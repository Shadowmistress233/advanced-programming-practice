package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.mapper.NotifyMapper;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 站内消息服务实现（模块 10 底座）。
 */
@Service
public class NotifyServiceImpl implements NotifyService {

    private static final Logger log = LoggerFactory.getLogger(NotifyServiceImpl.class);
    private static final Set<String> TYPES = Set.of("order", "audit", "credit", "system");

    private final NotifyMapper notifyMapper;
    private final TransactionTemplate requiresNewTx;

    public NotifyServiceImpl(NotifyMapper notifyMapper, PlatformTransactionManager transactionManager) {
        this.notifyMapper = notifyMapper;
        this.requiresNewTx = new TransactionTemplate(transactionManager);
        this.requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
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
    public void sendAfterCommit(Integer userId, String title, String content, String notifyType) {
        if (userId == null || title == null || title.isBlank()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        requiresNewTx.executeWithoutResult(status -> send(userId, title, content, notifyType));
                    } catch (Exception ex) {
                        log.warn("Failed to send post-commit notify to userId={}: {}", userId, ex.getMessage());
                    }
                }
            });
        } else {
            send(userId, title, content, notifyType);
        }
    }

    @Override
    public int countUnread(Integer userId) {
        return notifyMapper.countUnread(userId);
    }

    @Override
    public PageResult<Notify> pageMine(Integer userId, String notifyType, Integer isRead, int page, int pageSize) {
        if ((notifyType != null && !notifyType.isEmpty() && !TYPES.contains(notifyType))
                || (isRead != null && isRead != 0 && isRead != 1)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "消息类型或阅读状态无效");
        }
        PageHelper.startPage(page, pageSize);
        List<Notify> list = notifyMapper.selectByUser(userId, notifyType, isRead);
        return PageResult.from(new PageInfo<>(list), list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public int markRead(Integer userId, Integer notifyId, boolean all) {
        if (all ? notifyId != null : notifyId == null || notifyId < 1) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请选择单条消息或全部标为已读");
        }
        if (all) {
            notifyMapper.markAllRead(userId);
        } else {
            if (notifyMapper.findOwnedId(notifyId, userId) == null) {
                throw new BizException(ErrorCode.FORBIDDEN);
            }
            notifyMapper.markReadById(notifyId, userId);
        }
        return notifyMapper.countUnread(userId);
    }
}
