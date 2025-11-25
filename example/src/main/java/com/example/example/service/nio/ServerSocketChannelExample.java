package com.example.example.service.nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

/**
 * ServerSocketChannel 使用示例
 */
public class ServerSocketChannelExample {
    public static void main(String[] args) {
        try {
            // 打开 ServerSocketChannel
            ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();

            // 绑定端口并设置非阻塞模式
            serverSocketChannel.bind(new InetSocketAddress(8086));
            serverSocketChannel.configureBlocking(false);

            // 接受连接 - 没有连接时 socketChannel 是 null
            SocketChannel socketChannel = serverSocketChannel.accept();

            // 读取数据
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = socketChannel.read(buffer);

            // 写入数据
            String data = "Hello, Client";
            buffer.clear();
            buffer.put(data.getBytes());

            buffer.flip();
            while (buffer.hasRemaining()) {
                socketChannel.write(buffer);
            }

            // 关闭连接
            socketChannel.close();

            // 关闭 ServerSocketChannel
            serverSocketChannel.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
