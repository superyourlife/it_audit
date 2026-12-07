package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskStatisticsGroupObjectPageQueryVo;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsResultService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 批次统计结果可信权限查询实现。 */
@Service("techRiskStatisticsResultService")
public class TechRiskStatisticsResultServiceImpl implements TechRiskStatisticsResultService {
    private static final String ALL = "ALL";
    private static final String CATEGORY = "CATEGORY";
    private static final String ORGANIZATION = "ORG";
    private static final String REGION = "REGION";

    @Resource
    private TechRiskRunDao runDao;

    /**
     * 按认证角色和组织主档查询允许查看的统计范围。
     *
     * @param batchId 批次主键
     * @return 权限裁剪后的统计结果
     */
    @Override
    public TechRiskStatisticsResultVo queryResult(String batchId) {
        // 第一步：只在可信租户内读取批次，不接受请求方提供租户、角色或机构编码。
        String tenantId = TenantIdHolder.getTenantId();
        TechRiskRunBatch batch = runDao.selectBatch(tenantId, batchId);
        Assert.notNull(batch, "批次不存在");
        TrustedAccess access = resolveAccess();
        // 第二步：读取当前权限层级汇总，并按同一批次对象快照限制机构下钻集合。
        TechRiskStatisticsResultVo result = new TechRiskStatisticsResultVo();
        result.setBatchId(batchId); result.setStatisticsStatus(batch.getStatisticsStatus());
        result.setErrorSummary(batch.getStatisticsErrorSummary());
        result.setScopeType(access.scopeType); result.setScopeCode(access.scopeCode);
        result.setScopeName(access.scopeName); result.setCanDrillDown(access.canDrillDown);
        result.setMetrics(runDao.selectStatisticsResults(tenantId, batchId,
            access.scopeType, access.scopeCode));
        String organizationFilterType = ALL.equals(access.scopeType) ? null : access.scopeType;
        String organizationFilterCode = ALL.equals(access.scopeType) ? null : access.scopeCode;
        result.setOrganizations(runDao.selectStatisticsOrganizations(tenantId, batchId,
            organizationFilterType, organizationFilterCode));
        return result;
    }

    /** 读取当前租户批次已经持久化的策略快照，不调用策略 Handler。 */
    @Override
    public List<TechRiskStatisticsStrategyVo> queryStrategies(String batchId) {
        String tenantId = TenantIdHolder.getTenantId();
        requireBatch(tenantId, batchId);
        return runDao.selectSummaryStrategyVos(tenantId, batchId);
    }

    /** 读取指定策略下当前账号可见的分组快照；策略归属校验后按可信范围裁剪。 */
    @Override
    public List<TechRiskStatisticsGroupVo> queryGroups(String batchId, String strategyId) {
        String tenantId = TenantIdHolder.getTenantId();
        requireBatch(tenantId, batchId);
        requireStrategy(tenantId, batchId, strategyId);
        List<TechRiskStatisticsGroupVo> groups = runDao.selectSummaryGroupVos(tenantId, batchId, strategyId);
        ConsumerScope scope = resolveConsumerScope();
        if (groups.isEmpty() || ALL.equals(scope.type)) return groups;
        if (REGION.equals(scope.type)) {
            // 证监局只能看到成员全部属于本辖区的分组，跨辖区聚合分组一律不可见。
            Set<String> forbidden = new HashSet<>(runDao.selectSummaryGroupIdsWithForeignRegions(
                tenantId, batchId, strategyId, scope.code));
            return groups.stream().filter(group -> !forbidden.contains(group.getId()))
                .collect(Collectors.toList());
        }
        // 机构只能看到包含本机构成员的分组，供定位自身对象明细使用。
        Set<String> containing = new HashSet<>(runDao.selectSummaryGroupIdsContainingObject(
            tenantId, batchId, strategyId, scope.code));
        return groups.stream().filter(group -> containing.contains(group.getId()))
            .collect(Collectors.toList());
    }

