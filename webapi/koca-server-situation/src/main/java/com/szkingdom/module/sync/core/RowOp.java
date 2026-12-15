package com.szkingdom.module.sync.core;

import java.util.List;
import java.util.Map;

/**
 * 对一行的写操作，两边通用（证联网本地执行，或经 /apply 发给互联网执行）。
 *
 * @param type         INSERT / UPDATE / DELETE
 * @param pk           主键值，按登记顺序
 * @param values       INSERT 为整行；UPDATE 为要改的列（含显式写入的更新时间）；DELETE 为空
 * @param expectDigest 写入前这行应有的整行摘要。UPDATE、DELETE 时校验，不一致说明读取后又被业务改过，
 *                     本次放弃（CONFLICT），下一轮按最新数据重新合并；为空不校验
 */
public record RowOp(OpType type, List<String> pk, Map<String, String> values, String expectDigest) {

    public enum OpType { INSERT, UPDATE, DELETE }

    public static RowOp insert(List<String> pk, Map<String, String> row) {
        return new RowOp(OpType.INSERT, pk, row, null);
    }

    public static RowOp update(List<String> pk, Map<String, String> values, String expectDigest) {
        return new RowOp(OpType.UPDATE, pk, values, expectDigest);
    }

    public static RowOp delete(List<String> pk, String expectDigest) {
        return new RowOp(OpType.DELETE, pk, Map.of(), expectDigest);
    }
}
