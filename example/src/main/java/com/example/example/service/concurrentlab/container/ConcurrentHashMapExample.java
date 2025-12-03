package com.example.example.service.concurrentlab.container;

import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentHashMapExample {

    public static void main(String[] args) {
        // 创建 ConcurrentHashMap 实例
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

        //插入元素
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // 删除元素
        map.remove("B");

        // 查询元素
        int valueA = map.get("A");
        System.out.println("value for key 'A'：" + valueA);

        // 遍历元素
        for (String key : map.keySet()) {
            int value = map.get(key);
            System.out.println("key: " + key + ", value: " + value);
        }

    }

}
