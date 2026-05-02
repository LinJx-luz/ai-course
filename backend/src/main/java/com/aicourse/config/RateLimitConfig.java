package com.aicourse.config;

import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class RateLimitConfig {

    private final Map<Long, AtomicInteger> minuteCounters = new ConcurrentHashMap<>();
    private final Map<Long, AtomicInteger> hourCounters = new ConcurrentHashMap<>();
    private final Map<Long, Long> lastMinuteReset = new ConcurrentHashMap<>();
    private final Map<Long, Long> lastHourReset = new ConcurrentHashMap<>();

    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private static final int MAX_REQUESTS_PER_HOUR = 100;

    public boolean allowRequest(Long userId) {
        long now = System.currentTimeMillis();
        
        minuteCounters.computeIfAbsent(userId, k -> new AtomicInteger(0));
        hourCounters.computeIfAbsent(userId, k -> new AtomicInteger(0));
        
        long minuteStart = now - (now % 60000);
        Long lastMinute = lastMinuteReset.get(userId);
        if (lastMinute == null || lastMinute < minuteStart) {
            lastMinuteReset.put(userId, minuteStart);
            minuteCounters.get(userId).set(0);
        }
        
        long hourStart = now - (now % 3600000);
        Long lastHour = lastHourReset.get(userId);
        if (lastHour == null || lastHour < hourStart) {
            lastHourReset.put(userId, hourStart);
            hourCounters.get(userId).set(0);
        }
        
        if (minuteCounters.get(userId).get() >= MAX_REQUESTS_PER_MINUTE) {
            return false;
        }
        if (hourCounters.get(userId).get() >= MAX_REQUESTS_PER_HOUR) {
            return false;
        }
        
        minuteCounters.get(userId).incrementAndGet();
        hourCounters.get(userId).incrementAndGet();
        return true;
    }

    public int getRemainingRequests(Long userId) {
        int minuteUsed = minuteCounters.getOrDefault(userId, new AtomicInteger(0)).get();
        int hourUsed = hourCounters.getOrDefault(userId, new AtomicInteger(0)).get();
        return Math.min(MAX_REQUESTS_PER_MINUTE - minuteUsed, MAX_REQUESTS_PER_HOUR - hourUsed);
    }
}
