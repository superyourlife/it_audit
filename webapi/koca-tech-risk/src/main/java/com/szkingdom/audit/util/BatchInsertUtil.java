package com.szkingdom.audit.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BatchInsertUtil {

    /**
     * 批量插入数据 (每次100条)
     * @param list 插入对象列表
     * @param batchSize 批量插入数量
     * @param processor 方法
     * @param <T> 泛型
     */
    public static  <T> void batchProcess(List<T> list, int batchSize, Consumer<List<T>> processor) {
        if (list == null || list.isEmpty()) {
            return;
        }

/*
        List<List<T>> lists = splitList(list, batchSize);
        for (List<T> batchList : lists){
            processor.accept(batchList);
        }
*/


        int size = list.size();
        int batchNum = size / batchSize + 1;
        for (int i = 0; i < batchNum; i++) {
            int start = i * batchSize;
            int end = Math.min(start + batchSize, size);
            List<T> batchList = list.subList(start, end);
            if (!batchList.isEmpty()) {
                processor.accept(batchList);
            }
        }
    }

    public static <T> List<List<T>> splitList(List<T> largeList, int chunkSize) {
        List<List<T>> result = new ArrayList<>();
        int size = largeList.size();
        for (int i = 0; i < size; i += chunkSize) {
            int end = Math.min(size, i + chunkSize);
            result.add(new ArrayList<>(largeList.subList(i, end)));
        }
        return result;
    }

}
