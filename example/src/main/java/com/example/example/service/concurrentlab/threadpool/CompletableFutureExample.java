package com.example.example.service.concurrentlab.threadpool;

import javax.print.attribute.standard.PresentationDirection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class CompletableFutureExample {
    public static void main(String[] args) {

        // 1. 异步执行任务，并返回计算结果
        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
            // 模拟耗时操作
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 10;
        });

        // 2. 处理异步计算的结果，task完成后回调使用回调函数 thenApply()
        future.thenApply(result -> result * 2)
                .thenAcceptAsync(finalResult -> System.out.println("最终结果为：" + finalResult))
                .exceptionally(throwable -> {
                    System.out.println("任务执行出错：" + throwable.getMessage());
                    return null;
                });

        // 3. 等待异步任务执行完成
        try {
            Integer result = future.get();
            System.out.println("计算结果为：" + result);
        } catch (ExecutionException | InterruptedException e) {
            System.out.println("等待任务执行出错：" + e.getMessage());
        }
    }
}
