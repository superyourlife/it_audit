package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.LevelSon.ProductName;
import com.szkingdom.module.dataReport.dto.form.LevelSon.ProductNameVersion;
import com.szkingdom.module.dataReport.util.DictionarySelection;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;


/**
 * 重要信息系统信息
 */
@Data
@Schema(description = "重要信息系统信息")
public class ImportantSystemInfo implements IndicatorValidatable {

    /** 系统名称 */
    @IndicatorCode("1060101")
    @Schema(description = "系统名称")
    private String name;

    /** 重要信息系统系统类别 */
    @IndicatorCode("1060102")
    @Schema(description = "重要信息系统系统类别")
    private String category;

    /** 重要信息系统的业务类别 */
    @IndicatorCode(value = "1060111", customValueWhenOther = true)
    @Schema(description = "重要信息系统的业务类别")
    private String businessType;

    private String businessTypeValue;

    /** 是否是关基 */
    @IndicatorCode("1060103")
    @Schema(description = "是否是关基")
    private String critical;

    /** 是否是实时信息系统 */
    @IndicatorCode("1060104")
    @Schema(description = "是否是实时信息系统")
    private String realTimeSystem;

    /** 等级保护级别 */
    @IndicatorCode("1060105")
    @Schema(description = "等级保护级别")
    private String protectionLevel;

    /** 关联的等级保护备案证书编号 */
    @IndicatorCode("1060106")
    @Schema(description = "关联的等级保护备案证书编号")
    private String certificateNo;

    /** 系统上线日期 */
    @IndicatorCode("1060107")
    @Schema(description = "系统上线日期")
    private String onlineDate;

    /** 开发模式 */
    @IndicatorCode("1060108")
    @Schema(description = "开发模式")
    private String devMode;

    /** 信息技术服务商名称 */
    @IndicatorCode("1060109")
    @Schema(description = "信息技术服务商名称")
    private String vendorName;

    /** 信息技术服务商统一社会信用代码 */
    @IndicatorCode("1060110")
    @Schema(description = "信息技术服务商统一社会信用代码")
    private String vendorCode;

    /** 重要信息系统重大变更次数 */
    @IndicatorCode("1060201")
    @Schema(description = "重要信息系统重大变更次数")
    private String majorChangeCount;

    /** 重要信息系统变更总数 */
    @IndicatorCode("1060202")
    @Schema(description = "重要信息系统变更总数")
    private String changeCount;

    /** 重要信息系统紧急变更总数 */
    @IndicatorCode("1060203")
    @Schema(description = "重要信息系统紧急变更总数")
    private String emergencyChangeCount;

    /** 重要信息系统生产环境变更成功次数 */
    @IndicatorCode("1060204")
    @Schema(description = "重要信息系统生产环境变更成功次数")
    private String productionChangeSuccessCount;

    /** 主机房名称 */
    @IndicatorCode("1060301")
    @Schema(description = "主机房名称")
    private String mainRoom;

    /** 同城灾备机房名称 */
    @IndicatorCode("1060302")
    @Schema(description = "同城灾备机房名称")
    private String localDrRoom;

    /** 同城灾备处理能力 */
    @IndicatorCode("1060303")
    @Schema(description = "同城灾备处理能力")
    private String localDrCapacity;

    /** 异地灾备机房名称 */
    @IndicatorCode("1060304")
    @Schema(description = "异地灾备机房名称")
    private String remoteDrRoom;

    /** 异地灾备处理能力 */
    @IndicatorCode("1060305")
    @Schema(description = "异地灾备处理能力")
    private String remoteDrCapacity;

    /** 数据备份类型 */
    @IndicatorCode(value = "1060306", customValueWhenOther = true)
    @Schema(description = "数据备份类型")
    private String backupType;

    @Schema(description = "数据备份类型自定义的值")
    private String backupTypeValue;

    /** 数据备份频率 */
    @IndicatorCode("1060307")
    @Schema(description = "数据备份频率")
    private String backupFrequency;

    /** 备份验证频率 */
    @IndicatorCode("1060308")
    @Schema(description = "备份验证频率")
    private String backupVerifyFrequency;

    /** 系统备份能力等级 */
    @IndicatorCode("1060309")
    @Schema(description = "系统备份能力等级")
    private String backupLevel;

