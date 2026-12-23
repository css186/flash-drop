package com.flashdrop.flashdrop.utils;

import org.springframework.stereotype.Service;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisDataException;

import java.util.Collections;
import java.util.List;


@Service
public class JedisService {

    private final RedisClient redisClient;

    public JedisService(RedisClient redisClient) {
        this.redisClient = redisClient;
    }

    private static final String STOCK_DEDUCT_SCRIPT = """
            if (redis.call('exists', KEYS[1]) == 1) then
                local stock = tonumber(redis.call('get', KEYS[1]))
                if (not stock or stock <= 0) then
                    return -1
                end
                return redis.call('decr', KEYS[1])
            end
            return -1
            """;

    private volatile String stockDeductSha1;

    /**
     * Set kv pair
     * @param key
     * @param value
     */
    public void setValue(String key, Long value) {
        redisClient.set(key, String.valueOf(value));
    }

    /**
     * Get value by key
     * @param key
     * @return value
     */
    public String getValue(String key) {
        return redisClient.get(key);
    }


    public boolean stockDeductionValidator(String key) {
        List<String> keys = Collections.singletonList(key);
        List<String> args = Collections.emptyList();

        Long remaining;
        try {
            if (stockDeductSha1 == null) {
                stockDeductSha1 = redisClient.scriptLoad(STOCK_DEDUCT_SCRIPT);
            }
            remaining = (Long) redisClient.evalsha(stockDeductSha1, keys, args);
        }
        catch (JedisDataException e) {
            if (e.getMessage() != null && e.getMessage().contains("NOSCRIPT")) {
                remaining = (Long) redisClient.evalsha(STOCK_DEDUCT_SCRIPT, keys, args);
            }
            else {
                throw e;
            }
        }
        return remaining != null && remaining >= 0;
    }




}