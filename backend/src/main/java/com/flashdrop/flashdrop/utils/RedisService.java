package com.flashdrop.flashdrop.utils;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class RedisService {

    private static final RedisScript<Long> STOCK_DEDUCT_SCRIPT = RedisScript.of("""
            if (redis.call('exists', KEYS[1]) == 1) then
                local stock = tonumber(redis.call('get', KEYS[1]))
                if (not stock or stock <= 0) then
                    return -1
                end
                return redis.call('decr', KEYS[1])
            end
            return -1
            """, Long.class);

    private final StringRedisTemplate stringRedisTemplate;

    public RedisService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void setValue(String key, Long value) {
        stringRedisTemplate.opsForValue().set(key, String.valueOf(value));
    }

    public String getValue(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public boolean stockDeductionValidator(String key) {
        Long remaining = stringRedisTemplate.execute(
                STOCK_DEDUCT_SCRIPT,
                Collections.singletonList(key)
        );
        return remaining != null && remaining >= 0;
    }

}
