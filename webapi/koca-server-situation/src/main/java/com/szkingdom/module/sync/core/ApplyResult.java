package com.szkingdom.module.sync.core;

/**
 * 一个写操作的结果。
 * <ul>
 *   <li>OK：已写入（或本来就是目标状态）</li>
 *   <li>SKIPPED：按规则不写，算成功（例如互联网已清理的任务通知不再重建）</li>
 *   <li>CONFLICT：读取后这行又被业务改了，本次不写，下一轮重新合并</li>
 *   <li>ERROR：写库失败，记入失败表重试</li>
 * </ul>
 */
public record ApplyResult(Status status, String message) {

    public enum Status { OK, SKIPPED, CONFLICT, ERROR }

    public static final ApplyResult OK = new ApplyResult(Status.OK, null);

    public static ApplyResult skipped(String message) {
        return new ApplyResult(Status.SKIPPED, message);
    }

    public static ApplyResult conflict(String message) {
        return new ApplyResult(Status.CONFLICT, message);
    }

    public static ApplyResult error(String message) {
        return new ApplyResult(Status.ERROR, message);
    }

    public boolean success() {
        return status == Status.OK || status == Status.SKIPPED;
    }
}
