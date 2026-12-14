/*
 * <p>文件名称: SecurityOrgDomesticSupplyChainMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 判断证券机构基础软硬件供应链是否使用国产产品或厂商（决策23、F）。
 *
 * <p>认定规则：</p>
 * <ul>
 *   <li>操作系统、数据库、中间件、CPU、服务器：名称命中国产名单即为国产；名称为“其他”时，
 *       读同一产品子实例里的“是否国产”字段（1060411～1060414、1060416）；</li>
 *   <li>云平台（第 5 版，2026-12-14 用户确认）：1060415 已移除，改按云平台表 1120200 统计。每个云平台实例
 *       （1120201 云平台名称，排除“无”）看信息技术服务商 1120203：命中国产云服务商名单即为国产；选“其他”时读同一实例的
 *       1120205“是否国产”。同一机构同名云平台只算一次，任一实例认定为国产即算国产。</li>
 * </ul>
 * <p>产品名称和“是否国产”在同一个子实例里一一配对，通过{@link SecurityOrgInstanceTree}按实例读取。</p>
 */
@Component("securityOrgDomesticSupplyChainMetricHandler")
public class SecurityOrgDomesticSupplyChainMetricHandler implements TechRiskMetricHandler {

    private static final String OS_CODE = "1060401";
    private static final String DB_CODE = "1060403";
    private static final String MIDDLEWARE_CODE = "1060405";
    private static final String CPU_CODE = "1060407";
    private static final String CLOUD_CODE = "1060409";
    private static final String SERVER_CODE = "1060410";
    /** 云平台表（1120200）：名称、信息技术服务商、服务商选“其他”时的是否国产。 */
    static final String CLOUD_PLATFORM_GROUP = "1120200";
    static final String CLOUD_PLATFORM_NAME = "1120201";
    static final String CLOUD_PLATFORM_VENDOR = "1120203";
    static final String CLOUD_PLATFORM_DOMESTIC = "1120205";
    private static final String OTHER_NAME = "其他";
    private static final String NONE_VALUE = "无";
    private static final String YES = "是";

    /** 产品名称字段 → 同一实例里的“是否国产”字段。 */
    private static final Map<String, String> DOMESTIC_FLAG_CODES = Map.of(
        OS_CODE, "1060411", DB_CODE, "1060412", MIDDLEWARE_CODE, "1060413",
        CPU_CODE, "1060414", SERVER_CODE, "1060416");

    private static final Map<String, Target> TARGETS = targets();
    private static final Map<String, Set<String>> DOMESTIC_NAMES = domesticNames();
    /**
     * 国产云平台服务商（CLOUD_VENDOR 字典标签），2026-12-14 拟定，待用户按字典核对。
     * 匹配时去掉空白并忽略大小写；不在名单里且不是“其他”的服务商算非国产。
     */
    private static final Set<String> DOMESTIC_CLOUD_VENDORS = compactNames(
        "阿里云", "腾讯云", "华为云", "百度智能云", "天翼云", "移动云", "联通云", "京东云", "金山云",
        "UCloud优刻得", "优刻得", "火山引擎", "浪潮云", "紫光云", "青云QingCloud", "中国电子云", "曙光云",
        // 改造前云平台名单（历史名称）
        "阿里巴巴集团", "腾讯", "华为", "百度", "中国电信", "中国移动", "中国联通", "京东科技", "字节跳动");
    /**
     * 国产网络安全产品供应商（NETWORK_SEC_DEVICE_VENDOR 字典标签），2026-12-14 拟定，待用户按字典核对。
     */
    private static final Set<String> DOMESTIC_SECURITY_VENDORS = compactNames(
        "奇安信", "深信服", "天融信", "启明星辰", "绿盟科技", "安恒信息", "360", "三六零", "360数字安全",
        "华为", "新华三", "H3C", "亚信安全", "山石网科", "迪普科技", "网御星云", "长亭科技", "知道创宇",
        "微步在线", "安天", "瑞星", "卫士通", "中孚信息", "美创科技", "观安信息", "默安科技", "悬镜安全",
        "永信至诚", "盛邦安全", "安博通", "信安世纪", "格尔软件", "吉大正元", "数字认证", "三未信安",
        "北信源", "锐捷网络", "中兴通讯", "青藤云安全", "安全狗", "火绒", "腾讯云", "阿里云", "华为云",
        "百度智能云", "天翼云", "移动云", "联通云");

