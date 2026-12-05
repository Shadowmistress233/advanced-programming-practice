package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.config.ExchangeOrderStatusEnum;
import com.csu.campusloop.dto.ExchangeOrderCancelDTO;
import com.csu.campusloop.dto.ExchangeOrderCreateDTO;
import com.csu.campusloop.dto.ExchangeOrderQuery;
import com.csu.campusloop.entity.ExchangeOrder;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.ExchangeOrderMapper;
import com.csu.campusloop.mapper.ItemMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.ExchangeOrderService;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.ExchangeOrderCancelVO;
import com.csu.campusloop.vo.ExchangeOrderCreateVO;
import com.csu.campusloop.vo.ExchangeOrderDetailVO;
import com.csu.campusloop.vo.ExchangeOrderItemVO;
import com.csu.campusloop.vo.ExchangeOrderStatusVO;
import com.csu.campusloop.vo.ExchangeOrderVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 双模式流转服务实现（模块 03）。
 *
 * <p>关键约束：
 * <ol>
 *   <li>锁单一律用 {@code WHERE status = 1} 的条件更新 + 影响行数判定，禁止“先查后改”；</li>
 *   <li>交换模式固定按物品主键 ID 升序加锁，杜绝双向并发换物死锁；</li>
 *   <li>成对解锁只对 {@code status = 2} 生效，解锁失败仅记 warn、不阻断取消；</li>
 *   <li>站内通知属可丢消息，统一在事务提交后发送，通知失败不回滚主事务。</li>
 * </ol>
 */
