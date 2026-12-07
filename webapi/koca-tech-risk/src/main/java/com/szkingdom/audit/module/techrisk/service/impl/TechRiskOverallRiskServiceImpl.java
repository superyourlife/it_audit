/*
 * <p>文件名称: TechRiskOverallRiskServiceImpl.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategory;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskOverallRiskQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOverallRiskMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOverallRiskVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import com.szkingdom.audit.module.techrisk.service.TechRiskOverallRiskService;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsEngine;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 整体风险情况（行业关键指标）服务，方案 B（决策 B1）。
 *
 * <p>跑批时已经把每家机构的统计明细落到 {@code TB_M_TR_RUN_STAT}；成功批次不再变化，因此按“租户 + 批次”
 * 整体加载一次并缓存，之后的筛选（证监局、机构类型、机构，可任意组合）全部在内存里用统计引擎同一套聚合算法重算：
 * 比例 ∑分子 ÷ ∑分母、求和、匹配计数、跨机构去重等，和跑批时的分组结果口径完全一致。</p>
 *
 * <p>角色裁剪同机构风险详情页：证监局锁定本辖区（还能继续按机构类型、机构筛选，决策 B4），
 * 机构账号强制单机构模式且只能看本机构。</p>
 */
@Service("techRiskOverallRiskService")
public class TechRiskOverallRiskServiceImpl implements TechRiskOverallRiskService {
    /** 单机构模式。 */
    public static final String MODE_SINGLE = "SINGLE";
    /** 多机构（当前范围汇总）模式。 */
    public static final String MODE_MULTI = "MULTI";
    /** 详情页展示标记：统计页签里只展示 24 项行业关键指标，中间项和旧指标隐藏（决策 B17）。 */
    private static final String VISIBLE = "1";
    private static final String BOOLEAN_RESULT = "BOOLEAN";
    private static final int CACHE_LIMIT = 16;

