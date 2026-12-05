package com.csu.campusloop.service.impl;

import java.util.HashMap;
import java.util.Map;
import org.junit.Assert;
import org.junit.Test;

/**
 * 技能互补判定单元测试（模块 04）：固定「双向 complementary / 单向 highlyComplementary」口径，
 * 并覆盖“技能名带空格或全角字符仍能准确命中”的验收点。
 */
public class SkillComplementaryTest {

    private static Map<String, String> map(String... pairs) {
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(SkillServiceImpl.normalizeSkillName(pairs[i]), pairs[i + 1]);
        }
        return result;
    }

    @Test
    public void testBidirectionalMatch() {
        // A：提供 Java 辅导 / 需要 吉他；B：提供 吉他 / 需要 Java 辅导
        Map<String, String> myProvides = map("Java 辅导", "Java 辅导");
        Map<String, String> myNeeds = map("吉他", "吉他");
        Map<String, String> publisherProvides = map("吉他", "吉他");
        Map<String, String> publisherNeeds = map("Ｊａｖａ辅导", "Ｊａｖａ辅导");

        SkillServiceImpl.ComplementaryMatch match = SkillServiceImpl.matchComplementary(
                myProvides, myNeeds, publisherProvides, publisherNeeds);

        Assert.assertTrue("双向命中应为高度互补", match.isComplementary());
        Assert.assertTrue(match.isHighlyComplementary());
        Assert.assertEquals(2, match.getMatchTags().size());
        Assert.assertTrue(match.getMatchTags().contains("吉他"));
    }

    @Test
    public void testOneWayMatchIsNotHighlyComplementary() {
        // 对方提供我需要的吉他，但对方需要摄影、我并不能提供 → 仅单向命中
        Map<String, String> myProvides = map("Java 辅导", "Java 辅导");
        Map<String, String> myNeeds = map("吉他", "吉他");
        Map<String, String> publisherProvides = map("吉他", "吉他");
        Map<String, String> publisherNeeds = map("摄影", "摄影");

        SkillServiceImpl.ComplementaryMatch match = SkillServiceImpl.matchComplementary(
                myProvides, myNeeds, publisherProvides, publisherNeeds);

        Assert.assertFalse("仅单向命中不应判为高度互补", match.isComplementary());
        Assert.assertTrue("单向命中作为弱提示", match.isHighlyComplementary());
        Assert.assertEquals(1, match.getMatchTags().size());
        Assert.assertEquals("吉他", match.getMatchTags().get(0));
    }

    @Test
    public void testNoMatch() {
        SkillServiceImpl.ComplementaryMatch match = SkillServiceImpl.matchComplementary(
                map("Java 辅导", "Java 辅导"), map("吉他", "吉他"),
                map("篮球", "篮球"), map("日语", "日语"));
        Assert.assertFalse(match.isComplementary());
        Assert.assertFalse(match.isHighlyComplementary());
        Assert.assertTrue(match.getMatchTags().isEmpty());
    }

    @Test
    public void testFullWidthAndSpaceInsensitiveMatch() {
        // 我的“需要”写法带全角与空格，对方“提供”为半角 → 归一化后仍应命中双向互补
        SkillServiceImpl.ComplementaryMatch result = SkillServiceImpl.matchComplementary(
                map("摄影", "摄影"), map("Ｊａｖａ 辅导", "Java 辅导"),
                map("java辅导", "Java 辅导"), map("摄影", "摄影"));

        Assert.assertTrue("全角/空格差异不应影响互补判定", result.isComplementary());
        Assert.assertTrue(result.getMatchTags().contains("Java 辅导"));
    }
}