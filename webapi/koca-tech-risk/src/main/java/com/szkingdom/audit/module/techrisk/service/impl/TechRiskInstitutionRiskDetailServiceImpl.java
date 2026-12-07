/*
 * <p>文件名称: TechRiskInstitutionRiskDetailServiceImpl.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskInstitutionRiskDetailDataset;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategory;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskDetailQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskInstitutionRiskDetailService;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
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
 * 机构风险详情服务。
 * <p>
 * 成功批次的跑分结果不再变化，因此按“租户 + 批次”整体加载一次原始值并缓存，
 * 之后的筛选（统计大类、机构类型、证监局、机构）全部在内存中完成，避免每次切换筛选都回表。
 * 单机构：本机构值 + 全行业百分位；多机构：只用当前范围内机构重新计算五数、分箱、是/否和枚举计数。
 * </p>
 */
@Service("techRiskInstitutionRiskDetailService")
public class TechRiskInstitutionRiskDetailServiceImpl implements TechRiskInstitutionRiskDetailService {
    /** 缓存的批次数量上限；单批次约 200 机构 × 60 指标，内存占用很小。 */
    private static final int CACHE_LIMIT = 16;

    /** 按访问顺序淘汰的批次数据集缓存。 */
    private final Map<String, CachedBatch> cache = Collections.synchronizedMap(
        new LinkedHashMap<String, CachedBatch>(CACHE_LIMIT, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CachedBatch> eldest) {
                return size() > CACHE_LIMIT;
            }
        });

    @Resource
    private TechRiskRunDao runDao;
    @Resource
    private TechRiskObjectCategoryService objectCategoryService;
    @Resource
    private TechRiskConsumerAccessResolver accessResolver;

    /** {@inheritDoc} */
    @Override
    public TechRiskInstitutionRiskDetailVo query(TechRiskInstitutionRiskDetailQueryVo vo) {
        // 第一步：可信租户内确认批次存在且已成功，再按服务端认证信息确定可见范围。
        String tenantId = TenantIdHolder.getTenantId();
//        Assert.hasText(tenantId, "租户不存在");
        Assert.hasText(vo.getBatchId(), "批次主键不能为空");
        TechRiskRunBatch batch = runDao.selectBatch(tenantId, vo.getBatchId());
        Assert.notNull(batch, "批次不存在");
        Assert.isTrue("SUCCESS".equals(batch.getBatchStatus()), "仅成功批次可查看机构风险详情");
        TechRiskConsumerAccessResolver.Access access = accessResolver.resolve();
        CachedBatch cached = load(tenantId, vo.getBatchId());
        TechRiskInstitutionRiskDetailDataset dataset = cached.dataset;

        TechRiskInstitutionRiskDetailVo result = new TechRiskInstitutionRiskDetailVo();
        result.setBatchId(vo.getBatchId());
        result.setAccessScope(access.getType());
        result.setLockedCode(access.getCode());
        result.setIndustryObjectCount(dataset.getObjects().size());

        // 第二步：统计大类；空值表示全部大类，非法值直接拒绝。
        List<String> categories = categories(dataset.getMetrics());
        result.setMetricCategories(categories);
        String metricCategory = trimToNull(vo.getMetricCategory());
        Assert.isTrue(metricCategory == null || categories.contains(metricCategory), "统计大类不存在");
        result.setMetricCategory(metricCategory);
        List<TechRiskInstitutionRiskDetailMetricVo> metrics = dataset.getMetrics().stream()
            .filter(metric -> metricCategory == null || metricCategory.equals(metric.getParentCategoryName()))
            .collect(Collectors.toList());

        // 第三步：先按账号权限确定可见机构集合，请求参数只能在此集合内继续收窄。
        List<TechRiskInstitutionRiskDetailObjectVo> visible = visibleObjects(dataset, access);
        result.setRegions(regions(visible));
        result.setInstitutionTypes(institutionTypes(visible, cached.categoryIndex));

        if (TechRiskConsumerAccessResolver.ORG.equals(access.getType())) {
            // 机构账号：强制单机构模式且只能查看本机构，忽略请求方提交的机构、类型和辖区。
            TechRiskInstitutionRiskDetailObjectVo own = visible.get(0);
            result.setInstitutions(Collections.singletonList(own));
            single(result, dataset, own, metrics);
            // 决策28：机构账号看是否型指标只显示本机构的值，不返回全行业是/否家数（有效样本数保留）。
            result.getMetrics().forEach(metric -> {
                metric.setYesCount(null);
                metric.setNoCount(null);
            });
            return result;
        }

        String regionCode = TechRiskConsumerAccessResolver.REGION.equals(access.getType())
            ? access.getCode() : trimToNull(vo.getRegionCode());
        String institutionTypeId = trimToNull(vo.getInstitutionTypeId());
        result.setRegionCode(regionCode);
        result.setInstitutionTypeId(institutionTypeId);
        Set<String> typeIds = institutionTypeId == null ? null
            : descendants(institutionTypeId, cached.categoryIndex);
        List<TechRiskInstitutionRiskDetailObjectVo> scope = visible.stream()
            .filter(object -> regionCode == null || regionCode.equals(object.getRegionCode()))
            .filter(object -> typeIds == null || typeIds.contains(object.getInstitutionTypeId()))
            .collect(Collectors.toList());
        result.setInstitutions(scope);

        // 第四步：指定机构时进入单机构模式（机构须在账号可见范围内），否则对当前范围做多机构统计。
        String runObjectId = trimToNull(vo.getRunObjectId());
        if (runObjectId != null) {
            TechRiskInstitutionRiskDetailObjectVo selected = visible.stream()
                .filter(object -> runObjectId.equals(object.getRunObjectId())).findFirst().orElse(null);
            Assert.notNull(selected, "机构不存在或超出当前账号数据权限范围");
            return single(result, dataset, selected, metrics);
        }
        result.setMode(TechRiskInstitutionRiskDetailDataset.MODE_MULTI);
        result.setScopeObjectCount(scope.size());
        result.setMetrics(dataset.calculateMulti(scope.stream()
            .map(TechRiskInstitutionRiskDetailObjectVo::getRunObjectId).collect(Collectors.toList()), metrics));
        return result;
    }

    /** 填充单机构模式结果。 */
    private TechRiskInstitutionRiskDetailVo single(TechRiskInstitutionRiskDetailVo result,
        TechRiskInstitutionRiskDetailDataset dataset, TechRiskInstitutionRiskDetailObjectVo selected,
        List<TechRiskInstitutionRiskDetailMetricVo> metrics) {
        result.setMode(TechRiskInstitutionRiskDetailDataset.MODE_SINGLE);
        result.setRunObjectId(selected.getRunObjectId());
        result.setSelectedObject(selected);
        result.setScopeObjectCount(1);
        result.setMetrics(dataset.calculateSingle(selected.getRunObjectId(), metrics));
        return result;
    }

    /** 按账号权限裁剪机构；证监局按辖区、机构账号按本机构编码。 */
    private List<TechRiskInstitutionRiskDetailObjectVo> visibleObjects(TechRiskInstitutionRiskDetailDataset dataset,
        TechRiskConsumerAccessResolver.Access access) {
        List<TechRiskInstitutionRiskDetailObjectVo> objects = dataset.getObjects();
        if (TechRiskConsumerAccessResolver.REGION.equals(access.getType())) {
            return objects.stream().filter(object -> access.getCode().equals(object.getRegionCode()))
                .collect(Collectors.toList());
        }
        if (TechRiskConsumerAccessResolver.ORG.equals(access.getType())) {
            List<TechRiskInstitutionRiskDetailObjectVo> own = objects.stream()
                .filter(object -> access.getCode().equals(object.getObjectCode())).collect(Collectors.toList());
            Assert.notEmpty(own, "当前批次不包含本机构的评估结果");
            return own.subList(0, 1);
        }
        return objects;
    }

    /** 统计大类选项：按指标顺序（父分类排序号）去重。 */
    private List<String> categories(List<TechRiskInstitutionRiskDetailMetricVo> metrics) {
        Set<String> names = new LinkedHashSet<>();
        for (TechRiskInstitutionRiskDetailMetricVo metric : metrics) {
            if (StringUtils.hasText(metric.getParentCategoryName())) {
                names.add(metric.getParentCategoryName());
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

    /**
     * 机构类型选项：可见机构实际使用的类型及其全部上级，组成一棵树（parentId 指向上级）。
     * 分类已失效时退化为快照名称的根节点。
     */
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
        // 深度优先输出：同级按分类排序号、再按名称，保证前端树稳定且父节点总在子节点之前。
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

    /** 按层级深度优先追加机构类型选项。 */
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
    private CachedBatch load(String tenantId, String batchId) {
        String key = tenantId + "|" + batchId;
        CachedBatch cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        // 并发首次访问时可能重复构建一次，结果相同，不加全局锁以免阻塞其他批次。
        String domainId = runDao.selectBatchDomainId(tenantId, batchId);
        Assert.hasText(domainId, "批次所属领域不存在");
        List<TechRiskObjectCategoryVo> categories = objectCategoryService.queryAllByDomain(domainId);
        Map<String, TechRiskObjectCategory> categoryIndex = new LinkedHashMap<>();
        if (categories != null) {
            for (TechRiskObjectCategory category : categories) {
                if (category != null && category.getId() != null) {
                    categoryIndex.put(category.getId(), category);
                }
            }
        }
        List<TechRiskInstitutionRiskDetailObjectVo> objects = runDao.selectDetailObjects(tenantId, batchId);
        // 机构类型展示名称统一为完整路径（如“证券公司 / 综合类”），与机构风险矩阵口径一致。
        Map<String, String> paths = new HashMap<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            String path = path(object.getInstitutionTypeId(), categoryIndex, paths);
            if (path != null) {
                object.setInstitutionTypeName(path);
            }
        }
        TechRiskInstitutionRiskDetailDataset dataset = TechRiskInstitutionRiskDetailDataset.build(
            runDao.selectDetailMetrics(tenantId, batchId), objects, runDao.selectDetailValues(tenantId, batchId));
        cached = new CachedBatch(dataset, categoryIndex);
        cache.put(key, cached);
        return cached;
    }

    /** 沿父级链生成分类完整路径，防循环。 */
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

    /** 分类排序号，缺失时排在最后。 */
    private static int sortNo(TechRiskObjectCategory category) {
        return category == null || category.getSortNo() == null ? Integer.MAX_VALUE : category.getSortNo();
    }

    /** 去除首尾空白，空串归一为 null。 */
    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /** 缓存项：数据集 + 领域分类索引。 */
    private static final class CachedBatch {
        private final TechRiskInstitutionRiskDetailDataset dataset;
        private final Map<String, TechRiskObjectCategory> categoryIndex;

        /** 创建缓存项。 */
        private CachedBatch(TechRiskInstitutionRiskDetailDataset dataset,
            Map<String, TechRiskObjectCategory> categoryIndex) {
            this.dataset = dataset;
            this.categoryIndex = categoryIndex;
        }
    }
}
