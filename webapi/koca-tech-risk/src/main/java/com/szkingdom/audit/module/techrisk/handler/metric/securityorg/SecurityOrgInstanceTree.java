/*
 * <p>文件名称: SecurityOrgInstanceTree.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 一家机构一个报送年度的填报实例树（TSGZ_INDICATOR_DATA）。
 *
 * <p>KV表有三类行：</p>
 * <ul>
 *   <li>机构级字段：PARENT_ID为空，挂在根实例上（例如1030101）；</li>
 *   <li>实例字段：PARENT_ID为实例ID（例如系统106000001下的1060101）；</li>
 *   <li>关联行：INDICATOR_CODE为9位子实例ID、INDICATOR_VALUE为空，PARENT_ID为所属父实例，
 *       表示“子实例 → 父实例”的归属（例如系统106000001 → 演练子实例106080001）。</li>
 * </ul>
 * <p>子实例编号在全机构内连续编号，不能按编号推算归属，必须通过关联行（见开发注意事项§6.3）。</p>
 *
 * <p>取数提示：{@link TechRiskSecurityOrgDao#selectValues} 按 {@code INDICATOR_CODE = code OR LIKE code||'__'}
 * 查询，传入7位字段组前缀（例如1060800）即可同时取回该组的9位关联行，不需要另写查询。</p>
 */
public final class SecurityOrgInstanceTree {
    /** 机构级字段所在根实例的ID。 */
    public static final String ROOT_ID = "";

    private final String orgCode;
    private final Map<String, Instance> instances = new LinkedHashMap<>();

    private SecurityOrgInstanceTree(String orgCode) {
        this.orgCode = orgCode;
        instances.put(ROOT_ID, new Instance(ROOT_ID));
    }

    /**
     * 按机构分组构建实例树。
     *
     * @param rows 指标明细行；同一实例同一字段出现多次时保留先出现的行（DAO按ID倒序，即最新值）
     * @return 机构编码到实例树的映射，按行出现顺序排列
     */
    public static Map<String, SecurityOrgInstanceTree> build(List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        Map<String, SecurityOrgInstanceTree> result = new LinkedHashMap<>();
        if (rows == null) {
            return result;
        }
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
            if (row == null || !hasText(row.getOrgCode()) || !hasText(row.getMetricCode())) {
                continue;
            }
            String orgCode = row.getOrgCode().trim();
            result.computeIfAbsent(orgCode, SecurityOrgInstanceTree::new).accept(row);
        }
        return result;
    }

    /**
     * 构建单个机构的实例树，忽略其他机构的行。
     *
     * @param orgCode 机构编码
     * @param rows 指标明细行
     * @return 实例树；没有数据时只有空的根实例
     */
    public static SecurityOrgInstanceTree of(String orgCode, List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        SecurityOrgInstanceTree tree = build(rows).get(orgCode == null ? null : orgCode.trim());
        return tree == null ? new SecurityOrgInstanceTree(orgCode) : tree;
    }

    /** 机构编码。 */
    public String getOrgCode() {
        return orgCode;
    }

    /** 机构级字段所在的根实例。 */
    public Instance root() {
        return instances.get(ROOT_ID);
    }

    /**
     * 按ID查找实例。
     *
     * @param instanceId 实例ID
     * @return 实例；不存在时返回null
     */
    public Instance instance(String instanceId) {
        return instanceId == null ? null : instances.get(instanceId.trim());
    }

    /**
     * 返回ID以指定字段组前缀开头的全部实例，按ID排序。
     *
     * @param groupPrefix 字段组前缀，例如重要信息系统为1060000、AI模型为1090000
     * @return 实例列表
     */
    public List<Instance> instances(String groupPrefix) {
        return instances.values().stream()
            .filter(item -> !ROOT_ID.equals(item.id) && item.id.startsWith(groupPrefix))
            .sorted(Comparator.comparing(Instance::getId))
            .collect(Collectors.toList());
    }

    /** 处理一行明细：关联行建立父子关系，其余行记为所属实例的字段值。 */
    private void accept(TechRiskSecurityOrgDao.IndicatorValueRow row) {
        String code = row.getMetricCode().trim();
        String parentId = hasText(row.getParentId()) ? row.getParentId().trim() : ROOT_ID;
        Instance parent = instances.computeIfAbsent(parentId, Instance::new);
        if (isLinkRow(code, row.getIndicatorValue())) {
            Instance child = instances.computeIfAbsent(code, Instance::new);
            if (child.parent == null && child != parent) {
                child.parent = parent;
                parent.children.add(child);
            }
            return;
        }
        parent.values.putIfAbsent(code, row.getIndicatorValue());
    }

    /** 关联行：编码为9位数字且值为空。带值的9位编码按历史明细字段处理。 */
    static boolean isLinkRow(String code, String value) {
        return code.length() == 9 && code.chars().allMatch(Character::isDigit) && !hasText(value);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** 填报实例：系统、产品子实例、演练子实例、部门等。 */
    public static final class Instance {
        private final String id;
        private Instance parent;
        private final List<Instance> children = new ArrayList<>();
        private final Map<String, String> values = new LinkedHashMap<>();

        private Instance(String id) {
            this.id = id;
        }

        /** 实例ID；根实例为空字符串。 */
        public String getId() {
            return id;
        }

        /** 通过关联行确定的父实例；顶层实例返回null。 */
        public Instance getParent() {
            return parent;
        }

        /** 字段原始值；字段不存在时返回null，不做去空格以外的任何转换。 */
        public String value(String code) {
            String value = values.get(code);
            return value == null ? null : value.trim();
        }

        /** 是否填报了该字段（值非空白）。 */
        public boolean hasValue(String code) {
            return hasText(values.get(code));
        }

        /** 全部字段值（只读）。 */
        public Map<String, String> values() {
            return Collections.unmodifiableMap(values);
        }

        /** 通过关联行挂在本实例下的全部子实例，按ID排序。 */
        public List<Instance> children() {
            return children.stream().sorted(Comparator.comparing(Instance::getId))
                .collect(Collectors.toList());
        }

        /**
         * 指定字段组的子实例，例如系统下的数据库子实例传1060403、演练子实例传1060800。
         *
         * @param groupPrefix 子实例编号的7位前缀
         * @return 子实例列表，按ID排序
         */
        public List<Instance> children(String groupPrefix) {
            return children().stream().filter(child -> child.id.startsWith(groupPrefix))
                .collect(Collectors.toList());
        }
    }
}
