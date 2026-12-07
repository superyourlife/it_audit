/*
 * <p>文件名称: TechRiskObjectSyncHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.objectsync;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectSyncItem;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectSyncResultVo;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 科技风险对象同步模板。
 * <p>同步过程分六步：取数据、整理数据、准备分类、比对历史、处理缺失、批量落库。</p>
 * <p>子类一般只实现 {@link #loadObjects(String)}；有领域特殊规则时再覆写
 * {@link #processLoadedObjects(String, List)} 或 {@link #shouldInvalidateMissingObjects()}。</p>
 */
public abstract class TechRiskObjectSyncHandler {

    /** 单条 MySQL 批量 SQL 最大对象数量，避免 SQL 文本和参数数量过大。 */
    private static final int SYNC_BATCH_SIZE = 100;

    /** 返回客户下拉框中看到的处理器名称。 */
    public abstract String getDisplayName();

    /**
     * 返回下拉排序号，数字越小越靠前。
     *
     * @return 排序号
     */
    public abstract int getSortNo();

    /** 返回本处理器可服务的领域编码，服务层据此过滤可选处理器并校验同步请求。 */
    public abstract List<String> getSupportedDomainCodes();

    /**
     * 第 1 步：从外部系统加载对象。
     * <p>子类必须实现，只负责取数和转换；不得在这里逐条写数据库。</p>
     */
    public abstract List<TechRiskObjectSyncItem> loadObjects(String domainId);

    /**
     * 按固定模板执行完整同步。
     * <ol>
     *   <li>加载并预处理外部对象；</li>
     *   <li>一次性创建或取得本次所需分类；</li>
     *   <li>一次性查询领域内已有对象；</li>
     *   <li>内存比对后归集新增和更新；</li>
     *   <li>按策略处理本次未返回的旧同步对象；</li>
     *   <li>新增、更新对象分别批量写入。</li>
     * </ol>
     */
    public TechRiskObjectSyncResultVo sync(TechRiskObjectSyncContext context) {
        // 第 1 步：加载数据，并允许子类清洗、过滤或补齐字段。
        List<TechRiskObjectSyncItem> sourceItems = processLoadedObjects(context.getDomainId(),
            loadObjects(context.getDomainId()));
        Assert.notNull(sourceItems, "同步处理类返回数据不能为null");
        // 第 2 步：分类名称一次性提交给分类服务，避免逐对象查库。
        List<TechRiskObjectCategoryVo> categories = context.getCategoryService().ensureSyncCategories(
            context.getDomainId(), sourceItems.stream().map(TechRiskObjectSyncItem::getCategoryName)
                .collect(Collectors.toList()));
        // 第 3 步：一次性取回已有对象，后续仅在内存中匹配。
        List<TechRiskObject> existing = context.getObjectDao().selectByDomain(context.getDomainId());
        List<TechRiskObject> added = new ArrayList<>();
        List<TechRiskObject> updated = new ArrayList<>();
        // 第 4 步：归集新增与更新，循环中不写数据库。
        for (TechRiskObjectSyncItem item : sourceItems) {
            applyItem(context, categories, existing, added, updated, item);
        }
        // 第 5 步：重新同步默认使缺失对象失效；仅新增处理器可覆写为 false。
        int invalidated = shouldInvalidateMissingObjects()
            ? invalidateMissing(existing, sourceItems, updated, context.getUserNo()) : 0;
        // 第 6 步：新增和更新分别按 100 条切分批量写入。
        if (!added.isEmpty()) {
            executeInsertBatches(context, added);
        }
        if (!updated.isEmpty()) {
            executeUpdateBatches(context, updated);
        }
        if (shouldInvalidateMissingCategories()) {
            context.getCategoryService().invalidateMissingSyncCategories(context.getDomainId(),
                sourceItems.stream().map(TechRiskObjectSyncItem::getCategoryName)
                    .collect(Collectors.toList()));
        }
        if (shouldSyncScenes()) {
            List<TechRiskObject> synchronizedObjects = new ArrayList<>(existing);
            synchronizedObjects.addAll(added);
            context.getSceneSynchronizer().sync(context.getDomainId(), context.getUserNo(),
                sourceItems, synchronizedObjects);
        }
        return new TechRiskObjectSyncResultVo(added.size(), updated.size() - invalidated, invalidated);
    }

