package com.csu.campusloop.service;

import com.csu.campusloop.util.RedisHelper;
import com.csu.campusloop.util.RedisKey;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/** 与现有物品模块共用同一个兴趣榜，成员格式是 cat:分类编号。 */
@Service
public class TagService {
    public static final int VIEW = 1;
    public static final int FAVORITE = 3;
    public static final int PUBLISH = 5;
    private final RedisHelper redis;

    public TagService(RedisHelper redis) {
        this.redis = redis;
    }

    /** 由成功的业务操作在事务提交后调用。更新兴趣后让下次首页重新推荐。 */
    @Async
    public void addTagWeight(Integer userId, Integer categoryId, int weight) {
        redis.zincrbyWithExpire(RedisKey.userTag(userId), weight, "cat:" + categoryId, 30 * 86400L);
        redis.delete(cacheKey(userId));
    }

    public static String cacheKey(Integer userId) {
        return "cl:rec:cache:" + userId;
    }
}
