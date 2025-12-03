package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

public class FutureTaskWithThreadExample {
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

        // 创建一个线程，并将FutureTask对象传入
        Thread thread = new Thread(futureTask);
        System.out.println("任务已提交，等待计算结果…");

        // 启动线程
        thread.start();

        try {
            // 获取计算结果
            Integer result = futureTask.get();
            System.out.println("任务计算结果：" + result);
        } catch (Exception e) {
            System.out.println("任务执行出错：" + e.getMessage());
        }

    }
}
