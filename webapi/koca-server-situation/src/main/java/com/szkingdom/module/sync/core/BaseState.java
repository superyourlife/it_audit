package com.szkingdom.module.sync.core;

import java.util.Map;

/**
 * 合并基准：上次两边一致时这行的列摘要（不含主键和更新时间）和整行摘要。
 */
public record BaseState(Map<String, String> columnHashes, String rowDigest) {
}
