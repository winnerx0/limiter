package com.winnerx0.test_rate_limiting_service.service;

import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> redisScript;

    public RateLimitService(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
        this.redisScript = RedisScript.of(new ClassPathResource("lua/token-bucket.lua"), Long.class);
    }

    public boolean isAllowed(String userIP){

        List<String> keys = List.of("ratelimit:" + userIP);

        List<String> args = List.of(String.valueOf(System.currentTimeMillis()), "10", "0.001", "1", "60");

        Long result = redisTemplate.execute(redisScript, keys, args.toArray());

        return result != null && result == 1;
    }

}
