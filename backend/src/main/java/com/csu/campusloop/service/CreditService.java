package com.csu.campusloop.service;

/**
 * 诚信积分底座服务（模块 07 核心规则封装，供其他模块单向调用）。
 */
public interface CreditService {

    /**
     * 按配置字典规则变动用户诚信积分并记录流水。
     */
    void changeScoreByRule(Integer userId, String reasonType, Integer refId, String remark);

    /**
     * 按指定分值变动用户诚信积分并记录流水（用于申诉回补等场景）。
     */
    void changeScore(Integer userId, int delta, String reasonType, Integer refId, String remark);

    /**
     * 诚信积分 4 档等级映射的唯一出处。
     */
    static String resolveLevel(int score) {
        if (score >= 95) {
            return "信用极佳";
        }
        if (score >= 80) {
            return "信用良好";
        }
        if (score >= 60) {
            return "信用正常";
        }
        return "信用受限";
    }
}
