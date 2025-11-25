package com.example.example.service.nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

/**
 * Selector 使用示例
 */
public class SelectorExample {
    public static void main(String[] args) {
        try {
            // 打开 Selector
            Selector selector = Selector.open();

            SocketChannel channel1 = SocketChannel.open();
            channel1.connect(new InetSocketAddress("127.0.0.1", 8085));
            channel1.configureBlocking(false);

            SocketChannel channel2 = SocketChannel.open();
            channel2.connect(new InetSocketAddress("127.0.0.1", 8085));
            channel2.configureBlocking(false);

            // 将 Channel 注册到 Selector 上
            channel1.register(selector, SelectionKey.OP_READ);
            channel2.register(selector, SelectionKey.OP_WRITE);

            while (true) {
                // 轮询事件
                int readyChannels = selector.select();

                if (readyChannels == 0) {
                    continue;
                }

                Set<SelectionKey> selectionKeys = selector.selectedKeys();
                Iterator<SelectionKey> keyIterator = selectionKeys.iterator();

                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();

                    if (key.isAcceptable()) {
                        // 处理连接事件
                    } else if (key.isReadable()) {
                        // 处理读事件
                    } else if (key.isWritable()) {
                        // 处理写事件
                    }
                    keyIterator.remove();
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
