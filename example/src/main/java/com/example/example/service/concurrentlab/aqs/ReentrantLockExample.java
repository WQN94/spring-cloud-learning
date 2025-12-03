package com.example.example.service.concurrentlab.aqs;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 使用 ReentrantLock + Condition 实现一个阻塞队列
 */
public class ReentrantLockExample {
    public static void main(String[] args) {
        BlockingQueue queue = new BlockingQueue(10);
        new Producer(queue).produce(10);
        new Producer(queue).produce(5);
        new Consumer(queue).consume(10);
        new Consumer(queue).consume(5);

    }

    static class BlockingQueue {
        int size;
        int capacity;

        Lock lock = new ReentrantLock();
        // 设置两个条件队列，让线程在各自的条件队列等待，方便准确唤醒
        Condition full = lock.newCondition();
        Condition empty = lock.newCondition();

        public BlockingQueue(int capacity) {
            this.capacity = capacity;
        }

        public void produce(int num) {
            lock.lock();
            try {
                int left = num;
                while (left > 0) {
                    while (size >= capacity) {
                        System.out.println(Thread.currentThread() + ", before await");
                        full.await();
                        System.out.println(Thread.currentThread() + ", after await");
                    }

                    int incr = (left + size) > capacity ? (capacity - size) : left;
                    left -= incr;
                    size += incr;
                    System.out.println(Thread.currentThread() + ", produce = " + incr + ", size = " + size);
                    empty.signal();
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                lock.unlock();
            }
        }

        public void consume(int num) {
            lock.lock();
            int left = num;
            try {
                while (left > 0) {
                    while (size <= 0) {
                        System.out.println(Thread.currentThread() + ", before await");
                        empty.await();
                        System.out.println(Thread.currentThread() + ", after await");
                    }

                    int decr = (size - left) > 0 ? left : size;
                    left -= decr;
                    size -= decr;
                    System.out.println(Thread.currentThread() + ", consume = " + decr + ", size = " + size);
                    full.signal();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                lock.unlock();
            }
        }
    }

    static class Consumer {
        private BlockingQueue queue;
        public Consumer(BlockingQueue queue) {
            this.queue = queue;
        }

        public void consume(int num) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    queue.consume(num);
                }
            }, num + " Consumer thread").start();
        }
    }

    static class Producer {
        private BlockingQueue queue;
        public Producer(BlockingQueue queue) {
            this.queue = queue;
        }
        public void produce(int num) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    queue.produce(num);
                }
            }, num + " Producer thread").start();
        }
    }

}
