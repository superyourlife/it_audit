package com.szkingdom.module.dataReport.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szkingdom.module.dataReport.constant.DataReportCategoryConstants;
import com.szkingdom.module.dataReport.dto.form.*;
import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/**
 * 按一级分类集中定义填报记录的取数来源、JSON 解析类型和 Excel 工作表布局。
 */
public final class IndicatorReportExportConfigUtil {

    public static final Map<String, CategoryExportConfig> CATEGORY_EXPORT_CONFIG_MAP =
            buildCategoryExportConfigMap();

    /** 此工具类仅提供静态配置和查询方法。 */
    private IndicatorReportExportConfigUtil() {
    }

    /**
     * 获取全部可下载一级分类的导出配置。
     *
     * @return 分类代码到导出配置的不可变映射
     */
    public static Map<String, CategoryExportConfig> getCategoryExportConfigMap() {
        return CATEGORY_EXPORT_CONFIG_MAP;
    }

    /**
     * 按一级分类代码获取导出配置。
     *
     * @param categoryCode 一级分类代码
     * @return 导出配置，未配置时返回 null
     */
    public static CategoryExportConfig getCategoryExportConfig(String categoryCode) {
        return CATEGORY_EXPORT_CONFIG_MAP.get(categoryCode);
    }

    /**
     * 构建一级分类导出配置映射。
     *
     * @return 分类代码到导出配置的不可变映射
     */
    private static Map<String, CategoryExportConfig> buildCategoryExportConfigMap() {
        // 使用 LinkedHashMap 保持 zip 内 Excel 的输出顺序与填报分类顺序一致。
        Map<String, CategoryExportConfig> configs = new LinkedHashMap<>();
        configs.put(CATEGORY_ORG_BASIC, annualObject(
                CATEGORY_ORG_BASIC,
                AnnualIndicatorReportRecord::getOrgInfo,
                OrgBasicInfoDTO.class,
                ExportSheetStrategy.SINGLE_OBJECT
        ));
        configs.put(CATEGORY_STAFF_INPUT, annualObject(
                CATEGORY_STAFF_INPUT,
                AnnualIndicatorReportRecord::getStaffInput,
                StaffInput.class,
                ExportSheetStrategy.SINGLE_OBJECT
        ));
        configs.put(CATEGORY_IT_GOV_COMMITTEE, annualObject(
                CATEGORY_IT_GOV_COMMITTEE,
                AnnualIndicatorReportRecord::getItGovCommittee,
                ItGovCommittee.class,
                ExportSheetStrategy.IT_GOV_COMMITTEE
        ));
        configs.put(CATEGORY_IT_LEADER, realtimeObject(
                CATEGORY_IT_LEADER,
                RealtimeIndicatorReportRecord::getItExecutive,
                ItLeaderInfo.class,
                ExportSheetStrategy.SINGLE_OBJECT
        ));
        configs.put(CATEGORY_IT_DEPARTMENT, realtimeList(
                CATEGORY_IT_DEPARTMENT,
                RealtimeIndicatorReportRecord::getItDeptInfo,
                DepartmentDutyInfo.class,
                new TypeReference<List<DepartmentDutyInfo>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_CAPITAL_INVESTMENT, annualObject(
                CATEGORY_CAPITAL_INVESTMENT,
                AnnualIndicatorReportRecord::getFundInvest,
                CapitalInvestmentDTO.class,
                ExportSheetStrategy.SINGLE_OBJECT
        ));
        configs.put(CATEGORY_COMPUTER_ROOM, annualList(
                CATEGORY_COMPUTER_ROOM,
                AnnualIndicatorReportRecord::getMachineRoom,
                ComputerRoomDTO.class,
                new TypeReference<List<ComputerRoomDTO>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_CLOUD_PLATFORM, annualList(
                CATEGORY_CLOUD_PLATFORM,
                AnnualIndicatorReportRecord::getCloudPlatform,
                CloudPlatformInfo.class,
                new TypeReference<List<CloudPlatformInfo>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_INTERNET_RESOURCE, realtimeObject(
                CATEGORY_INTERNET_RESOURCE,
                RealtimeIndicatorReportRecord::getInternetRes,
                InternetResourceInfoDTO.class,
                ExportSheetStrategy.INTERNET_RESOURCE
        ));
        configs.put(CATEGORY_NETWORK_DEVICE, annualList(
                CATEGORY_NETWORK_DEVICE,
                AnnualIndicatorReportRecord::getNetworkDevice,
                NetDeviceInfo.class,
                new TypeReference<List<NetDeviceInfo>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_NETWORK_SECURITY, annualObject(
                CATEGORY_NETWORK_SECURITY,
                AnnualIndicatorReportRecord::getNetworkSecurity,
                NetworkSecurityProtectionInfo.class,
                ExportSheetStrategy.NETWORK_SECURITY
        ));
        configs.put(CATEGORY_IMPORTANT_SYSTEM, annualList(
                CATEGORY_IMPORTANT_SYSTEM,
                AnnualIndicatorReportRecord::getImportantSystem,
                ImportantSystemInfo.class,
                new TypeReference<List<ImportantSystemInfo>>() {
                },
                ExportSheetStrategy.IMPORTANT_SYSTEM,
                "1060101",
                null
        ));
        configs.put(CATEGORY_WEBSITE, realtimeList(
                CATEGORY_WEBSITE,
                RealtimeIndicatorReportRecord::getWebsite,
                WebsiteDTO.class,
                new TypeReference<List<WebsiteDTO>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_AI_MODEL, annualList(
                CATEGORY_AI_MODEL,
                AnnualIndicatorReportRecord::getAiModel,
                AiModelInfo.class,
                new TypeReference<List<AiModelInfo>>() {
                },
                ExportSheetStrategy.SECOND_CATEGORY_OBJECTS,
                "1090101",
                null
        ));
        configs.put(CATEGORY_IMPORTANT_DATA, annualList(
                CATEGORY_IMPORTANT_DATA,
                AnnualIndicatorReportRecord::getImportantData,
                ImportantDataInfo.class,
                new TypeReference<List<ImportantDataInfo>>() {
                },
                ExportSheetStrategy.IMPORTANT_DATA,
                "1100101",
                null
        ));
        configs.put(CATEGORY_LEVEL_PROTECTION, annualObject(
                CATEGORY_LEVEL_PROTECTION,
                AnnualIndicatorReportRecord::getLevelProtect,
                LevelProtectionDTO.class,
                ExportSheetStrategy.LEVEL_PROTECTION
        ));
        configs.put(CATEGORY_CRYPTO_ASSESSMENT, annualList(
                CATEGORY_CRYPTO_ASSESSMENT,
                AnnualIndicatorReportRecord::getCryptoAssess,
                CryptoAssessmentDTO.class,
                new TypeReference<List<CryptoAssessmentDTO>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_CRITICAL_ASSESSMENT, annualList(
                CATEGORY_CRITICAL_ASSESSMENT,
                AnnualIndicatorReportRecord::getCiiProtect,
                CriticalAssessmentDTO.class,
                new TypeReference<List<CriticalAssessmentDTO>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_CYBER_DRILL, annualObject(
                CATEGORY_CYBER_DRILL,
                AnnualIndicatorReportRecord::getAttackDefense,
                CyberDrillDTO.class,
                ExportSheetStrategy.CYBER_DRILL
        ));
        configs.put(CATEGORY_RISK_AUDIT, annualList(
                CATEGORY_RISK_AUDIT,
                AnnualIndicatorReportRecord::getRiskAudit,
                RiskAuditDTO.class,
                new TypeReference<List<RiskAuditDTO>>() {
                },
                ExportSheetStrategy.LIST_OBJECT,
                null,
                null
        ));
        configs.put(CATEGORY_CHANGE_PLAN, annualList(
                CATEGORY_CHANGE_PLAN,
                AnnualIndicatorReportRecord::getSystemChangePlan,
                ChangePlanDTO.class,
                new TypeReference<List<ChangePlanDTO>>() {
                },
                ExportSheetStrategy.SINGLE_SECOND_CATEGORY_LIST,
                null,
                CHANGE_PLAN_PARENT_PREFIX
        ));
        configs.put(CATEGORY_CHANGE_RECORD, realtimeList(
                CATEGORY_CHANGE_RECORD,
                RealtimeIndicatorReportRecord::getSystemChange,
                ChangeRecordDTO.class,
                new TypeReference<List<ChangeRecordDTO>>() {
                },
                ExportSheetStrategy.SINGLE_SECOND_CATEGORY_LIST,
                null,
                CHANGE_RECORD_PARENT_PREFIX
        ));
        // 3010000 是自定义表单，只保存文件信息，不参与对象转换和下载。
        return Collections.unmodifiableMap(configs);
    }

    /**
     * 创建年度记录单对象分类配置。
     *
     * @param categoryCode  一级分类代码
     * @param valueGetter   年度记录字段读取函数
     * @param targetType    JSON 反序列化目标类型
     * @param sheetStrategy sheet 构建策略
     * @return 分类导出配置
     */
    private static CategoryExportConfig annualObject(
            String categoryCode,
            Function<AnnualIndicatorReportRecord, String> valueGetter,
            Class<?> targetType,
            ExportSheetStrategy sheetStrategy
    ) {
        // 单对象分类不需要 TypeReference，后续直接按 targetType 解析 JSON。
        return new CategoryExportConfig(
                categoryCode,
                DataReportCategoryConstants.categoryName(categoryCode),
                ExportRecordSource.ANNUAL,
                valueGetter,
                null,
                targetType,
                null,
                sheetStrategy,
                null,
                null
        );
    }

    /**
     * 创建年度记录列表分类配置。
     *
     * @param categoryCode         一级分类代码
     * @param valueGetter          年度记录字段读取函数
     * @param targetType           列表元素类型
     * @param typeReference        JSON 反序列化列表类型
     * @param sheetStrategy        sheet 构建策略
     * @param primaryIndicatorCode 主标识指标代码
     * @param parentIdPrefix       父级编号前缀
     * @param <T>                  列表元素泛型
     * @return 分类导出配置
     */
    private static <T> CategoryExportConfig annualList(
            String categoryCode,
            Function<AnnualIndicatorReportRecord, String> valueGetter,
            Class<T> targetType,
            TypeReference<List<T>> typeReference,
            ExportSheetStrategy sheetStrategy,
            String primaryIndicatorCode,
            String parentIdPrefix
    ) {
        // 列表分类保留 TypeReference，避免 Jackson 丢失列表元素类型。
        return new CategoryExportConfig(
                categoryCode,
                DataReportCategoryConstants.categoryName(categoryCode),
                ExportRecordSource.ANNUAL,
                valueGetter,
                null,
                targetType,
                typeReference,
                sheetStrategy,
                primaryIndicatorCode,
                parentIdPrefix
        );
    }

    /**
     * 创建实时记录单对象分类配置。
     *
     * @param categoryCode  一级分类代码
     * @param valueGetter   实时记录字段读取函数
     * @param targetType    JSON 反序列化目标类型
     * @param sheetStrategy sheet 构建策略
     * @return 分类导出配置
     */
    private static CategoryExportConfig realtimeObject(
            String categoryCode,
            Function<RealtimeIndicatorReportRecord, String> valueGetter,
            Class<?> targetType,
            ExportSheetStrategy sheetStrategy
    ) {
        // 实时单对象分类只配置实时字段读取函数，年度读取函数保持为空。
        return new CategoryExportConfig(
                categoryCode,
                DataReportCategoryConstants.categoryName(categoryCode),
                ExportRecordSource.REALTIME,
                null,
                valueGetter,
                targetType,
                null,
                sheetStrategy,
                null,
                null
        );
    }

    /**
     * 创建实时记录列表分类配置。
     *
     * @param categoryCode         一级分类代码
     * @param valueGetter          实时记录字段读取函数
     * @param targetType           列表元素类型
     * @param typeReference        JSON 反序列化列表类型
     * @param sheetStrategy        sheet 构建策略
     * @param primaryIndicatorCode 主标识指标代码
     * @param parentIdPrefix       父级编号前缀
     * @param <T>                  列表元素泛型
     * @return 分类导出配置
     */
    private static <T> CategoryExportConfig realtimeList(
            String categoryCode,
            Function<RealtimeIndicatorReportRecord, String> valueGetter,
            Class<T> targetType,
            TypeReference<List<T>> typeReference,
            ExportSheetStrategy sheetStrategy,
            String primaryIndicatorCode,
            String parentIdPrefix
    ) {
        // 实时列表分类保留实时字段读取函数和列表泛型信息。
        return new CategoryExportConfig(
                categoryCode,
                DataReportCategoryConstants.categoryName(categoryCode),
                ExportRecordSource.REALTIME,
                null,
                valueGetter,
                targetType,
                typeReference,
                sheetStrategy,
                primaryIndicatorCode,
                parentIdPrefix
        );
    }

    /**
     * 导出数据来源记录类型。
     */
    public enum ExportRecordSource {
        /**
         * 年度指标报送记录。
         */
        ANNUAL,

        /**
         * 实时指标报送记录。
         */
        REALTIME
    }

    /**
     * Excel sheet 构建策略。
     */
    public enum ExportSheetStrategy {
        /**
         * 单对象单 sheet。
         */
        SINGLE_OBJECT,

        /**
         * 列表对象单 sheet。
         */
        LIST_OBJECT,

        /**
         * 互联网出口地址和主域名各自生成明细 sheet。
         */
        INTERNET_RESOURCE,

        /**
         * 治理委员会汇总和会议明细。
         */
        IT_GOV_COMMITTEE,

        /**
         * 重要信息系统二级分类和嵌套明细。
         */
        IMPORTANT_SYSTEM,

        /**
         * 重要及核心数据二级分类和存储系统明细。
         */
        IMPORTANT_DATA,

        /**
         * 按二级分类拆分为多个 sheet。
         */
        SECOND_CATEGORY_OBJECTS,

        /**
         * 等保汇总和系统明细合并。
         */
        LEVEL_PROTECTION,

        /**
         * 导出攻防演习汇总，有适用明细时另建明细工作表。
         */
        CYBER_DRILL,

        /**
         * 只有一个二级分类的列表 sheet。
         */
        SINGLE_SECOND_CATEGORY_LIST,

        /**
         * 网络安全防护八类明细拆分。
         */
        NETWORK_SECURITY
    }

    /**
     * 一级分类导出配置。
     *
     * @param categoryCode          一级分类代码
     * @param categoryName          一级分类名称
     * @param source                数据来源记录类型
     * @param annualValueGetter     年度记录字段读取函数
     * @param realtimeValueGetter   实时记录字段读取函数
     * @param targetType            单对象类型或列表元素类型
     * @param listTypeReference     列表 JSON 解析类型
     * @param sheetStrategy         sheet 构建策略
     * @param primaryIndicatorCode  主标识指标代码
     * @param parentIdPrefix        父级编号前缀
     */
    public record CategoryExportConfig(
            String categoryCode,
            String categoryName,
            ExportRecordSource source,
            Function<AnnualIndicatorReportRecord, String> annualValueGetter,
            Function<RealtimeIndicatorReportRecord, String> realtimeValueGetter,
            Class<?> targetType,
            TypeReference<?> listTypeReference,
            ExportSheetStrategy sheetStrategy,
            String primaryIndicatorCode,
            String parentIdPrefix
    ) {
        /**
         * 构建当前分类导出的 Excel 文件名。
         *
         * @return Excel 文件名
         */
        public String fileName() {
            // 文件名按需求不拼年度，只使用一级分类中文名。
            return categoryName + ".xlsx";
        }

        /**
         * 判断当前分类是否为列表 JSON。
         *
         * @return true 表示列表 JSON
         */
        public boolean listValue() {
            // 配置了 listTypeReference 即表示需要按列表解析。
            return listTypeReference != null;
        }

        /**
         * 从年度或实时记录中读取当前分类的表单 JSON。
         *
         * @param annualRecord   年度记录
         * @param realtimeRecord 实时记录
         * @return 表单 JSON 字符串，所需记录或读取函数为空时返回 {@code null}
         */
        public String readFormData(
                AnnualIndicatorReportRecord annualRecord,
                RealtimeIndicatorReportRecord realtimeRecord
        ) {
            if (source == ExportRecordSource.ANNUAL) {
                // 年度分类只从年度记录读取字段，记录为空时跳过。
                return annualRecord == null || annualValueGetter == null
                        ? null
                        : annualValueGetter.apply(annualRecord);
            }
            // 实时分类只从实时记录读取字段，记录为空时跳过。
            return realtimeRecord == null || realtimeValueGetter == null
                    ? null
                    : realtimeValueGetter.apply(realtimeRecord);
        }
    }
}
