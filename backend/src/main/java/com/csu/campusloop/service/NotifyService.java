package com.csu.campusloop.service;

import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.vo.PageResult;

/**
 * 站内消息横切底座服务（模块 10）。
 */
public interface NotifyService {

    void send(Integer userId, String title, String content, String notifyType);

    /**
     * 主事务提交后再以独立事务发送可丢站内通知；无活跃事务时直接发送。
     */
    void sendAfterCommit(Integer userId, String title, String content, String notifyType);

    int countUnread(Integer userId);

    PageResult<Notify> pageMine(Integer userId, String notifyType, Integer isRead, int page, int pageSize);

    int markRead(Integer userId, Integer notifyId, boolean all);
}
