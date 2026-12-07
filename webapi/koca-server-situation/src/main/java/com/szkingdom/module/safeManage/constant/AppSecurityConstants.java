package com.szkingdom.module.safeManage.constant;

import java.util.List;

public final class AppSecurityConstants {
    private AppSecurityConstants() { }

    public static final String FILING = "FILING";
    public static final String CERTIFICATION = "CERTIFICATION";
    public static final List<String> PLATFORMS = List.of("Android", "iOS", "鸿蒙", "小程序", "其它");
    public static final List<String> NEWS_TYPES = List.of("漏洞", "资讯", "风险");
    public static final List<String> CERT_STATUSES = List.of("有效", "暂停", "注销", "撤销", "失效");
    public static final List<String> YES_NO = List.of("是", "否");
    public static final List<String> PUBLIC_STATUSES = List.of("已公示", "未公示");
    public static final List<String> ORG_TYPES = List.of("证券", "基金", "期货", "会管单位");

    // 含展示序号，不含操作列；与列表、编辑字段保持一致。
    public static final List<String> FILING_HEADERS = List.of(
            "序号", "App 名称", "APP编码", "机构名称", "统一社会信用代码", "机构类型", "机构注册地（省/市）", "机构注册地（市）",
            "所属证监局", "适用移动平台类型", "是否通过证券期货业 App 安全认证",
            "认证证书编号", "公示状态", "公示时间", "支持华为手机应用市场下载",
            "检测支持IPV6访问的应用流量占比", "检测时间", "备注");
    public static final List<String> CERT_HEADERS = List.of(
            "序号", "App 产品名称", "APP编码", "适用移动平台类型", "App 版本号",
            "证书编号", "单位名称", "机构类型", "所属证监局", "检测机构", "证书状态");
    public static final List<String> NEWS_HEADERS = List.of("序号", "标题", "资讯类型", "发布日期", "正文");
    public static final long MAX_IMPORT_BYTES = 10L * 1024 * 1024;
    public static final int MAX_IMPORT_ROWS = 10000;
}
