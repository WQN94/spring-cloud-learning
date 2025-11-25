package com.example.example.service.nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

/**
 * SocketChannel 使用示例
 */
public class SocketChannelExample {

    public static void main(String[] args) {
        try {
            // 打开 SocketChannel
            SocketChannel socketChannel = SocketChannel.open();

            // 连接远程服务器
            socketChannel.connect(new InetSocketAddress("127.0.0.1", 8085));

            // 读取数据
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = socketChannel.read(buffer);

            // 写入数据
            String data = "Hello, Server";
            buffer.clear();
            buffer.put(data.getBytes());
            buffer.flip();

            while (buffer.hasRemaining()) {
                socketChannel.write(buffer);
            }

            // 非阻塞式
            socketChannel.configureBlocking(false);

            // 关闭通道
            socketChannel.close();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
