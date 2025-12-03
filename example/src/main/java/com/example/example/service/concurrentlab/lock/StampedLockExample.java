package com.example.example.service.concurrentlab.lock;

import java.util.HashMap;
import java.util.concurrent.locks.StampedLock;

/**
 * StampedLock 的性能之所以比 ReadWriteLock 还要好，
 * 其关键是 StampedLock 支持乐观读的方式。ReadWriteLock
 * 支持多个线程同时读，但是当多个线程同时读的时候，所有的写操作会被阻塞；
 * 而 StampedLock 提供的乐观读，是允许一个线程获取写锁的，
 * 也就是说不是所有的写操作都被阻塞。
 */
public class StampedLockExample {
    private HashMap<String, Object> cache = new HashMap<>();
    private final StampedLock sLock = new StampedLock(); // 不可重入锁

    public Object get(String key) {
        long stamp = sLock.tryOptimisticRead();
        Object result = cache.get(key);

        if (!sLock.validate(stamp)) {
            try {
                stamp = sLock.readLock();
                result = cache.get(key);
            } finally {
                sLock.unlockRead(stamp);
            }
        }
        return result;
    }

    public void write(String key, Object value) {
        long stamp = 0;
        try {
            stamp = sLock.writeLock();
            cache.put(key, value);
        } finally {
            sLock.unlockWrite(stamp);
        }
    }
}
