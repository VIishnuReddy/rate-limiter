package org.example;


import org.example.strategies.FixedWindowStrategy;
import org.example.strategies.SlidingWindowStrategy;
import org.example.strategies.TokenBucketStrategy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        RateLimiter rateLimiter = new RateLimiter(new TokenBucketStrategy(5,2
        ));
        String userId1= "user1";
        String userId2 = "user2";
        ExecutorService executorService = Executors.newFixedThreadPool(100);
        AtomicInteger totalAllowed =new AtomicInteger(0);
        for(int i=0;i<100;i++){
            Thread.sleep(300);
            executorService.submit(()-> {
                RateLimitResult rateLimitResult= rateLimiter.allowRequest(userId1);

                if(rateLimitResult.isAllowed()){
                    System.out.println("user 1 " +rateLimitResult.getRequestsRemaining()+
                    " more requests");
                    totalAllowed.incrementAndGet();
                } else{
                    System.out.println("user 1 reached "+ rateLimitResult.getRequestsRemaining()+
                            " retry after "+rateLimitResult.getRetryAfter()/1000+" seconds");
                }
            });
        }
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(totalAllowed);
    }
}