package com.example.example.service.concurrentlab.synctools;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CountDownLatchExample {

    static ExecutorService executor =Executors.newFixedThreadPool(2);

    public static void main(String[] args) throws InterruptedException {

        boolean hasOrder = true;
        while (hasOrder) {
            CountDownLatch latch = new CountDownLatch(2);
            // 查询订单
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    System.out.println("查询订单完成");
                    latch.countDown();
                }
            });

            hasOrder = false;

            // 查询派单
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    System.out.println("查询派单完成");
                    latch.countDown();
                }
            });

            latch.await();
            // 执行对账
            Thread.sleep(100);
            System.out.println("对账完成");
            System.out.println("-------------------------");
        }
    }

}
