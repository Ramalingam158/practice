package com.practice.java.concurrency;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CacheService {
    private final Map<String, Double> localCache = new ConcurrentHashMap<>();

    public void updateCache(String location, Double fare) {
        localCache.put(location, fare);
    }
}
