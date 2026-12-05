package com.csu.campusloop.util;

import java.util.Locale;

/**
 * 全站统一 Redis 键规范（前缀 cl:）。
 */
public final class RedisKey {

    private static final String PREFIX = "cl:";

    private RedisKey() {
    }

    public static String loginFail(String username) {
        String normalized = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        return PREFIX + "auth:fail:" + normalized;
    }

    public static String authCode(String studentNo) {
        return PREFIX + "auth:code:" + studentNo;
    }

    public static String userTag(Integer userId) {
        return PREFIX + "tag:weight:" + userId;
    }

    public static String hotItems(String campus) {
        return PREFIX + "hot:items:" + (campus == null || campus.isBlank() ? "ALL" : campus);
    }

    public static String activityQuota(Integer activityId) {
        return PREFIX + "activity:quota:" + activityId;
    }
}
