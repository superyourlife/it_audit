package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.SecondCategory;
import com.szkingdom.module.dataReport.dto.form.*;
import com.szkingdom.module.dataReport.dto.form.netSec.*;
import com.szkingdom.module.dataReport.dto.form.LevelSon.DataInteractionInfo;
import com.szkingdom.module.dataReport.dto.form.LevelSon.DataStorageSystemInfo;
import com.szkingdom.module.dataReport.dto.form.LevelSon.ProductNameVersion;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.util.IndicatorRemark;
import com.szkingdom.module.dataReport.util.IndicatorReportExportConfigUtil;
import com.szkingdom.module.dataReport.util.IndicatorReportExportConfigUtil.CategoryExportConfig;
import com.szkingdom.module.dataReport.util.CryptoAssessmentFormData;
import com.szkingdom.module.dataReport.util.LevelProtectionFormData;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/**
 * 填报记录下载文件构建器。
 * <p>
 * 负责将筛选后的表单 JSON 转换为按一级分类拆分的 Excel，并打包为 zip。
 */
@Component
public class IndicatorReportRecordDownloadHelper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构建填报数据 zip 下载文件。
     *
     * @param formDataMap 一级分类代码到表单 JSON 的映射
     * @return 填报数据 zip 文件
     * @throws Exception JSON 解析或 Excel 生成失败时抛出异常
     */
    public DocUtil.DownloadFile buildDownloadFile(Map<String, String> formDataMap) throws Exception {
        List<DocUtil.DownloadFile> categoryFiles = new ArrayList<>();
        // 遍历导出配置，3010000 未配置，因此不会进入下载流程。
        for (CategoryExportConfig config : IndicatorReportExportConfigUtil.getCategoryExportConfigMap().values()) {
            String formData = formDataMap == null ? null : formDataMap.get(config.categoryCode());
            if (StringUtils.isBlank(formData) || "null".equals(formData.trim())) {
                // 当前分类未保存数据时，不生成对应 Excel。
                continue;
            }
            List<DocUtil.SheetData> sheets = buildDownloadSheets(config, formData);
            if (CollectionUtils.isEmpty(sheets)) {
                continue;
            }
            // 每个一级分类生成一个 xlsx 文件，再放入 zip。
            categoryFiles.add(DocUtil.buildXlsxDownloadFile(config.fileName(), sheets));
        }
        return DocUtil.buildZipDownloadFile("填报数据.zip", categoryFiles);
    }

    /**
     * 按分类配置选择具体的 sheet 构建策略。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 当前分类的 sheet 列表
     * @throws Exception JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws Exception {
        // sheetStrategy 只描述构建规则，具体字段解析仍由 config.targetType/listTypeReference 决定。
        switch (config.sheetStrategy()) {
            case SINGLE_OBJECT:
                return buildSingleObjectDownloadSheets(config, formData);
            case LIST_OBJECT:
                return buildListObjectDownloadSheets(config, formData);
            case INTERNET_RESOURCE:
                return buildInternetResourceDownloadSheets(formData);
            case IT_GOV_COMMITTEE:
                return buildItGovCommitteeDownloadSheets(formData);
            case IMPORTANT_SYSTEM:
                return buildImportantSystemDownloadSheets(config, formData);
            case IMPORTANT_DATA:
                return buildImportantDataDownloadSheets(config, formData);
            case SECOND_CATEGORY_OBJECTS:
                return buildSecondCategoryDownloadSheets(config, formData);
            case LEVEL_PROTECTION:
                return buildLevelProtectionDownloadSheets(config, formData);
            case CYBER_DRILL:
                return buildCyberDrillDownloadSheets(config, formData);
            case SINGLE_SECOND_CATEGORY_LIST:
                return buildSingleSecondCategoryListDownloadSheets(config, formData);
            case NETWORK_SECURITY:
                return buildNetworkSecurityDownloadSheets(formData);
            default:
                return Collections.emptyList();
        }
    }

    /**
     * 构建单对象分类的下载 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 单 sheet 列表
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildSingleObjectDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        // 单对象分类直接按 DTO 类型反序列化为一行数据。
        Object value = objectMapper.readValue(formData, config.targetType());
        return Collections.singletonList(DocUtil.buildObjectSheet(
                config.categoryName(),
                Collections.singletonList(DocUtil.objectRow(value, null)),
                List.of(config.targetType()),
                null,
                false,
                null
        ));
    }

    /**
     * 构建普通列表分类的下载 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 单 sheet 列表
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildListObjectDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        // 列表分类每个元素输出为一行，DocUtil 会追加“序号”和“明细编号”。
        List<?> values = parseListFormData(config, formData);
        return Collections.singletonList(DocUtil.buildObjectSheet(
                config.categoryName(),
                objectRows(values),
                List.of(config.targetType()),
                null,
                true,
                null
        ));
    }

    private List<DocUtil.SheetData> buildInternetResourceDownloadSheets(String formData)
            throws JsonProcessingException {
        InternetResourceInfoDTO resources = objectMapper.readValue(formData, InternetResourceInfoDTO.class);
        DocUtil.SheetData addresses = DocUtil.buildObjectSheet(
                "互联网出口地址",
                objectRows(resources.getExitAddresses()),
                List.of(InternetResourceInfoDTO.ExitAddress.class),
                null,
                true,
                null
        );
        List<List<String>> domainRows = new ArrayList<>();
        for (String domain : CollectionUtils.emptyIfNull(resources.getMainDomain())) {
            if (StringUtils.isNotBlank(domain)) {
                domainRows.add(List.of(String.valueOf(domainRows.size() + 1), "", domain));
            }
        }
        DocUtil.SheetData domains = new DocUtil.SheetData(
                "互联网主域名", List.of("序号", "明细编号", "互联网主域名"), domainRows);
        return List.of(addresses, domains);
    }

    /**
     * 构建治理委员会汇总和会议明细 sheet。
     *
     * @param formData 表单 JSON 字符串
     * @return 治理委员会汇总、委员会会议明细两个 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildItGovCommitteeDownloadSheets(String formData)
            throws JsonProcessingException {
        ItGovCommittee value = objectMapper.readValue(formData, ItGovCommittee.class);
        if (value == null) {
            return Collections.emptyList();
        }
        List<DocUtil.SheetData> sheets = new ArrayList<>();
        sheets.add(DocUtil.buildObjectSheetByCodes(
                ORG_GOVERNANCE_SUMMARY_SHEET_NAME,
                Collections.singletonList(DocUtil.objectRow(value, null)),
                List.of(ItGovCommittee.class),
                ORG_GOVERNANCE_SUMMARY_CODES,
                false,
                null
        ));
        // 委员会会议明细来自对象内的 committeeMeetings 列表。
        sheets.add(DocUtil.buildObjectSheetByCodes(
                COMMITTEE_MEETING_DETAIL_SHEET_NAME,
                objectRows(value.getCommitteeMeetings()),
                List.of(CommitteeMeetingInfo.class),
                COMMITTEE_MEETING_DETAIL_CODES,
                true,
                null
        ));
        return sheets;
    }

    /**
     * 构建重要信息系统二级分类及供应链产品明细 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 重要信息系统的全部 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildImportantSystemDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        List<ImportantSystemInfo> values = objectMapper.readValue(
                formData, new TypeReference<List<ImportantSystemInfo>>() {
                });
        List<DocUtil.SheetData> sheets = new ArrayList<>();
        for (SecondCategory secondCategory : DOWNLOAD_SECOND_CATEGORY_MAP.get(config.categoryCode())) {
            // 应急演练为一对多明细，每行保留所属系统名称。
            boolean emergencyDrill = "10608".equals(secondCategory.codePrefix());
            sheets.add(buildSecondCategorySheet(
                    config,
                    secondCategory,
                    emergencyDrill
                            ? nestedObjectRows(values, ImportantSystemInfo::getEmergencyDrill)
                            : objectRows(values),
                    emergencyDrill
                            ? List.of(ImportantSystemInfo.class, EmergencyDrillInfo.class)
                            : List.of(ImportantSystemInfo.class)
            ));
        }
        // 产品字段使用非数字指标注解，单独展开，避免按二级指标前缀筛选时丢失。
        sheets.add(buildVersionedSystemProductSheet("操作系统明细", values, ImportantSystemInfo::getOs));
        sheets.add(buildVersionedSystemProductSheet("数据库明细", values, ImportantSystemInfo::getDb));
        sheets.add(buildVersionedSystemProductSheet("中间件明细", values, ImportantSystemInfo::getMiddleware));
        sheets.add(buildVersionedSystemProductSheet("中央处理器明细", values, ImportantSystemInfo::getCpu));
        sheets.add(buildSystemProductSheet(
                "服务器厂商明细",
                values,
                ImportantSystemInfo::getServerVendor,
                List.of("服务器厂商", "服务器厂商自定义值", "是否国产"),
                product -> List.of(
                        StringUtils.defaultString(product.getDictValue()),
                        StringUtils.defaultString(IndicatorRemark.whenOther(
                                product.getDictValue(), product.getActualValue())),
                        StringUtils.defaultString(product.getIsDomestic()))
        ));
        return sheets;
    }

    /**
     * 构建重要及核心数据二级分类，并展开存储系统明细。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 重要及核心数据的全部 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildImportantDataDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        List<ImportantDataInfo> values = objectMapper.readValue(
                formData, new TypeReference<List<ImportantDataInfo>>() {
                });
        List<DocUtil.SheetData> sheets = new ArrayList<>();
        for (SecondCategory secondCategory : DOWNLOAD_SECOND_CATEGORY_MAP.get(config.categoryCode())) {
            if ("11002".equals(secondCategory.codePrefix())) {
                sheets.add(buildSecondCategorySheet(config, secondCategory, importantDataStorageRows(values),
                        List.of(ImportantDataInfo.class, DataInteractionInfo.class, DataStorageSystemInfo.class))
                        .withMultilineCells());
            } else {
                sheets.add(buildSecondCategorySheet(config, secondCategory, objectRows(values),
                        List.of(ImportantDataInfo.class)));
            }
        }
        return sheets;
    }

    /** 每个存储系统独立成行，交互明细只填入所属数据的首行。 */
    private List<DocUtil.ObjectRow> importantDataStorageRows(List<ImportantDataInfo> values) {
        List<DocUtil.ObjectRow> rows = new ArrayList<>();
        for (ImportantDataInfo value : CollectionUtils.emptyIfNull(values)) {
            if (value == null) {
                continue;
            }
            List<DataStorageSystemInfo> systems = CollectionUtils.emptyIfNull(value.getStorageSystems())
                    .stream().filter(Objects::nonNull).toList();
            if (systems.isEmpty()) {
                systems = Collections.singletonList(null);
            }

            List<String> interactions = new ArrayList<>();
            List<String> processors = new ArrayList<>();
            for (DataInteractionInfo detail : CollectionUtils.emptyIfNull(value.getInteractionDetails())) {
                if (detail == null || StringUtils.isBlank(detail.getInteraction())) {
                    continue;
                }
                String interaction = detail.getInteraction().trim();
                interactions.add(interaction.replaceAll("\\R", " "));
                processors.add(DataInteractionInfo.NO_INTERACTION.equals(interaction)
                        ? "" : StringUtils.trimToEmpty(detail.getOtherDataProcessor()).replaceAll("\\R", " "));
            }
            DataInteractionInfo summary = new DataInteractionInfo();
            summary.setInteraction(String.join("\n", interactions));
            summary.setOtherDataProcessor(String.join("\n", processors));
            for (DataStorageSystemInfo system : systems) {
                rows.add(DocUtil.objectRow(Arrays.asList(value, summary, system), null));
                summary = null;
            }
        }
        return rows;
    }

    /**
     * 构建按二级分类拆分的列表对象 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 二级分类 sheet 列表
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildSecondCategoryDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        // 普通二级分类使用同一批明细行，靠主标识列跨 sheet 对齐。
        List<?> values = parseListFormData(config, formData);
        List<DocUtil.ObjectRow> rows = objectRows(values);
        List<DocUtil.SheetData> sheets = new ArrayList<>();
        // 每个二级分类根据指标码前缀筛选表头列。
        for (SecondCategory secondCategory : DOWNLOAD_SECOND_CATEGORY_MAP.getOrDefault(
                config.categoryCode(), Collections.emptyList())) {
            sheets.add(buildSecondCategorySheet(config, secondCategory, rows, List.of(config.targetType())));
        }
        return sheets;
    }

    /**
     * 按二级分类筛选指标列，并补齐跨 sheet 关联的主标识。
     *
     * @param config         分类导出配置
     * @param secondCategory 二级分类
     * @param rows           导出行
     * @param targetTypes    同一行包含的 DTO 类型
     * @return 二级分类 sheet
     */
    private DocUtil.SheetData buildSecondCategorySheet(
            CategoryExportConfig config,
            SecondCategory secondCategory,
            List<DocUtil.ObjectRow> rows,
            List<Class<?>> targetTypes
    ) {
        return DocUtil.buildObjectSheetByPrefix(
                secondCategory.sheetName(),
                rows,
                targetTypes,
                secondCategory.codePrefix(),
                true,
                config.primaryIndicatorCode()
        );
    }

    /**
     * 构建“网络安全等级保护”分类的下载 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 等保汇总字段和系统明细字段合并后的单 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildLevelProtectionDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        // 等保保存为单对象，其中可能包含多个系统明细。
        JsonNode data = LevelProtectionFormData.normalize(objectMapper.readTree(formData));
        LevelProtectionDTO value = objectMapper.treeToValue(data, LevelProtectionDTO.class);
        List<DocUtil.ObjectRow> rows = nestedObjectRows(
                Collections.singletonList(value),
                LevelProtectionDTO::getLevelProtectionSystems
        );
        return Collections.singletonList(DocUtil.buildObjectSheet(
                config.categoryName(),
                rows,
                List.of(LevelProtectionDTO.class, LevelProtectionSystemInfo.class),
                null,
                true,
                null
        ));
    }

    private List<DocUtil.SheetData> buildCyberDrillDownloadSheets(CategoryExportConfig config, String formData)
            throws JsonProcessingException {
        CyberDrillDTO value = objectMapper.readValue(formData, CyberDrillDTO.class);
        DocUtil.SheetData summary = DocUtil.buildObjectSheet(
                config.categoryName(),
                List.of(DocUtil.objectRow(value, null)),
                List.of(CyberDrillDTO.class),
                null,
                false,
                null
        );
        List<CyberDrillDetailDTO> details = value.applicableDrillDetails();
        if (details.isEmpty()) {
            return List.of(summary);
        }
        for (CyberDrillDetailDTO detail : details) {
            if (detail != null && detail.usesRectificationFile()) {
                detail.setRectification(null);
            }
        }
        DocUtil.SheetData detailSheet = DocUtil.buildObjectSheet(
                "攻防演习明细",
                objectRows(details),
                List.of(CyberDrillDetailDTO.class),
                null,
                true,
                null
        );
        return List.of(summary, detailSheet);
    }

    /**
     * 构建只有一个二级分类的列表对象 sheet。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 单个二级分类 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildSingleSecondCategoryListDownloadSheets(
            CategoryExportConfig config,
            String formData
    ) throws JsonProcessingException {
        // 重大变更计划和重大变更记录各自只有一个二级分类。
        List<SecondCategory> secondCategories = DOWNLOAD_SECOND_CATEGORY_MAP.get(config.categoryCode());
        if (CollectionUtils.isEmpty(secondCategories)) {
            return Collections.emptyList();
        }
        SecondCategory secondCategory = secondCategories.get(0);
        return Collections.singletonList(DocUtil.buildObjectSheetByPrefix(
                secondCategory.sheetName(),
                objectRows(parseListFormData(config, formData)),
                List.of(config.targetType()),
                secondCategory.codePrefix(),
                true,
                null
        ));
    }

    /**
     * 构建网络安全防护的八类明细 sheet。
     *
     * @param formData 表单 JSON 字符串
     * @return 八类网络安全防护明细 sheet
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<DocUtil.SheetData> buildNetworkSecurityDownloadSheets(String formData)
            throws JsonProcessingException {
        NetworkSecurityProtectionInfo value = objectMapper.readValue(formData, NetworkSecurityProtectionInfo.class);
        if (value == null) {
            return Collections.emptyList();
        }
        List<DocUtil.SheetData> sheets = new ArrayList<>();
        sheets.add(buildNetworkSecuritySheet(
                "网络安全产品", value.getNetworkSecurityProducts(), NetworkSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "主机及终端安全产品", value.getEndpointSecurityProducts(), EndpointSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "数据安全产品", value.getDataSecurityProducts(), DataSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "开发安全产品", value.getDevelopmentSecurityProducts(), DevelopmentSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "云安全产品", value.getCloudSecurityProducts(), CloudSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "应用安全产品", value.getApplicationSecurityProducts(), ApplicationSecurityProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "安全管理和运营产品", value.getSecurityManagementOperationProducts(),
                SecurityManagementOperationProductInfo.class
        ));
        sheets.add(buildNetworkSecuritySheet(
                "安全服务", value.getSecurityServices(), SecurityServiceInfo.class
        ));
        return sheets;
    }

    /**
     * 将单个网络安全防护对象中的一类明细展开为 sheet。
     *
     * @param sheetName  sheet 名称
     * @param details    防护明细列表
     * @param targetType 明细 DTO 类型
     * @param <T>        明细类型
     * @return 防护明细 sheet
     */
    private <T> DocUtil.SheetData buildNetworkSecuritySheet(
            String sheetName,
            List<T> details,
            Class<T> targetType
    ) {
        return DocUtil.buildObjectSheet(
                sheetName, objectRows(details), List.of(targetType), null, true, null
        );
    }

    /**
     * 构建包含产品名称、自定义值和版本号的系统供应链明细。
     *
     * @param sheetName      sheet 名称
     * @param values         重要信息系统列表
     * @param productsGetter 产品列表读取函数
     * @return 产品版本明细 sheet
     */
    private DocUtil.SheetData buildVersionedSystemProductSheet(
            String sheetName,
            List<ImportantSystemInfo> values,
            Function<ImportantSystemInfo, List<ProductNameVersion>> productsGetter
    ) {
        return buildSystemProductSheet(
                sheetName,
                values,
                productsGetter,
                List.of("产品名称", "产品名称自定义值", "版本号", "是否国产"),
                product -> List.of(
                        StringUtils.defaultString(product.getDictValue()),
                        StringUtils.defaultString(IndicatorRemark.whenOther(
                                product.getDictValue(), product.getActualValue())),
                        StringUtils.defaultString(product.getVersion()),
                        StringUtils.defaultString(product.getIsDomestic()))
        );
    }

    /**
     * 将无数字指标注解的供应链产品展开为独立明细行。
     *
     * @param sheetName      sheet 名称
     * @param values         重要信息系统列表
     * @param productsGetter 产品列表读取函数
     * @param productHeaders 产品列名称
     * @param productCells   产品单元格读取函数
     * @param <T>            产品类型
     * @return 带所属系统名称的产品明细 sheet
     */
    private <T> DocUtil.SheetData buildSystemProductSheet(
            String sheetName,
            List<ImportantSystemInfo> values,
            Function<ImportantSystemInfo, List<T>> productsGetter,
            List<String> productHeaders,
            Function<T, List<String>> productCells
    ) {
        List<String> headers = new ArrayList<>(List.of("序号", "明细编号", "系统名称"));
        headers.addAll(productHeaders);
        List<List<String>> rows = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(values)) {
            for (ImportantSystemInfo value : values) {
                if (value == null) {
                    continue;
                }
                List<T> products = productsGetter.apply(value);
                if (CollectionUtils.isEmpty(products)) {
                    continue;
                }
                for (T product : products) {
                    if (product == null) {
                        continue;
                    }
                    List<String> row = new ArrayList<>(List.of(
                            String.valueOf(rows.size() + 1), "", StringUtils.defaultString(value.getName())));
                    row.addAll(productCells.apply(product));
                    rows.add(row);
                }
            }
        }
        return new DocUtil.SheetData(sheetName, headers, rows);
    }

    /**
     * 合并父对象与一对多子明细，子明细为空时仍保留父对象。
     *
     * @param values        父对象列表
     * @param detailsGetter 子明细列表读取函数
     * @param <P>           父对象类型
     * @param <T>           子明细类型
     * @return 可供多 DTO 合并表头读取的导出行
     */
    private <P, T> List<DocUtil.ObjectRow> nestedObjectRows(
            List<P> values,
            Function<P, List<T>> detailsGetter
    ) {
        if (CollectionUtils.isEmpty(values)) {
            return Collections.emptyList();
        }
        List<DocUtil.ObjectRow> rows = new ArrayList<>();
        for (P value : values) {
            if (value == null) {
                continue;
            }
            int previousSize = rows.size();
            List<T> details = detailsGetter.apply(value);
            if (CollectionUtils.isNotEmpty(details)) {
                for (T detail : details) {
                    if (detail != null) {
                        rows.add(DocUtil.objectRow(Arrays.asList(value, detail), null));
                    }
                }
            }
            if (rows.size() == previousSize) {
                rows.add(DocUtil.objectRow(Arrays.asList(value, null), null));
            }
        }
        return rows;
    }

    /**
     * 按配置中的列表类型解析表单 JSON。
     *
     * @param config   分类导出配置
     * @param formData 表单 JSON 字符串
     * @return 表单列表数据，解析结果不是列表时返回空列表
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private List<?> parseListFormData(CategoryExportConfig config, String formData) throws JsonProcessingException {
        // 历史 AI 模型数据中 appMode 为字符串，下载时兼容转换为单元素数组。
        if (CATEGORY_AI_MODEL.equals(config.categoryCode())) {
            formData = normalizeAiModelAppMode(formData);
        }
        // listTypeReference 保留泛型信息，避免 List 元素被解析成 Map。
        Object value;
        if (CATEGORY_CRYPTO_ASSESSMENT.equals(config.categoryCode())) {
            JsonNode data = CryptoAssessmentFormData.normalize(objectMapper.readTree(formData));
            value = objectMapper.treeToValue(data, config.listTypeReference());
        } else {
            value = objectMapper.readValue(formData, config.listTypeReference());
        }
        return value instanceof List<?> list ? list : Collections.emptyList();
    }

    /**
     * 将历史 AI 模型表单中的字符串 appMode 转为字符串数组，兼容下载旧数据。
     *
     * @param formData AI 模型列表 JSON
     * @return 兼容处理后的 JSON
     * @throws JsonProcessingException JSON 解析失败
     */
    private String normalizeAiModelAppMode(String formData) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(formData);
        if (!root.isArray()) {
            return formData;
        }
        for (JsonNode item : root) {
            if (!item.isObject()) {
                continue;
            }
            JsonNode appMode = item.get("appMode");
            if (appMode != null && appMode.isTextual()) {
                ((ObjectNode) item).putArray("appMode").add(appMode.asText());
            }
        }
        return objectMapper.writeValueAsString(root);
    }

    /**
     * 将 DTO 列表转换为 DocUtil 可识别的导出行。
     *
     * @param values DTO 列表
     * @return 导出行列表
     */
    private List<DocUtil.ObjectRow> objectRows(List<?> values) {
        if (CollectionUtils.isEmpty(values)) {
            return Collections.emptyList();
        }
        List<DocUtil.ObjectRow> rows = new ArrayList<>();
        for (Object value : values) {
            if (value != null) {
                // 基于记录表 JSON 下载时没有 parentId，明细编号列保持为空。
                rows.add(DocUtil.objectRow(value, null));
            }
        }
        return rows;
    }
}
