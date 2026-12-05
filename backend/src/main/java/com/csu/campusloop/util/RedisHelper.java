package com.csu.campusloop.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * Jedis 轻量封装：支持全部读写操作在 Redis 不可用时平滑降级，不阻断主业务流程。
 */
@Component
public class RedisHelper implements DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(RedisHelper.class);

    private final JedisPool jedisPool;

    public RedisHelper(
            @Value("${redis.host:127.0.0.1}") String host,
            @Value("${redis.port:6379}") int port,
            @Value("${redis.password:}") String password,
            @Value("${redis.database:3}") int database,
            @Value("${redis.timeout:2000}") int timeout,
            @Value("${redis.pool.maxTotal:50}") int maxTotal,
            @Value("${redis.pool.maxIdle:16}") int maxIdle,
            @Value("${redis.pool.minIdle:4}") int minIdle) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(maxTotal);
        poolConfig.setMaxIdle(maxIdle);
        poolConfig.setMinIdle(minIdle);
        poolConfig.setTestOnBorrow(false);
        String actualPassword = (password == null || password.isBlank()) ? null : password;
        this.jedisPool = new JedisPool(poolConfig, host, port, timeout, actualPassword, database);
    }

    public String get(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(key);
        } catch (Exception ex) {
            log.warn("Redis get failed, degrading gracefully for key={}: {}", key, ex.getMessage());
            return null;
        }
    }

    public Long incrWithExpire(String key, long ttlSeconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long value = jedis.incr(key);
            if (value != null && value == 1L) {
                jedis.expire(key, ttlSeconds);
            }
            return value;
        } catch (Exception ex) {
            log.warn("Redis incr failed, degrading gracefully for key={}: {}", key, ex.getMessage());
            return null;
        }
    }

    public void expire(String key, long ttlSeconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.expire(key, ttlSeconds);
        } catch (Exception ex) {
            log.warn("Redis expire failed for key={}: {}", key, ex.getMessage());
        }
    }

    public void delete(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(key);
        } catch (Exception ex) {
            log.warn("Redis del failed for key={}: {}", key, ex.getMessage());
        }
    }

    public void zincrbyWithExpire(String key, double score, String member, long ttlSeconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.zincrby(key, score, member);
            jedis.expire(key, ttlSeconds);
        } catch (Exception ex) {
            log.warn("Redis zincrby failed, degrading gracefully for key={}: {}", key, ex.getMessage());
        }
    }

    @Override
    public void destroy() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
        }
    }
}
