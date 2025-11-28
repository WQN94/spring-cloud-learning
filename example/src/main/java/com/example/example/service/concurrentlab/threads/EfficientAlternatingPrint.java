package com.example.example.service.concurrentlab.threads;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 线程交替打印（ReentrantLock + Condition）
 */
public class EfficientAlternatingPrint {
    private static int number = 0;
    private static final ReentrantLock lock = new ReentrantLock();
    private static final Condition oddCondition = lock.newCondition();
    private static final Condition evenCondition = lock.newCondition();
    private static volatile boolean shutdown = false;

    public static void main(String[] args) throws InterruptedException {
        Thread oddThread = new Thread(() -> {
            try {
                lock.lock();
                while (!shutdown && number <= 100) {
                    if (number % 2 == 0) {
                        oddCondition.await();
                    }
                    if (!shutdown && number <= 100) {
                        System.out.println("Odd thread: " + number++);
                        evenCondition.signal();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        });

        Thread evenThread = new Thread(() -> {
            try {
                lock.lock();
                while (!shutdown && number <= 100) {
                    if (number % 2 != 0) {
                        evenCondition.await();
                    }
                    if (!shutdown && number <= 100) {
                        System.out.println("Even thread: " + number++);
                        oddCondition.signal();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        });

        oddThread.start();
        evenThread.start();

        // 3秒后停止程序
        Thread.sleep(3000);
        shutdown = true;
        
        // 唤醒所有等待的线程
        lock.lock();
        try {
            oddCondition.signal();
            evenCondition.signal();
        } finally {
            lock.unlock();
        }

        oddThread.join();
        evenThread.join();
    }
}
