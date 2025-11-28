package com.example.example.service.concurrentlab.threads;

/**
 * 线程状态
 */
public class ThreadStateExample {
    public static void main(String[] args) {

        // 新建状态
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (ThreadStateExample.class) {
                    System.out.println("thread name:" + Thread.currentThread().getName());
                }
            }
        });

//        System.out.println("1 - thread state:" + t.getState());
//        System.out.println();

        t.start();
//        System.out.println("2 - thread state:" + t.getState());
//        System.out.println();

        synchronized (ThreadStateExample.class) {
            try {
                Thread.sleep(100);
                System.out.println("3 - thread state:" + t.getState());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

    }
}