    /** 读取指定策略分组的汇总结果；按可信范围强制分组归属与可见性校验。 */
    @Override
    public List<TechRiskStatisticsMetricVo> queryResults(String batchId, String strategyId,
        String groupId) {
        String tenantId = TenantIdHolder.getTenantId();
        requireBatch(tenantId, batchId);
        ConsumerScope scope = resolveConsumerScope();
        if (runDao.selectRunSummaryStrategies(tenantId, batchId).isEmpty()) {
            // 旧批次没有策略快照时，将参数解释为旧范围类型和编码，仅对全量账号兼容读取，
            // 防止受限账号把参数改写成任意 scopeType/scopeCode 读取越权数据。
            requireAllScope(scope, "历史批次统计结果超出当前账号数据权限范围");
            return runDao.selectStatisticsResults(tenantId, batchId, strategyId, groupId);
        }
        requireGroup(tenantId, batchId, strategyId, groupId);
        // 分组聚合是整组范围统计，机构账号无权查看，直接拒绝而不是缩小范围后返回。
        if (ORGANIZATION.equals(scope.type)) {
            throw new IllegalArgumentException("机构账号无权查看分组汇总结果");
        }
        if (REGION.equals(scope.type)) {
            requireRegionGroupVisible(tenantId, batchId, strategyId, groupId, scope.code);
        }
        return runDao.selectSummaryResultVos(tenantId, batchId, strategyId, groupId);
    }

    /** 分页读取指定分组成员明细；成员查询强制叠加账号可信范围条件。 */
    @Override
    public PageListResult<TechRiskStatisticsGroupObjectVo> queryGroupObjects(TechRiskStatisticsGroupObjectPageQueryVo query) {
        String tenantId = TenantIdHolder.getTenantId();
        String batchId = query.getBatchId();
        requireBatch(tenantId, batchId);
        ConsumerScope scope = resolveConsumerScope();
        query.setTenantId(tenantId);
        if (runDao.selectRunSummaryStrategies(tenantId, batchId).isEmpty()) {
            requireAllScope(scope, "历史批次统计结果超出当前账号数据权限范围");
            // 旧批次只保留范围结果，沿用旧机构结果查询作为只读兼容降级。
            return new PageListResult<>(runDao.selectStatisticsOrganizations(tenantId, batchId, query.getStrategyId(), query.getGroupId())
                .stream().map(this::legacyObject).collect(Collectors.toList()));
        }
        requireGroup(tenantId, batchId, query.getStrategyId(), query.getGroupId());
        // 服务端回填成员范围条件并覆盖请求方提交值，任何成员行都无法越过账号范围。
        if (REGION.equals(scope.type)) {
            requireRegionGroupVisible(tenantId, batchId, query.getStrategyId(),
                query.getGroupId(), scope.code);
            query.setScopeType(REGION); query.setScopeCode(scope.code);
        } else if (ORGANIZATION.equals(scope.type)) {
            requireObjectGroupVisible(tenantId, batchId, query.getStrategyId(),
                query.getGroupId(), scope.code);
            query.setScopeType(ORGANIZATION); query.setScopeCode(scope.code);
        } else {
            query.setScopeType(null); query.setScopeCode(null);
        }
        PageListResult<TechRiskStatisticsGroupObjectVo> page = new PageListResult<>(runDao.selectSummaryGroupObjectPageVos(query));
        List<TechRiskStatisticsGroupObjectVo> pageObjects = page.getBody().getData();
        if (pageObjects == null || pageObjects.isEmpty()) return page;
        List<String> ids = pageObjects.stream().map(TechRiskStatisticsGroupObjectVo::getRunObjectId).collect(Collectors.toList());
        List<TechRiskStatisticsGroupObjectVo> details = runDao.selectSummaryGroupObjectDetails(tenantId, batchId, query.getGroupId(), ids);
        page.getBody().setData(details);
        return page;
    }

