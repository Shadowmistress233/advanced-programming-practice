package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.config.ExchangeOrderStatusEnum;
import com.csu.campusloop.entity.ExchangeOrder;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.mapper.ItemMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.ExchangeOrderDetailVO;
import com.csu.campusloop.vo.ExchangeOrderItemVO;
import com.csu.campusloop.vo.ExchangeOrderVO;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 流转单列表与详情视图拼装器（模块 03 内部协作类）：
 * 集中维护流转方式文案、详情 VO 组装、可执行动作判定与四步进度条计算。
 */
@Component
class ExchangeOrderViewAssembler {

    static final String MODE_EXCHANGE = "exchange";
    static final String MODE_CONSIGN = "consign";
    private static final String ROLE_FROM = "from";
    private static final String ROLE_TO = "to";

    private final ItemMapper itemMapper;
    private final UserMapper userMapper;

    ExchangeOrderViewAssembler(ItemMapper itemMapper, UserMapper userMapper) {
        this.itemMapper = itemMapper;
        this.userMapper = userMapper;
    }

    void fillListDisplay(List<ExchangeOrderVO> list) {
        for (ExchangeOrderVO vo : list) {
            vo.setTradeModeText(modeText(vo.getTradeMode()));
            vo.setOrderStatusText(ExchangeOrderStatusEnum.labelOf(vo.getOrderStatus()));
        }
    }

    ExchangeOrderDetailVO buildDetail(ExchangeOrder order, boolean isFrom) {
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

    String modeText(String tradeMode) {
        if (MODE_EXCHANGE.equals(tradeMode)) {
            return "以物易物";
        }
        if (MODE_CONSIGN.equals(tradeMode)) {
            return "低价寄售";
        }
        return "未知方式";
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
        return PermissionUtil.displayName(userMapper.selectById(userId));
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
}
