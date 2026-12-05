package com.csu.campusloop.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * 密码哈希工具类：全站统一使用 jBCrypt 不可逆哈希。
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean matches(String rawPassword, String encodedHash) {
        if (rawPassword == null || encodedHash == null || encodedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, encodedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
