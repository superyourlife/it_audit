/*
 * <p>文件名称: TechRiskInstitutionTypePaths.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionTypeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMatrixRowVo;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** 根据对象分类层级解析机构类型完整展示路径。 */
public final class TechRiskInstitutionTypePaths {
    private static final String PATH_SEPARATOR = " / ";

    /** 工具类不允许实例化。 */
    private TechRiskInstitutionTypePaths() {
    }

    /**
     * 反查对象分类并补齐机构类型选择项和矩阵行的完整路径。
     *
     * @param categories 批次所属领域的全部对象分类
     * @param institutionTypes 批次实际使用的机构类型选择项
     * @param rows 当前页机构风险矩阵行
     */
    public static void resolve(List<? extends TechRiskObjectCategory> categories,
        List<TechRiskInstitutionTypeVo> institutionTypes, List<TechRiskMatrixRowVo> rows) {
        // 第一步：一次建立分类索引和路径缓存，避免逐机构反复遍历分类集合。
        Map<String, TechRiskObjectCategory> categoryIndex = new HashMap<>();
        if (categories != null) {
            for (TechRiskObjectCategory category : categories) {
                if (category != null && category.getId() != null) {
                    categoryIndex.put(category.getId(), category);
                }
            }
        }
        Map<String, String> pathCache = new HashMap<>();
        // 第二步：仅在分类可追溯时覆盖快照名称，分类缺失时保留历史降级值。
        applyPaths(institutionTypes, TechRiskInstitutionTypeVo::getId,
            TechRiskInstitutionTypeVo::setName, categoryIndex, pathCache);
        applyPaths(rows, TechRiskMatrixRowVo::getInstitutionTypeId,
            TechRiskMatrixRowVo::setInstitutionTypeName, categoryIndex, pathCache);
    }

    /**
     * 将解析出的路径应用到指定展示对象。
     *
     * @param items 待补齐展示名称的数据
     * @param idGetter 分类主键读取器
     * @param nameSetter 展示名称写入器
     * @param categoryIndex 分类索引
     * @param pathCache 已解析路径缓存
     * @param <T> 展示对象类型
     */
    private static <T> void applyPaths(List<T> items,
        Function<T, String> idGetter, BiConsumer<T, String> nameSetter,
        Map<String, TechRiskObjectCategory> categoryIndex, Map<String, String> pathCache) {
        // 对空集合直接返回；同一分类路径只解析一次并复用于所有机构。
        if (items == null) {
            return;
        }
        for (T item : items) {
            String path = resolvePath(idGetter.apply(item), categoryIndex, pathCache);
            if (path != null && !path.isEmpty()) {
                nameSetter.accept(item, path);
            }
        }
    }

    /**
     * 从叶子分类沿父级链生成完整路径，并防止异常循环数据导致死循环。
     *
     * @param categoryId 叶子分类主键
     * @param categoryIndex 分类索引
     * @param pathCache 已解析路径缓存
     * @return 完整分类路径；分类不存在时返回空
     */
    private static String resolvePath(String categoryId,
        Map<String, TechRiskObjectCategory> categoryIndex, Map<String, String> pathCache) {
        // 第一步：优先使用缓存，并在叶子分类不存在时触发快照名称回退。
        if (categoryId == null || !categoryIndex.containsKey(categoryId)) {
            return null;
        }
        if (pathCache.containsKey(categoryId)) {
            return pathCache.get(categoryId);
        }
        // 第二步：沿父级链收集名称；循环、断链或空名称均视为无法形成完整路径。
        List<String> names = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        TechRiskObjectCategory current = categoryIndex.get(categoryId);
        while (current != null) {
            if (current.getId() == null || !visited.add(current.getId())
                || current.getCategoryName() == null
                || current.getCategoryName().trim().isEmpty()) {
                pathCache.put(categoryId, null);
                return null;
            }
            names.add(current.getCategoryName().trim());
            String parentId = current.getParentId();
            if (parentId == null || parentId.trim().isEmpty()) {
                break;
            }
            current = categoryIndex.get(parentId);
            if (current == null) {
                pathCache.put(categoryId, null);
                return null;
            }
        }
        Collections.reverse(names);
        String path = String.join(PATH_SEPARATOR, names);
        pathCache.put(categoryId, path);
        return path;
    }
}
