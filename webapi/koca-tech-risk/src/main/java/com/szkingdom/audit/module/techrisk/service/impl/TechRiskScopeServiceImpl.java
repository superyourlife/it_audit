/*
 * <p>文件名称: TechRiskScopeServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskScopeDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScope;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScopeItem;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskScopeService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 科技风险统一运行范围服务实现。 */
@Service("techRiskScopeService")
public class TechRiskScopeServiceImpl implements TechRiskScopeService {

    private static final String VALIDATION_SCOPE_ID = "VALIDATION_SCOPE";

    @Resource
    private TechRiskScopeDao scopeDao;

    @Resource
    private IdGenerator idGenerator;

    /**
     * 复用相同的已有规则，或在事务中创建新的不可变范围。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param existingScopeId 可选的已有范围主键
     * @param input 待保存的嵌套范围规则
     * @param userNo 可信创建人
     * @return 复用或新建的范围
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskScopeVo resolveOrCreate(String tenantId, String domainId,
        String existingScopeId, TechRiskRunScopeVo input, String userNo) {
        // 第一步：校验跑分业务边界；租户允许为空，但已有范围仍须匹配同一租户语义。
        Assert.hasText(domainId, "所属领域不能为空");
        Assert.notNull(input, "对象范围不能为空");
        Assert.hasText(userNo, "创建人不能为空");
        if (hasText(existingScopeId)) {
            TechRiskScope existing = loadRequiredScope(tenantId, existingScopeId);
            Assert.isTrue(domainId.equals(existing.getDomainId()), "运行范围不属于当前领域");
            if (existing.sameRule(input)) {
                return TechRiskScopeVo.from(existing);
            }
        }

        // 第二步：先由领域工厂归一化并批量校验全部引用，失败请求不消耗业务主键。
        Timestamp createdTime = new Timestamp(System.currentTimeMillis());
        TechRiskScope validatedRule = TechRiskScope.create(VALIDATION_SCOPE_ID, tenantId,
            domainId, input, userNo, createdTime);
        validateReferences(validatedRule);

        // 第三步：校验通过后申请主键和全部明细主键，在同一事务内批量写入。
        String scopeId = idGenerator.getId("TECH_RISK_SCOPE");
        TechRiskScope scope = TechRiskScope.create(scopeId, tenantId, domainId, input, userNo,
            createdTime);
        List<String> itemIds = scope.referenceIds().isEmpty()
            ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_SCOPE_ITEM", scope.referenceIds().size());
        List<TechRiskScopeItem> items = TechRiskScopeItem.createAll(scope, itemIds);
        Assert.isTrue(scopeDao.insert(scope) == 1, "运行范围保存失败");
        if (!items.isEmpty()) {
            // JDBC批量可能返回SUCCESS_NO_INFO；成功与否由批处理异常传播给事务边界。
            scopeDao.insertItems(items);
        }
        return TechRiskScopeVo.from(scope);
    }

    /**
     * 按可信租户查询一个完整范围。
     *
     * @param tenantId 可信租户主键
     * @param scopeId 范围主键
     * @return 完整范围
     */
    @Override
    public TechRiskScopeVo queryById(String tenantId, String scopeId) {
        // 第一步：通过统一装配入口加载范围，确保租户约束和持久化规则校验不分叉。
        return TechRiskScopeVo.from(loadRequiredScope(tenantId, scopeId));
    }

