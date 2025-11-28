package com.example.example.service.concurrentlab.threads;

import java.util.concurrent.Semaphore;

/**
 * 线程交替打印（Semaphore）
 */
public class SemaphoreAlternatingPrint {
    private static int number = 0;
    private static final Semaphore oddSemaphore = new Semaphore(1);
    private static final Semaphore evenSemaphore = new Semaphore(0);
    private static volatile boolean shutdown = false;

    public static void main(String[] args) throws InterruptedException {
        Thread oddThread = new Thread(() -> {
            try {
                while (!shutdown && number <= 100) {
                    oddSemaphore.acquire();
                    if (!shutdown && number <= 100) {
                        System.out.println("Odd thread: " + number++);
                    }
                    evenSemaphore.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread evenThread = new Thread(() -> {
            try {
                while (!shutdown && number <= 100) {
                    evenSemaphore.acquire();
                    if (!shutdown && number <= 100) {
                        System.out.println("Even thread: " + number++);
                    }
                    oddSemaphore.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        oddThread.start();
        evenThread.start();

        // 3秒后停止程序
        Thread.sleep(3000);
        shutdown = true;
        
        // 释放信号量让线程可以正常退出
        oddSemaphore.release();
        evenSemaphore.release();

        oddThread.join();
        evenThread.join();
    }
}
