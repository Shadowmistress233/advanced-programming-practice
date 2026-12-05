package com.csu.campusloop.aspect;

import com.csu.campusloop.mapper.OperLogMapper;
import com.csu.campusloop.vo.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作审计切面（模块 14 底座）：
 * 方法执行前后提取操作人（确保退出销毁 Session 前与登录后写入 Session 均能准确记录），
 * 异常静默不阻断主业务，严禁记录密码。
 */
@Aspect
@Component
public class OperLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperLogAspect.class);
    private static final ThreadLocal<StringBuilder> EXTRA_DETAIL = new ThreadLocal<>();

    private final OperLogMapper operLogMapper;

    public OperLogAspect(OperLogMapper operLogMapper) {
        this.operLogMapper = operLogMapper;
    }

    /** 允许被 @OperLog 标注的业务方法附加本次关键单号/结果摘要，合并写入同一条审计日志。 */
    public static void appendDetail(String detail) {
        if (detail == null || detail.isBlank()) {
            return;
        }
        StringBuilder sb = EXTRA_DETAIL.get();
        if (sb != null) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(detail.trim());
        }
    }

    @Around("@annotation(operLogAnnotation)")
    public Object aroundOperLog(ProceedingJoinPoint pjp, OperLog operLogAnnotation) throws Throwable {
        LoginUser beforeUser = extractLoginUser();
        EXTRA_DETAIL.set(new StringBuilder());
        Object result;
        String detail;
        try {
            result = pjp.proceed();
            StringBuilder sb = EXTRA_DETAIL.get();
            detail = sb != null ? sb.toString() : "";
        } finally {
            EXTRA_DETAIL.remove();
        }
        try {
            LoginUser actualUser = extractLoginUser();
            if (actualUser == null) {
                actualUser = beforeUser;
            }
            com.csu.campusloop.entity.OperLog record = new com.csu.campusloop.entity.OperLog();
            record.setOperType(operLogAnnotation.type());
            String baseDesc = operLogAnnotation.desc().isBlank()
                    ? pjp.getSignature().getName()
                    : operLogAnnotation.desc();
            String desc = detail.isEmpty() ? baseDesc : baseDesc + " [" + detail + "]";
            record.setOperDesc(desc.length() > 250 ? desc.substring(0, 250) : desc);
            if (actualUser != null) {
                record.setUserId(actualUser.getUserId());
                record.setUserName(actualUser.getUsername());
                record.setRole(actualUser.getRole());
            }
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                record.setIpAddress(attrs.getRequest().getRemoteAddr());
            }
            operLogMapper.insert(record);
            log.info("OperLog recorded: type={}, user={}, ip={}",
                    record.getOperType(), record.getUserName(), record.getIpAddress());
        } catch (Exception ex) {
            log.warn("Failed to persist oper_log (non-blocking): {}", ex.getMessage());
        }
        return result;
    }

    private LoginUser extractLoginUser() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        try {
            Object userObj = session.getAttribute(LoginUser.SESSION_KEY);
            return (userObj instanceof LoginUser) ? (LoginUser) userObj : null;
        } catch (IllegalStateException ex) {
            return null;
        }
    }
}
