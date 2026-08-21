package com.mx.spring.redis;

import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.redis.pubsub.RedisMessageHandler;
import com.mx.spring.redis.pubsub.RedisPubSubOps;
import com.mx.spring.redis.stream.RedisStreamOps;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/7.
 * @Time: 17:06.
 * @Description: Redis 操作统一入口
 */
@Component
@RequiredArgsConstructor
public class RedisApi {

    private final StringRedisTemplate redisTemplate;

    private final RedisStreamOps streamOps;

    private final RedisPubSubOps pubSubOps;

    // ================= String 操作 =================

    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, JSON.toJSONString(value));
    }

    public void set(String key, Object value, Duration timeout) {
        redisTemplate.opsForValue().set(key, JSON.toJSONString(value), timeout);
    }

    public Boolean setIfAbsent(String key, Object value) {
        return redisTemplate.opsForValue().setIfAbsent(key, JSON.toJSONString(value));
    }

    public Boolean setIfAbsent(String key, Object value, Duration timeout) {
        return redisTemplate.opsForValue().setIfAbsent(key, JSON.toJSONString(value), timeout);
    }

    public void multiSet(Map<String, Object> map) {
        Map<String, String> strMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            strMap.put(entry.getKey(), JSON.toJSONString(entry.getValue()));
        }
        redisTemplate.opsForValue().multiSet(strMap);
    }

    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public <T> T get(String key, Class<T> clazz) {
        String value = get(key);
        if (value == null) {
            return null;
        }
        return JSON.parseObject(value, clazz);
    }

    public List<String> multiGet(Collection<String> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }

    public String getAndDelete(String key) {
        return redisTemplate.opsForValue().getAndDelete(key);
    }

    public Boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public Boolean expire(String key, Duration timeout) {
        return redisTemplate.expire(key, timeout);
    }

    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        return redisTemplate.expire(key,timeout, timeUnit);
    }

    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    public Long getExpire(String key, TimeUnit timeUnit) {
        return redisTemplate.getExpire(key,timeUnit);
    }

    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    public Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    public Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    // ================= Hash 操作 =================

    public void hSetByJson(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, JSON.toJSONString(value));
    }

    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }


    public void hSetAll(String key, Map<String, Object> map) {
        Map<String, String> strMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            strMap.put(entry.getKey(), JSON.toJSONString(entry.getValue()));
        }
        redisTemplate.opsForHash().putAll(key, strMap);
    }

    public <T> T hGet(String key, String hashKey, Class<T> clazz) {
        Object value = redisTemplate.opsForHash().get(key, hashKey);
        return value == null ? null : JSON.parseObject(value.toString(), clazz);
    }

    public Object hGet(String key, String hashKey) {
       return redisTemplate.opsForHash().get(key, hashKey);
    }

    public Long hDel(String key, Object... hashKeys) {
        return redisTemplate.opsForHash().delete(key, hashKeys);
    }

    public Boolean hExists(String key, Object hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    public Set<Object> hKeys(String key) {
        return redisTemplate.opsForHash().keys(key);
    }

    public List<Object> hValues(String key) {
        return redisTemplate.opsForHash().values(key);
    }

    public Long hLen(String key) {
        return redisTemplate.opsForHash().size(key);
    }

    public Long hIncrement(String key, String hashKey, long delta) {
        return redisTemplate.opsForHash().increment(key, hashKey, delta);
    }

    public Map<Object, Object> hEntries(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    // ================= List 操作 =================

    public Long lLeftPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, JSON.toJSONString(value));
    }

    public <T> T lLeftPop(String key, Class<T> clazz) {
        String value = redisTemplate.opsForList().leftPop(key);
        return value == null ? null : JSON.parseObject(value, clazz);
    }

    public Long lRightPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, JSON.toJSONString(value));
    }

    public <T> T lRightPop(String key, Class<T> clazz) {
        String value = redisTemplate.opsForList().rightPop(key);
        return value == null ? null : JSON.parseObject(value, clazz);
    }

    public <T> T lRightPop(String key, Duration timeout, Class<T> clazz) {
        String value = redisTemplate.opsForList().rightPop(key, timeout);
        return value == null ? null : JSON.parseObject(value, clazz);
    }

    public List<String> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    public Long lLen(String key) {
        return redisTemplate.opsForList().size(key);
    }

    public void lTrim(String key, long start, long end) {
        redisTemplate.opsForList().trim(key, start, end);
    }

    public String lIndex(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    // ================= Set 操作 =================

    public Long sAdd(String key, Object... values) {
        String[] jsonValues = Arrays.stream(values)
                .map(JSON::toJSONString)
                .toArray(String[]::new);
        return redisTemplate.opsForSet().add(key, jsonValues);
    }

    public <T> Set<T> sMembers(String key, Class<T> clazz) {
        Set<String> members = redisTemplate.opsForSet().members(key);
        if (members == null || members.isEmpty()) {
            return Collections.emptySet();
        }
        Set<T> result = new HashSet<>();
        for (String member : members) {
            result.add(JSON.parseObject(member, clazz));
        }
        return result;
    }

    public Boolean sIsMember(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, JSON.toJSONString(value));
    }

    public Long sRemove(String key, Object... values) {
        String[] jsonValues = Arrays.stream(values)
                .map(JSON::toJSONString)
                .toArray(String[]::new);
        return redisTemplate.opsForSet().remove(key, (Object[]) jsonValues);
    }

    public Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    public String sPop(String key) {
        return redisTemplate.opsForSet().pop(key);
    }

    public Set<String> sInter(String key, String otherKey) {
        return redisTemplate.opsForSet().intersect(key, otherKey);
    }

    public Set<String> sUnion(String key, String otherKey) {
        return redisTemplate.opsForSet().union(key, otherKey);
    }

    public Set<String> sDiff(String key, String otherKey) {
        return redisTemplate.opsForSet().difference(key, otherKey);
    }

    // ================= ZSet（Sorted Set）操作 =================

    public Boolean zAdd(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, JSON.toJSONString(value), score);
    }

    public Long zRemove(String key, Object... values) {
        String[] jsonValues = Arrays.stream(values)
                .map(JSON::toJSONString)
                .toArray(String[]::new);
        return redisTemplate.opsForZSet().remove(key, (Object[]) jsonValues);
    }

    public Set<String> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    public Set<String> zRevRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    public Set<String> zRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    public Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, JSON.toJSONString(value));
    }

    public Long zRank(String key, Object value) {
        return redisTemplate.opsForZSet().rank(key, JSON.toJSONString(value));
    }

    public Long zRevRank(String key, Object value) {
        return redisTemplate.opsForZSet().reverseRank(key, JSON.toJSONString(value));
    }

    public Long zCard(String key) {
        return redisTemplate.opsForZSet().zCard(key);
    }

    public Double zIncrementScore(String key, Object value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, JSON.toJSONString(value), delta);
    }

    public Long zRemoveRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().removeRangeByScore(key, min, max);
    }

    // ================= Stream 操作 (委托给 RedisStreamOps) =================

    public RecordId sendStream(String streamKey, Map<String, String> body) {
        return streamOps.send(streamKey, body);
    }

    public Long streamAck(String streamKey, String groupName, RecordId... recordIds) {
        return streamOps.ack(streamKey, groupName, recordIds);
    }

    public void streamCreateGroup(String streamKey, String groupName) {
        streamOps.createGroup(streamKey, groupName);
    }

    public Long streamDelete(String streamKey, RecordId... recordIds) {
        return streamOps.delete(streamKey, recordIds);
    }

    public Long streamLen(String streamKey) {
        return streamOps.len(streamKey);
    }

    public Long streamTrim(String streamKey, long maxLen) {
        return streamOps.trim(streamKey, maxLen);
    }

    public void addStreamListener(String streamKey, String groupName, String consumerName,
                                  StreamListener<String, MapRecord<String, String, String>> listener) {
        streamOps.addListener(streamKey, groupName, consumerName, listener);
    }

    // ================= Pub/Sub 操作 =================

    /**
     * 启动 Pub/Sub listener container（订阅前必须先调用）
     */
    public void startPubSub() {
        pubSubOps.start();
    }

    /**
     * 停止 Pub/Sub listener container
     */
    public void stopPubSub() {
        pubSubOps.stop();
    }

    /**
     * Pub/Sub listener container 是否正在运行
     */
    public boolean isPubSubRunning() {
        return pubSubOps.isRunning();
    }

    /**
     * 发布原始字符串消息
     */
    public void publish(String channel, String message) {
        pubSubOps.publish(channel, message);
    }

    /**
     * 发布消息（对象会被 JSON 序列化为字符串后发送）
     */
    public void publishJson(String channel, Object value) {
        pubSubOps.publishJson(channel, value);
    }

    /**
     * 订阅单个频道
     */
    public void subscribe(String channel, RedisMessageHandler handler) {
        pubSubOps.subscribe(channel, handler);
    }

    /**
     * 批量订阅多个频道
     */
    public void subscribe(Collection<String> channels, RedisMessageHandler handler) {
        pubSubOps.subscribe(channels, handler);
    }

    /**
     * 取消指定频道订阅
     */
    public void unsubscribe(String channel, RedisMessageHandler handler) {
        pubSubOps.unsubscribe(channel, handler);
    }

    /**
     * 批量取消频道订阅
     */
    public void unsubscribe(Collection<String> channels, RedisMessageHandler handler) {
        pubSubOps.unsubscribe(channels, handler);
    }

    /**
     * 取消某个 handler 的所有订阅
     */
    public void unsubscribeAll(RedisMessageHandler handler) {
        pubSubOps.unsubscribeAll(handler);
    }
}
