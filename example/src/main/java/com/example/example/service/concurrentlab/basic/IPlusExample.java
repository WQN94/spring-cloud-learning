package com.example.example.service.concurrentlab.basic;

/**
 * 可见性例子
 * volatile 只能解决可见性问题，不能解决原子性问题（a++ 不是原子操作）
 */
public class IPlusExample {
//    static int a;
    static volatile int a;

    public static void main(String[] args) {
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 5000; i++) {
                    a++;
                }
            }
        });

        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 5000; i++) {
                    a++;
                }
            }
        });

        t1.start();
        t2.start();

        try {
            t1.join(); // 主线程阻塞，直到 t1 执行完
            t2.join(); // 祝线程阻塞，直到 t2 执行完
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("a = " + a);
    }
}