    /** 故障应对能力分级 */
    @IndicatorCode("1060316")
    @Schema(description = "故障应对能力分级")
    private String faultResponseLevel;

    /** 故障应对RTO */
    @IndicatorCode("1060310")
    @Schema(description = "故障应对RTO")
    private String faultRto;

    /** 故障应对RPO */
    @IndicatorCode("1060311")
    @Schema(description = "故障应对RPO")
    private String faultRpo;

    /** 灾难应对能力分级 */
    @IndicatorCode("1060317")
    @Schema(description = "灾难应对能力分级")
    private String disasterResponseLevel;

    /** 灾难应对RTO */
    @IndicatorCode("1060312")
    @Schema(description = "灾难应对RTO")
    private String disasterRto;

    /** 灾难应对RPO */
    @IndicatorCode("1060313")
    @Schema(description = "灾难应对RPO")
    private String disasterRpo;

    /** 重大灾难应对能力分级 */
    @IndicatorCode("1060318")
    @Schema(description = "重大灾难应对能力分级")
    private String majorDisasterResponseLevel;

    /** 重大灾难应对RTO */
    @IndicatorCode("1060314")
    @Schema(description = "重大灾难应对RTO")
    private String majorDisasterRto;

    /** 重大灾难应对RPO */
    @IndicatorCode("1060315")
    @Schema(description = "重大灾难应对RPO")
    private String majorDisasterRpo;

    /** 操作系统 */
    @IndicatorCode("os")
    @Schema(description = "操作系统")
    private List<ProductNameVersion> os;

    /** 数据库 */
    @IndicatorCode("db")
    @Schema(description = "数据库")
    private List<ProductNameVersion> db;

    /** 中间件 */
    @IndicatorCode("middleware")
    @Schema(description = "中间件")
    private List<ProductNameVersion> middleware;

    /** 中央处理器 */
    @IndicatorCode("cpu")
    @Schema(description = "中央处理器")
    private List<ProductNameVersion> cpu;

    /** 云平台名称 */
    @IndicatorCode("1060409")
    @Schema(description = "云平台名称")
    private String cloudVendor;

    /** 服务器厂商 */
    @IndicatorCode("serverVendor")
    @Schema(description = "服务器厂商")
    private List<ProductName> serverVendor;

    /** 业务日志留存时间 */
    @IndicatorCode("1060501")
    @Schema(description = "业务日志留存时间")
    private String businessLogRetention;

    /** 系统日志留存时间 */
    @IndicatorCode("1060502")
    @Schema(description = "系统日志留存时间")
    private String systemLogRetention;

    /** 是否属于交易结算类系统 */
    @IndicatorCode("1060601")
    @Schema(description = "是否属于交易结算类系统")
    private String tradingSettlement;

    /** 系统类别 */
    @IndicatorCode("1060602")
    @Schema(description = "系统类别")
    private List<String> systemCategories;

    /** 年度压力测试次数 */
    @IndicatorCode("1060603")
    @Schema(description = "年度压力测试次数")
    private String stressTestCount;

    /** 最近一次测试时间 */
    @IndicatorCode("1060604")
    @Schema(description = "最近一次测试时间")
    private String lastTestDate;

    /** 峰值订单速率历史最大值-（证券交易所-交易系统） */
    @IndicatorCode("1060607")
    @Schema(description = "峰值订单速率历史最大值-（证券交易所-交易系统）")
    private String peakOrderRateMax;

    /** 峰值订单速率历史最大值压力测试结果-（证券交易所-交易系统） */
    @IndicatorCode("1060608")
    @Schema(description = "峰值订单速率历史最大值压力测试结果-（证券交易所-交易系统）")
    private String peakOrderRateMaxStressTestResult;

    /** 总订单笔数历史最大值-（证券交易所-交易系统） */
    @IndicatorCode("1060609")
    @Schema(description = "总订单笔数历史最大值-（证券交易所-交易系统）")
    private String totalOrderMax;

    /** 总订单笔数历史最大值压力测试结果-（证券交易所-交易系统） */
    @IndicatorCode("1060610")
    @Schema(description = "总订单笔数历史最大值压力测试结果-（证券交易所-交易系统）")
    private String totalOrderMaxStressTestResult;

    /** 总成交笔数历史最大值-（证券交易所-交易系统） */
    @IndicatorCode("1060611")
    @Schema(description = "总成交笔数历史最大值-（证券交易所-交易系统）")
    private String totalTradeMax;

