package com.example.example.service.concurrentlab.aqs;

import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.LockSupport;

public class AQSExample {

    // 用来记录当前加锁状态，记录加锁次数
    // 值为 0/1，为1时表示已经有一个线程持有了锁
    private volatile int state = 0;

    // 表示当前持有锁的对象
    private Thread localHolder;

    // 定义一个线程安全（底层是CAS算法保证线程安全的）的队列，用于存放等待的线程
    private ConcurrentLinkedQueue<Thread> waiters = new ConcurrentLinkedQueue<>();

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public Thread getLocalHolder() {
        return localHolder;
    }

    public void setLocalHolder(Thread localHolder) {
        this.localHolder = localHolder;
    }

    // 尝试加锁
    public boolean acquire() {
        // CAS算法，保证任意时刻只有一个线程可以拿到锁
        Thread currentThread = Thread.currentThread();
        int state = getState();
        // 如果锁还没有被任何线程持有，则尝试获取锁
        if (state == 0) {
            // 如果等待队列中没有线程或者当前线程是等待队列中的第一个线程（公平锁），并且当前线程成功获取锁（修改了state状态），则设置当前线程为锁的持有者
            if ((waiters.size() == 0 || currentThread == waiters.peek()) && compareAndSwapState(0, 1)) {
                setLocalHolder(currentThread);
                return true;
            }
        }
        return false;
    }

    // 加锁
    public void lock() {
        // 尝试获取锁成功，则无需执行下面逻辑
        if (!acquire()) {
            // 如果尝试获取锁失败，则将当前线程放入等待队列中
            Thread currentThread = Thread.currentThread();
            waiters.add(currentThread);

            // 如果没有加锁成功，则使此线程一直自旋在本方法
            for (; ; ) {
                //让步出线程
                //1：Thread.yield();但是循环之后还是在占用cpu，不推荐
                //2：Thread.sleep(1000);不推荐，原因如下
                //（1）：设置时常大之后，其他线程已经释放锁，本线程还在睡眠，浪费时间
                //（2）：设置时常小之后，导致不停的睡眠启动线程，系统开销大
                //3：Thread.wait();不推荐，因为在唤醒线程的时候，无法准确指定唤醒那一个线程；
                //4：使用Unsafe类中的park()和unpark()方法，进行手动的释放和开启线程（此两种方法已经重写在了jdk的LockSupport类中）
                /*
                    //jdk中的方法体
                    public static void park(Object blocker) {
                        Thread t = Thread.currentThread();
                        setBlocker(t, blocker);
                        U.park(false, 0L);
                        setBlocker(t, (Object)null);
                    }
                 */

                // 判断当前线程是否是等待队列中的第一个线程，如果是则尝试获取锁，获取成功跳出循环
                if (canAcquire(currentThread) && acquire()) {

                    // 当前线程获取到锁之后，将它从等待队列中移除
                    // waiters.poll() 方法弹出的可能不是当前线程添加的元素，使用remove更准确
                    waiters.remove(currentThread);
                    return;
                }
                // 否则，则将当前线程挂起，等待被唤醒(阻塞当前线程，将此线程的所有数据放入内存中的运行时数据区)
                LockSupport.park(currentThread);
            }
        }
    }

    private boolean canAcquire(Thread currentThread) {
        return waiters.peek() == currentThread;
    }

    // 解锁
    public void unlock() {
        if (Thread.currentThread() != getLocalHolder()) {
            throw new RuntimeException("当前线程不是锁的持有者");
        }

        // 将state和LocalHolder都置为空，表示当前锁空闲
        int currentState = getState();
        if (compareAndSwapState(currentState, 0)) {
            setLocalHolder(null);

            // 唤醒等待队列中的第一个线程
            Thread nextThread = waiters.peek();
            if (nextThread != null) {
                LockSupport.unpark(nextThread);
            }
        }
    }


    /**
     * CAS算法
     * @param except：目前值
     * @param update：要更新后的值
     * @return
     */
    private boolean compareAndSwapState(int except, int update) {
        return unsafe.compareAndSwapInt(this, stateOffset, except, update);
    }

    // 通过反射机制获取到Unsafe对象
    private static final Unsafe unsafe = UnsafeInstance.reflectGetUnsafe();

    // 在内存的偏移量值，因为CAS中需要此参数
    private static long stateOffset;

    static {
        try {
            // 找到state字段在内存中的偏移量值
            stateOffset = unsafe.objectFieldOffset(AQSExample.class.getDeclaredField("state"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class UnsafeInstance {
        // 获取 Unsafe 对象
        public static Unsafe reflectGetUnsafe() {
            // 通过反射机制获取到Unsafe对象
            Field field = null;
            try {
                // theUnsafe 是 Unsafe 的一个静态成员变量
                field = Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                return (Unsafe) field.get(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }
    }
}
