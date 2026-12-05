package com.csu.campusloop.config;

import org.junit.Assert;
import org.junit.Test;

/**
 * 流转单状态机单元测试（模块 03）：覆盖《03-05》四（三）4 的合法迁移表与越级拦截。
 */
public class ExchangeOrderStatusEnumTest {

    @Test
    public void testPendingCanOnlyConfirmOrCancel() {
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(0, 1));
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(0, 4));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(0, 2));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(0, 3));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(0, 5));
    }

    @Test
    public void testConfirmedCanAppointOrCancel() {
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(1, 2));
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(1, 4));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(1, 3));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(1, 0));
    }

    @Test
    public void testAppointedCanFinishCancelOrBreach() {
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(2, 3));
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(2, 4));
        Assert.assertTrue(ExchangeOrderStatusEnum.canTransit(2, 5));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(2, 1));
    }

    @Test
    public void testTerminalStatesHaveNoTransition() {
        for (int status = 3; status <= 5; status++) {
            for (int target = 0; target <= 5; target++) {
                Assert.assertFalse("terminal " + status + " -> " + target,
                        ExchangeOrderStatusEnum.canTransit(status, target));
            }
            Assert.assertTrue(ExchangeOrderStatusEnum.isTerminal(status));
        }
        Assert.assertFalse(ExchangeOrderStatusEnum.isTerminal(0));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(null, 1));
        Assert.assertFalse(ExchangeOrderStatusEnum.canTransit(0, null));
    }

    @Test
    public void testLabels() {
        Assert.assertEquals("待确认", ExchangeOrderStatusEnum.labelOf(0));
        Assert.assertEquals("已违约", ExchangeOrderStatusEnum.labelOf(5));
        Assert.assertEquals("未知状态", ExchangeOrderStatusEnum.labelOf(99));
        Assert.assertNull(ExchangeOrderStatusEnum.of(null));
    }
}