    /** 总成交笔数历史最大值压力测试结果-（证券交易所-交易系统） */
    @IndicatorCode("1060612")
    @Schema(description = "总成交笔数历史最大值压力测试结果-（证券交易所-交易系统）")
    private String totalTradeMaxStressTestResult;

    /** 日结算量历史最大值-（中国结算/中国结算分公司-结算系统） */
    @IndicatorCode("1060613")
    @Schema(description = "日结算量历史最大值-（中国结算/中国结算分公司-结算系统）")
    private String dailySettlementMax;

    /** 日结算量历史最大值压力测试结果-（中国结算/中国结算分公司-结算系统） */
    @IndicatorCode("1060614")
    @Schema(description = "日结算量历史最大值压力测试结果-（中国结算/中国结算分公司-结算系统）")
    private String dailySettlementMaxStressTestResult;

    /** 日开户处理量历史最大值-（中国结算/中国结算分公司-开户系统） */
    @IndicatorCode("1060615")
    @Schema(description = "日开户处理量历史最大值-（中国结算/中国结算分公司-开户系统）")
    private String dailyAccountOpenMax;

    /** 日开户处理量历史最大值压力测试结果-（中国结算/中国结算分公司-开户系统） */
    @IndicatorCode("1060616")
    @Schema(description = "日开户处理量历史最大值压力测试结果-（中国结算/中国结算分公司-开户系统）")
    private String dailyAccountOpenMaxStressTestResult;

    /** 峰值订单速率历史最大值-（期货交易所-交易系统） */
    @IndicatorCode("1060617")
    @Schema(description = "峰值订单速率历史最大值-（期货交易所-交易系统）")
    private String peakOrderRateMax2;

    /** 峰值订单速率历史最大值压力测试结果-（期货交易所-交易系统） */
    @IndicatorCode("1060618")
    @Schema(description = "峰值订单速率历史最大值压力测试结果-（期货交易所-交易系统）")
    private String peakOrderRateMax2StressTestResult;

    /** 总订单笔数历史最大值-（期货交易所-交易系统） */
    @IndicatorCode("1060619")
    @Schema(description = "总订单笔数历史最大值-（期货交易所-交易系统）")
    private String totalOrderMax2;

    /** 总订单笔数历史最大值压力测试结果-（期货交易所-交易系统） */
    @IndicatorCode("1060620")
    @Schema(description = "总订单笔数历史最大值压力测试结果-（期货交易所-交易系统）")
    private String totalOrderMax2StressTestResult;

    /** 总成交笔数历史最大值-（期货交易所-交易系统） */
    @IndicatorCode("1060621")
    @Schema(description = "总成交笔数历史最大值-（期货交易所-交易系统）")
    private String totalTradeMax2;

    /** 总成交笔数历史最大值压力测试结果-（期货交易所-交易系统） */
    @IndicatorCode("1060622")
    @Schema(description = "总成交笔数历史最大值压力测试结果-（期货交易所-交易系统）")
    private String totalTradeMax2StressTestResult;

    /** 总成交笔数历史最大值-（期货交易所-结算系统） */
    @IndicatorCode("1060623")
    @Schema(description = "总成交笔数历史最大值-（期货交易所-结算系统）")
    private String totalTradeMax3;

    /** 总成交笔数历史最大值压力测试结果-（期货交易所-结算系统） */
    @IndicatorCode("1060624")
    @Schema(description = "总成交笔数历史最大值压力测试结果-（期货交易所-结算系统）")
    private String totalTradeMax3StressTestResult;

    /** 总持仓条数历史最大值-（期货交易所） */
    @IndicatorCode("1060625")
    @Schema(description = "总持仓条数历史最大值-（期货交易所）")
    private String totalPositionMax;

    /** 日结算处理容量压力测试结果-（期货交易所） */
    @IndicatorCode("1060626")
    @Schema(description = "日结算处理容量压力测试结果-（期货交易所）")
    private String dailySettlementCapacityStressTestResult;

    /** 日开户处理量历史最大值-（期货市场监控中心-开户系统） */
    @IndicatorCode("1060627")
    @Schema(description = "日开户处理量历史最大值-（期货市场监控中心-开户系统）")
    private String dailyAccountOpenMax2;

