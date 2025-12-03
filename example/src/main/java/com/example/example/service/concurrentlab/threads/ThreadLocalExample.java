package com.example.example.service.concurrentlab.threads;

import java.util.concurrent.atomic.AtomicInteger;

public class ThreadLocalExample {

    private static ThreadLocal<AtomicInteger> threadLocal = ThreadLocal.withInitial(AtomicInteger::new);

    public static void main(String[] args) {
        Runnable incrementTask = () -> {
            // 获取当前线程的变量副本
            AtomicInteger value = threadLocal.get();
            // 对变量进行操作
            value.incrementAndGet();
            // 打印当前线程的变量值
            System.out.println(Thread.currentThread().getName() + ": " + value);
            // 清除当前线程的变量副本
            threadLocal.remove();
        };

        // 创建多个线程并执行任务
        Thread thread1 = new Thread(incrementTask);
        Thread thread2 = new Thread(incrementTask);
        Thread thread3 = new Thread(incrementTask);

        thread1.start();
        thread2.start();
        thread3.start();
    }
}
