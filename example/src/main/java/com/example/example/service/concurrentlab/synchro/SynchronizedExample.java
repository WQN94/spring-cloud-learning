package com.example.example.service.concurrentlab.synchro;

/**
 * 先执行javac SynchronizedDemo.java 命令生成编译后的 .class 文件
 * 然后执行javap -c -s -v -l SynchronizedDemo.class 就可以看到该类的字节码信息
 */
public class SynchronizedExample {

    public void method() {
        synchronized (this) {
            System.out.println("Method 1 start");
        }
    }
}
