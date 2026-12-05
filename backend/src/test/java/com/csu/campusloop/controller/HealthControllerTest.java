package com.csu.campusloop.controller;

import java.util.Map;
import org.junit.Assert;
import org.junit.Test;

/**
 * 第 0 阶段工程探针单元测试：验证 /api/health 返回结构与约定值一致。
 */
public class HealthControllerTest {

    @Test
    public void testHealthReturnsExpectedPayload() {
        HealthController controller = new HealthController();
        Map<String, Object> response = controller.health();

        Assert.assertNotNull(response);
        Assert.assertEquals(Integer.valueOf(0), response.get("code"));
        Assert.assertEquals("ok", response.get("msg"));
        Assert.assertEquals("up", response.get("data"));
    }
}