    /** 日开户处理量历史最大值压力测试结果-（期货市场监控中心-开户系统） */
    @IndicatorCode("1060628")
    @Schema(description = "日开户处理量历史最大值压力测试结果-（期货市场监控中心-开户系统）")
    private String dailyAccountOpenMax2StressTestResult;

    /** 漏洞扫描频率 */
    @IndicatorCode(value = "1060701", customValueWhenOther = true)
    @Schema(description = "漏洞扫描频率")
    private String vulnScanFrequency;

    @Schema(description = "漏洞扫描频率自定义的值")
    private String vulnScanFrequencyValue;

    /** 渗透测试频率 */
    @IndicatorCode(value = "1060702", customValueWhenOther = true)
    @Schema(description = "渗透测试频率")
    private String pentestFrequency;

    @Schema(description = "渗透测试频率自定义的值")
    private String pentestFrequencyValue;

    /** 重要信息系统应急演练 */
    @Schema(description = "重要信息系统应急演练")
    private List<EmergencyDrillInfo> emergencyDrill;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        validateListItems(os, "操作系统", type);
        validateListItems(db, "数据库", type);
        validateListItems(middleware, "中间件", type);
        validateListItems(cpu, "中央处理器", type);
        validateListItems(serverVendor, "服务器厂商", type);
        validateListItems(emergencyDrill, "重要信息系统应急演练", type);

        if (!"submit".equals(type)) {
            return;
        }