    /** 按访问顺序淘汰的批次数据集缓存。 */
    private final Map<String, Dataset> cache = Collections.synchronizedMap(
        new LinkedHashMap<String, Dataset>(CACHE_LIMIT, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Dataset> eldest) {
                return size() > CACHE_LIMIT;
            }
        });

    @Resource
    private TechRiskRunDao runDao;
    @Resource
    private TechRiskObjectCategoryService objectCategoryService;
    @Resource
    private TechRiskConsumerAccessResolver accessResolver;
    @Resource
    private TechRiskStatisticsEngine statisticsEngine;

    /** {@inheritDoc} */
    @Override
    public TechRiskOverallRiskVo query(TechRiskOverallRiskQueryVo vo) {
        // 第一步：可信租户内确认批次存在且已成功，再按服务端认证信息确定可见范围。
        String tenantId = TenantIdHolder.getTenantId();
        Assert.hasText(vo.getBatchId(), "批次主键不能为空");
        TechRiskRunBatch batch = runDao.selectBatch(tenantId, vo.getBatchId());
        Assert.notNull(batch, "批次不存在");
        Assert.isTrue("SUCCESS".equals(batch.getBatchStatus()), "仅成功批次可查看整体风险情况");
        TechRiskConsumerAccessResolver.Access access = accessResolver.resolve();
        Dataset dataset = load(tenantId, batch);

        TechRiskOverallRiskVo result = new TechRiskOverallRiskVo();
        result.setBatchId(vo.getBatchId());
        result.setAccessScope(access.getType());
        result.setLockedCode(access.getCode());
        List<TechRiskModelMetric> visibleMetrics = dataset.visibleMetrics.stream()
            .filter(metric -> access.isSecurityEventVisible() || !"AQSJ_SUM".equalsIgnoreCase(metric.getMetricCode()))
            .collect(Collectors.toList());
        result.setMetricCategories(categories(visibleMetrics));

        // 第二步：先按账号权限确定可见机构，请求参数只能在此集合内继续收窄。
        List<TechRiskInstitutionRiskDetailObjectVo> visible = visibleObjects(dataset, access);
        result.setVisibleObjectCount(visible.size());
        result.setRegions(regions(visible));
        result.setInstitutionTypes(institutionTypes(visible, dataset.categoryIndex));

        if (TechRiskConsumerAccessResolver.ORG.equals(access.getType())) {
            // 机构账号：强制单机构模式，忽略请求方提交的机构、类型和辖区。
            TechRiskInstitutionRiskDetailObjectVo own = visible.get(0);
            result.setInstitutions(Collections.singletonList(own));
            return single(result, dataset, visibleMetrics, own);
        }

        // 第三步：证监局账号的辖区由服务端锁定；机构类型包含全部下级；两者可以同时生效。
        String regionCode = TechRiskConsumerAccessResolver.REGION.equals(access.getType())
            ? access.getCode() : trimToNull(vo.getRegionCode());
        String institutionTypeId = trimToNull(vo.getInstitutionTypeId());
        result.setRegionCode(regionCode);
        result.setInstitutionTypeId(institutionTypeId);
        Set<String> typeIds = institutionTypeId == null ? null : descendants(institutionTypeId, dataset.categoryIndex);
        List<TechRiskInstitutionRiskDetailObjectVo> scope = visible.stream()
            .filter(object -> regionCode == null || regionCode.equals(object.getRegionCode()))
            .filter(object -> typeIds == null || typeIds.contains(object.getInstitutionTypeId()))
            .collect(Collectors.toList());
        result.setInstitutions(scope);

        // 第四步：指定机构时进入单机构模式（机构须在账号可见范围内），否则对当前范围重算。
        String runObjectId = trimToNull(vo.getRunObjectId());
        if (runObjectId != null) {
            TechRiskInstitutionRiskDetailObjectVo selected = visible.stream()
                .filter(object -> runObjectId.equals(object.getRunObjectId())).findFirst().orElse(null);
            Assert.notNull(selected, "机构不存在或超出当前账号数据权限范围");
            return single(result, dataset, visibleMetrics, selected);
        }
        result.setMode(MODE_MULTI);
        result.setScopeObjectCount(scope.size());
        result.setMetrics(calculate(dataset, visibleMetrics, scope, "SCOPE", "SCOPE", "当前范围", false));
        return result;
    }

    /** 单机构模式：同一套聚合算法作用在一家机构上（ORG 口径）。 */
    private TechRiskOverallRiskVo single(TechRiskOverallRiskVo result, Dataset dataset,
        List<TechRiskModelMetric> visibleMetrics, TechRiskInstitutionRiskDetailObjectVo selected) {
        result.setMode(MODE_SINGLE);
        result.setRunObjectId(selected.getRunObjectId());
        result.setSelectedObject(selected);
        result.setScopeObjectCount(1);
        result.setMetrics(calculate(dataset, visibleMetrics, Collections.singletonList(selected), "ORG",
            selected.getObjectCode(), selected.getObjectName(), true));
        return result;
    }

    /** 对一组机构重算全部统计指标，只输出详情页展示的指标行。 */
    private List<TechRiskOverallRiskMetricVo> calculate(Dataset dataset, List<TechRiskModelMetric> visibleMetrics,
        List<TechRiskInstitutionRiskDetailObjectVo> objects, String scopeType, String scopeCode,
        String scopeName, boolean single) {
        List<TechRiskRunStat> details = new ArrayList<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            details.addAll(dataset.statsByObject.getOrDefault(object.getRunObjectId(), Collections.emptyList()));
        }
        Map<String, TechRiskRunStatResult> results = new HashMap<>();
        for (TechRiskRunStatResult item : statisticsEngine.calculateScope(dataset.metrics, details, scopeType,
            scopeCode, scopeName)) {
            results.put(item.getModelMetricId(), item);
        }
        Map<String, List<TechRiskRunStat>> detailsByMetric = details.stream()
            .filter(item -> item.getModelMetricId() != null)
            .collect(Collectors.groupingBy(TechRiskRunStat::getModelMetricId));
        List<TechRiskOverallRiskMetricVo> rows = new ArrayList<>();
        for (TechRiskModelMetric metric : visibleMetrics) {
            TechRiskOverallRiskMetricVo row = metadata(metric);
            List<TechRiskRunStat> metricDetails = detailsByMetric.getOrDefault(metric.getId(), Collections.emptyList());
            row.setValidCount((int) metricDetails.stream().filter(TechRiskRunStat::isSuccess).count());
            row.setEmptyCount((int) metricDetails.stream().filter(TechRiskRunStat::isEmptyValue).count());
            row.setFailedCount((int) metricDetails.stream().filter(TechRiskRunStat::isFailed).count());
            TechRiskRunStatResult result = results.get(metric.getId());
            if (result != null) {
                row.setResultValue(result.getResultValue());
                row.setNumeratorValue(result.getNumeratorValue());
                row.setDenominatorValue(result.getDenominatorValue());
                row.setResultStatus(result.getResultStatus());
                row.setErrorMessage(result.getErrorMessage());
            }
            if (single) {
                applySingle(row, metricDetails);
            }
            rows.add(row);
        }
        return rows;
    }

    /** 单机构：空值 / 失败给出本机构自己的原因；结果类型为 BOOLEAN 时给出“是 / 否”（决策 B3）。 */
    private void applySingle(TechRiskOverallRiskMetricVo row, List<TechRiskRunStat> metricDetails) {
        TechRiskRunStat own = metricDetails.isEmpty() ? null : metricDetails.get(0);
        if (own != null && !own.isSuccess() && StringUtils.hasText(own.getErrorMessage())) {
            row.setErrorMessage(own.getErrorMessage());
        }
        if (!BOOLEAN_RESULT.equals(row.getResultType()) || own == null || !own.isSuccess()) {
            return;
        }
        boolean yes;
        if ("1".equals(own.getMatchedFlag()) || "0".equals(own.getMatchedFlag())) {
            yes = "1".equals(own.getMatchedFlag());
        } else if (own.getNumeratorValue() != null) {
            yes = own.getNumeratorValue().compareTo(BigDecimal.ZERO) > 0;
        } else {
            yes = own.getNumericValue() != null && own.getNumericValue().compareTo(BigDecimal.ZERO) > 0;
        }
        row.setFlagValue(yes ? "是" : "否");
    }

    /** 指标行元数据，全部取模型版本快照（历史批次不受主档后续修改影响）。 */
    private TechRiskOverallRiskMetricVo metadata(TechRiskModelMetric metric) {
        TechRiskOverallRiskMetricVo row = new TechRiskOverallRiskMetricVo();
        row.setModelMetricId(metric.getId());
        row.setMetricCode(metric.getMetricCode());
        row.setMetricName(metric.getMetricName());
        row.setCategoryName(metric.getCategoryName());
        row.setCategorySortNo(metric.getCategorySortNo());
        row.setSortNo(metric.getStatSortNo() == null ? metric.getSortNo() : metric.getStatSortNo());
        row.setMetricDesc(metric.getMetricDesc());
        row.setCalcDesc(metric.getCalcDesc());
        row.setComplianceRequirement(metric.getComplianceRequirement());
        row.setDisplayUnit(metric.getDisplayUnit());
        row.setDecimalScale(metric.getDecimalScale());
        row.setAggregationType(metric.getStatAggType());
        row.setResultType(metric.getResultType());
        return row;
    }

    /** 按账号权限裁剪机构；证监局按辖区、机构账号按本机构编码。 */
    private List<TechRiskInstitutionRiskDetailObjectVo> visibleObjects(Dataset dataset,
        TechRiskConsumerAccessResolver.Access access) {
        List<TechRiskInstitutionRiskDetailObjectVo> objects = dataset.objects;
        if (TechRiskConsumerAccessResolver.REGION.equals(access.getType())) {
            return objects.stream().filter(object -> access.getCode().equals(object.getRegionCode()))
                .collect(Collectors.toList());
        }
        if (TechRiskConsumerAccessResolver.ORG.equals(access.getType())) {
            List<TechRiskInstitutionRiskDetailObjectVo> own = objects.stream()
                .filter(object -> access.getCode().equals(object.getObjectCode())).collect(Collectors.toList());
            Assert.notEmpty(own, "当前批次不包含本机构的统计结果");
            return own.subList(0, 1);
        }
        return objects;
    }

    /** 统计大类选项：按指标顺序（分类排序号）去重。 */
    private List<String> categories(List<TechRiskModelMetric> metrics) {
        Set<String> names = new LinkedHashSet<>();
        for (TechRiskModelMetric metric : metrics) {
            if (StringUtils.hasText(metric.getCategoryName())) {
                names.add(metric.getCategoryName());
            }
        }
        return new ArrayList<>(names);
    }

    /** 证监局选项：仅包含可见机构实际出现的辖区，按名称排序。 */
    private List<TechRiskInstitutionRiskDetailOptionVo> regions(List<TechRiskInstitutionRiskDetailObjectVo> objects) {
        Map<String, String> regions = new HashMap<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            if (StringUtils.hasText(object.getRegionCode())) {
                regions.putIfAbsent(object.getRegionCode(),
                    StringUtils.hasText(object.getRegionName()) ? object.getRegionName() : object.getRegionCode());
            }
        }
        Comparator<Map.Entry<String, String>> byName = Map.Entry.comparingByValue();
        return regions.entrySet().stream()
            .sorted(byName.thenComparing(Map.Entry::getKey))
            .map(entry -> TechRiskInstitutionRiskDetailOptionVo.of(entry.getKey(), entry.getValue(), null))
            .collect(Collectors.toList());
    }

    /** 机构类型选项：可见机构实际使用的类型及其全部上级，深度优先输出（同机构风险详情页）。 */
    private List<TechRiskInstitutionRiskDetailOptionVo> institutionTypes(
        List<TechRiskInstitutionRiskDetailObjectVo> objects, Map<String, TechRiskObjectCategory> categoryIndex) {
        Map<String, TechRiskInstitutionRiskDetailOptionVo> options = new LinkedHashMap<>();
        Map<String, String> fallbackNames = new LinkedHashMap<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            String typeId = object.getInstitutionTypeId();
            if (!StringUtils.hasText(typeId)) {
                continue;
            }
            if (!categoryIndex.containsKey(typeId)) {
                fallbackNames.putIfAbsent(typeId, object.getInstitutionTypeName());
                continue;
            }
            Set<String> guard = new HashSet<>();
            String current = typeId;
            while (current != null && categoryIndex.containsKey(current) && guard.add(current)) {
                TechRiskObjectCategory category = categoryIndex.get(current);
                String parentId = category.getParentId() != null && categoryIndex.containsKey(category.getParentId())
                    ? category.getParentId() : null;
                options.putIfAbsent(current,
                    TechRiskInstitutionRiskDetailOptionVo.of(current, category.getCategoryName(), parentId));
                current = parentId;
            }
        }
        Comparator<TechRiskInstitutionRiskDetailOptionVo> order = Comparator
            .comparingInt((TechRiskInstitutionRiskDetailOptionVo option) -> sortNo(categoryIndex.get(option.getId())))
            .thenComparing(TechRiskInstitutionRiskDetailOptionVo::getName, Comparator.nullsLast(String::compareTo));
        Map<String, List<TechRiskInstitutionRiskDetailOptionVo>> children = new HashMap<>();
        for (TechRiskInstitutionRiskDetailOptionVo option : options.values()) {
            children.computeIfAbsent(option.getParentId() == null ? "" : option.getParentId(),
                ignored -> new ArrayList<>()).add(option);
        }
        List<TechRiskInstitutionRiskDetailOptionVo> ordered = new ArrayList<>();
        appendTree("", children, order, ordered);
        fallbackNames.forEach((id, name) -> ordered.add(TechRiskInstitutionRiskDetailOptionVo.of(id,
            StringUtils.hasText(name) ? name : id, null)));
        return ordered;
    }

    private void appendTree(String parentId, Map<String, List<TechRiskInstitutionRiskDetailOptionVo>> children,
        Comparator<TechRiskInstitutionRiskDetailOptionVo> order, List<TechRiskInstitutionRiskDetailOptionVo> target) {
        List<TechRiskInstitutionRiskDetailOptionVo> level = children.getOrDefault(parentId, Collections.emptyList());
        level.sort(order);
        for (TechRiskInstitutionRiskDetailOptionVo option : level) {
            target.add(option);
            appendTree(option.getId(), children, order, target);
        }
    }

    /** 选中类型及其全部下级类型主键。 */
    private Set<String> descendants(String typeId, Map<String, TechRiskObjectCategory> categoryIndex) {
        Set<String> result = new HashSet<>();
        result.add(typeId);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (TechRiskObjectCategory category : categoryIndex.values()) {
                if (category.getParentId() != null && result.contains(category.getParentId())
                    && result.add(category.getId())) {
                    changed = true;
                }
            }
        }
        return result;
    }

    /** 读取或构建批次数据集。 */
    private Dataset load(String tenantId, TechRiskRunBatch batch) {
        String key = tenantId + "|" + batch.getId();
        Dataset cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        // 并发首次访问时可能重复构建一次，结果相同，不加全局锁以免阻塞其他批次。
        String domainId = runDao.selectBatchDomainId(tenantId, batch.getId());
        Assert.hasText(domainId, "批次所属领域不存在");
        Map<String, TechRiskObjectCategory> categoryIndex = new LinkedHashMap<>();
        List<TechRiskObjectCategoryVo> categories = objectCategoryService.queryAllByDomain(domainId);
        if (categories != null) {
            for (TechRiskObjectCategory category : categories) {
                if (category != null && category.getId() != null) {
                    categoryIndex.put(category.getId(), category);
                }
            }
        }
        List<TechRiskModelMetric> metrics = runDao.selectOverallMetrics(tenantId, batch.getId());
        List<TechRiskRunStat> stats = runDao.selectOverallStats(tenantId, batch.getId());
        Assert.isTrue(stats != null && !stats.isEmpty(), "该批次没有统计明细（统计状态："
            + (batch.getStatisticsStatus() == null ? "未知" : batch.getStatisticsStatus())
            + "），可能统计执行失败或模型未配置统计指标");
        Map<String, List<TechRiskRunStat>> statsByObject = new HashMap<>();
        for (TechRiskRunStat stat : stats) {
            stat.restoreDistinctValues();
            statsByObject.computeIfAbsent(stat.getRunObjectId(), ignored -> new ArrayList<>()).add(stat);
        }
        List<TechRiskInstitutionRiskDetailObjectVo> objects = runDao.selectOverallObjects(tenantId, batch.getId());
        Map<String, String> paths = new HashMap<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            String path = path(object.getInstitutionTypeId(), categoryIndex, paths);
            if (path != null) {
                object.setInstitutionTypeName(path);
            }
        }
        List<TechRiskModelMetric> visibleMetrics = metrics.stream()
            .filter(metric -> VISIBLE.equals(metric.getDetailVisible())).collect(Collectors.toList());
        Dataset dataset = new Dataset(objects, metrics, visibleMetrics, statsByObject, categoryIndex);
        cache.put(key, dataset);
        return dataset;
    }

    /** 沿父级链生成分类完整路径（如“证券公司 / 综合类”），防循环。 */
    private String path(String categoryId, Map<String, TechRiskObjectCategory> categoryIndex,
        Map<String, String> cachePaths) {
        if (categoryId == null || !categoryIndex.containsKey(categoryId)) {
            return null;
        }
        String known = cachePaths.get(categoryId);
        if (known != null) {
            return known;
        }
        List<String> names = new ArrayList<>();
        Set<String> guard = new HashSet<>();
        String current = categoryId;
        while (current != null && categoryIndex.containsKey(current) && guard.add(current)) {
            TechRiskObjectCategory category = categoryIndex.get(current);
            names.add(0, category.getCategoryName());
            current = category.getParentId();
        }
        String path = names.stream().filter(Objects::nonNull).collect(Collectors.joining(" / "));
        cachePaths.put(categoryId, path);
        return path;
    }

    private static int sortNo(TechRiskObjectCategory category) {
        return category == null || category.getSortNo() == null ? Integer.MAX_VALUE : category.getSortNo();
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /** 批次数据集：机构快照、全部统计指标快照（含公式依赖）、展示指标、按机构分组的统计明细。 */
    private static final class Dataset {
        private final List<TechRiskInstitutionRiskDetailObjectVo> objects;
        private final List<TechRiskModelMetric> metrics;
        private final List<TechRiskModelMetric> visibleMetrics;
        private final Map<String, List<TechRiskRunStat>> statsByObject;
        private final Map<String, TechRiskObjectCategory> categoryIndex;

        private Dataset(List<TechRiskInstitutionRiskDetailObjectVo> objects, List<TechRiskModelMetric> metrics,
            List<TechRiskModelMetric> visibleMetrics, Map<String, List<TechRiskRunStat>> statsByObject,
            Map<String, TechRiskObjectCategory> categoryIndex) {
            this.objects = objects;
            this.metrics = metrics;
            this.visibleMetrics = visibleMetrics;
            this.statsByObject = statsByObject;
            this.categoryIndex = categoryIndex;
        }
    }
}
