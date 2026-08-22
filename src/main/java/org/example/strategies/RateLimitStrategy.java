package org.example.strategies;

import org.example.RateLimitResult;

public interface RateLimitStrategy {
    RateLimitResult allowRequest(String userId);
}
