package com.bukovina.platform.infrastructure.ratelimit.redis;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rate-limit", name = "provider", havingValue = "redis")
public class RedisTokenBucketStore {

  private static final DefaultRedisScript<List> CONSUME_SCRIPT =
      new DefaultRedisScript<>(
          """
          local capacity = tonumber(ARGV[1])
          local refillMillis = tonumber(ARGV[2])
          local ttlMillis = math.max(tonumber(ARGV[3]), refillMillis)
          local serverTime = redis.call('TIME')
          local now = tonumber(serverTime[1]) * 1000 + math.floor(tonumber(serverTime[2]) / 1000)
          local state = redis.call('HMGET', KEYS[1], 'tokens', 'updatedAt')
          local tokens = tonumber(state[1]) or capacity
          local updatedAt = tonumber(state[2]) or now
          if updatedAt > now then updatedAt = now end
          tokens = math.min(capacity, tokens + ((now - updatedAt) * capacity / refillMillis))
          local allowed = 0
          local retryAfter = 0
          if tokens >= 1 then
            tokens = tokens - 1
            allowed = 1
          else
            retryAfter = math.ceil((1 - tokens) * refillMillis / capacity)
          end
          redis.call('HSET', KEYS[1], 'tokens', tokens, 'updatedAt', now)
          redis.call('PEXPIRE', KEYS[1], ttlMillis)
          return {allowed, retryAfter}
          """,
          List.class);

  private static final DefaultRedisScript<List> CONSUME_PAIR_SCRIPT =
      new DefaultRedisScript<>(
          """
          local serverTime = redis.call('TIME')
          local now = tonumber(serverTime[1]) * 1000 + math.floor(tonumber(serverTime[2]) / 1000)

          local function loadState(key, capacity, refillMillis)
            local state = redis.call('HMGET', key, 'tokens', 'updatedAt')
            local tokens = tonumber(state[1]) or capacity
            local updatedAt = tonumber(state[2]) or now
            if updatedAt > now then updatedAt = now end
            tokens = math.min(capacity, tokens + ((now - updatedAt) * capacity / refillMillis))
            return tokens
          end

          local firstCapacity = tonumber(ARGV[1])
          local firstRefillMillis = tonumber(ARGV[2])
          local secondCapacity = tonumber(ARGV[3])
          local secondRefillMillis = tonumber(ARGV[4])
          local ttlMillis = math.max(tonumber(ARGV[5]), firstRefillMillis, secondRefillMillis)
          local firstTokens = loadState(KEYS[1], firstCapacity, firstRefillMillis)
          local secondTokens = loadState(KEYS[2], secondCapacity, secondRefillMillis)
          local allowed = 0
          local retryAfter = 0

          if firstTokens >= 1 and secondTokens >= 1 then
            firstTokens = firstTokens - 1
            secondTokens = secondTokens - 1
            allowed = 1
          else
            if firstTokens < 1 then
              retryAfter = math.max(
                retryAfter,
                math.ceil((1 - firstTokens) * firstRefillMillis / firstCapacity))
            end
            if secondTokens < 1 then
              retryAfter = math.max(
                retryAfter,
                math.ceil((1 - secondTokens) * secondRefillMillis / secondCapacity))
            end
          end

          redis.call('HSET', KEYS[1], 'tokens', firstTokens, 'updatedAt', now)
          redis.call('PEXPIRE', KEYS[1], ttlMillis)
          redis.call('HSET', KEYS[2], 'tokens', secondTokens, 'updatedAt', now)
          redis.call('PEXPIRE', KEYS[2], ttlMillis)
          return {allowed, retryAfter}
          """,
          List.class);

  private final StringRedisTemplate redisTemplate;

  public RedisTokenBucketStore(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  public ConsumptionResult consume(
      String key, int capacity, Duration refillPeriod, Duration cacheTtl) {
    List<?> result =
        redisTemplate.execute(
            CONSUME_SCRIPT,
            List.of(key),
            Integer.toString(capacity),
            Long.toString(refillPeriod.toMillis()),
            Long.toString(cacheTtl.toMillis()));
    return result(result);
  }

  public ConsumptionResult consumePair(
      String firstKey,
      int firstCapacity,
      Duration firstRefillPeriod,
      String secondKey,
      int secondCapacity,
      Duration secondRefillPeriod,
      Duration cacheTtl) {
    List<?> result =
        redisTemplate.execute(
            CONSUME_PAIR_SCRIPT,
            List.of(firstKey, secondKey),
            Integer.toString(firstCapacity),
            Long.toString(firstRefillPeriod.toMillis()),
            Integer.toString(secondCapacity),
            Long.toString(secondRefillPeriod.toMillis()),
            Long.toString(cacheTtl.toMillis()));
    return result(result);
  }

  public void reset(String key) {
    redisTemplate.delete(key);
  }

  private static ConsumptionResult result(List<?> values) {
    if (values == null || values.size() != 2) {
      throw new IllegalStateException("REDIS_RATE_LIMIT_INVALID_RESULT");
    }
    return new ConsumptionResult(number(values.get(0)) == 1, number(values.get(1)));
  }

  private static long number(Object value) {
    if (value instanceof Number number) {
      return number.longValue();
    }
    throw new IllegalStateException("REDIS_RATE_LIMIT_INVALID_RESULT");
  }

  public record ConsumptionResult(boolean consumed, long retryAfterMillis) {}
}