    /** 读取分组对象选项；按可信范围强制分组归属、可见性与成员范围条件。 */
    @Override
    public List<TechRiskStatisticsGroupObjectOptionVo> queryGroupObjectOptions(String batchId, String strategyId, String groupId) {
        String tenantId = TenantIdHolder.getTenantId();
        requireBatch(tenantId, batchId);
        ConsumerScope scope = resolveConsumerScope();
        if (runDao.selectRunSummaryStrategies(tenantId, batchId).isEmpty()) {
            requireAllScope(scope, "历史批次统计结果超出当前账号数据权限范围");
            return runDao.selectSummaryGroupObjectOptions(tenantId, batchId, strategyId, groupId, null, null);
        }
        requireGroup(tenantId, batchId, strategyId, groupId);
        if (REGION.equals(scope.type)) {
            requireRegionGroupVisible(tenantId, batchId, strategyId, groupId, scope.code);
            return runDao.selectSummaryGroupObjectOptions(tenantId, batchId, strategyId, groupId, REGION, scope.code);
        }
        if (ORGANIZATION.equals(scope.type)) {
            requireObjectGroupVisible(tenantId, batchId, strategyId, groupId, scope.code);
            return runDao.selectSummaryGroupObjectOptions(tenantId, batchId, strategyId, groupId, ORGANIZATION, scope.code);
        }
        return runDao.selectSummaryGroupObjectOptions(tenantId, batchId, strategyId, groupId, null, null);
    }

    /** 校验批次存在且属于当前可信租户。 */
    private TechRiskRunBatch requireBatch(String tenantId, String batchId) {
        Assert.hasText(batchId, "批次主键不能为空");
        TechRiskRunBatch batch = runDao.selectBatch(tenantId, batchId);
        Assert.notNull(batch, "批次不存在");
        return batch;
    }

    /** 校验策略快照归属于指定批次。 */
    private void requireStrategy(String tenantId, String batchId, String strategyId) {
        Assert.hasText(strategyId, "汇总策略快照主键不能为空");
        boolean owned = runDao.selectRunSummaryStrategies(tenantId, batchId).stream()
            .anyMatch(item -> strategyId.equals(item.getId()));
        Assert.isTrue(owned, "汇总策略不属于该批次");
    }

    /** 校验分组快照同时归属于指定批次和策略。 */
    private void requireGroup(String tenantId, String batchId, String strategyId, String groupId) {
        requireStrategy(tenantId, batchId, strategyId);
        Assert.hasText(groupId, "汇总分组快照主键不能为空");
        boolean owned = runDao.selectRunSummaryGroups(tenantId, batchId, strategyId).stream()
            .anyMatch(item -> groupId.equals(item.getId()));
        Assert.isTrue(owned, "汇总分组不属于该策略");
    }

    /** 校验证监局可见：分组内不允许存在辖区外或未标注辖区的成员。 */
    private void requireRegionGroupVisible(String tenantId, String batchId, String strategyId,
        String groupId, String regionCode) {
        boolean visible = !runDao.selectSummaryGroupIdsWithForeignRegions(
            tenantId, batchId, strategyId, regionCode).contains(groupId);
        Assert.isTrue(visible, "无权访问该分组，分组不在您的辖区范围内");
    }

    /** 校验机构可见：分组必须包含本机构成员。 */
    private void requireObjectGroupVisible(String tenantId, String batchId, String strategyId,
        String groupId, String objectCode) {
        boolean visible = runDao.selectSummaryGroupIdsContainingObject(
            tenantId, batchId, strategyId, objectCode).contains(groupId);
        Assert.isTrue(visible, "无权访问该分组，分组不包含本机构数据");
    }

    /** 历史兼容读取仅对全量账号放行，受限账号直接拒绝。 */
    private void requireAllScope(ConsumerScope scope, String message) {
        Assert.isTrue(ALL.equals(scope.type), message);
    }

