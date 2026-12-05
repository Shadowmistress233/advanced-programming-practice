package com.csu.campusloop.service;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.config.*;
import com.csu.campusloop.dto.*;
import com.csu.campusloop.entity.*;
import com.csu.campusloop.mapper.*;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
    private static final Set<String> TYPES = Set.of("虚假描述", "违禁物品", "恶意爽约", "骚扰辱骂");
    private static final String APPEAL = "积分申诉";
    private static final Pattern CREDIT_REF = Pattern.compile("^\\[creditLogId=([0-9]{1,10})\\] ");
    private final ReportMapper reports;
    private final AdminAuditMapper audit;
    private final UserMapper users;
    private final ItemService items;
    private final CreditService credits;
    private final ApplicationEventPublisher events;
    private final AdminAuditTrail trail;

    public ReportService(ReportMapper reports, AdminAuditMapper audit, UserMapper users, ItemService items,
                         CreditService credits, ApplicationEventPublisher events, AdminAuditTrail trail) {
        this.reports = reports;
        this.audit = audit;
        this.users = users;
        this.items = items;
        this.credits = credits;
        this.events = events;
        this.trail = trail;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> submit(LoginUser user, ReportSubmission request) {
        PermissionUtil.checkLoggedIn(user);
        if (!TYPES.contains(request.getReportType())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请选择普通举报类型");
        }
        if (request.getItemId() != null && audit.lockItem(request.getItemId()) == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "举报物品不存在");
        }
        Report report = new Report();
        report.setItemId(request.getItemId());
        report.setReportType(request.getReportType());
        report.setReportContent(request.getReportContent());
        report.setReporterId(user.getUserId());
        report.setHandleStatus(0);
        reports.insert(report);
        return Map.of("reportId", report.getId(), "handleStatus", 0);
    }

    public PageResult<ReportVO> list(LoginUser admin, Integer status, String type, PageQuery page) {
        PermissionUtil.checkRole(admin, "admin");
        if (status != null && (status < 0 || status > 2)) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }
        PageHelper.startPage(page.getNormalizedPage(), page.getNormalizedPageSize());
        List<Report> list = audit.reports(status, type);
        return PageResult.from(new PageInfo<>(list), list.stream().map(ReportVO::from).toList());
    }

    @OperLog(type = "REPORT_HANDLE", desc = "处理举报或复核积分申诉")
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Map<String, Integer> handle(LoginUser admin, Integer id, ReportDecision decision) {
        PermissionUtil.checkRole(admin, "admin");
        Report report = audit.lockReport(id);
        int status = decision.getHandleStatus();
        if (report == null || audit.closeReport(id, status, admin.getUsername()) != 1) {
            throw new BizException(ErrorCode.INVALID_STATE, "工单不存在或已处理");
        }
        String action = decision.getAction().trim();
        String remark = decision.getRemark();
        if (status == 2) {
            if (!Set.of("reject", "驳回", "驳回申请", "驳回举报", "驳回申诉").contains(action)
                    || remark == null || remark.isBlank()) {
                throw new BizException(ErrorCode.PARAM_ERROR, "驳回须选择驳回动作并填写理由");
            }
        } else if (APPEAL.equals(report.getReportType())) {
            refund(report, action, remark);
        } else {
            penalize(report, action, admin);
        }
        trail.record(admin, "REPORT_HANDLE_RESULT", "reportId=" + id + " status=" + status + " action=" + action);
        String result = "工单 #" + id + "：" + action + (remark == null ? "" : "，" + remark);
        events.publishEvent(new AuditNotice(report.getReporterId(), "工单处理结果", result));
        return Map.of("reportId", id, "handleStatus", status);
    }

    private void penalize(Report report, String action, LoginUser admin) {
        Item item = report.getItemId() == null ? null : audit.lockItem(report.getItemId());
        if (item == null) {
            throw new BizException(ErrorCode.INVALID_STATE, "无法核实被处置对象");
        }
        Integer owner = item.getOwnerId();
        switch (action) {
            case "offShelf", "下架物品" -> {
                if (!Set.of(0, 1).contains(item.getStatus())
                        || items.changeStatus(item.getId(), item.getStatus(), 4) != 1) {
                    throw new BizException(ErrorCode.INVALID_STATE);
                }
            }
            case "deduct", "扣分" -> credits.changeScoreByRule(owner, "report_valid", report.getId(), "举报核实");
            case "restrict", "限制发布" -> {
                users.selectByIdForUpdate(owner);
                audit.restrictPublishing(admin.getUserId(), admin.getUsername(), owner);
            }
            case "disable", "停用账号" -> {
                if (audit.disableAccount(owner) != 1) {
                    throw new BizException(ErrorCode.INVALID_STATE);
                }
            }
            default -> throw new BizException(ErrorCode.PARAM_ERROR, "不支持的违规处置动作");
        }
    }

    private void refund(Report report, String action, String remark) {
        boolean transfer = "转扣违约方".equals(action) || "transfer".equals(action);
        if (!transfer && !Set.of("refund", "回补积分").contains(action)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "不支持的申诉处置动作");
        }
        var match = CREDIT_REF.matcher(Objects.toString(report.getReportContent(), ""));
        if (!match.find() || Long.parseLong(match.group(1)) > Integer.MAX_VALUE) {
            throw new BizException(ErrorCode.INVALID_STATE, "工单缺少有效扣分流水");
        }
        int ref = Integer.parseInt(match.group(1));
        CreditLog log = audit.lockCredit(ref);
        if (log == null || !report.getReporterId().equals(log.getUserId()) || log.getChangeValue() >= 0
                || audit.existingRefund(ref, log.getUserId()) != null) {
            throw new BizException(ErrorCode.INVALID_STATE, "流水无法回补");
        }
        if (transfer) {
            if (!"timeout".equals(log.getReasonType()) || remark == null || remark.isBlank()) {
                throw new BizException(ErrorCode.PARAM_ERROR, "转扣须关联超时单并说明归责");
            }
            Integer counterparty = audit.timeoutCounterparty(log.getRefId(), log.getUserId());
            if (counterparty == null) {
                throw new BizException(ErrorCode.INVALID_STATE, "无法从原单核实违约方");
            }
            credits.changeScore(counterparty, -10, "no_show", log.getRefId(), remark);
        }
        credits.changeScore(log.getUserId(), -log.getChangeValue(), "appeal_refund", ref, remark);
    }
}
