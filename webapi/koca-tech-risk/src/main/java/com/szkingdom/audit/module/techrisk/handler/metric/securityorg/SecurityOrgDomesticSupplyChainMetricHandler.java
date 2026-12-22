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
     * 国产云平台服务商：CLOUD_VENDOR 字典（《填报数据 (6)》1120203 枚举值）中排在境外厂商（AWS 起）之前的选项，
     * 2026-12-14 按用户提供的字典整理。匹配时去掉空白并忽略大小写；境外厂商不在名单里，选“其他”读 1120205。
     */
    private static final Set<String> DOMESTIC_CLOUD_VENDORS = compactNames(
        "上证云", "深证云", "阿里云", "百度智能云", "华为云", "火山引擎", "金山云", "京东云", "联通云", "腾讯云", "天翼云", "移动云", "UCloud");
    /**
     * 国产网络安全产品供应商：NETWORK_SEC_DEVICE_VENDOR 字典（《填报数据 (6)》1120502 等 8 个供应商字段共用的
     * 436 项枚举值）中排在境外厂商（Abnormal Security 起）之前的 284 项，2026-12-14 按用户提供的字典整理。
     * 境外厂商 151 项不在名单里；选“其他”读同一产品的“是否国产”。
     */
    private static final Set<String> DOMESTIC_SECURITY_VENDORS = compactNames(
        "360", "Cellopoint", "coremail", "阿里巴巴", "阿里云", "艾科网信", "爱加密", "安百科技", "安博通", "安达亚科技", "安帝科技",
        "安恒信息", "安华金和", "安几科技", "安络科技", "安普诺", "安全玻璃盒", "安胜华信", "安胜网络", "安势信息", "安天", "安芯网盾", "安易科技", "安在软件",
        "昂楷科技", "傲盾", "奥联", "百度安全", "梆梆安全", "保旺达", "北方实验室", "北信源", "比瓴科技", "边界无限", "博智安全", "创安恒宇", "从云科技",
        "大拙信息", "德迅安全", "迪瞰科技", "迪普科技", "缔安科技", "电信安全", "顶象", "鼎夏智能", "东方通", "东进技术", "东软", "斗象科技", "方向标",
        "飞驰云联", "飞天诚信", "格尔软件", "谷安天下", "固信软件", "观安信息", "观成科技", "观初科技", "国城科技", "国科云", "国舜科技", "国泰网信",
        "国投智能", "国旭网络", "海泰方圆", "海峡信息", "海云安", "汉邦京泰", "汉华信安", "航天壹进制", "和利时", "恒安嘉新", "恒正鑫科技", "鸿渐科技",
        "鸿数科技", "互普科技", "华境安全", "华清信安", "华顺信安", "华为", "华为云", "华易数安", "华云安", "灰度科技", "惠而特", "慧天云海", "霍因科技",
        "吉大正元", "极盾科技", "几维安全", "嘉诚信息", "简网科技", "江民新科", "江南天安", "江南信安", "匠数科技", "捷普", "捷兴信源", "锦行科技", "经纬信安",
        "精容数安", "竞远安全", "九州信泰", "九州云腾", "久安世纪", "聚丁科技", "聚铭网络", "君立华域", "开源网安", "靠谱邮件", "科来", "科力锐科技",
        "科能腾达", "酷德啄木鸟", "快快网络", "快快云安全", "兰云科技", "浪潮云", "棱镜七彩", "联成科技", "联软科技", "联通数科", "炼石网络", "猎鹰安全",
        "零零信安", "六方云", "漏洞银行", "珞安科技", "绿盟科技", "蚂蚁数科", "美创科技", "美团", "敏捷科技", "明朝万达", "魔方安全", "墨云科技", "默安科技",
        "南北科技", "南凌科技", "宁盾", "派拉软件", "鹏信科技", "齐安科技", "齐治科技", "奇安信", "奇安星城", "奇盾信息", "启明星辰", "乾冠安全", "青藤云安全",
        "全知科技", "日志易", "戎磐网络", "融汇画方", "瑞和云图", "瑞数信息", "瑞星", "睿安致远", "塞讯信息", "赛宁网安", "三未信安", "山石网科", "闪捷信息",
        "上讯信息", "尚思卓越", "哨云科技", "摄星科技", "申石软件", "深思数盾", "深信达", "深信服", "深圳", "深圳ca", "神州数码", "神州泰岳", "圣博润",
        "盛邦安全", "时代亿信", "矢安科技", "世安智慧", "世平信息", "守内安", "数安行", "数存科技", "数盾科技", "数美科技", "数默科技", "数篷科技", "数字认证",
        "烁博信息", "思福迪", "思客云", "思维世纪", "四叶草安全", "碳泽信息", "腾讯", "腾讯云", "螣龙科技", "天防安全", "天际友盟", "天空卫士", "天宽科技",
        "天磊卫士", "天融信", "天威诚信", "天帷信息", "通付盾", "万里红", "万物安全", "万雍科技", "网际思安", "网宿安全", "网藤科技", "网易易盾", "威努特",
        "微步在线", "卫达信息", "卫道信息", "卫士通", "未岚科技", "文盾信息", "问顶", "雾见安全", "雾帜智能", "喜数科技", "小盾安全", "小佑科技", "孝道科技",
        "芯盾时代", "新华三", "信安世纪", "信刻", "悬镜安全", "雪诺科技", "亚信安全", "亚洲诚信", "亿格云", "亿赛通", "亿信华辰", "易安联", "溢信科技",
        "英方软件", "盈高科技", "瀛云科技", "永信至诚", "御安信息", "原点数安", "远江盛邦", "远望信息", "云盾智慧", "云集至", "云科安信", "云起无垠",
        "云天安全", "云弈科技", "云智信安", "长亭科技", "丈八网安", "兆日科技", "正中信息", "知道创宇", "指掌易", "志翔科技", "秩简科技", "智恒网安",
        "中创软件", "中孚信息", "中国电信", "中国联通", "中国通服", "中国移动", "中科华赛", "中科锐眼", "中科天齐", "中科网威", "中企通信", "中新赛克",
        "中新网安", "中信网安", "中移互联网", "中宇万通", "众智维科技", "竹云", "卓望数码");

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
            // 字典里排在境外厂商之间，2026-12-22 用户确认算国产
            "Lenovo",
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
