package org.example.strategies;

import lombok.AllArgsConstructor;
import org.example.RateLimitResult;
import org.example.state.SlidingState;

import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;


public class SlidingWindowStrategy implements RateLimitStrategy{

   private final int limit;
    private final long windowSize;

    public SlidingWindowStrategy(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
    }



    private ConcurrentHashMap<String, SlidingState> userStates = new ConcurrentHashMap<>();

    @Override
    public RateLimitResult allowRequest(String userId) {
        long currentTime = System.currentTimeMillis();
        AtomicReference<RateLimitResult> result = new AtomicReference<>();

        userStates.compute(userId, (key, request) -> {
            //new request
            if (request == null) {
                result.set(new RateLimitResult(true,
                        limit - 1,
                        0));
                SlidingState slidingState = new SlidingState();
                slidingState.getTimestamps().add(currentTime);
                return slidingState;
            }

            // time limit exceeded
            Deque<Long> timestamps = request.getTimestamps();
            long cutoff = currentTime - windowSize;
            while (!timestamps.isEmpty() &&
                    timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }

            //if limit exceeds
            if (timestamps.size() >= limit) {
                long retryAfter = timestamps.peekFirst() +
                        windowSize - currentTime;

                result.set(new RateLimitResult(false, 0, retryAfter));
                return request;
            }

            // allow request
            timestamps.addLast(currentTime);
            result.set(new RateLimitResult(true, limit - timestamps.size(),
                    0)
            );

            return request;
        });
        return result.get();
        }
    }