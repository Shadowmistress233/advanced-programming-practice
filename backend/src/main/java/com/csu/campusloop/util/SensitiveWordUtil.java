package com.csu.campusloop.util;

import java.util.Arrays;
import java.util.List;

/**
 * 校园违禁词与敏感词基础过滤工具。
 */
public final class SensitiveWordUtil {

    private static final List<String> BLOCKED_WORDS = Arrays.asList(
            "管制刀具", "仿真枪", "烟花爆竹", "代考", "枪手", "刷单", "赌博", "博彩", "毒品", "色情"
    );

    private SensitiveWordUtil() {
    }

    public static String findHit(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String lower = text.toLowerCase();
        for (String word : BLOCKED_WORDS) {
            if (lower.contains(word.toLowerCase())) {
                return word;
            }
        }
        return null;
    }

    public static boolean contains(String text) {
        return findHit(text) != null;
    }
}
