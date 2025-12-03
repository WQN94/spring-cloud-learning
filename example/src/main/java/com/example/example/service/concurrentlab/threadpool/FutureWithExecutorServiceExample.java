package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FutureWithExecutorServiceExample {
    public static void main(String[] args) {
        // 创建一个ExecutorService，这里使用固定大小为1的线程池
        ExecutorService executor = Executors.newFixedThreadPool(1);

        // 创建一个Callable对象，用于执行具体的任务
        Callable<Integer> task = () -> {
            int sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum += i;
                Thread.sleep(100); // 模拟任务执行时间
            }
            return sum;
        };

        // 提交任务并获得Future对象
        Future<Integer> future = executor.submit(task);
        System.out.println("任务已提交，等待计算结果…");

        try {
            // 等待任务执行完成，并获取计算结果
            Integer result = future.get();
            System.out.println("任务计算结果：" + result);
        } catch (Exception e) {
            System.out.println("任务执行出错：" + e.getMessage());
        }

        // 关闭线程池
        executor.shutdown();
    }
}
