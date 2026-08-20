package org.example;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        RateLimiter rateLimiter = new RateLimiter(5,10000);
        String userId1= "user1";
        String userId2 = "user2";
        rateLimiter.allowRequests(userId1);
        ExecutorService executorService = Executors.newFixedThreadPool(100);
        AtomicInteger totalAllowed =new AtomicInteger(0);
        for(int i=0;i<10;i++){
            executorService.submit(()-> {
                RateLimitResult rateLimitResult= rateLimiter.allowRequests(userId1);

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