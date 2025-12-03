package com.example.example.service.concurrentlab.lock;

import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockExample {

    private HashMap<String, Object> cache = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock(); // 默认非公平锁

    public void put(String key, Object value) {
        try {
            lock.lock();
            cache.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    public Object get(String key) {
        try {
            lock.lock();
            return cache.get(key);
        } finally {
            lock.unlock();
        }
    }
}
