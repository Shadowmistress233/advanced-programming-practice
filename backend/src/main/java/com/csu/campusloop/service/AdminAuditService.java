package com.csu.campusloop.service;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.config.*;
import com.csu.campusloop.dto.*;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.mapper.AdminAuditMapper;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.TreeSet;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAuditService {
    private final AdminAuditMapper mapper;
    private final ItemService items;
    private final CreditService credits;
    private final ApplicationEventPublisher events;
    private final AdminAuditTrail trail;

    public AdminAuditService(AdminAuditMapper mapper, ItemService items, CreditService credits,
                             ApplicationEventPublisher events, AdminAuditTrail trail) {
        this.mapper = mapper;
        this.items = items;
        this.credits = credits;
        this.events = events;
        this.trail = trail;
    }

    public PageResult<PendingItemVO> pending(LoginUser admin, String campus, Integer categoryId, PageQuery page) {
        PermissionUtil.checkRole(admin, "admin");
        PageHelper.startPage(page.getNormalizedPage(), page.getNormalizedPageSize());
        List<Item> list = mapper.pending(campus, categoryId);
        return PageResult.from(new PageInfo<>(list), list.stream().map(PendingItemVO::from).toList());
    }

    @OperLog(type = "ITEM_AUDIT", desc = "审核待上架物品")
    @Transactional(rollbackFor = Exception.class)
    public int audit(LoginUser admin, AuditDecision request) {
        PermissionUtil.checkRole(admin, "admin");
        boolean pass = request.getPass();
        if (!pass && (request.getReason() == null || request.getReason().isBlank())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "驳回原因必填");
        }
        var ids = new TreeSet<>(request.getItemIds());
        for (Integer id : ids) {
            Item item = mapper.lockItem(id);
            if (item == null || items.changeStatus(id, 0, pass ? 1 : 4) != 1) {
                throw new BizException(ErrorCode.INVALID_STATE, "物品已离开待审队列");
            }
            if (pass) {
                credits.changeScoreByRule(item.getOwnerId(), "publish", id, "物品审核通过");
            }
            trail.record(admin, "ITEM_AUDIT_RESULT", "itemId=" + id + (pass ? " status=1" : " status=4"));
            String decision = pass ? "已通过审核" : "被驳回：" + request.getReason();
            events.publishEvent(new AuditNotice(item.getOwnerId(), "物品审核结果", item.getTitle() + decision));
        }
        return ids.size();
    }
}
