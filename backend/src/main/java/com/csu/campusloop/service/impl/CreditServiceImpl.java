package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.DictConfigHolder;
import com.csu.campusloop.entity.CreditLog;
import com.csu.campusloop.mapper.CreditLogMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.CreditService;
import com.csu.campusloop.service.NotifyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 诚信积分底座实现：从 DictConfigHolder 读取最新规则，事务内同步更新用户分值与积分流水。
 */
@Service
public class CreditServiceImpl implements CreditService {

    private final UserMapper userMapper;
    private final CreditLogMapper creditLogMapper;
    private final DictConfigHolder dictConfigHolder;
    private final NotifyService notifyService;

    public CreditServiceImpl(UserMapper userMapper,
                             CreditLogMapper creditLogMapper,
                             DictConfigHolder dictConfigHolder,
                             NotifyService notifyService) {
        this.userMapper = userMapper;
        this.creditLogMapper = creditLogMapper;
        this.dictConfigHolder = dictConfigHolder;
        this.notifyService = notifyService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeScoreByRule(Integer userId, String reasonType, Integer refId, String remark) {
        int delta = dictConfigHolder.getCreditDelta(reasonType);
        if (delta == 0) {
            return;
        }
        changeScore(userId, delta, reasonType, refId, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeScore(Integer userId, int delta, String reasonType, Integer refId, String remark) {
        if (userId == null || delta == 0) {
            return;
        }
        com.csu.campusloop.entity.User user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            return;
        }
        int currentScore = user.getCreditScore() != null ? user.getCreditScore() : 0;
        int actualDelta = (currentScore + delta < 0) ? -currentScore : delta;
        if (actualDelta == 0) {
            return;
        }
        userMapper.updateCreditScoreDelta(userId, actualDelta);
        CreditLog logRecord = new CreditLog();
        logRecord.setUserId(userId);
        logRecord.setChangeValue(actualDelta);
        logRecord.setReasonType(reasonType);
        logRecord.setRefId(refId);
        logRecord.setRemark(remark);
        creditLogMapper.insert(logRecord);

        String sign = actualDelta > 0 ? "+" + actualDelta : String.valueOf(actualDelta);
        notifyService.send(userId, "诚信积分变动通知",
                "您的诚信积分变动 " + sign + " 分（" + (remark != null ? remark : reasonType) + "）。",
                "credit");
    }
}
