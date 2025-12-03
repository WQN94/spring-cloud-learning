package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.*;

public class FutureTaskExample {
    public static void main(String[] args) {

        // 创建一个Callable对象，用于执行具体的任务
        Callable<Integer> task = () -> {
            int sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum += i;
                Thread.sleep(100); // 模拟任务执行时间
            }
            return sum;
        };

        // 创建一个FutureTask对象，将Callable对象作为参数传入
        FutureTask<Integer> futureTask = new FutureTask<>(task);

        // 创建一个线程池，并提交FutureTask给线程池
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(futureTask);
        System.out.println("任务已提交，等待计算结果…");

        try {
            // 等待任务执行完成，并获取计算结果，可以设置超时时间
            Integer result = futureTask.get(5, TimeUnit.SECONDS);
            System.out.println("任务计算结果：" + result);
        } catch (Exception e) {
            System.out.println("任务执行出错：" + e.getMessage());
        }

        // 关闭线程池
        executor.shutdown();

    }
}
