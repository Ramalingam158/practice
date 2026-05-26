package com.practice.java.concurrency;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.LongAdder;

@Component
public class RideHailer {
    private final CacheService cacheService;
    private final RoutePredictionService routePredictionService;
    private final SurgeCalculatorService surgeCalculatorService;
    private final EngineA engineA;
    private final EngineB engineB;

    private final LongAdder successfulRequests = new LongAdder();
    private final LongAdder failedRequests = new LongAdder();

    private ExecutorService cpuPool = new ThreadPoolExecutor(
            2, 2, 1, TimeUnit.MINUTES, new LinkedBlockingQueue<>(10), r -> new Thread(r, "cpu-pool-thread"), new ThreadPoolExecutor.CallerRunsPolicy()
    );

    private ExecutorService ioPool = new ThreadPoolExecutor(
            4, 4, 1, TimeUnit.MINUTES, new LinkedBlockingQueue<>(10), r -> new Thread(r, "io-pool-thread"), new ThreadPoolExecutor.CallerRunsPolicy()
    );

    public RideHailer(CacheService cacheService, RoutePredictionService routePredictionService, SurgeCalculatorService surgeCalculatorService, EngineA engineA, EngineB engineB) {
        this.cacheService = cacheService;
        this.routePredictionService = routePredictionService;
        this.surgeCalculatorService = surgeCalculatorService;
        this.engineA = engineA;
        this.engineB = engineB;
    }

    public double calculateHailFare(String loc) {
        List<String> route = routePredictionService.calculateRoute(loc);
        CompletableFuture<Double> engARes = CompletableFuture.supplyAsync(() -> engineA.calculatePrice(route), ioPool);
        CompletableFuture<Double> engBRes = CompletableFuture.supplyAsync(() -> engineB.calculatePrice(route), ioPool);

        AtomicBoolean hasFailed = new AtomicBoolean(false);
        CompletableFuture<Double> fareResult = CompletableFuture.anyOf(engARes, engBRes)
                .thenApply(fare -> (double) fare)
                .exceptionally((ex) -> {
                    System.out.println("Failed computation: " + ex.getMessage());
                    hasFailed.set(true);
                    return 20.0d;
                })
                .thenApplyAsync(surgeCalculatorService::computeSurgeHike, cpuPool);

        Double finalFare = fareResult.join();
        cacheService.updateCache(loc, finalFare);

        if(hasFailed.get()) {
            failedRequests.add(1);
        } else {
            successfulRequests.add(1);
        }
        return finalFare;
    }
}