@Service
public class ExchangeOrderServiceImpl implements ExchangeOrderService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeOrderServiceImpl.class);

    private static final String MODE_EXCHANGE = "exchange";
    private static final String MODE_CONSIGN = "consign";
    private static final String NOTIFY_TYPE_ORDER = "order";
    private static final String ROLE_FROM = "from";
    private static final String ROLE_TO = "to";
    private static final DateTimeFormatter ORDER_NO_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int STATUS_LOCKED = 2;
    private static final int STATUS_ON_SALE = 1;

    private final ExchangeOrderMapper orderMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final NotifyService notifyService;
    private final TransactionTemplate transactionTemplate;

    public ExchangeOrderServiceImpl(ExchangeOrderMapper orderMapper,
                                    ItemMapper itemMapper,
                                    UserMapper userMapper,
                                    NotifyService notifyService,
                                    PlatformTransactionManager transactionManager) {
        this.orderMapper = orderMapper;
        this.itemMapper = itemMapper;
        this.userMapper = userMapper;
        this.notifyService = notifyService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeOrderCreateVO create(ExchangeOrderCreateDTO dto, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);
        Integer currentUserId = current.getUserId();
        Integer targetItemId = dto.getItemId();
        boolean isExchange = MODE_EXCHANGE.equals(dto.getTradeMode());

        // 1. 目标物品必须在售、未删除且非本人发布（不区分“不存在”与“不可操作”，避免探测他人下架物品）
        Item target = itemMapper.selectById(targetItemId);
        if (target == null || Integer.valueOf(1).equals(target.getIsDeleted())
                || !Integer.valueOf(STATUS_ON_SALE).equals(target.getStatus())) {
            throw new BizException(ErrorCode.INVALID_STATE, "该物品当前不可发起流转");
        }
        if (currentUserId.equals(target.getOwnerId())) {
            throw new BizException(ErrorCode.INVALID_STATE, "不能向自己发布的物品发起流转");
        }
        // 2. 流转方式必须与目标物品一致，前端传错模式不得顺手改写物品属性
        if (!dto.getTradeMode().equals(target.getTradeMode())) {
            throw new BizException(ErrorCode.INVALID_STATE, "流转方式与目标物品不一致");
        }

        // 3. 交换模式：换出物品必须属于发起人、在售、未删除且不同于目标物品
        Item offer = null;
        if (isExchange) {
            if (dto.getOfferItemId() == null) {
                throw new BizException(ErrorCode.PARAM_ERROR, "以物易物需选择一件本人换出物品");
            }
            if (dto.getOfferItemId().equals(targetItemId)) {
                throw new BizException(ErrorCode.INVALID_STATE, "换出物品不能与目标物品相同");
            }
            offer = itemMapper.selectById(dto.getOfferItemId());
            if (offer == null || Integer.valueOf(1).equals(offer.getIsDeleted())
                    || !Integer.valueOf(STATUS_ON_SALE).equals(offer.getStatus())
                    || !currentUserId.equals(offer.getOwnerId())) {
                throw new BizException(ErrorCode.INVALID_STATE, "换出物品不在售或不属于本人");
            }
        }

        // 4. 条件更新锁单：交换模式按主键 ID 升序依次加锁，任一失败整体回滚返回 2101
        List<Integer> lockedItems = new ArrayList<>();
        if (isExchange) {
            int firstId = Math.min(targetItemId, dto.getOfferItemId());
            int secondId = Math.max(targetItemId, dto.getOfferItemId());
            if (itemMapper.changeStatus(firstId, STATUS_ON_SALE, STATUS_LOCKED) != 1
                    || itemMapper.changeStatus(secondId, STATUS_ON_SALE, STATUS_LOCKED) != 1) {
                throw new BizException(ErrorCode.ITEM_ALREADY_LOCKED);
            }
            lockedItems.add(targetItemId);
            lockedItems.add(dto.getOfferItemId());
        } else {
            if (itemMapper.changeStatus(targetItemId, STATUS_ON_SALE, STATUS_LOCKED) != 1) {
                throw new BizException(ErrorCode.ITEM_ALREADY_LOCKED);
            }
            lockedItems.add(targetItemId);
        }

        // 5. 写入单据：order_status = 0，confirm_time / verify_code 留空
        ExchangeOrder order = new ExchangeOrder();
        order.setOrderNo(nextOrderNo());
        order.setItemId(targetItemId);
        order.setOfferItemId(isExchange ? dto.getOfferItemId() : null);
        order.setFromUserId(currentUserId);
        order.setToUserId(target.getOwnerId());
        order.setTradeMode(dto.getTradeMode());
        order.setOrderStatus(ExchangeOrderStatusEnum.PENDING.getCode());
        orderMapper.insert(order);

        // 6. 事务提交后通知物品所有者（通知失败仅记 warn，不回滚锁单）
        String modeText = isExchange ? "以物易物" : "低价寄售";
        StringBuilder content = new StringBuilder()
                .append("「").append(displayName(current)).append("」对你在售的「")
                .append(target.getTitle()).append("」发起了").append(modeText)
                .append("，单号 ").append(order.getOrderNo()).append("，请及时确认。");
        if (dto.getMessage() != null && !dto.getMessage().isBlank()) {
            content.append("留言：").append(trimForNotify(dto.getMessage()));
        }
        notifyAfterCommit(target.getOwnerId(), "收到新的" + modeText + "请求", content.toString(), NOTIFY_TYPE_ORDER);

        return new ExchangeOrderCreateVO(order.getId(), order.getOrderNo(),
                ExchangeOrderStatusEnum.PENDING.getCode(), lockedItems);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeOrderStatusVO confirm(Integer orderId, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        ExchangeOrder order = requireParticipant(orderId, current);

        // 仅物品所有者（to_user_id）可确认接单
        if (!current.getUserId().equals(order.getToUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅物品所有者可确认接单");
        }
        if (!ExchangeOrderStatusEnum.canTransit(order.getOrderStatus(), ExchangeOrderStatusEnum.CONFIRMED.getCode())) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }
        if (orderMapper.confirmOrder(orderId) != 1) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }

        notifyAfterCommit(order.getFromUserId(), "对方已确认接单",
                "你的流转单 " + order.getOrderNo() + " 已由物品所有者确认接单，请在 48 小时内预约面交。",
                NOTIFY_TYPE_ORDER);
        return new ExchangeOrderStatusVO(orderId, ExchangeOrderStatusEnum.CONFIRMED.getCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeOrderCancelVO cancel(ExchangeOrderCancelDTO dto, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        if (dto.getCloseReason() == null || dto.getCloseReason().isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "取消原因不能为空");
        }
        ExchangeOrder order = requireParticipant(dto.getId(), current);

        // 仅 0/1/2 可取消，3/4/5 为终态
        if (!ExchangeOrderStatusEnum.canTransit(order.getOrderStatus(), ExchangeOrderStatusEnum.CANCELLED.getCode())) {
            throw new BizException(ErrorCode.INVALID_STATE, "当前状态不允许取消该流转单");
        }
        String reason = dto.getCloseReason().trim();
        if (orderMapper.cancelOrder(order.getId(), order.getOrderStatus(), reason) != 1) {
            throw new BizException(ErrorCode.INVALID_STATE, "流转单状态已变化，请刷新后重试");
        }
        List<Integer> unlockedItems = unlockItems(order);

        Integer peerId = current.getUserId().equals(order.getFromUserId())
                ? order.getToUserId() : order.getFromUserId();
        notifyAfterCommit(peerId, "流转单已取消",
                "流转单 " + order.getOrderNo() + " 已被对方取消，原因：" + reason + "，物品已解锁回在售状态。",
                NOTIFY_TYPE_ORDER);

        return new ExchangeOrderCancelVO(order.getId(),
                ExchangeOrderStatusEnum.CANCELLED.getCode(), unlockedItems);
    }

    @Override
    public PageResult<ExchangeOrderVO> pageMine(ExchangeOrderQuery query, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        String roleType = normalizeRoleType(query.getRoleType());
        Integer orderStatus = query.getOrderStatus();
        if (orderStatus != null && ExchangeOrderStatusEnum.of(orderStatus) == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "流转单状态取值非法");
        }

        PageHelper.startPage(query.getNormalizedPage(), query.getNormalizedPageSize());
        List<ExchangeOrderVO> list = orderMapper.selectMinePage(current.getUserId(), roleType, orderStatus);
        PageInfo<ExchangeOrderVO> pageInfo = new PageInfo<>(list);
        for (ExchangeOrderVO vo : list) {
            vo.setTradeModeText(modeText(vo.getTradeMode()));
            vo.setOrderStatusText(ExchangeOrderStatusEnum.labelOf(vo.getOrderStatus()));
        }
        return PageResult.from(pageInfo, list);
    }

    @Override
    public ExchangeOrderDetailVO detail(Integer orderId, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        // 接口 #11 的错误码只有 1003/1005：单据不存在与无权查看统一返回 1003，避免按 ID 探测他人单据
        ExchangeOrder order = orderId == null ? null : orderMapper.selectById(orderId);
        if (order == null || !isParticipant(order, current)) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权查看该流转单");
        }
        boolean isFrom = current.getUserId().equals(order.getFromUserId());

        ExchangeOrderDetailVO vo = new ExchangeOrderDetailVO();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTradeMode(order.getTradeMode());
        vo.setTradeModeText(modeText(order.getTradeMode()));
        vo.setOrderStatus(order.getOrderStatus());
        vo.setOrderStatusText(ExchangeOrderStatusEnum.labelOf(order.getOrderStatus()));
        vo.setFromUserId(order.getFromUserId());
        vo.setToUserId(order.getToUserId());
        vo.setFromUserName(loadUserName(order.getFromUserId()));
        vo.setToUserName(loadUserName(order.getToUserId()));
        vo.setRoleType(isFrom ? ROLE_FROM : ROLE_TO);
        vo.setItem(buildItemVO(order.getItemId()));
        if (order.getOfferItemId() != null) {
            vo.setOfferItem(buildItemVO(order.getOfferItemId()));
        }
        vo.setConfirmTime(order.getConfirmTime());
        vo.setAppointTime(order.getAppointTime());
        vo.setAppointPlace(order.getAppointPlace());
        vo.setFinishTime(order.getFinishTime());
        vo.setCreateTime(order.getCreateTime());
        vo.setCloseReason(order.getCloseReason());
        vo.setAllowedActions(resolveAllowedActions(order, isFrom));
        vo.setSteps(buildSteps(order.getOrderStatus()));
        return vo;
    }

    @Override
    public int closeTimeoutOrders(LocalDateTime now) {
        LocalDateTime pendingDeadline = now.minusHours(24);
        LocalDateTime confirmedDeadline = now.minusHours(48);
        List<ExchangeOrder> candidates = orderMapper.selectTimeoutOrders(pendingDeadline, confirmedDeadline);
        if (candidates.isEmpty()) {
            return 0;
        }
        int closed = 0;
        for (ExchangeOrder order : candidates) {
            try {
                // 每单独立事务：单笔失败不影响其他单据，下次巡检自动重试
                Boolean done = transactionTemplate.execute(status ->
                        closeOneTimeoutOrder(order, pendingDeadline, confirmedDeadline));
                if (Boolean.TRUE.equals(done)) {
                    closed++;
                }
            } catch (Exception ex) {
                log.warn("Close timeout order failed, orderId={}: {}", order.getId(), ex.getMessage());
            }
        }
        if (closed > 0) {
            log.info("Timeout inspection closed {} exchange order(s) at {}", closed, now);
        }
        return closed;
    }

    /**
     * 单笔超时关单（在独立事务内执行）：条件更新胜出者才解锁物品并发送通知。
     */
    private boolean closeOneTimeoutOrder(ExchangeOrder order, LocalDateTime pendingDeadline,
                                         LocalDateTime confirmedDeadline) {
        int updated;
        String reason;
        if (Integer.valueOf(ExchangeOrderStatusEnum.PENDING.getCode()).equals(order.getOrderStatus())) {
            updated = orderMapper.closePendingTimeout(order.getId(), pendingDeadline);
            reason = "超时未接单，系统自动取消";
        } else {
            updated = orderMapper.closeConfirmedTimeout(order.getId(), confirmedDeadline);
            reason = "超时未预约面交，系统自动取消";
        }
        if (updated != 1) {
            return false;
        }
        unlockItems(order);
        String content = "流转单 " + order.getOrderNo() + " " + reason + "，物品已解锁回在售状态。";
        notifyAfterCommit(order.getFromUserId(), "流转单已超时关闭", content, NOTIFY_TYPE_ORDER);
        notifyAfterCommit(order.getToUserId(), "流转单已超时关闭", content, NOTIFY_TYPE_ORDER);
        return true;
    }

    /**
     * 成对解锁：目标物品与换出物品由 2 锁定态回 1 在售态。
     * 解锁失败（物品已被后台下架等）只记 warn，不阻断取消事务。
     */
    private List<Integer> unlockItems(ExchangeOrder order) {
        List<Integer> unlocked = new ArrayList<>();
        if (unlockOne(order.getItemId())) {
            unlocked.add(order.getItemId());
        }
        if (order.getOfferItemId() != null && !order.getOfferItemId().equals(order.getItemId())
                && unlockOne(order.getOfferItemId())) {
            unlocked.add(order.getOfferItemId());
        }
        return unlocked;
    }

    private boolean unlockOne(Integer itemId) {
        int affected = itemMapper.changeStatus(itemId, STATUS_LOCKED, STATUS_ON_SALE);
        if (affected == 0) {
            log.warn("Unlock item skipped, itemId={} is not in locked state", itemId);
            return false;
        }
        return true;
    }

    /**
     * 查询单据并校验当前用户为参与方（发起方或物品所有者），否则 1003。
     */
    private ExchangeOrder requireParticipant(Integer orderId, LoginUser current) {
        if (orderId == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "流转单 ID 不能为空");
        }
        ExchangeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ErrorCode.INVALID_STATE, "流转单不存在");
        }
        if (!isParticipant(order, current)) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权查看或操作该流转单");
        }
        return order;
    }

    private boolean isParticipant(ExchangeOrder order, LoginUser current) {
        return current != null && current.getUserId() != null
                && (current.getUserId().equals(order.getFromUserId())
                || current.getUserId().equals(order.getToUserId()));
    }

    private ExchangeOrderItemVO buildItemVO(Integer itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BizException(ErrorCode.INVALID_STATE, "流转单关联物品已不存在");
        }
        ExchangeOrderItemVO vo = new ExchangeOrderItemVO();
        vo.setItemId(item.getId());
        vo.setTitle(item.getTitle());
        vo.setCoverUrl(item.getCoverUrl());
        vo.setTradeMode(item.getTradeMode());
        vo.setTradeModeText(modeText(item.getTradeMode()));
        vo.setExpectItem(item.getExpectItem());
        vo.setPrice(item.getPrice());
        vo.setCampus(item.getCampus());
        vo.setConditionLevel(item.getConditionLevel());
        vo.setOwnerId(item.getOwnerId());
        vo.setOwnerName(loadUserName(item.getOwnerId()));
        vo.setStatus(item.getStatus());
        return vo;
    }

    private String loadUserName(Integer userId) {
        if (userId == null) {
            return "";
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return "";
        }
        return user.getRealName() != null && !user.getRealName().isBlank()
                ? user.getRealName() : user.getUsername();
    }

    /**
     * 按“当前身份 + 状态机”计算可执行动作，前端只渲染、不自行推断。
     */
    private List<String> resolveAllowedActions(ExchangeOrder order, boolean isFrom) {
        List<String> actions = new ArrayList<>();
        Integer status = order.getOrderStatus();
        if (ExchangeOrderStatusEnum.isTerminal(status)) {
            return actions;
        }
        if (Integer.valueOf(ExchangeOrderStatusEnum.PENDING.getCode()).equals(status) && !isFrom) {
            actions.add("confirm");
        }
        if (ExchangeOrderStatusEnum.canTransit(status, ExchangeOrderStatusEnum.CANCELLED.getCode())) {
            actions.add("cancel");
        }
        return actions;
    }

    private List<ExchangeOrderDetailVO.Step> buildSteps(Integer status) {
        List<ExchangeOrderDetailVO.Step> steps = new ArrayList<>();
        int[] codes = {
                ExchangeOrderStatusEnum.PENDING.getCode(),
                ExchangeOrderStatusEnum.CONFIRMED.getCode(),
                ExchangeOrderStatusEnum.APPOINTED.getCode(),
                ExchangeOrderStatusEnum.FINISHED.getCode()
        };
        boolean abnormal = status != null
                && (status == ExchangeOrderStatusEnum.CANCELLED.getCode()
                || status == ExchangeOrderStatusEnum.BREACHED.getCode());
        for (int code : codes) {
            String state;
            if (abnormal) {
                state = "skipped";
            } else if (status != null && code < status) {
                state = "done";
            } else if (status != null && code == status) {
                state = ExchangeOrderStatusEnum.FINISHED.getCode() == status ? "done" : "current";
            } else {
                state = "todo";
            }
            steps.add(new ExchangeOrderDetailVO.Step(code, ExchangeOrderStatusEnum.labelOf(code), state));
        }
        return steps;
    }

    private String normalizeRoleType(String roleType) {
        if (roleType == null || roleType.isBlank()) {
            return null;
        }
        String normalized = roleType.trim();
        if (!ROLE_FROM.equals(normalized) && !ROLE_TO.equals(normalized)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "roleType 仅支持 from 或 to");
        }
        return normalized;
    }

    private String modeText(String tradeMode) {
        if (MODE_EXCHANGE.equals(tradeMode)) {
            return "以物易物";
        }
        if (MODE_CONSIGN.equals(tradeMode)) {
            return "低价寄售";
        }
        return "未知方式";
    }

    /**
     * 单号规则：CL + yyyyMMdd + 6 位随机流水（唯一性由 uk_order_no 兜底，冲突按 2102 返回，不重试）。
     */
    private String nextOrderNo() {
        String datePart = LocalDate.now().format(ORDER_NO_DATE);
        int seq = RANDOM.nextInt(1_000_000);
        return "CL" + datePart + String.format("%06d", seq);
    }

    private String displayName(LoginUser current) {
        if (current.getRealName() != null && !current.getRealName().isBlank()) {
            return current.getRealName();
        }
        return current.getUsername() != null ? current.getUsername() : "同学";
    }

    private String trimForNotify(String message) {
        String trimmed = message.trim();
        return trimmed.length() > 120 ? trimmed.substring(0, 120) + "…" : trimmed;
    }

    /**
     * 站内通知在事务提交后发送：通知属可丢消息，失败仅记 warn，绝不回滚锁单/取消等主事务。
     *
     * <p>实现说明：{@code TransactionSynchronization.afterCommit} 在提交线程内同步回调
     * （非独立线程池），因此通知耗时会计入本次请求；考虑到通知写入为单条 insert 且失败不阻断主流程，
     * 这里不再引入 @Async 线程池，避免额外配置与线程泄漏风险。
     */
    private void notifyAfterCommit(Integer userId, String title, String content, String notifyType) {
        if (userId == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notifyService.send(userId, title, content, notifyType);
                }
            });
        } else {
            notifyService.send(userId, title, content, notifyType);
        }
    }
}