    /**
     * 第 1 步扩展点：加载后处理，默认原样返回。
     * <p>子类可覆写以去重、过滤无效数据、映射分类或补齐字段。</p>
     */
    protected List<TechRiskObjectSyncItem> processLoadedObjects(String domainId,
        List<TechRiskObjectSyncItem> sourceItems) {
        return sourceItems;
    }

    /**
     * 控制第 5 步是否将旧同步对象逻辑失效。
     * <p>默认 {@code true} 用于全量重新同步；仅新增、增量补数处理器应覆写为 {@code false}。</p>
     */
    protected boolean shouldInvalidateMissingObjects() {
        return true;
    }

    /** 返回是否根据同步项的场景名称维护场景和对象关联。 */
    protected boolean shouldSyncScenes() {
        return false;
    }

    /** 返回是否停用本次来源中已消失的同步分类。 */
    protected boolean shouldInvalidateMissingCategories() {
        return false;
    }

    /** 第 4 步通用比对：校验分类和编码归属，再归集到新增或更新集合。 */
    private void applyItem(TechRiskObjectSyncContext context, List<TechRiskObjectCategoryVo> categories,
        List<TechRiskObject> existingObjects, List<TechRiskObject> added, List<TechRiskObject> updated,
        TechRiskObjectSyncItem item) {
        TechRiskObjectCategoryVo category = categories.stream()
            .filter(value -> item.getCategoryName().equals(value.getCategoryName()))
            .findFirst().orElse(null);
        Assert.notNull(category, "同步对象分类不存在：" + item.getCategoryName());
        TechRiskObject current = existingObjects.stream()
            .filter(value -> "SYNC".equals(value.getSourceType()))
            .filter(value -> item.getSourceId().equals(value.getSourceId()))
            .findFirst().orElse(null);
        TechRiskObject codeOwner = existingObjects.stream()
            .filter(value -> item.getObjectCode().equals(value.getObjectCode()))
            .findFirst().orElse(null);
        if (current == null && codeOwner != null) {
            Assert.isTrue("SYNC".equals(codeOwner.getSourceType()),
                "同步对象代码与手动对象重复：" + item.getObjectCode());
            current = codeOwner;
        }
        if (current != null && codeOwner != null) {
            Assert.isTrue(current.getId().equals(codeOwner.getId()),
                "同步对象代码已被其他对象使用：" + item.getObjectCode());
        }
        if (current == null) {
            added.add(TechRiskObject.createFromSync(context.getDomainId(), category.getId(), item,
                context.getUserNo()));
        } else {
            Assert.isTrue("SYNC".equals(current.getSourceType()),
                "同步对象代码与手动对象重复：" + item.getObjectCode());
            if (!current.matchesSyncItem(item, category.getId())) {
                current.applySyncItem(item, category.getId(), context.getUserNo());
                updated.add(current);
            }
        }
    }

    /** 第 5 步默认实现：使来源标识未出现在本次数据中的有效同步对象失效。 */
    private int invalidateMissing(List<TechRiskObject> existing, List<TechRiskObjectSyncItem> source,
        List<TechRiskObject> updated, String userNo) {
        int count = 0;
        for (TechRiskObject object : existing) {
            boolean returned = source.stream().anyMatch(item -> item.getSourceId().equals(object.getSourceId()));
            if ("SYNC".equals(object.getSourceType()) && !returned && object.isActive()) {
                object.invalidateFromSync(userNo);
                updated.add(object);
                count++;
            }
        }
        return count;
    }

    /** 将新增对象每 100 条组成一条 INSERT SQL；整个同步仍由外层事务统一提交。 */
    private void executeInsertBatches(TechRiskObjectSyncContext context,
        List<TechRiskObject> objects) {
        for (int start = 0; start < objects.size(); start += SYNC_BATCH_SIZE) {
            int end = Math.min(start + SYNC_BATCH_SIZE, objects.size());
            context.getObjectDao().insertBatch(objects.subList(start, end));
        }
    }

    /** 将更新对象每 100 条组成一批 UPDATE SQL；整个同步仍由外层事务统一提交。 */
    private void executeUpdateBatches(TechRiskObjectSyncContext context,
        List<TechRiskObject> objects) {
        for (int start = 0; start < objects.size(); start += SYNC_BATCH_SIZE) {
            int end = Math.min(start + SYNC_BATCH_SIZE, objects.size());
            context.getObjectDao().updateBatch(objects.subList(start, end));
        }
    }

}
