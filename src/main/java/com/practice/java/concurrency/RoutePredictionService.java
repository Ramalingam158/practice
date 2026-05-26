package com.practice.java.concurrency;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoutePredictionService {
    public List<String> calculateRoute(String location) {
        return List.of("Indira Nagar", "Halasuru", location);
    }
}