    private final TechRiskSecurityOrgDao securityOrgDao;

    /** 创建基础软硬件供应链国产化指标处理器。 */
    public SecurityOrgDomesticSupplyChainMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "基础软硬件供应链国产化获取指标";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 35;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        return Collections.singleton("SECURITY_ORG");
    }

    /**
     * 统计机构各类基础软硬件中的国产产品或厂商数量；云平台另提供“有效云平台数量”作为国产化率分母。
     *
     * @param context 指标批量取数上下文
     * @return 目标指标的数量原始值
     */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验上下文，并只保留本处理器负责的目标指标和有效机构对象。
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context,
            "模型运行时间范围不能为空");
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TargetMetric> targets = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics()).stream()
            .map(this::resolveTarget)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        if (objects.isEmpty() || targets.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：名称字段和配对的“是否国产”字段一次查询，避免逐机构查询。
        List<String> orgCodes = objects.stream()
            .map(TechRiskMetricHandlerUtils::resolveOrgCode)
            .distinct()
            .collect(Collectors.toList());
        List<String> sourceCodes = targets.stream().map(item -> item.target().sourceCode()).distinct()
            .collect(Collectors.toList());
        List<String> queryCodes = new ArrayList<>(sourceCodes);
        sourceCodes.stream().map(DOMESTIC_FLAG_CODES::get).filter(Objects::nonNull)
            .filter(code -> !queryCodes.contains(code)).forEach(queryCodes::add);
        if (queryCodes.remove(CLOUD_CODE)) {
            queryCodes.addAll(List.of(CLOUD_PLATFORM_NAME, CLOUD_PLATFORM_VENDOR, CLOUD_PLATFORM_DOMESTIC));
        }
        TechRiskTimeRangeVo timeRange = context.getTimeRange();
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows;
        if (timeRange.isLatestReport()) {
            rows = securityOrgDao.selectLatestAnnualValues(orgCodes, queryCodes);
        } else {
            String reportYear = timeRange.getTimePoint() != null
                ? timeRange.getTimePoint() : timeRange.getAnnualReportYear();
            TechRiskMetricHandlerUtils.requireText(reportYear, "基础软硬件供应链报告年度不能为空");
            rows = securityOrgDao.selectValues(orgCodes, reportYear, queryCodes);
        }

        // 第三步：按机构建实例树，逐个产品实例判定国产，再构造数量结果。
        Map<String, SecurityOrgInstanceTree> trees = SecurityOrgInstanceTree.build(rows);
        Map<String, List<String>> detailsByKey = indexRows(rows, trees);
        trees.forEach((orgCode, tree) -> indexClouds(detailsByKey, orgCode, tree));
        List<TechRiskMetricValueVo> results = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String orgCode = TechRiskMetricHandlerUtils.resolveOrgCode(object);
            for (TargetMetric target : targets) {
                List<String> details = detailsByKey.getOrDefault(
                    key(orgCode, target.target()), Collections.emptyList());
                results.add(TechRiskMetricHandlerUtils.value(object.getId(), target.metric(),
                    Integer.toString(details.size()), target.target().kind().description,
                    details));
            }
        }
        return results;
    }

    /** 将目标指标名称和编码映射到表单源字段编码和统计口径。 */
    private static Map<String, Target> targets() {
        Map<String, Target> result = new HashMap<>();
        addTarget(result, OS_CODE, Kind.DOMESTIC, "操作系统产品名称_国产", "1060401_GC_COUNT", "1060401_国产");
        addTarget(result, DB_CODE, Kind.DOMESTIC, "数据库产品名称_国产", "1060403_GC_COUNT", "1060403_国产");
        addTarget(result, MIDDLEWARE_CODE, Kind.DOMESTIC, "中间件产品名称_国产", "1060405_GC_COUNT", "1060405_国产");
        addTarget(result, CPU_CODE, Kind.DOMESTIC, "中央处理器名称_国产", "1060407_GC_COUNT", "1060407_国产");
        addTarget(result, CLOUD_CODE, Kind.DOMESTIC, "云平台厂商_国产", "1060409_GC_COUNT", "1060409_国产");
        addTarget(result, SERVER_CODE, Kind.DOMESTIC, "服务器厂商_国产", "1060410_GC_COUNT", "1060410_国产");
        // 云平台国产化率的分母：填了云平台且不为“无”的系统数（通用计数处理器会把“无”也算进去）。
        addTarget(result, CLOUD_CODE, Kind.VALID_COUNT, "有效云平台数量", "1060409_YX_COUNT", "1060409_有效");
        return Collections.unmodifiableMap(result);
    }

    /** 注册一个目标指标的兼容编码和显示名称。 */
    private static void addTarget(Map<String, Target> result, String sourceCode, Kind kind,
        String metricName, String shortCode, String sourceStyleCode) {
        Target target = new Target(sourceCode, kind);
        result.put(normalize(metricName), target);
        result.put(normalize(shortCode), target);
        result.put(normalize(sourceStyleCode), target);
    }

    /**
     * 初始化暂存的国产产品和厂商名单，后续可替换为字典服务。
     *
     * <p>名单由两部分组成：新版填报字典（《填报数据》“新版填报数据-2026-10-12”页枚举值）中
     * 排在境外产品之前的国产选项，以及改造前历史填报使用的旧名称（保留以兼容历史年报）。
     * 填报值保存的是字典标签，选择“其他”时实际名称保存在备注中，不参与名单匹配，改读配对的“是否国产”。
     * 云平台不在这里，按云平台表 1120200 的服务商判断，见 {@link #isDomesticCloudVendor}。</p>
     */
    private static Map<String, Set<String>> domesticNames() {
        Map<String, Set<String>> result = new LinkedHashMap<>();
        result.put(OS_CODE, names(
            // 新版字典
            "HarmonyOS", "阿里云服务器操作系统", "方德高可信服务器操作系统", "方德桌面操作系统",
            "华为云欧拉操作系统", "凝思安全操作系统欧拉版", "麒麟信安服务器操作系统",
            "腾讯云Linux服务器操作系统", "天翼云CTyunOS系统", "统信服务器操作系统", "统信桌面操作系统",
            "新支点服务器操作系统", "银河麒麟高级服务器操作系统", "银河麒麟桌面操作系统",
            // 历史名称
            "openEuler", "银河麒麟操作系统", "统信 UOS", "中标麒麟", "红旗 Linux", "普华 Linux"));
        result.put(DB_CODE, names(
            // 新版字典
            "阿里云PolarDB数据库管理软件", "阿里云云原生数据仓库AnalyticDB PostgreSQL版软件",
            "达梦数据库管理系统", "大云海山数据库", "工业时序数据库管理系统（TimechoDB）",
            "海盒数据库管理系统（SeaboxSQL）", "海量数据库管理系统G100", "瀚高安全版数据库系统",
            "瀚高数据库管理系统", "华为云DWS数据仓库软件", "金仓分布式HTAP数据库集群软件",
            "金仓数据库管理系统KingbaseES", "南大通用安全数据库管理系统（GBase 8s）",
            "南大通用大规模分布式并行数据库集群系统（GBase 8a MPP Cluster）",
            "南大通用多模多态数据库管理系统（GBase 8c）", "磐维数据库", "平安RASESQL集中式数据库软件",
            "平凯数据库企业版软件", "神通数据库管理系统", "腾讯云分布式数据库TDSQL管理系统",
            "天翼云TeleDB数据库软件", "万里安全数据库软件", "星环分布式数据库软件（Transwarp ArgoDB）",
            "虚谷数据库管理系统", "崖山分布式数据库管理系统", "崖山数据库管理系统", "优炫数据库管理系统",
            "中国银联UPDRDB分布式数据库管理系统", "DolphinDB数据库软件", "GaussDB", "GoldenDB EBASE",
            "GoldenDB Lite数据库", "GoldenDB数据库", "Kingwow（金乌）数据库", "OceanBase数据库软件",
            "PolarDB", "TaurusDB", "TDSQL关系型数据库管理系统软件",
            // 历史名称
            "达梦数据库", "KingbaseES", "openGauss", "OceanBase", "TiDB", "GBase", "神通数据库",
            "人大金仓"));
        result.put(MIDDLEWARE_CODE, names("东方通中间件(TongWeb/TongHTTP)", "金蝶 Apusic", "宝兰德中间件",
            "普元中间件", "中创中间件 InforSuite", "金蝶 MQ / Apusic MQ", "金蝶 MQ", "Apusic MQ",
            "蓝盾中间件"));
        result.put(CPU_CODE, names(
            // 新版字典
            "飞腾信息技术有限公司", "海光信息技术股份有限公司", "海思技术有限公司",
            "龙芯中科技术股份有限公司", "上海兆芯集成电路股份有限公司", "深圳市海思半导体有限公司",
            "无锡先进技术研究院", "中电科申泰信息科技有限公司",
            // 历史名称
            "龙芯中科", "海光信息", "飞腾信息", "兆芯集成", "海思半导体", "申泰科技", "华为", "申威科技"));
        result.put(SERVER_CODE, names(
            // 新版字典
            "华为", "浪潮", "新华三", "中科曙光", "中兴通讯",
            // 历史名称
            "Inspur 浪潮", "新华三 H3C", "Huawei"));
        return Collections.unmodifiableMap(result);
    }

    /** 创建规范化后的名称集合。 */
    private static Set<String> names(String... values) {
        Set<String> result = new HashSet<>();
        for (String value : values) {
            result.add(normalize(value));
        }
        return Collections.unmodifiableSet(result);
    }

    /**
     * 逐行判定国产，按机构和目标索引命中的明细。
     *
     * <p>按行遍历而不是按实例去重，兼容层级改造前同一父级下挂多条同名字段的历史数据；
     * “是否国产”统一从该行所属实例读取，保证名称和标记来自同一个产品子实例。</p>
     */
    private Map<String, List<String>> indexRows(List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        Map<String, SecurityOrgInstanceTree> trees) {
        Map<String, List<String>> result = new HashMap<>();
        if (rows == null) {
            return result;
        }
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
            if (row == null || !TechRiskMetricHandlerUtils.hasText(row.getOrgCode())
                || !TechRiskMetricHandlerUtils.hasText(row.getMetricCode())
                || !TechRiskMetricHandlerUtils.hasText(row.getIndicatorValue())) {
                continue;
            }
            String sourceCode = resolveSourceCode(row.getMetricCode());
            if (sourceCode == null) {
                continue;
            }
            String orgCode = row.getOrgCode().trim();
            String name = row.getIndicatorValue().trim();
            SecurityOrgInstanceTree tree = trees.get(orgCode);
            SecurityOrgInstanceTree.Instance instance = tree == null ? null
                : tree.instance(TechRiskMetricHandlerUtils.hasText(row.getParentId())
                    ? row.getParentId() : SecurityOrgInstanceTree.ROOT_ID);
            String flag = instance == null ? null : instance.value(DOMESTIC_FLAG_CODES.get(sourceCode));
            if (isDomestic(sourceCode, name, flag)) {
                add(result, orgCode, new Target(sourceCode, Kind.DOMESTIC), name);
            }
        }
        return result;
    }

    /** 云平台表 1120200：有效云平台（名称不为“无”）按名称去重，任一实例为国产即算国产。 */
    private void indexClouds(Map<String, List<String>> result, String orgCode, SecurityOrgInstanceTree tree) {
        for (Map.Entry<String, Boolean> cloud : cloudPlatforms(tree).entrySet()) {
            add(result, orgCode, new Target(CLOUD_CODE, Kind.VALID_COUNT), cloud.getKey());
            if (cloud.getValue()) {
                add(result, orgCode, new Target(CLOUD_CODE, Kind.DOMESTIC), cloud.getKey());
            }
        }
    }

    /**
     * 本机构的云平台（1120200 实例）及是否国产，按云平台名称去重，供整体风险情况页复用。
     *
     * @param tree 机构实例树
     * @return 云平台名称 → 是否国产（有序）
     */
    public static Map<String, Boolean> cloudPlatforms(SecurityOrgInstanceTree tree) {
        Map<String, Boolean> clouds = new LinkedHashMap<>();
        for (SecurityOrgInstanceTree.Instance platform : tree.instances(CLOUD_PLATFORM_GROUP)) {
            String name = platform.value(CLOUD_PLATFORM_NAME);
            if (!TechRiskMetricHandlerUtils.hasText(name) || NONE_VALUE.equals(name)) {
                continue;
            }
            boolean domestic = isDomesticCloudVendor(platform.value(CLOUD_PLATFORM_VENDOR),
                platform.value(CLOUD_PLATFORM_DOMESTIC));
            clouds.merge(name, domestic, Boolean::logicalOr);
        }
        return clouds;
    }

    /**
     * 云平台服务商（1120203）是否国产：命中国产云服务商名单即为国产；选“其他”时看 1120205“是否国产”。
     *
     * @param vendor 服务商字典标签
     * @param flag 1120205 取值
     * @return 是否国产
     */
    public static boolean isDomesticCloudVendor(String vendor, String flag) {
        return isDomesticVendor(DOMESTIC_CLOUD_VENDORS, vendor, flag);
    }

    /**
     * 网络安全产品供应商（1120502、1120505 … 1120523）是否国产：命中国产供应商名单即为国产；
     * 选“其他”（或旧数据没填供应商）时看同一实例的“是否国产”（1120525～1120532）。
     *
     * @param vendor 供应商字典标签
     * @param flag 是否国产取值
     * @return 是否国产
     */
    public static boolean isDomesticSecurityVendor(String vendor, String flag) {
        return isDomesticVendor(DOMESTIC_SECURITY_VENDORS, vendor, flag);
    }

    private static boolean isDomesticVendor(Set<String> domesticVendors, String vendor, String flag) {
        String value = vendor == null ? "" : vendor.trim();
        if (!value.isEmpty() && !OTHER_NAME.equals(value)) {
            return domesticVendors.contains(compact(value));
        }
        return YES.equals(flag == null ? null : flag.trim());
    }

    /** 去掉全部空白并转大写，兼容“UCloud 优刻得 / UCloud优刻得”这类写法差异。 */
    private static String compact(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private static Set<String> compactNames(String... values) {
        Set<String> result = new HashSet<>();
        for (String value : values) {
            result.add(compact(value));
        }
        return Collections.unmodifiableSet(result);
    }

    /**
     * 国产认定规则（决策 23、F），供整体风险情况页国产化率统计处理器复用，保证两页口径一致。
     *
     * @param sourceCode 名称字段编码：1060401、1060403、1060405、1060407、1060410（云平台见 {@link #cloudPlatforms}）
     * @param name 产品名称或厂商（字典标签）
     * @param flag 同一子实例里的“是否国产”取值
     * @return 是否国产
     */
    public static boolean isDomesticProduct(String sourceCode, String name, String flag) {
        if (sourceCode == null || name == null || !DOMESTIC_NAMES.containsKey(sourceCode)) {
            return false;
        }
        return isDomestic(sourceCode, name.trim(), flag == null ? null : flag.trim());
    }

    /** 名单优先；“其他”读配对的是否国产。 */
    private static boolean isDomestic(String sourceCode, String name, String flag) {
        if (DOMESTIC_NAMES.get(sourceCode).contains(normalize(name))) {
            return true;
        }
        return OTHER_NAME.equals(name) && YES.equals(flag);
    }

    private void add(Map<String, List<String>> result, String orgCode, Target target, String detail) {
        result.computeIfAbsent(key(orgCode, target), ignored -> new ArrayList<>()).add(detail);
    }

    /** 将基础指标编码或两位明细编码（层级改造前的历史结构）解析为六个名称字段之一。 */
    private String resolveSourceCode(String metricCode) {
        String normalized = metricCode.trim();
        for (String sourceCode : DOMESTIC_NAMES.keySet()) {
            if (sourceCode.equalsIgnoreCase(normalized)
                || (normalized.regionMatches(true, 0, sourceCode, 0, sourceCode.length())
                && normalized.length() == sourceCode.length() + 2)) {
                return sourceCode;
            }
        }
        return null;
    }

    /** 按指标名称或兼容编码解析国产化目标。 */
    private TargetMetric resolveTarget(TechRiskMetric metric) {
        Target target = TARGETS.get(normalize(metric.getMetricName()));
        if (target == null) {
            target = TARGETS.get(normalize(metric.getMetricCode()));
        }
        return target == null ? null : new TargetMetric(metric, target);
    }

    /** 生成机构和目标的稳定索引键。 */
    private String key(String orgCode, Target target) {
        return orgCode + "\u0000" + target.sourceCode() + "\u0000" + target.kind();
    }

    /** 统一名称匹配规则，去除首尾空格并忽略大小写。 */
    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    /** 统计口径。 */
    private enum Kind {
        /** 国产产品或厂商数量。 */
        DOMESTIC("国产产品或厂商数量"),
        /** 有效数量（不含“无”），仅云平台使用。 */
        VALID_COUNT("有效云平台数量（不含“无”）");

        private final String description;

        Kind(String description) {
            this.description = description;
        }
    }

    /** 目标的源字段和统计口径。 */
    private record Target(String sourceCode, Kind kind) {
    }

    /** 目标指标及其源字段口径。 */
    private record TargetMetric(TechRiskMetric metric, Target target) {
    }
}
