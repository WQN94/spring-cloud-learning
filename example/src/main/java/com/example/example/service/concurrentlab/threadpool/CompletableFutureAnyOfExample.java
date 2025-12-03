package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class CompletableFutureAnyOfExample {

    public static void main(String[] args) {

        CompletableFuture<Integer> future1 = CompletableFuture.supplyAsync(() -> {
            // 模拟耗时操作
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 10;
        });

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            // 模拟耗时操作
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return "Hello";
        });


        // 任意一个CompletableFuture完成后执行回调函数
        CompletableFuture<Object> resultFuture = CompletableFuture.anyOf(future1, future2);
        resultFuture.thenAcceptAsync(result -> {
            System.out.println("第一个完成的任务结果为：" + result);
            // 在此处编写想要执行的回调函数逻辑
        });

        // 使用 get() 方法等待异步任务执行完成
        try {
            System.out.println(future1.get());
            Thread.sleep(100);
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