        validateRequiredFields(orgType);
    }

    private void validateRequiredFields(String orgType) {
        requirePresent(name, "系统名称");
        requirePresent(category, "重要信息系统系统类别");
        requirePresent(businessType, "重要信息系统的业务类别");
        requirePresent(critical, "是否是关基");
        requirePresent(realTimeSystem, "是否是实时信息系统");
        requirePresent(protectionLevel, "等级保护级别");
        validateCertificateNoForSubmit();
        requirePresent(onlineDate, "系统上线日期");
        requirePresent(devMode, "开发模式");
        validateVendorRequired();
        requirePresent(majorChangeCount, "重要信息系统重大变更次数");
        requirePresent(changeCount, "重要信息系统变更总数");
        requirePresent(emergencyChangeCount, "重要信息系统紧急变更总数");
        requirePresent(productionChangeSuccessCount, "重要信息系统生产环境变更成功次数");
        requirePresent(mainRoom, "主机房名称");
        validateDisasterRecoveryRequired();
        requirePresent(backupType, "数据备份类型");
        requireOtherValue(backupType, backupTypeValue, "数据备份类型自定义的值");
        requirePresent(backupFrequency, "数据备份频率");
        requirePresent(backupVerifyFrequency, "备份验证频率");
        requirePresent(backupLevel, "系统备份能力等级");
        requirePresent(faultResponseLevel, "故障应对能力分级");
        requirePresent(faultRto, "故障应对RTO");
        requirePresent(faultRpo, "故障应对RPO");
        requirePresent(disasterResponseLevel, "灾难应对能力分级");
        requirePresent(disasterRto, "灾难应对RTO");
        requirePresent(disasterRpo, "灾难应对RPO");
        requirePresent(majorDisasterResponseLevel, "重大灾难应对能力分级");
        requirePresent(majorDisasterRto, "重大灾难应对RTO");
        requirePresent(majorDisasterRpo, "重大灾难应对RPO");
        requirePresent(cloudVendor, "云平台名称");
        requirePresent(businessLogRetention, "业务日志留存时间");
        requirePresent(systemLogRetention, "系统日志留存时间");
        requirePresent(tradingSettlement, "是否属于交易结算类系统");
        if ("是".equals(tradingSettlement)) {
            requirePresentList(systemCategories, "系统类别");
        }
        requirePresent(stressTestCount, "年度压力测试次数");
        requirePresent(lastTestDate, "最近一次测试时间");
        validateOrgTypeRequired(orgType);
        requirePresent(vulnScanFrequency, "漏洞扫描频率");
        requireOtherValue(vulnScanFrequency, vulnScanFrequencyValue, "漏洞扫描频率自定义的值");
        requirePresent(pentestFrequency, "渗透测试频率");
        requireOtherValue(pentestFrequency, pentestFrequencyValue, "渗透测试频率自定义的值");
    }

    private void requireOtherValue(String selection, String value, String fieldName) {
        if (DictionarySelection.hasOther(selection)) {
            requirePresent(value, fieldName);
        }
    }

    public void validateCertificateNoForSubmit() {
        if (!requiresCertificateNo()) {
            if (!"无".equals(certificateNo)) {
                ReportFieldValidation.reject("关联的等级保护备案证书编号", "等级保护级别为一级或未定级时，关联的等级保护备案证书编号必须为“无”");
            }
            return;
        }
        requirePresent(certificateNo, "关联的等级保护备案证书编号");
        if ("无".equals(StringUtils.trim(certificateNo))) {
            ReportFieldValidation.reject("关联的等级保护备案证书编号", "请补齐等级保护备案证书编号后再提交");
        }
    }

    public boolean requiresCertificateNo() {
        String level = StringUtils.trimToEmpty(protectionLevel);
        return !"一级".equals(level) && !"未定级".equals(level);
    }

    private void validateVendorRequired() {
        if (requiresVendor()) {
            requirePresent("无".equals(StringUtils.trim(vendorName)) ? null : vendorName, "信息技术服务商名称");
            requirePresent(vendorCode, "信息技术服务商统一社会信用代码");
            return;
        }
        if (StringUtils.isNotBlank(devMode) && !"无".equals(vendorName)) {
            ReportFieldValidation.reject("信息技术服务商名称", "当前开发模式的信息技术服务商名称只能填写无");
        }
        if (StringUtils.isNotBlank(devMode) && !"无".equals(vendorCode)) {
            ReportFieldValidation.reject("信息技术服务商统一社会信用代码", "当前开发模式的信息技术服务商统一社会信用代码只能填写无");
        }
    }

    private boolean requiresVendor() {
        return List.of("联合开发", "外包开发", "外购").contains(StringUtils.trimToEmpty(devMode));
    }

    private void validateDisasterRecoveryRequired() {
        if (StringUtils.isNotBlank(localDrRoom)) {
            requirePresent(localDrCapacity, "同城灾备处理能力");
        }
        if (StringUtils.isNotBlank(remoteDrRoom)) {
            requirePresent(remoteDrCapacity, "异地灾备处理能力");
        }
    }

    /**
     * 校验列表元素。
     *
     * @param items    列表数据
     * @param listName 列表名称
     * @param type     类型：save-保存，submit-提交审核
     */
    private <T extends IndicatorValidatable> void validateListItems(
            List<T> items, String listName, String type) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            try {
                items.get(i).validate(type, null);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }



    /**
     * 按机构类型 + 系统类别校验压力测试相关指标必填。
     * 系统类别字典值：交易系统、行情系统、结算系统、开户系统。
     *
     * @param orgType 机构类型
     */
    private void validateOrgTypeRequired(String orgType) {
        if ("证券交易所".equals(orgType)) {
            if (hasSystemCategory("交易系统")) {
                requirePresent(peakOrderRateMax, "峰值订单速率历史最大值（证券交易所-交易系统）");
                requirePresent(peakOrderRateMaxStressTestResult, "峰值订单速率历史最大值压力测试结果（证券交易所-交易系统）");
                requirePresent(totalOrderMax, "总订单笔数历史最大值（证券交易所-交易系统）");
                requirePresent(totalOrderMaxStressTestResult, "总订单笔数历史最大值压力测试结果（证券交易所-交易系统）");
                requirePresent(totalTradeMax, "总成交笔数历史最大值（证券交易所-交易系统）");
                requirePresent(totalTradeMaxStressTestResult, "总成交笔数历史最大值压力测试结果（证券交易所-交易系统）");
            }
        }
        if ("期货交易所".equals(orgType)) {
            requirePresent(totalPositionMax, "总持仓条数历史最大值（期货交易所）");
            requirePresent(dailySettlementCapacityStressTestResult, "日结算处理容量压力测试结果（期货交易所）");
            if (hasSystemCategory("交易系统")) {
                requirePresent(peakOrderRateMax2, "峰值订单速率历史最大值（期货交易所-交易系统）");
                requirePresent(peakOrderRateMax2StressTestResult, "峰值订单速率历史最大值压力测试结果（期货交易所-交易系统）");
                requirePresent(totalOrderMax2, "总订单笔数历史最大值（期货交易所-交易系统）");
                requirePresent(totalOrderMax2StressTestResult, "总订单笔数历史最大值压力测试结果（期货交易所-交易系统）");
                requirePresent(totalTradeMax2, "总成交笔数历史最大值（期货交易所-交易系统）");
                requirePresent(totalTradeMax2StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-交易系统）");
            }
            if (hasSystemCategory("结算系统")) {
                requirePresent(totalTradeMax3, "总成交笔数历史最大值（期货交易所-结算系统）");
                requirePresent(totalTradeMax3StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-结算系统）");

            }
        }
        if ("中国结算".equals(orgType) || "中国结算分公司".equals(orgType)) {
            if (hasSystemCategory("结算系统")) {
                requirePresent(dailySettlementMax, "日结算量历史最大值（中国结算/中国结算分公司-结算系统）");
                requirePresent(dailySettlementMaxStressTestResult, "日结算量历史最大值压力测试结果（中国结算/中国结算分公司-结算系统）");
            }
            if (hasSystemCategory("开户系统")) {
                requirePresent(dailyAccountOpenMax, "日开户处理量历史最大值（中国结算/中国结算分公司-开户系统）");
                requirePresent(dailyAccountOpenMaxStressTestResult, "日开户处理量历史最大值压力测试结果（中国结算/中国结算分公司-开户系统）");
            }
        }
        if ("期货市场监控中心".equals(orgType)) {
            if (hasSystemCategory("开户系统")) {
                requirePresent(dailyAccountOpenMax2, "日开户处理量历史最大值（期货市场监控中心-开户系统）");
                requirePresent(dailyAccountOpenMax2StressTestResult, "日开户处理量历史最大值压力测试结果（期货市场监控中心-开户系统）");
            }
        }
    }

    /**
     * 判断系统类别中是否包含指定类别。
     *
     * @param category 系统类别字典值
     * @return 是否包含
     */
    private boolean hasSystemCategory(String category) {
        return CollectionUtils.isNotEmpty(systemCategories) && systemCategories.contains(category);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "系统名称");
        validateLengthIfPresent(category, "重要信息系统系统类别");
        validateLengthIfPresent(businessType, "重要信息系统的业务类别");
        validateLengthIfPresent(critical, "是否是关基");
        validateLengthIfPresent(realTimeSystem, "是否是实时信息系统");
        validateLengthIfPresent(protectionLevel, "等级保护级别");
        validateLengthIfPresent(certificateNo, "关联的等级保护备案证书编号");
        validateLengthIfPresent(onlineDate, "系统上线日期");
        validateLengthIfPresent(devMode, "开发模式");
        validateLengthIfPresent(vendorName, "信息技术服务商名称");
        validateLengthIfPresent(vendorCode, "信息技术服务商统一社会信用代码");
        validateLengthIfPresent(majorChangeCount, "重要信息系统重大变更次数");
        validateLengthIfPresent(changeCount, "重要信息系统变更总数");
        validateLengthIfPresent(emergencyChangeCount, "重要信息系统紧急变更总数");
        validateLengthIfPresent(productionChangeSuccessCount, "重要信息系统生产环境变更成功次数");
        validateLengthIfPresent(mainRoom, "主机房名称");
        validateLengthIfPresent(localDrRoom, "同城灾备机房名称");
        validateLengthIfPresent(localDrCapacity, "同城灾备处理能力");
        validateLengthIfPresent(remoteDrRoom, "异地灾备机房名称");
        validateLengthIfPresent(remoteDrCapacity, "异地灾备处理能力");
        validateLengthIfPresent(backupType, "数据备份类型");
        validateLengthIfPresent(backupTypeValue, "数据备份类型自定义的值");
        validateLengthIfPresent(backupFrequency, "数据备份频率");
        validateLengthIfPresent(backupVerifyFrequency, "备份验证频率");
        validateLengthIfPresent(backupLevel, "系统备份能力等级");
        validateLengthIfPresent(faultResponseLevel, "故障应对能力分级");
        validateLengthIfPresent(faultRto, "故障应对RTO");
        validateLengthIfPresent(faultRpo, "故障应对RPO");
        validateLengthIfPresent(disasterResponseLevel, "灾难应对能力分级");
        validateLengthIfPresent(disasterRto, "灾难应对RTO");
        validateLengthIfPresent(disasterRpo, "灾难应对RPO");
        validateLengthIfPresent(majorDisasterResponseLevel, "重大灾难应对能力分级");
        validateLengthIfPresent(majorDisasterRto, "重大灾难应对RTO");
        validateLengthIfPresent(majorDisasterRpo, "重大灾难应对RPO");
        validateLengthIfPresent(cloudVendor, "云平台名称");
        validateLengthIfPresent(businessLogRetention, "业务日志留存时间");
        validateLengthIfPresent(systemLogRetention, "系统日志留存时间");
        validateLengthIfPresent(tradingSettlement, "是否属于交易结算类系统");
        validateLengthIfPresent(stressTestCount, "年度压力测试次数");
        validateLengthIfPresent(lastTestDate, "最近一次测试时间");
        validateLengthIfPresent(peakOrderRateMax, "峰值订单速率历史最大值（证券交易所-交易系统）");
        validateLengthIfPresent(peakOrderRateMaxStressTestResult, "峰值订单速率历史最大值压力测试结果（证券交易所-交易系统）");
        validateLengthIfPresent(totalOrderMax, "总订单笔数历史最大值（证券交易所-交易系统）");
        validateLengthIfPresent(totalOrderMaxStressTestResult, "总订单笔数历史最大值压力测试结果（证券交易所-交易系统）");
        validateLengthIfPresent(totalTradeMax, "总成交笔数历史最大值（证券交易所-交易系统）");
        validateLengthIfPresent(totalTradeMaxStressTestResult, "总成交笔数历史最大值压力测试结果（证券交易所-交易系统）");
        validateLengthIfPresent(dailySettlementMax, "日结算量历史最大值（中国结算/中国结算分公司-结算系统）");
        validateLengthIfPresent(dailySettlementMaxStressTestResult, "日结算量历史最大值压力测试结果（中国结算/中国结算分公司-结算系统）");
        validateLengthIfPresent(dailyAccountOpenMax, "日开户处理量历史最大值（中国结算/中国结算分公司-开户系统）");
        validateLengthIfPresent(dailyAccountOpenMaxStressTestResult, "日开户处理量历史最大值压力测试结果（中国结算/中国结算分公司-开户系统）");
        validateLengthIfPresent(peakOrderRateMax2, "峰值订单速率历史最大值（期货交易所-交易系统）");
        validateLengthIfPresent(peakOrderRateMax2StressTestResult, "峰值订单速率历史最大值压力测试结果（期货交易所-交易系统）");
        validateLengthIfPresent(totalOrderMax2, "总订单笔数历史最大值（期货交易所-交易系统）");
        validateLengthIfPresent(totalOrderMax2StressTestResult, "总订单笔数历史最大值压力测试结果（期货交易所-交易系统）");
        validateLengthIfPresent(totalTradeMax2, "总成交笔数历史最大值（期货交易所-交易系统）");
        validateLengthIfPresent(totalTradeMax2StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-交易系统）");
        validateLengthIfPresent(totalTradeMax3, "总成交笔数历史最大值（期货交易所-结算系统）");
        validateLengthIfPresent(totalTradeMax3StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-结算系统）");
        validateLengthIfPresent(totalPositionMax, "总持仓条数历史最大值（期货交易所）");
        validateLengthIfPresent(dailySettlementCapacityStressTestResult, "日结算处理容量压力测试结果（期货交易所）");
        validateLengthIfPresent(dailyAccountOpenMax2, "日开户处理量历史最大值（期货市场监控中心-开户系统）");
        validateLengthIfPresent(dailyAccountOpenMax2StressTestResult, "日开户处理量历史最大值压力测试结果（期货市场监控中心-开户系统）");
        validateLengthIfPresent(vulnScanFrequency, "漏洞扫描频率");
        validateLengthIfPresent(vulnScanFrequencyValue, "漏洞扫描频率自定义的值");
        validateLengthIfPresent(pentestFrequency, "渗透测试频率");
        validateLengthIfPresent(pentestFrequencyValue, "渗透测试频率自定义的值");
    }

    private void validateFormatFieldsIfPresent() {
        if (requiresVendor() || !"无".equals(vendorCode)) {
            validateFormatIfPresent(vendorCode, "信息技术服务商统一社会信用代码", "USCC");
        }
        validateFormatIfPresent(onlineDate, "系统上线日期", "DATE_YYYY_MM");
        validateFormatIfPresent(lastTestDate, "最近一次测试时间", "DATE_YYYY_MM");
        validateFormatIfPresent(majorChangeCount, "重要信息系统重大变更次数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(changeCount, "重要信息系统变更总数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(emergencyChangeCount, "重要信息系统紧急变更总数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(productionChangeSuccessCount, "重要信息系统生产环境变更成功次数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(stressTestCount, "年度压力测试次数", "NON_NEGATIVE_INTEGER");
        // 1060607～1060628 压测历史最大值和结果只填数值（单位见填报说明），供压测容量指标比较。
        validateFormatIfPresent(peakOrderRateMax, "峰值订单速率历史最大值（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(peakOrderRateMaxStressTestResult, "峰值订单速率历史最大值压力测试结果（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalOrderMax, "总订单笔数历史最大值（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalOrderMaxStressTestResult, "总订单笔数历史最大值压力测试结果（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMax, "总成交笔数历史最大值（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMaxStressTestResult, "总成交笔数历史最大值压力测试结果（证券交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailySettlementMax, "日结算量历史最大值（中国结算/中国结算分公司-结算系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailySettlementMaxStressTestResult, "日结算量历史最大值压力测试结果（中国结算/中国结算分公司-结算系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailyAccountOpenMax, "日开户处理量历史最大值（中国结算/中国结算分公司-开户系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailyAccountOpenMaxStressTestResult, "日开户处理量历史最大值压力测试结果（中国结算/中国结算分公司-开户系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(peakOrderRateMax2, "峰值订单速率历史最大值（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(peakOrderRateMax2StressTestResult, "峰值订单速率历史最大值压力测试结果（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalOrderMax2, "总订单笔数历史最大值（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalOrderMax2StressTestResult, "总订单笔数历史最大值压力测试结果（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMax2, "总成交笔数历史最大值（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMax2StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-交易系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMax3, "总成交笔数历史最大值（期货交易所-结算系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalTradeMax3StressTestResult, "总成交笔数历史最大值压力测试结果（期货交易所-结算系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(totalPositionMax, "总持仓条数历史最大值（期货交易所）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailySettlementCapacityStressTestResult, "日结算处理容量压力测试结果（期货交易所）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailyAccountOpenMax2, "日开户处理量历史最大值（期货市场监控中心-开户系统）", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(dailyAccountOpenMax2StressTestResult, "日开户处理量历史最大值压力测试结果（期货市场监控中心-开户系统）", "NON_NEGATIVE_INTEGER");
        validatePercentIfPresent(localDrCapacity, "同城灾备处理能力");
        validatePercentIfPresent(remoteDrCapacity, "异地灾备处理能力");
        validateFormatIfPresent(faultRto, "故障应对RTO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateFormatIfPresent(faultRpo, "故障应对RPO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateFormatIfPresent(disasterRto, "灾难应对RTO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateFormatIfPresent(disasterRpo, "灾难应对RPO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateFormatIfPresent(majorDisasterRto, "重大灾难应对RTO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateFormatIfPresent(majorDisasterRpo, "重大灾难应对RPO", RegexValidateUtils.TYPE_NUMBER_GT_ZERO);
        validateLogRetentionIfPresent(businessLogRetention, "业务日志留存时间");
        validateLogRetentionIfPresent(systemLogRetention, "系统日志留存时间");
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void requirePresentList(List<String> values, String fieldName) {
        if (CollectionUtils.isEmpty(values)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateFormatIfPresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value) || StringUtils.isBlank(dataFormat)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }

    private void validateLogRetentionIfPresent(String value, String fieldName) {
        if ("-1".equals(value)) {
            return;
        }
        validateFormatIfPresent(value, fieldName, RegexValidateUtils.TYPE_NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES);
    }

    /**
     * 不等于“无” 时 才进行百分数格式校验
     * 百分数对应数值范围为 0 到 1，格式为 0.00% 到 100.00%，小数点后必须有两位小数。
     * @param value 数据
     * @param fieldName 字段名
     */
    private void validatePercentIfPresent(String value, String fieldName) {
        if (StringUtils.isBlank(value) || "无".equals(value)) {
            return;
        }
        if (!value.matches("^\\d+\\.\\d{2}%$")
                || !RegexValidateUtils.validate(value, RegexValidateUtils.TYPE_PERCENTAGE_TWO_DECIMAL_PLACES)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }

}
