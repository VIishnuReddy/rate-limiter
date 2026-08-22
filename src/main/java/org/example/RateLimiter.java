package org.example;


import org.example.strategies.RateLimitStrategy;

public class RateLimiter {

    private final RateLimitStrategy rateLimitStrategy;

    public RateLimiter(RateLimitStrategy rateLimitStrategy){
        this.rateLimitStrategy=rateLimitStrategy;
    }

    public RateLimitResult allowRequest(String userId){
        return rateLimitStrategy.allowRequest(userId);
    }

//


}
