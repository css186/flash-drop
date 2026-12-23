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

    private static final RedisScript<Long> STOCK_DEDUCT_WITH_QTY_SCRIPT = RedisScript.of("""
            local qty = tonumber(ARGV[1])
            if (not qty or qty <= 0 or math.floor(qty) ~= qty) then
                return -1
            end
        
            local stock = tonumber(redis.call('get', KEYS[1]))
            if (not stock or stock <= 0 or stock < qty) then
                return -1
            end
        
            return redis.call('decrby', KEYS[1], qty)
            """, Long.class);

    private static final RedisScript<Long> STOCK_RESTORE_SCRIPT = RedisScript.of("""
        local qty = tonumber(ARGV[1])
        if (not qty or qty <= 0 or math.floor(qty) ~= qty) then
            return -1
        end
        if (redis.call('exists', KEYS[1]) == 1) then
            return redis.call('incrby', KEYS[1], qty)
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

    public boolean stockDeductionValidator(String key, int quantity) {
        Long remaining = stringRedisTemplate.execute(
                STOCK_DEDUCT_WITH_QTY_SCRIPT,
                Collections.singletonList(key),
                String.valueOf(quantity) // ARGV[1]
        );
        return remaining != null && remaining >= 0;
    }


    public boolean restoreStock(String key, int quantity) {
        Long remaining = stringRedisTemplate.execute(
                STOCK_RESTORE_SCRIPT,
                Collections.singletonList(key),
                String.valueOf(quantity)
        );
        return remaining != null && remaining >= 0;
    }

}
