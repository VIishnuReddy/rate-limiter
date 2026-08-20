package org.example;


import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class RateLimiter {
    private final int limit;
    private final long windowSize;

    private final ConcurrentHashMap<String, UserRequest> users = new ConcurrentHashMap<>();

    public RateLimiter(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
    }

    // Concurrent hashmap + putIfAbsent and lock on critical section
//    public RateLimitResult allowRequest(String userId) {
//        UserRequest request = users.get(userId);
//        long currentTime = System.currentTimeMillis();
//        if (request == null) {
//            UserRequest newRequest = new UserRequest(1,currentTime);
//           UserRequest existing = users.putIfAbsent(userId,newRequest);
//           if(existing==null) {
//               return new RateLimitResult(true,limit-1,0) ;
//           }
//             request=existing;
//        }
//        synchronized (request) {
//            if (currentTime >= request.getWindowStart() + windowSize) {
//                request.setCount(1);
//                request.setWindowStart(currentTime);
//                return new RateLimitResult(true, limit - request.getCount(), 0);
//            }
//            if (request.getCount() >= limit) {
//                return new RateLimitResult(false, 0, windowSize +
//                        request.getWindowStart() - currentTime);
//            }
//
//            request.setCount(request.getCount() + 1);
//            return new RateLimitResult(
//                    true,
//                    limit - request.getCount(),
//                    0
//            );
//        }
//    }
    // compute handles one thread to reach at a time
    public RateLimitResult allowRequests(String userId){
        long currentTime = System.currentTimeMillis();
        AtomicReference<RateLimitResult> result = new AtomicReference<>();

        users.compute(userId,(key, request)->{
            //new request
            if(request == null){
                result.set(new RateLimitResult(true,limit-1,0));
                return new UserRequest(1, currentTime);
            }

            // time limit exceeded
            if(currentTime>= request.getWindowStart()+windowSize){
                request.setCount(1);
                request.setWindowStart(currentTime);
              result.set(new RateLimitResult(true,limit,0));
              return request;
            }

            //if limit exceeds
            if(request.getCount()>=limit){
               result.set(new RateLimitResult(false,0,
                       request.getWindowStart()+windowSize-currentTime));
               return request;
            }

            // allow request
            request.setCount(request.getCount()+1);
            result.set(new RateLimitResult(true,
                    limit-request.getCount(),
                    0));
            return request;
        }
    );
        return result.get();
    }
}
