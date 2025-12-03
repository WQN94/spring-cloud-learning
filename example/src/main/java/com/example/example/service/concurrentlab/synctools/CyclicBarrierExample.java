package com.example.example.service.concurrentlab.synctools;

import java.util.concurrent.*;

public class CyclicBarrierExample {

    static ExecutorService executor = Executors.newFixedThreadPool(2);

    public static void main(String[] args) throws InterruptedException, BrokenBarrierException {

        CyclicBarrier cyclicBarrier = new CyclicBarrier(3);
        boolean hasOrder = true;
        while (hasOrder) {
            // 查询订单
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(100);
                        System.out.println("查询订单");
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            cyclicBarrier.await();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

            hasOrder = false;

            // 查询派单
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(100);
                        System.out.println("查询派单");
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            cyclicBarrier.await();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

            cyclicBarrier.await();
            // 执行对账
            Thread.sleep(100);
            System.out.println("对账完成");
            System.out.println("-------------------------");
        }
    }
}
