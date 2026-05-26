package com.practice.java.concurrency;

import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class SurgeCalculatorService {
    private Random random = new Random();

    public Double computeSurgeHike(double price) {
        try {
            int waitTime = random.nextInt(1000, 5000);
            Thread.sleep(waitTime);
            return price * random.nextDouble(1.0, 3.5);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
