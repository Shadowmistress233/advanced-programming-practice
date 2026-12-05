package com.csu.campusloop.service;

import com.csu.campusloop.service.NotifyService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/** 仅在审核事务成功后启动独立事务投递结果。 */
public record AuditNotice(Integer userId, String title, String message) {
    @Component
    public static class Listener {
        private final NotifyService notifications;

        public Listener(NotifyService notifications) {
            this.notifications = notifications;
        }

        @TransactionalEventListener
        @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
        public void deliver(AuditNotice notice) {
            notifications.send(notice.userId(), notice.title(), notice.message(), "audit");
        }
    }
}
