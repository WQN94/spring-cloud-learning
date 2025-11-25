package com.example.example.service.nio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;

/**
 * NIO 案例 - 服务端代码
 */
public class ServerConnect {

    private static final int BUF_SIZE = 1024;
    private static final int PORT = 8086;
    private static final int TIMEOUT = 3000;

    public static void main(String[] args) {
        selector();
    }

    public static void selector() {
        Selector selector = null;
        ServerSocketChannel ssc = null;

        try {
            selector = Selector.open();
            ssc = ServerSocketChannel.open();

            ssc.socket().bind(new InetSocketAddress(PORT));
            ssc.configureBlocking(false);
            ssc.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                if (selector.select(TIMEOUT) == 0) {
                    System.out.println("==");
                    continue;
                }

                Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
                while (iterator.hasNext()) {
                    SelectionKey key = iterator.next();
                    if (key.isAcceptable()) {
                        handleAccept(key);
                    }
                    if (key.isReadable()) {
                        handleRead(key);
                    }
                    if (key.isWritable() && key.isValid()) {
                        handleWrite(key);
                    }
                    if (key.isConnectable()) {
                        System.out.println("isConnectable = true");
                    }
                    iterator.remove();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (selector != null) {
                    selector.close();
                }
                if (ssc != null) {
                    ssc.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel ssChannel = (ServerSocketChannel) key.channel();
        SocketChannel sc = ssChannel.accept();
        sc.configureBlocking(false);
        sc.register(key.selector(), SelectionKey.OP_READ, ByteBuffer.allocateDirect(BUF_SIZE));
    }

    public static void handleRead(SelectionKey key) throws IOException {
        SocketChannel sc = (SocketChannel) key.channel();
        ByteBuffer buffer = (ByteBuffer) key.attachment();

        // 方案一：用于累积所有数据的缓冲区
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // 方案二：适用于文本数据
        StringBuilder sb = new StringBuilder();

        long bytesRead = sc.read(buffer);
        while (bytesRead > 0) {
            buffer.flip();

            // 输出字节
            /*while (buffer.hasRemaining()) {
                System.out.println((char) buffer.get());
            }*/

            // 输出字符串
            // 方案一：将当前buffer中的数据写入累积缓冲区
            /*byte[] temp = new byte[buffer.remaining()];
            buffer.get(temp);
            baos.write(temp);*/

            // 方案二：将buffer中的数据转换为字符串并追加
            while (buffer.hasRemaining()) {
                sb.append((char) buffer.get());
            }

            System.out.println();
            buffer.clear();
            bytesRead = sc.read(buffer);
        }

        // 所有数据接收完成后一次性输出
        // 方案一
        /*if (baos.size() > 0) {
            String receivedData = new String(baos.toByteArray());
            System.out.println("接收到的完整数据:");
            System.out.println(receivedData);
        }*/
        // 方案二
        if (sb.length() > 0) {
            System.out.println("接收到的完整数据:");
            System.out.println(sb.toString());
        }

        buffer.put(("服务器端成功接收信息").getBytes());
        buffer.flip();
        sc.write(buffer);
        buffer.clear();
        if (bytesRead == -1) {
            sc.close();
        }
    }

    public static void handleWrite(SelectionKey key) throws IOException {
        System.out.println("write to client");

        ByteBuffer buffer = (ByteBuffer) key.attachment();
        buffer.flip();

        String data = "Hello, Client!";
        buffer.put(data.getBytes());
        SocketChannel sc = (SocketChannel) key.channel();
        while (buffer.hasRemaining()) {
            sc.write(buffer);
        }
        buffer.compact();
    }
}
