package com.example.example.service.concurrentlab.threadpool;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinExample {

    public static void main(String[] args) {
        // 假设有一个很大的数组
        int[] array = {1,2,3,4,5,6,7,8,9,10};

        ForkJoinPool forkJoinPool = new ForkJoinPool();
        Integer result = forkJoinPool.invoke(new SumTask(array, 0, array.length - 1));
        System.out.println("数组元素的和为：" + result);
    }

    static class SumTask extends RecursiveTask<Integer> {
        // 设置阈值，小于该阈值的任务将不再细分，直接计算结果
        private static final int THRESHOLD = 5;
        private int[] array;
        private int start;
        private int end;

        public SumTask(int[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Integer compute() {
            if (end - start <= THRESHOLD) {
                long sum = 0;
                for (int i = start; i <= end; i++) {
                    sum += array[i];
                }
                return (int) sum;
            } else {
                int middle = (start + end) >>> 1;
                System.out.println("正在计算[" + start + "," + middle + "], [" + (middle + 1) + "," + end + "]");
                SumTask leftTask = new SumTask(array, start, middle);
                SumTask rightTask = new SumTask(array, middle + 1, end);
                leftTask.fork(); // 异步执行左边的任务
                Integer rightResult = rightTask.compute(); // 同步执行右边的子任务
                Integer leftResult = leftTask.join(); // 获取左边子任务的结果
                return leftResult + rightResult;
            }
        }
    }
}
