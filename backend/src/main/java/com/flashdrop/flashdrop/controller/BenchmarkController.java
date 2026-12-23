package com.flashdrop.flashdrop.controller;

import com.flashdrop.flashdrop.utils.JedisService;
import com.flashdrop.flashdrop.utils.RedisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bench")
public class BenchmarkController {

    private final RedisService redisService;

    private final JedisService jedisService;

    public BenchmarkController (
        RedisService redisService,
        JedisService jedisService
    ) {
        this.redisService = redisService;
        this.jedisService = jedisService;
    }


    @PostMapping("/lettuce/{eventId}")
    public boolean lettuceBenchmark(@PathVariable Long eventId) {
        return redisService.stockDeductionValidator("stock:" + eventId);
    }

    @PostMapping("/jedis/{eventId}")
    public boolean jedisBenchmark(@PathVariable Long eventId) {
        return jedisService.stockDeductionValidator("stock:" + eventId);
    }

    @PostMapping("/reset/{eventId}")
    public ResponseEntity<Map<String, Long>> reset(@PathVariable Long eventId) {
        String key = "stock:" + eventId;
        Long value = 100000L;
        redisService.setValue(key, value);
        jedisService.setValue(key, value);
        Map<String, Long> response = new HashMap<>();
        response.putIfAbsent(key, value);
        return ResponseEntity.ok(response);
    }

}
