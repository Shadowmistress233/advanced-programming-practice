package com.csu.campusloop.controller;

import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpSession;
import java.util.Collections;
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
    public Result<PageResult<Notify>> list(@RequestParam(required = false) String notifyType,
                                           @RequestParam(required = false) Integer isRead,
                                           PageQuery pageQuery,
                                           HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        return Result.ok(notifyService.pageMine(
                current.getUserId(), notifyType, isRead,
                pageQuery.getNormalizedPage(), pageQuery.getNormalizedPageSize()));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> unreadCount(HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        int count = notifyService.countUnread(current.getUserId());
        return Result.ok(Collections.singletonMap("unreadCount", count));
    }

    @PostMapping("/read")
    public Result<Map<String, Integer>> markRead(@RequestBody(required = false) Map<String, Object> body,
                                                 HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        PermissionUtil.checkLoggedIn(current);
        Integer notifyId = null;
        boolean all = false;
        if (body != null) {
            Object allObj = body.get("all");
            if (allObj instanceof Boolean) {
                all = (Boolean) allObj;
            }
            Object idObj = body.get("notifyId");
            if (idObj instanceof Number) {
                notifyId = ((Number) idObj).intValue();
            }
        }
        int unread = notifyService.markRead(current.getUserId(), notifyId, all);
        return Result.ok(Collections.singletonMap("unreadCount", unread));
    }
}
