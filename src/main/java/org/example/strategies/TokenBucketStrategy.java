package org.example.strategies;

import org.example.RateLimitResult;
import org.example.state.TokenState;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class TokenBucketStrategy implements RateLimitStrategy{

    private final int capacity;
    private final int refillRate;

    ConcurrentHashMap<String, TokenState> userStates = new ConcurrentHashMap<>();

    public TokenBucketStrategy(int capacity, int refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
    }

    public RateLimitResult allowRequest(String userId){
        long currentTime = System.currentTimeMillis();
        AtomicReference<RateLimitResult> result = new AtomicReference<>();
            userStates.compute(userId, (key, request)->{
                if(request==null){
                     TokenState tokenState = new TokenState(capacity-1, currentTime);
                    result.set(new RateLimitResult(true,(int) tokenState.getTokens(), 0));
                    return tokenState;
                }
                long elapsedTime = currentTime-request.getLastRefillTime();
                double elapsedSeconds= elapsedTime/1000.0;
                double tokensToAdd = elapsedSeconds*refillRate;

                double newTokens = Math.min(capacity,request.getTokens()+tokensToAdd);

                request.setTokens(newTokens);
                request.setLastRefillTime(currentTime);

                if(request.getTokens()<1){
                    double tokensNeeded = 1-request.getTokens();
                    double secondsToWait = tokensNeeded/refillRate;

                    long retryAfter = (long) (secondsToWait*1000);

                    result.set(new RateLimitResult(false,0, retryAfter));
                    return request;
                }

                request.setTokens(request.getTokens()-1);

                result.set(new RateLimitResult(true, (int) request.getTokens(),0));
                return request;
            });
        return result.get();
    }
}
