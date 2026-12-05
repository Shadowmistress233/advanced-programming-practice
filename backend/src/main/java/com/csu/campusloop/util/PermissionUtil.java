package com.csu.campusloop.util;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.vo.LoginUser;

/**
 * 权限与资源归属校验工具类。
 */
public final class PermissionUtil {

    private PermissionUtil() {
    }

    public static void checkLoggedIn(LoginUser current) {
        if (current == null || current.getUserId() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
    }

    public static void checkRole(LoginUser current, String... allowedRoles) {
        checkLoggedIn(current);
        for (String role : allowedRoles) {
            if (role.equals(current.getRole())) {
                return;
            }
        }
        throw new BizException(ErrorCode.FORBIDDEN);
    }

    public static void checkAuthenticatedStudent(LoginUser current) {
        checkRole(current, "student");
        if (!Integer.valueOf(1).equals(current.getAuthStatus())) {
            throw new BizException(ErrorCode.FORBIDDEN, "请先完成校园身份认证");
        }
    }

    public static void checkOwner(Integer currentUserId, Integer ownerId) {
        if (currentUserId == null || !currentUserId.equals(ownerId)) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅允许操作本人发布的资源");
        }
    }

    public static String displayName(User user) {
        return user == null ? "" : displayName(user.getRealName(), user.getUsername(), "");
    }

    public static String displayName(LoginUser user, String fallback) {
        return user == null ? fallback : displayName(user.getRealName(), user.getUsername(), fallback);
    }

    public static String displayName(String realName, String username, String fallback) {
        if (realName != null && !realName.isBlank()) {
            return realName;
        }
        return (username != null && !username.isBlank()) ? username : fallback;
    }
}
