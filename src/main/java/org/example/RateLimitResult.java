package org.example;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RateLimitResult {
    private final boolean allowed;
    private final int requestsRemaining;
    private  final long retryAfter;

    public RateLimitResult(boolean allowed, int requestsRemaining, long retryAfter) {
        this.allowed = allowed;
        this.requestsRemaining = requestsRemaining;
        this.retryAfter = retryAfter;
    }
}
