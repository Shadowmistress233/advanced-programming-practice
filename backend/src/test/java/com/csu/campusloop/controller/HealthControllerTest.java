package com.csu.campusloop.controller;

import com.csu.campusloop.vo.Result;
import org.junit.Assert;
import org.junit.Test;

/**
 * 工程探针单元测试：验证 /api/health 返回结构与约定值一致。
 */
public class HealthControllerTest {

    @Test
    public void testHealthReturnsExpectedPayload() {
        HealthController controller = new HealthController();
        Result<String> response = controller.health();

        Assert.assertNotNull(response);
        Assert.assertEquals(0, response.getCode());
        Assert.assertEquals("ok", response.getMsg());
        Assert.assertEquals("up", response.getData());
    }
}
