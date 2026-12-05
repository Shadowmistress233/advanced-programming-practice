package com.csu.campusloop.service;

import com.csu.campusloop.entity.OperLog;
import com.csu.campusloop.mapper.OperLogMapper;
import com.csu.campusloop.vo.LoginUser;
import org.springframework.stereotype.Component;

/** 补充审核结果摘要，仅保存业务编号与已验证的动作。 */
@Component
public class AdminAuditTrail {
    private final OperLogMapper logs;

    public AdminAuditTrail(OperLogMapper logs) {
        this.logs = logs;
    }

    public void record(LoginUser admin, String type, String summary) {
        OperLog entry = new OperLog();
        entry.setUserId(admin.getUserId());
        entry.setUserName(admin.getUsername());
        entry.setRole(admin.getRole());
        entry.setOperType(type);
        entry.setOperDesc(summary);
        logs.insert(entry);
    }
}
