package com.csu.campusloop.service.impl;

import org.junit.Assert;
import org.junit.Test;

/**
 * 技能名归一化单元测试（模块 04）：覆盖“带空格或全角字符仍能准确命中高度互补”的验收点。
 */
public class SkillNameNormalizeTest {

    @Test
    public void testTrimAndIgnoreCase() {
        Assert.assertEquals("java辅导", SkillServiceImpl.normalizeSkillName("  Java 辅导 "));
        Assert.assertEquals(SkillServiceImpl.normalizeSkillName("吉他"),
                SkillServiceImpl.normalizeSkillName(" 吉 他 "));
    }

    @Test
    public void testFullWidthToHalfWidth() {
        Assert.assertEquals("java辅导", SkillServiceImpl.normalizeSkillName("Ｊａｖａ辅导"));
        Assert.assertEquals(SkillServiceImpl.normalizeSkillName("吉他"),
                SkillServiceImpl.normalizeSkillName("吉他\u3000"));
    }

    @Test
    public void testDifferentSkillsNotMatched() {
        Assert.assertNotEquals(SkillServiceImpl.normalizeSkillName("Java 辅导"),
                SkillServiceImpl.normalizeSkillName("吉他"));
    }

    @Test
    public void testNullAndBlank() {
        Assert.assertEquals("", SkillServiceImpl.normalizeSkillName(null));
        Assert.assertEquals("", SkillServiceImpl.normalizeSkillName("   "));
    }

    /**
     * LIKE 转义：% 与 _ 必须转成字面量，'!' 自身需先自转义（顺序敏感）。
     */
    @Test
    public void testEscapeLike() {
        Assert.assertEquals("100!%", SkillServiceImpl.escapeLike("100%"));
        Assert.assertEquals("a!_b", SkillServiceImpl.escapeLike("a_b"));
        Assert.assertEquals("a!!b", SkillServiceImpl.escapeLike("a!b"));
        Assert.assertEquals("!!!%", SkillServiceImpl.escapeLike("!%"));
        Assert.assertEquals("java辅导", SkillServiceImpl.escapeLike("java辅导"));
        Assert.assertNull(SkillServiceImpl.escapeLike(null));
    }
}