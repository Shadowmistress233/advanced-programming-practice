package com.csu.campusloop;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.CampusLoopObjectMapper;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.config.GlobalExceptionHandler;
import com.csu.campusloop.util.PasswordUtil;
import com.csu.campusloop.util.SensitiveWordUtil;
import com.csu.campusloop.vo.Result;
import java.time.LocalDateTime;
import org.junit.Assert;
import org.junit.Test;

/**
 * 公共基础组件单元测试：覆盖 24 个响应码、全局异常处理、BCrypt 校验、时间序列化与敏感词过滤。
 */
public class CommonCoreTest {

    @Test
    public void testAll24ErrorCodesPresent() {
        Assert.assertEquals(24, ErrorCode.values().length);
        Assert.assertEquals(0, ErrorCode.SUCCESS.getCode());
        Assert.assertEquals(1001, ErrorCode.PARAM_ERROR.getCode());
        Assert.assertEquals(1005, ErrorCode.ACCOUNT_DISABLED.getCode());
        Assert.assertEquals(2101, ErrorCode.ITEM_ALREADY_LOCKED.getCode());
        Assert.assertEquals(5001, ErrorCode.SYSTEM_ERROR.getCode());
    }

    @Test
    public void testGlobalExceptionHandlerResponses() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        Result<String> ok = Result.ok("data");
        Assert.assertEquals(0, ok.getCode());
        Assert.assertEquals("ok", ok.getMsg());

        Result<Void> paramErr = handler.handleBizException(new BizException(ErrorCode.PARAM_ERROR), null);
        Assert.assertEquals(1001, paramErr.getCode());

        Result<Void> lockErr = handler.handleBizException(new BizException(ErrorCode.ITEM_ALREADY_LOCKED), null);
        Assert.assertEquals(2101, lockErr.getCode());

        Result<Void> sysErr = handler.handleUnexpected(new RuntimeException("boom"), null);
        Assert.assertEquals(5001, sysErr.getCode());
    }

    @Test
    public void testBcryptMatchesSeedHash() {
        String seedHash = "$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq";
        Assert.assertTrue(PasswordUtil.matches("123456", seedHash));
        Assert.assertFalse(PasswordUtil.matches("wrongpass", seedHash));
    }

    @Test
    public void testLocalDateTimeSerialization() throws Exception {
        CampusLoopObjectMapper mapper = new CampusLoopObjectMapper();
        LocalDateTime dt = LocalDateTime.of(2026, 12, 5, 14, 30, 0);
        String json = mapper.writeValueAsString(dt);
        Assert.assertEquals("\"2026-12-05 14:30:00\"", json);
    }

    @Test
    public void testSensitiveWordFilter() {
        Assert.assertTrue(SensitiveWordUtil.contains("出售管制刀具一把"));
        Assert.assertFalse(SensitiveWordUtil.contains("全新数据结构与算法教材"));
    }
}
