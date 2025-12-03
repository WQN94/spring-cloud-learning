package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.*;

public class SubmitTest {
    public static void main(String[] args) {
        ExecutorService es = Executors.newCachedThreadPool();

        Future<String> future = es.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                return "future result";
            }
        });

        try {
            String result = future.get();
            System.out.println(result);
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }
}
