package com.szkingdom.module.operationStatistics.model;

/** orgId和region均由服务端确定；empty时禁止查询。 */
public record StatisticsScope(boolean empty, String orgId, String region) {
}
