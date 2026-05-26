package com.practice.java.concurrency;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class EngineB {
    private Random random = new Random();

    public Double calculatePrice(List<String> route) {
        try {
            int num = random.nextInt();
            long waitTime = random.nextLong(1000, 5000);
            Thread.currentThread().wait(waitTime);

            if(num % 17 == 0) {
                throw new RuntimeException("Network Issue: Engine B");
            }

            return route.size() * random.nextDouble(10.0, 50.0);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
