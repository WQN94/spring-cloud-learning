package com.example.example.service.nio;

import java.nio.ByteBuffer;

/**
 * Buffer 基本操作
 */
public class BufferExample {
    public static void main(String[] args) {
        // 创建一个 ByteBuffer
        ByteBuffer buffer = ByteBuffer.allocate(1024);

        // 写入数据到缓冲区
        buffer.put((byte) 'H');
        buffer.put((byte) 'e');
        buffer.put((byte) 'l');
        buffer.put((byte) 'l');
        buffer.put((byte) 'o');

        // 切换为读取模式
        buffer.flip();

        // 从缓冲区读取数据
        while (buffer.hasRemaining()) {
            System.out.println((char) buffer.get());
        }
        System.out.println();

        // 清空缓冲区
        buffer.clear();

        // 再次写入数据
        buffer.put((byte) 'W');
        buffer.put((byte) 'o');
        buffer.put((byte) 'r');
        buffer.put((byte) 'l');
        buffer.put((byte) 'd');

        // 切换为读取模式
        buffer.flip();

        // 从缓冲区读取部分数据
        System.out.println("First:" + (char)buffer.get());
        System.out.println("Second:" + (char)buffer.get());

        // compact() 方法演示
        // 在写入模式下，将所有未读完的数据移到缓冲区的开头，重置位置和上界，准备继续写入数据。
        buffer.compact();
        buffer.put((byte) 'a');
        buffer.put((byte) 'b');

        // 从缓冲区读取剩余数据
        buffer.flip();
        while (buffer.hasRemaining()){
            System.out.println((char) buffer.get());
        }
        System.out.println();

        // rewind() 方法演示
        // 重置位置为 0，保持上界不变，准备重新读取缓冲区中的数据
        buffer.rewind();

        // 从缓冲区重新读取数据
        while (buffer.hasRemaining()){
            System.out.println((char) buffer.get());
        }
        System.out.println();
    }
}
