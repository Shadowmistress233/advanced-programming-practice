package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.service.TagService;
import com.csu.campusloop.util.RedisKey;
import com.csu.campusloop.vo.RecommendItemVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisPooled;

/** 公共 RedisHelper 尚未提供的排行榜读取、JSON 缓存和原子收藏操作。 */
@Component
public class RecommendStore implements DisposableBean {
    private static final Logger log = LoggerFactory.getLogger(RecommendStore.class);
    private final ObjectMapper json = new ObjectMapper();
    private final JedisPooled redis;

    public RecommendStore(@Value("${redis.host:127.0.0.1}") String host,
                          @Value("${redis.port:6379}") int port,
                          @Value("${redis.password:}") String password,
                          @Value("${redis.database:3}") int database,
                          @Value("${redis.timeout:2000}") int timeout) {
        redis = new JedisPooled(new HostAndPort(host, port), DefaultJedisClientConfig.builder()
                .password(password.isBlank() ? null : password).database(database).timeoutMillis(timeout).build());
    }

    /** 校区是筛选条件。上次缓存的校区不同，就用兴趣榜重新查。 */
    public record Selection(String campus, List<Integer> categories, List<RecommendItemVO> items) {}

    public Selection load(Integer userId, String campus) {
        try {
            String value = redis.get(TagService.cacheKey(userId));
            if (value != null) {
                Selection saved = json.readValue(value, Selection.class);
                if (Objects.equals(campus, saved.campus()) && !saved.categories().isEmpty()
                        && !saved.items().isEmpty()) {
                    return saved;
                }
            }
            List<Integer> top = redis.zrevrange(RedisKey.userTag(userId), 0, 4).stream()
                    .map(member -> member.replaceFirst("^cat:", ""))
                    .map(Integer::valueOf).toList();
            return new Selection(campus, top, List.of());
        } catch (Exception ex) {
            log.warn("读取兴趣榜或缓存失败，改查热门物品", ex);
            return null;
        }
    }

    /** 缓存只保留十分钟，写失败时本次请求仍可返回查到的物品。 */
    public void save(Integer userId, Selection selection) {
        try {
            redis.setex(TagService.cacheKey(userId), 600, json.writeValueAsString(selection));
        } catch (Exception ex) {
            log.warn("写入推荐缓存失败", ex);
        }
    }

    public List<Integer> hotIds(String campus) {
        try {
            return redis.zrevrange(RedisKey.hotItems(campus), 0, 11).stream().map(Integer::valueOf).toList();
        } catch (Exception ex) {
            log.warn("读取校区热门榜失败，改用数据库浏览量", ex);
            return List.of();
        }
    }

    /** 榜单为空时，用数据库热度初始化一天。已有榜单时保留浏览流程写入的分数。 */
    public void seedHot(String campus, List<RecommendItemVO> cards) {
        if (cards.isEmpty() || (campus != null && !campus.equals(cards.get(0).getCampus()))) {
            return;
        }
        List<String> scores = new ArrayList<>();
        for (RecommendItemVO card : cards) {
            scores.add(Objects.toString(card.getViewCount(), "0"));
            scores.add(card.getId().toString());
        }
        // 不覆盖并发请求刚建好的榜单，写分数和设置过期时间一起执行。
        try {
            redis.eval("""
                    if redis.call('EXISTS', KEYS[1]) == 1 then return 0 end
                    redis.call('ZADD', KEYS[1], unpack(ARGV))
                    return redis.call('EXPIRE', KEYS[1], 86400)
                    """, List.of(RedisKey.hotItems(campus)), scores);
        } catch (RuntimeException ex) {
            log.warn("回填校区热门榜失败", ex);
        }
    }

    private static String favoriteKey(Integer userId) {
        return "cl:fav:user:" + userId;
    }

    /** 一段 Lua 在 Redis 内一次执行，避免两个请求同时读到未收藏又都执行添加。 */
    private static final String TOGGLE = """
            local added = redis.call('SADD', KEYS[1], ARGV[1])
            if added == 0 then redis.call('SREM', KEYS[1], ARGV[1]) end
            redis.call('EXPIRE', KEYS[1], 2592000)
            return added
            """;

    public boolean toggle(Integer userId, Integer itemId) {
        try {
            return Long.valueOf(1).equals(redis.eval(TOGGLE, List.of(favoriteKey(userId)), List.of(itemId.toString())));
        } catch (RuntimeException ex) {
            // 收藏只有 Redis 一份存储，写失败不能向用户返回“已收藏”。
            log.warn("收藏状态写入失败", ex);
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "收藏暂不可用，请稍后重试");
        }
    }

    public boolean contains(Integer userId, Integer itemId) {
        try {
            return redis.sismember(favoriteKey(userId), itemId.toString());
        } catch (RuntimeException ex) {
            log.warn("读取收藏状态失败", ex);
            return false;
        }
    }

    @Override
    public void destroy() {
        redis.close();
    }
}
