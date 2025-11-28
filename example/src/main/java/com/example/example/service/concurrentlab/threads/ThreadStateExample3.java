package com.example.example.service.concurrentlab.threads;

/**
 * 两个线程交替打印奇数和偶数
 */
public class ThreadStateExample3 {

    static int i = 0;

    public static void main(String[] args) {
        Object lock = new Object();

        // 打印奇数的线程
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    synchronized (lock) {
                        // 如果是偶数就释放锁，进入等待状态，等待被唤醒
                        if (i % 2 == 0) {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        System.out.println("thread name:" + Thread.currentThread().getName() + ", i = " + i);
                        i++;
                        lock.notifyAll();
                    }
                }
            }
        });

        // 打印偶数
        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    synchronized (lock) {
                        if (i % 2 != 0) {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        System.out.println("thread name:" + Thread.currentThread().getName() + ", i = " + i);
                        i++;
                        lock.notifyAll();
                    }
                }
            }
        });

        t1.start();
        t2.start();
        // 等待两个线程执行完毕，再关闭主线程
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
