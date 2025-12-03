package com.example.example.service.concurrentlab.container;

import java.util.concurrent.ArrayBlockingQueue;

public class ProducerConsumerExample {

    // 创建一个最多存储3个元素的 ArrayBlockingQueue
    private static ArrayBlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);

    public static void main(String[] args) {
        // 创建一个生产者线程 和 一个消费者线程
        Thread producerThread = new Thread(new Producer());
        Thread consumerThread = new Thread(new Consumer());

        // 启动两个线程，分别执行 Producer 和 Consumer
        producerThread.start();
        consumerThread.start();
    }

    static class Producer implements Runnable {
        @Override
        public void run() {
            try {
                int count = 1;
                while (true) {
                    // 将数据放入队列中
                    queue.put(count);
                    System.out.println("生产者生产数据: " + count);
                    count++;
                    //等待一段事件后继续生产数据
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    static class Consumer implements Runnable {
        @Override
        public void run() {
            try {
                while (true) {
                    // 从队列中取出数据
                    int data = queue.take();
                    System.out.println("消费者消费数据: " + data);
                    // 等待一段时间后继续消费数据
                    Thread.sleep(1002);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
