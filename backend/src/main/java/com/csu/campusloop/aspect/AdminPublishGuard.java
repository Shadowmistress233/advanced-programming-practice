package com.csu.campusloop.aspect;

import com.csu.campusloop.config.*;
import com.csu.campusloop.entity.Category;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.mapper.AdminAuditMapper;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/** 在模块 02 的写事务内复核分类及后台限发决定，与后台管理使用同一分类行锁。 */
@Aspect
@Component
public class AdminPublishGuard {
    private final AdminAuditMapper audit;

    public AdminPublishGuard(AdminAuditMapper audit) {
        this.audit = audit;
    }

    @Before("(execution(* com.csu.campusloop.mapper.ItemMapper.insert(..)) || "
            + "execution(* com.csu.campusloop.mapper.ItemMapper.updateEditableByOwner(..))) && args(item)")
    public void check(Item item) {
        Category category = audit.lockCategory(item.getCategoryId());
        if (category == null || !Integer.valueOf(1).equals(category.getIsShow())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "分类已删除或隐藏");
        }
        if (audit.publishingRestriction(item.getOwnerId()) != null) {
            throw new BizException(ErrorCode.CREDIT_RESTRICTED, "后台已限制该账号发布");
        }
    }
}