    /** 从认证上下文解析消费端可见范围；默认全量，避免误伤平台运营与内部管理角色。 */
    private ConsumerScope resolveConsumerScope() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Collection<AuthRole> roles = principal.getAuthRoles() == null
            ? Collections.emptyList() : principal.getAuthRoles();
        String organizationCode = organizationCode(principal);
        // 证监局：范围限定为本辖区，可下钻本辖区对象。
        if (hasRole(roles, "证监局")) {
            Assert.hasText(organizationCode, "当前登录用户机构编码不存在");
            return new ConsumerScope(REGION, organizationCode);
        }
        // 机构（含核心机构人员）：范围限定为本机构对象，分组聚合接口由各查询守卫拒绝。
        if (hasRole(roles, "机构人员")) {
            Assert.hasText(organizationCode, "当前登录用户机构编码不存在");
            return new ConsumerScope(ORGANIZATION, organizationCode);
        }
        return new ConsumerScope(ALL, ALL);
    }

    /** 统计消费端可信访问范围。 */
    private static class ConsumerScope {
        private final String type;
        private final String code;

        /** 创建消费端访问范围。 */
        private ConsumerScope(String type, String code) {
            this.type = type; this.code = code;
        }
    }

    /** 将旧版机构结果转换为统一对象下钻结构。 */
    private TechRiskStatisticsGroupObjectVo legacyObject(
        TechRiskStatisticsOrganizationResultVo source) {
        TechRiskStatisticsGroupObjectVo target = new TechRiskStatisticsGroupObjectVo();
        target.setObjectCode(source.getObjectCode()); target.setObjectName(source.getObjectName());
        target.setCategoryCode(source.getCategoryCode()); target.setCategoryName(source.getCategoryName());
        target.setRegionCode(source.getRegionCode()); target.setRegionName(source.getRegionName());
        target.setModelMetricId(source.getModelMetricId()); target.setMetricCode(source.getMetricCode());
        target.setMetricName(source.getMetricName()); target.setResultStatus(source.getResultStatus());
        target.setErrorMessage(source.getErrorMessage());
        target.setNumeratorValue(source.getNumeratorValue()); target.setDenominatorValue(source.getDenominatorValue());
        target.setResultStatus(source.getResultStatus());
        return target;
    }

    /** 从认证上下文解析科技司、证监局或机构访问范围。 */
    private TrustedAccess resolveAccess() {
        // 第一步：认证主体及机构编码必须存在，缺失时拒绝而不是降级为更大范围。
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        String organizationCode = organizationCode(principal);
        Collection<AuthRole> roles = principal.getAuthRoles() == null
            ? Collections.emptyList() : principal.getAuthRoles();
        // 第二步：科技司角色优先获得全部机构范围，不使用客户端声明的角色。
        if (hasRole(roles, "科技司")) {
            return new TrustedAccess(ALL, ALL, "全部机构", true);
        }
        Assert.hasText(organizationCode, "当前登录用户机构编码不存在");
        // 第三步：证监局编码直接匹配执行时固化的对象分类编码，名称仅用于展示。
        if (hasRole(roles, "证监局")) {
            TechRiskOrganizationInfoVo organization = runDao.selectOrganization(organizationCode);
            Assert.notNull(organization, "当前登录用户组织主档不存在");
            Assert.hasText(organization.getOrgName(), "当前登录用户组织名称不存在");
            return new TrustedAccess(CATEGORY, organizationCode, organization.getOrgName(), true);
        }
        // 第四步：其他角色按机构处理，只能读取自身ORG结果和自身机构行。
        return new TrustedAccess(ORGANIZATION, organizationCode, null, false);
    }

    /** 从认证主体扩展信息读取可信组织编码。 */
    private String organizationCode(TrustedPrincipal principal) {
        Map<String, Object> others = principal.getOthers();
        Object orgInfo = others == null ? null : others.get("orgInfo");
        if (!(orgInfo instanceof Map<?, ?>)) { return null; }
        Object code = ((Map<?, ?>) orgInfo).get("orgCode");
        return code == null ? null : String.valueOf(code);
    }

    /** 判断认证角色名称是否包含指定监管角色。 */
    private boolean hasRole(Collection<AuthRole> roles, String keyword) {
        return roles.stream().anyMatch(role -> role != null && role.getRoleName() != null
            && role.getRoleName().contains(keyword));
    }

    /** 当前请求的可信统计范围。 */
    private static class TrustedAccess {
        private final String scopeType;
        private final String scopeCode;
        private final String scopeName;
        private final boolean canDrillDown;

        /** 创建可信访问范围。 */
        private TrustedAccess(String scopeType, String scopeCode, String scopeName,
            boolean canDrillDown) {
            this.scopeType = scopeType; this.scopeCode = scopeCode;
            this.scopeName = scopeName; this.canDrillDown = canDrillDown;
        }
    }
}
