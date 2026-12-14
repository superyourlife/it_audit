package com.szkingdom.module.dataReport.service.impl;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.reflect.Field;
import java.util.Map;

/** 将表单 DTO 的校验字段名称和指标编码映射到 Excel 导入列。 */
final class ReportImportLabels {
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("coversAllInformationSystems", "是否覆盖公司所有信息系统"),
            Map.entry("itEmployeesRemark", "IT人员总人数为0时备注"),
            Map.entry("securityEmployeesRemark", "网络安全人员人数为0时备注"),
            Map.entry("businessType", "重要信息系统的业务类别"),
            Map.entry("businessTypeValue", "其他重要信息系统业务类别子类的具体内容"),
            Map.entry("backupTypeValue", "数据备份类型自定义的值"),
            Map.entry("vulnScanFrequencyValue", "漏洞扫描频率自定义的值"),
            Map.entry("pentestFrequencyValue", "渗透测试频率自定义的值"),
            Map.entry("mainFunctionValue", "主要功能自定义的值"),
            Map.entry("scenarioValue", "应用场景自定义的值"),
            Map.entry("appMode", "应用模式"),
            Map.entry("customerCount", "如涉及交易，服务的客户量"),
            Map.entry("systemCategories", "系统类别"),
            Map.entry("tradingSettlement", "是否属于交易结算类系统"),
            Map.entry("mainRoom", "主机房名称"),
            Map.entry("localDrCapacity", "同城灾备处理能力"),
            Map.entry("remoteDrCapacity", "异地灾备处理能力"),
            Map.entry("localDrRoom", "同城灾备机房名称"),
            Map.entry("remoteDrRoom", "异地灾备机房名称"),
            Map.entry("backupVerifyFrequency", "备份验证频率"),
            Map.entry("backupLevel", "系统备份能力等级"),
            Map.entry("storageSystems", "数据主要存储的应用系统名称"),
            Map.entry("protectionLevel", "等级保护级别"),
            Map.entry("certificateNo", "关联的等级保护备案证书编号"),
            Map.entry("cloudVendor", "云平台名称"),
            Map.entry("external", "与其他数据处理者的交互情况"),
            Map.entry("externalName", "其他数据处理者"),
            Map.entry("dictValue", "产品名称"),
            Map.entry("actualValue", "产品名称自定义的值"),
            Map.entry("version", "版本号"),
            Map.entry("typeValue", "网络设备类型自定义的值"),
            Map.entry("drillScopeValue", "应急演练场景范围自定义的值"),
            Map.entry("scopeValue", "信息技术审计范围自定义值"));

    /** 优先取导入专用标签，其他属性沿用 DTO 的字段说明。 */
    static String label(Class<?> dto, String property) {
        String label = LABELS.get(property);
        if (label != null) return label;
        Field field = field(dto, property);
        Schema schema = field == null ? null : field.getAnnotation(Schema.class);
        return schema == null || schema.description().isBlank() ? null : schema.description();
    }

    /** 读取属性的指标编码，「其他」说明属性可沿用主选项的编码。 */
    static String code(Class<?> dto, String property) {
        Field field = field(dto, property);
        IndicatorCode indicator = field == null ? null : field.getAnnotation(IndicatorCode.class);
        if (indicator == null && property.endsWith("Value")) {
            field = field(dto, property.substring(0, property.length() - 5));
            indicator = field == null ? null : field.getAnnotation(IndicatorCode.class);
        }
        return indicator == null ? null : indicator.value();
    }

    /** 对标签匹配打分，完全匹配优先，部分匹配按匹配文字长度区分。 */
    static int score(String message, String label) {
        message = message.replace("-（", "（");
        label = label.replace("-（", "（");
        if (message.equals(label)) return 1000 + label.length();
        if (message.contains(label)) return label.length();
        if (message.length() >= 4 && label.contains(message)) return message.length();
        return 0;
    }

    /** 查找 DTO 声明的属性，表格派生列没有同名属性时返回空。 */
    private static Field field(Class<?> type, String name) {
        if (type == null) return null;
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private ReportImportLabels() {}
}

