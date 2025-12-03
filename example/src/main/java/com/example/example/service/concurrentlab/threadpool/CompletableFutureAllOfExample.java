package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class CompletableFutureAllOfExample {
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

        // 在所有CompletableFuture都完成后执行回调函数
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1, future2);
        allFutures.thenRun(() -> {
            System.out.println("所有任务完成,开始执行回调函数");
            try {
                System.out.println("future1 的结果为：" + future1.get());
                System.out.println("future2 的结果为：" + future2.get());
            } catch (Exception e) {
                e.printStackTrace();
            }
            // 在此处编写想要执行的回调函数逻辑
        });

        // 使用 get() 方法等待异步任务执行完成
        try {
            System.out.println(allFutures.get());
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
