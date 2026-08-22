package org.example.strategies;

import org.example.RateLimitResult;
import org.example.state.FixedState;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class FixedWindowStrategy implements RateLimitStrategy{

    private final int limit;
    private final long windowSize;

    private final ConcurrentHashMap<String, FixedState> userStates = new ConcurrentHashMap<>();

        public FixedWindowStrategy(int limit, long windowSize) {
             this.limit = limit;
             this.windowSize = windowSize;
        }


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
                            return new FixedState(1, currentTime);
                        }

                        // time limit exceeded
                        if (currentTime >= request.getWindowStart() + windowSize) {
                            request.setCount(1);
                            request.setWindowStart(currentTime);
                            result.set(new RateLimitResult(true,
                                    limit,
                                    0));
                            return request;
                        }

                        //if limit exceeds
                        if (request.getCount() >= limit) {
                            result.set(new RateLimitResult(false, 0,
                                    request.getWindowStart() + windowSize - currentTime));
                            return request;
                        }

                        // allow request
                        request.setCount(request.getCount() + 1);
                        result.set(new RateLimitResult(true,
                                limit - request.getCount(),
                                0));
                        return request;
                    }
            );
            return result.get();
        }
    }

