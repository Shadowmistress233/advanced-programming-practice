package com.csu.campusloop.controller;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.NotifyVO;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpSession;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站内消息接口控制器（#32 / #33 / #34）。
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final NotifyService notifyService;

    public MessageController(NotifyService notifyService) {
        this.notifyService = notifyService;
    }

    @GetMapping
    public Result<PageResult<NotifyVO>> list(@RequestParam(required = false) String notifyType,
                                           @RequestParam(required = false) Integer isRead,
                                           PageQuery pageQuery,
                                           HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        PageResult<Notify> messages = notifyService.pageMine(
                current.getUserId(), notifyType, isRead,
                pageQuery.getNormalizedPage(), pageQuery.getNormalizedPageSize());
        return Result.ok(new PageResult<>(messages.getTotal(),
                messages.getList().stream().map(NotifyVO::new).toList(),
                messages.getPages(), messages.getPageNum(), messages.getPageSize()));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> unreadCount(HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        int count = notifyService.countUnread(current.getUserId());
        return Result.ok(Map.of("unreadCount", count));
    }

    @PostMapping("/read")
    public Result<Map<String, Integer>> markRead(@RequestBody ObjectNode body,
                                                 HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        JsonNode all = body.get("all");
        JsonNode id = body.get("notifyId");
        if ((all != null && !all.isBoolean())
                || (id != null && (!id.isIntegralNumber() || !id.canConvertToInt()))) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }
        int unread = notifyService.markRead(current.getUserId(), id == null ? null : id.intValue(),
                all != null && all.booleanValue());
        return Result.ok(Map.of("unreadCount", unread));
    }
}