    /**
     * 按可信租户批量查询并装配完整范围。
     *
     * @param tenantId 可信租户主键
     * @param scopeIds 范围主键集合
     * @return 完整范围集合
     */
    @Override
    public List<TechRiskScopeVo> queryByIds(String tenantId, List<String> scopeIds) {
        // 第一步：归一化批量主键，空集合直接返回且不访问数据库；租户允许为空。
        List<String> normalizedIds = normalizeIds(scopeIds);
        if (normalizedIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 第二步：主表和全部明细各查询一次，再在内存中完成强类型装配。
        return assembleScopes(tenantId, scopeDao.selectByIds(tenantId, normalizedIds))
            .stream().map(TechRiskScopeVo::from).toList();
    }

    /**
     * 按租户、领域和类型查询完整范围。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param type 范围类型
     * @return 完整范围集合
     */
    @Override
    public List<TechRiskScopeVo> queryByType(String tenantId, String domainId,
        TechRiskRunScopeType type) {
        // 第一步：校验领域和范围类型；空租户由 Mapper 限定为 TENANT_ID IS NULL。
        Assert.hasText(domainId, "所属领域不能为空");
        Assert.notNull(type, "范围类型不能为空");
        // 第二步：批量加载根和明细，并复核领域归属后输出展示协议。
        List<TechRiskScope> scopes = assembleScopes(tenantId,
            scopeDao.selectByType(tenantId, domainId, type));
        Assert.isTrue(scopes.stream().allMatch(scope -> domainId.equals(scope.getDomainId())),
            "运行范围不属于当前领域");
        return scopes.stream().map(TechRiskScopeVo::from).toList();
    }

    /**
     * 在每次执行时按当前有效关系动态解析对象。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param scopeId 范围主键
     * @return 当前有效对象，按首次查询顺序去重
     */
    @Override
    public List<TechRiskObject> resolveObjects(String tenantId, String domainId, String scopeId) {
        // 第一步：以租户查询范围并再次确认领域，建立动态关系查询的可信边界。
        Assert.hasText(domainId, "所属领域不能为空");
        TechRiskScope scope = loadRequiredScope(tenantId, scopeId);
        Assert.isTrue(domainId.equals(scope.getDomainId()), "运行范围不属于当前领域");

        // 第二步：只查询当前仍有效的分类、场景及对象；失效引用自然不产生结果。
        List<TechRiskObject> objects;
        TechRiskRunScopeType type = TechRiskRunScopeType.valueOf(scope.getScopeType());
        if (type == TechRiskRunScopeType.ALL) {
            objects = scopeDao.selectAllObjects(domainId);
        } else if (type == TechRiskRunScopeType.CATEGORY) {
            objects = scopeDao.selectObjectsByCategories(domainId, scope.referenceIds());
        } else {
            objects = scopeDao.selectObjectsByScenes(domainId, scope.referenceIds());
        }

        // 第三步：按数据库首次返回顺序稳定去重，防止一个对象属于多个场景时重复运行。
        LinkedHashMap<String, TechRiskObject> uniqueObjects = new LinkedHashMap<>();
        for (TechRiskObject object : safeList(objects)) {
            if (object != null && hasText(object.getId())) {
                uniqueObjects.putIfAbsent(object.getId(), object);
            }
        }
        return new ArrayList<>(uniqueObjects.values());
    }

    /**
     * 查询并装配指定租户的一个必需范围。
     *
     * @param tenantId 可信租户主键
     * @param scopeId 范围主键
     * @return 完成领域校验的范围聚合
     */
    private TechRiskScope loadRequiredScope(String tenantId, String scopeId) {
        // 第一步：主键必须完整；租户为空时只允许查询同为空租户的跑分范围。
        Assert.hasText(scopeId, "范围主键不能为空");
        TechRiskScopeDao.ScopeRecord root = scopeDao.selectById(tenantId, scopeId);
        Assert.notNull(root, "运行范围不存在或不属于当前租户");
        Assert.isTrue(Objects.equals(tenantId, root.getTenantId()),
            "运行范围不存在或不属于当前租户");
        // 第二步：一次加载该范围全部明细，并通过受控重建入口恢复不可变聚合。
        List<TechRiskScope> scopes = assembleScopes(tenantId, List.of(root));
        Assert.isTrue(scopes.size() == 1, "运行范围装配失败");
        return scopes.get(0);
    }

    /**
     * 批量装配范围主表和明细，并严格校验持久化归属。
     *
     * @param tenantId 可信租户主键
     * @param roots 范围主表投影
     * @return 不可变范围聚合集合
     */
    private List<TechRiskScope> assembleScopes(String tenantId,
        List<TechRiskScopeDao.ScopeRecord> roots) {
        // 第一步：清理空投影并收集全部主键，保证明细只查询一次。
        List<TechRiskScopeDao.ScopeRecord> safeRoots = safeList(roots).stream()
            .filter(Objects::nonNull).toList();
        if (safeRoots.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> scopeIds = safeRoots.stream().map(TechRiskScopeDao.ScopeRecord::getId).toList();
        List<TechRiskScopeDao.ScopeItemRecord> items = safeList(scopeDao.selectItems(scopeIds));

        // 第二步：按范围主键在内存分组，避免循环查询明细。
        Map<String, List<TechRiskScopeDao.ScopeItemRecord>> itemsByScope = items.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(TechRiskScopeDao.ScopeItemRecord::getScopeId,
                LinkedHashMap::new, Collectors.toList()));

        // 第三步：按可空租户语义复核归属，并将主表领域和类型交给领域入口严格重建。
        List<TechRiskScope> result = new ArrayList<>(safeRoots.size());
        for (TechRiskScopeDao.ScopeRecord root : safeRoots) {
            Assert.isTrue(Objects.equals(tenantId, root.getTenantId()),
                "运行范围不存在或不属于当前租户");
            List<TechRiskScopeDao.ScopeItemRecord> scopeItems = itemsByScope.getOrDefault(
                root.getId(), Collections.emptyList());
            List<String> referenceIds = scopeItems.stream()
                .map(TechRiskScopeDao.ScopeItemRecord::getReferenceId).toList();
            result.add(TechRiskScope.rehydrate(root.getId(), root.getTenantId(), root.getDomainId(),
                root.getScopeType(), referenceIds, root.getCreatedUserNo(), root.getGmtCreated()));
        }
        return result;
    }

    /**
     * 批量校验分类或场景引用当前有效且属于范围领域。
     *
     * @param scope 待保存的归一化范围
     */
    private void validateReferences(TechRiskScope scope) {
        // 第一步：全量范围没有引用，无需访问分类或场景表。
        TechRiskRunScopeType type = TechRiskRunScopeType.valueOf(scope.getScopeType());
        if (type == TechRiskRunScopeType.ALL) {
            return;
        }
        // 第二步：一次批量查询并按集合严格比对，任何失效或跨领域引用都拒绝创建。
        List<String> activeIds = type == TechRiskRunScopeType.CATEGORY
            ? scopeDao.selectActiveCategoryIds(scope.getDomainId(), scope.referenceIds())
            : scopeDao.selectActiveSceneIds(scope.getDomainId(), scope.referenceIds());
        LinkedHashSet<String> activeIdSet = new LinkedHashSet<>(safeList(activeIds));
        String message = type == TechRiskRunScopeType.CATEGORY
            ? "分类范围包含无效或不属于当前领域的项"
            : "场景范围包含无效或不属于当前领域的项";
        Assert.isTrue(activeIdSet.size() == scope.referenceIds().size()
            && activeIdSet.containsAll(scope.referenceIds()), message);
    }

    /**
     * 过滤空白主键并按首次出现顺序去重。
     *
     * @param ids 原始主键集合
     * @return 归一化主键集合
     */
    private List<String> normalizeIds(List<String> ids) {
        // 第一步：过滤空白并稳定去重，避免无意义或重复的IN条件。
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String id : ids) {
            if (hasText(id)) {
                normalized.add(id.trim());
            }
        }
        return new ArrayList<>(normalized);
    }

    /**
     * 将可能为空的数据库集合归一化为空列表。
     *
     * @param source 原始集合
     * @param <T> 元素类型
     * @return 非null集合
     */
    private <T> List<T> safeList(List<T> source) {
        // 第一步：隔离DAO实现可能返回null的差异，业务分支只处理集合。
        return source == null ? Collections.emptyList() : source;
    }

    /**
     * 判断字符串是否包含非空白业务内容。
     *
     * @param value 待判断字符串
     * @return 有业务内容时返回true
     */
    private boolean hasText(String value) {
        // 第一步：统一服务内可选主键与对象标识的空白规则。
        return value != null && !value.trim().isEmpty();
    }

}
