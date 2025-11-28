package com.example.example.service.concurrentlab.threads;

/**
 * 线程状态 - WAITTING
 */
public class ThreadStateExample2 {
    public static void main(String[] args) {
        final Object lock = new Object();

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (lock) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    System.out.println("thread name:" + Thread.currentThread().getName());
                }
            }
        });
        t.start();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        synchronized (lock) {
            System.out.println("current thread name:" + Thread.currentThread().getName() + ", thread t state = " + t.getState());
            lock.notify();
        }

        try {
            t.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
