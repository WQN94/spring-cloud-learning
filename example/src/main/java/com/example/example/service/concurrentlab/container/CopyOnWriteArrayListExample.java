package com.example.example.service.concurrentlab.container;

import java.util.concurrent.CopyOnWriteArrayList;

public class CopyOnWriteArrayListExample {
    public static void main(String[] args) {
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();

        // 添加元素
        list.add("A");
        list.add("B");
        list.add("C");

        // 迭代元素
        for (String element : list) {
            System.out.println(element);
        }

        // 修改元素（会创建新的底层数组）
        list.set(0, "D");

        // 移除元素（会创建新的底层数组）
        list.remove(1);
    }
}
