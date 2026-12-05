package com.csu.campusloop.service.impl;

import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.mapper.NotifyMapper;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 站内消息服务实现（模块 10 底座）。
 */
@Service
public class NotifyServiceImpl implements NotifyService {

    private static final Logger log = LoggerFactory.getLogger(NotifyServiceImpl.class);

    private final NotifyMapper notifyMapper;

    public NotifyServiceImpl(NotifyMapper notifyMapper) {
        this.notifyMapper = notifyMapper;
    }

    @Override
    public void send(Integer userId, String title, String content, String notifyType) {
        if (userId == null || title == null || title.isBlank()) {
            return;
        }
        try {
            Notify notify = new Notify();
            notify.setUserId(userId);
            notify.setTitle(title);
            notify.setContent(content);
            notify.setNotifyType(notifyType != null ? notifyType : "system");
            notify.setIsRead(0);
            notifyMapper.insert(notify);
        } catch (Exception ex) {
            log.warn("Failed to send notify to userId={}: {}", userId, ex.getMessage());
        }
    }

    @Override
    public int countUnread(Integer userId) {
        return notifyMapper.countUnread(userId);
    }

    @Override
    public PageResult<Notify> pageMine(Integer userId, String notifyType, Integer isRead, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Notify> list = notifyMapper.selectByUser(userId, notifyType, isRead);
        return PageResult.from(new PageInfo<>(list), list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markRead(Integer userId, Integer notifyId, boolean all) {
        if (all) {
            notifyMapper.markAllRead(userId);
        } else if (notifyId != null) {
            notifyMapper.markReadById(notifyId, userId);
        }
        return notifyMapper.countUnread(userId);
    }
}
