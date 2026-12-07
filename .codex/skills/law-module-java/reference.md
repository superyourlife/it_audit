# koca-server-it-audit 模块开发详细参考

> 本文档以 law 模块为示例，规范适用于所有 `com.szkingdom.audit.module.*` 下的模块。

## law 模块 Controller 与接口路径（示例）

| Controller | 路径前缀 | 描述 |
|-----------|---------|------|
| `LawController` | `/law` | 法律法规主表 |
| `LawChapterController` | `/lawChapter` | 法规章节 |
| `LawRuleController` | `/lawRule` | 法规条例（条文） |
| `LawClassController` | `/lawClass` | 法规分类/层级 |
| `LawLinkController` | `/lawLink` | 法规关联关系 |
| `LawFileController` | `/lawFile` | 法规附件 |
| `LawIssueController` | `/lawIssue` | 法规发行机构 |
| `LawUserLinkController` | `/lawUserLink` | 法规责任人关联 |
| `LawTeamLinkController` | `/lawTeamLink` | 法规责任团队关联 |
| `LawAuditLinkController` | `/lawAuditLink` | 法规审计任务关联 |
| `LawManagementController` | `/lawManagement` | 法规管理（综合） |

## Law 实体核心字段枚举値

| 字段 | 类型 | 枚举値 |
|------|------|--------|
| `lawType` | Integer | 1=外规, 0=内规 |
| `lawLevel` | Integer | 0=强制执行, 1=建议执行, 2=全部 |
| `state` | String | 0=删除, 1=生效, 2=失效, 3=历史版本 |
| `lawExecuteTarget` | Integer | 1=经营机构, 2=关基单位, 4=会管单位, 8=监管单位 |

---

## 充血模型实践（多表级联操作模式）

添加/修改涉及关联表时，将关联表的构建逻辑封装到对应实体工厂方法或私有方法：

```java
// 实体工厂方法（充血模型）
public class LawUserLink {
    public static LawUserLink createFrom(String lawId, String userId, String userNo, IdGenerator idGenerator) {
        Assert.hasText(lawId, "lawId不能为空");
        Assert.hasText(userId, "userId不能为空");
        LawUserLink link = new LawUserLink();
        link.setId(idGenerator.nextId());
        link.setLawId(lawId);
        link.setUserId(userId);
        link.setCreatedUserNo(userNo);
        link.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        return link;
    }
}

// Service 中调用（规范4：禁止循环内getID）
private List<LawUserLink> buildUserLinks(List<String> userIds, String lawId, String userNo) {
    if (CollectionUtils.isEmpty(userIds)) return Collections.emptyList();
    return userIds.stream()
        .map(userId -> LawUserLink.createFrom(lawId, userId, userNo, idGenerator))
        .collect(Collectors.toList());
}

// 一次性批量写入
@Transactional(rollbackFor = Exception.class)
public Integer add(LawAddVo addVo) {
    TrustedPrincipal principal = AuthContextHolder.getPrincipal();
    // 主表
    Law law = Law.createFrom(addVo, principal.getUserNo(), idGenerator);
    lawDao.insert(law);
    // 关联表批量写（规范4：不循环操作）
    List<LawUserLink> userLinks = buildUserLinks(addVo.getUserIds(), law.getId(), principal.getUserNo());
    if (!userLinks.isEmpty()) lawUserLinkDao.insertBatch(userLinks);
    return 1;
}
```

---

## 规范4：批量查询 + Map 关联模式（禁 N+1）

```java
// 典型场景：给列表中每条记录填充关联名称
public List<XxxVo> buildVoList(List<Xxx> list) {
    if (CollectionUtils.isEmpty(list)) return Collections.emptyList();

    // 1. 收集所有需要查询的关联ID（一次性收集）
    List<String> relatedIds = list.stream()
        .map(Xxx::getRelatedId)
        .filter(StringUtils::isNotBlank)
        .distinct()
        .collect(Collectors.toList());

    // 2. 批量查询（一次IO）
    Map<String, Related> relatedMap = relatedIds.isEmpty()
        ? Collections.emptyMap()
        : relatedDao.selectByIds(relatedIds).stream()
            .collect(Collectors.toMap(Related::getId, Function.identity()));

    // 3. 内存关联赋値
    return list.stream().map(item -> {
        XxxVo vo = new XxxVo();
        BeanUtils.copyProperties(item, vo);
        Related related = relatedMap.get(item.getRelatedId());
        if (related != null) {
            vo.setRelatedName(related.getName());
        }
        return vo;
    }).collect(Collectors.toList());
}
```

---

## 规范5：MyBatis XML 跨库兼容写法完整规范

### 5.1 SELECT — 基础查询模板

```xml
<select id="selectPage" resultType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    SELECT
        T.ID,
        T.NAME,
        T.STATE,
        T.TENANT_ID,
        T.GMT_CREATED,
        T.CREATED_USER_NO
    FROM TB_XXX T
    <where>
        <if test="name != null and name != ''">
            <!-- ✅ 模糊查询：用 <bind> 拼接通配符，不用数据库函数 -->
            <bind name="nameBind" value="'%' + name + '%'"/>
            AND T.NAME LIKE #{nameBind}
        </if>
        <if test="state != null and state != ''">
            AND T.STATE = #{state}
        </if>
        <if test="tenantId != null and tenantId != ''">
            AND T.TENANT_ID = #{tenantId}
        </if>
        <!-- ✅ 日期范围：用 BETWEEN，两端由 Java 层传 Timestamp 字符串 -->
        <if test="startTime != null and startTime != ''">
            AND T.GMT_CREATED &gt;= #{startTime}
        </if>
        <if test="endTime != null and endTime != ''">
            AND T.GMT_CREATED &lt;= #{endTime}
        </if>
    </where>
    <!-- ✅ 排序空值兜底：ORDER BY CASE WHEN 代替 NULLS LAST（Oracle专属）-->
    ORDER BY
        CASE WHEN T.SORT_NO IS NULL THEN '999' ELSE T.SORT_NO END ASC,
        T.GMT_CREATED DESC
</select>
```

### 5.2 SELECT — 多条件分支（`<choose>`）

```xml
<select id="selectByCondition" resultType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    SELECT T.* FROM TB_XXX T
    <where>
        <!-- ✅ 多租户隔离标准写法 -->
        <choose>
            <when test="onlyTenantDataFlag != null and onlyTenantDataFlag == '1'">
                AND T.TENANT_ID = #{tenantId}
            </when>
            <otherwise>
                <!-- 不限租户，不加条件 -->
            </otherwise>
        </choose>
        <if test="type != null">
            AND T.TYPE = #{type}
        </if>
    </where>
</select>
```

### 5.3 SELECT — 批量 IN 查询（必须先判空）

```xml
<select id="selectByIds" resultType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    SELECT * FROM TB_XXX
    WHERE
    <!-- ✅ 必须加 ids.size() > 0 判空，空集合会产生 IN() 语法错误 -->
    <if test="ids != null and ids.size() > 0">
        ID IN
        <foreach collection="ids" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
    </if>
    <if test="ids == null or ids.size() == 0">
        1 = 0
    </if>
</select>
```

### 5.4 SELECT — 关联查询（JOIN + 动态条件）

```xml
<select id="selectWithRelated" resultType="com.szkingdom.audit.module.xxx.pojo.XxxVo">
    SELECT
        T.ID,
        T.NAME,
        <!-- ✅ NULL 兜底：用 COALESCE，禁止 IFNULL/NVL/ISNULL -->
        COALESCE(R.RELATED_NAME, '') AS relatedName
    FROM TB_XXX T
    LEFT JOIN TB_RELATED R ON R.ID = T.RELATED_ID
    <where>
        <if test="name != null and name != ''">
            <bind name="nameBind" value="'%' + name + '%'"/>
            AND T.NAME LIKE #{nameBind}
        </if>
    </where>
    ORDER BY T.GMT_CREATED DESC
</select>
```

### 5.5 SELECT — 使用 `<sql>` + `<include>` 复用片段

```xml
<!-- 定义公共列片段（避免重复写列名）-->
<sql id="baseColumns">
    T.ID, T.NAME, T.STATE, T.TENANT_ID, T.GMT_CREATED, T.GMT_MODIFIED,
    T.CREATED_USER_NO, T.MODIFIED_USER_NO
</sql>

<!-- 定义公共查询条件片段 -->
<sql id="baseWhere">
    <if test="state != null and state != ''">
        AND T.STATE = #{state}
    </if>
    <if test="tenantId != null and tenantId != ''">
        AND T.TENANT_ID = #{tenantId}
    </if>
</sql>

<!-- 使用 include 引用 -->
<select id="selectPage" resultType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    SELECT <include refid="baseColumns"/>
    FROM TB_XXX T
    <where>
        <include refid="baseWhere"/>
        <if test="name != null and name != ''">
            <bind name="nameBind" value="'%' + name + '%'"/>
            AND T.NAME LIKE #{nameBind}
        </if>
    </where>
    ORDER BY T.GMT_CREATED DESC
</select>
```

### 5.6 INSERT — 单条插入

```xml
<insert id="insert" parameterType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    INSERT INTO TB_XXX (
        ID, NAME, STATE,
        TENANT_ID, GMT_CREATED, GMT_MODIFIED,
        CREATED_USER_NO, MODIFIED_USER_NO
    ) VALUES (
        #{id}, #{name}, #{state},
        #{tenantId},
        <!-- ✅ 时间由 Java 层传入，禁止 NOW()/SYSDATE() -->
        #{gmtCreated}, #{gmtModified},
        #{createdUserNo}, #{modifiedUserNo}
    )
</insert>
```

### 5.7 INSERT — 批量插入（`<foreach>` 标准写法）

```xml
<!-- ✅ 标准批量插入，兼容所有数据库 -->
<!-- ❌ 禁止用 open="begin" close="end;" —— 这是 Oracle PL/SQL 专属语法 -->
<insert id="insertBatch" parameterType="java.util.List">
    INSERT INTO TB_XXX (
        ID, NAME, STATE, TENANT_ID,
        GMT_CREATED, CREATED_USER_NO
    )
    <foreach collection="list" item="item" separator="UNION ALL">
        SELECT
            #{item.id}, #{item.name}, #{item.state}, #{item.tenantId},
            #{item.gmtCreated}, #{item.createdUserNo}
        FROM DUAL
    </foreach>
</insert>
```

> **注意**：部分数据库（如 MySQL）支持 `VALUES (..),(..),(..)` 多值语法，但 Oracle 不支持。
>
> 若只需兼容 MySQL/PostgreSQL，可用：
> ```xml
> INSERT INTO TB_XXX (ID, NAME) VALUES
> <foreach collection="list" item="item" separator=",">
>     (#{item.id}, #{item.name})
> </foreach>
> ```
> **推荐方案**：DAO 提供真正的批量写接口，并按项目已支持的跨库批量能力实现；数据量大时在 Java 层分批，但每批仍执行一次批量提交。禁止在循环中逐条调用 `insert()`。

### 5.8 UPDATE — 动态单条更新（`<set>`）

```xml
<update id="update" parameterType="com.szkingdom.audit.module.xxx.pojo.Xxx">
    UPDATE TB_XXX
    <!-- ✅ <set> 自动去掉末尾多余逗号 -->
    <set>
        <if test="name != null and name != ''">NAME = #{name},</if>
        <if test="state != null">STATE = #{state},</if>
        <!-- ✅ 时间由 Java 层传入，禁止 NOW()/SYSDATE() -->
        <if test="gmtModified != null">GMT_MODIFIED = #{gmtModified},</if>
        <if test="modifiedUserNo != null">MODIFIED_USER_NO = #{modifiedUserNo},</if>
    </set>
    WHERE ID = #{id}
</update>
```

### 5.9 UPDATE — 批量更新（跨库兼容方案）

```xml
<!-- ❌ 禁止（Oracle PL/SQL 专属，MySQL/PostgreSQL 不支持）：
<update id="updateBatch">
    <foreach open="begin" close="end;" separator=";">
        UPDATE TB_XXX SET ... WHERE ID = #{item.id}
    </foreach>
</update>
-->

<!-- ✅ 方案1：XML 中用 <foreach> 但不用 begin/end（依赖 allowMultiQueries=true，不推荐）-->
<!-- ✅ 方案2（推荐）：DAO 提供批量更新接口；Java 层只负责按容量分批，每批一次提交 -->
```

**Java 层分批更新标准写法：**
```java
/**
 * 分批更新业务对象，避免单次参数过多且不产生逐条数据库提交。
 *
 * @param entities 已完成业务校验和审计字段填充的实体
 */
@Transactional(rollbackFor = Exception.class)
public void updateBatch(List<Xxx> entities) {
    // 第一步：空集合直接结束，避免生成无效 SQL。
    if (CollectionUtils.isEmpty(entities)) {
        return;
    }

    // 第二步：按数据库参数容量分批，每批仍使用一次批量更新。
    List<List<Xxx>> partitions = ListUtils.partition(entities, 500);
    for (List<Xxx> partition : partitions) {
        xxxDao.updateBatch(partition);
    }
}
```

### 5.10 DELETE — 单条 / 批量删除

```xml
<!-- 单条删除（逻辑删除优先，物理删除慎用）-->
<update id="deleteById">
    UPDATE TB_XXX SET STATE = '0', GMT_MODIFIED = #{gmtModified}
    WHERE ID = #{id}
</update>

<!-- ✅ 批量逻辑删除 -->
<update id="deleteBatch" parameterType="java.util.List">
    UPDATE TB_XXX SET STATE = '0'
    WHERE ID IN
    <foreach collection="list" item="id" open="(" separator="," close=")">
        #{id}
    </foreach>
</update>

<!-- ✅ 按关联ID物理删除（关联表专用）-->
<delete id="deleteByRelatedId">
    DELETE FROM TB_XXX_LINK WHERE RELATED_ID = #{relatedId}
</delete>

<!-- ✅ 按多个关联ID批量物理删除 -->
<delete id="deleteByRelatedIds" parameterType="java.util.List">
    DELETE FROM TB_XXX_LINK
    WHERE RELATED_ID IN
    <foreach collection="list" item="id" open="(" separator="," close=")">
        #{id}
    </foreach>
</delete>
```

---

### 5.11 禁止使用的数据库专属函数（完整清单）

| 禁止写法 | 所属数据库 | 正确替代方案 |
|---------|-----------|-------------|
| `NOW()`, `SYSDATE()` | MySQL | Java层传入 `new Timestamp(System.currentTimeMillis())` |
| `SYSDATE`, `SYSTIMESTAMP` | Oracle | Java层传入 Timestamp |
| `GETDATE()` | SQL Server | Java层传入 Timestamp |
| `IFNULL(a, b)` | MySQL | `COALESCE(a, b)` |
| `NVL(a, b)` | Oracle | `COALESCE(a, b)` |
| `ISNULL(a, b)` | SQL Server | `COALESCE(a, b)` |
| `LIMIT n` | MySQL/PostgreSQL | 使用 PageHelper（禁止写在XML） |
| `ROWNUM <= n` | Oracle | 使用 PageHelper |
| `TOP n` | SQL Server | 使用 PageHelper |
| `AUTO_INCREMENT` | MySQL | Java层 `idGenerator.nextId()` |
| `SEQUENCE.nextval` | Oracle | Java层 `idGenerator.nextId()` |
| `DATE_FORMAT(d, '%Y-%m-%d')` | MySQL | Java层格式化后传字符串参数 |
| `STR_TO_DATE(s, '%Y-%m-%d')` | MySQL | Java层解析后传 Timestamp 参数 |
| `TO_CHAR(d, 'YYYY-MM-DD')` | Oracle | Java层格式化后传字符串参数 |
| `TO_DATE(s, 'YYYY-MM-DD')` | Oracle | Java层解析后传 Timestamp 参数 |
| `CONVERT(VARCHAR, d, 120)` | SQL Server | Java层格式化后传字符串参数 |
| `GROUP_CONCAT(...)` | MySQL | Java层 `String.join(",", list)` |
| `LISTAGG(...)` | Oracle | Java层聚合字符串 |
| `CONCAT(a, STR_TO_DATE(...))` | MySQL | ❌ 拆分为 Java 层处理后传参 |
| `NULLS LAST` / `NULLS FIRST` | Oracle/PostgreSQL | `ORDER BY CASE WHEN col IS NULL THEN 1 ELSE 0 END` |
| `ROWID` | Oracle | 禁止使用，用业务主键 |
| `DUAL` 单独使用 | Oracle | 禁止依赖，批量INSERT见5.7说明 |
| `open="begin" close="end;"` | Oracle PL/SQL | 使用项目跨库批量能力或分批调用批量 DAO（见5.9）|

---

### 5.12 常见场景速查

| 场景 | 正确写法 |
|------|----------|
| 模糊查询 | `<bind name="xBind" value="'%' + x + '%'"/>` + `LIKE #{xBind}` |
| 动态WHERE | `<where>` 标签 |
| 动态UPDATE | `<set>` 标签 |
| 多条件分支 | `<choose><when><otherwise>` |
| SQL片段复用 | `<sql id="...">` + `<include refid="..."/>` |
| IN查询 | `<foreach open="(" separator="," close=")">` |
| 批量IN判空 | `<if test="ids != null and ids.size() > 0">` |
| NULL兜底 | `COALESCE(col, defaultVal)` |
| 时间传入 | Java层传 `Timestamp`，XML直接 `#{gmtCreated}` |
| 分页 | Java层 `PageHelper.startPage()`，XML不写LIMIT |
| 空值排序 | `ORDER BY CASE WHEN col IS NULL THEN '999' ELSE col END` |
| 批量更新 | Java层按容量分批 + 每批一次批量 DAO，不写 `begin...end` |
| 字符串拼接 | Java层完成，禁止在XML中用 `CONCAT(a, DATE_FORMAT(...))` |

---

## 批量操作注意事项

- `insertBatch` 返回 `Integer`（插入行数）
- `updateBatch` / `deleteBatch` 无返回值
- 先 delete 旧关联数据，再重新 insertBatch，避免重复
- 循环内不得调用 `idGenerator.nextId()` 或任何单条 Dao 查询、写入；主键必须一次批量申请
- **批量更新禁止在 XML 中使用 `open="begin" close="end;"`（Oracle专属）**，使用项目跨库批量能力；需要控制容量时按批次调用批量 DAO
- **批量插入必须使用批量 DAO**；需要控制容量时按批次调用批量 DAO，禁止循环逐条 `insert()`

---

## 当前用户与租户上下文

工程标准上下文类型：

```java
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
```

业务 Service 在入口处读取一次可信上下文。创建人、修改人、上传人、租户和角色不得从前端 VO 复制：

```java
/**
 * 获取当前已认证的操作上下文。
 *
 * @return 当前操作上下文
 * @throws IllegalArgumentException 用户未登录或租户上下文缺失时抛出
 */
private CurrentOperator requireCurrentOperator() {
    // 第一步：从认证上下文获取当前用户，不允许使用默认管理员兜底。
    TrustedPrincipal principal = AuthContextHolder.getPrincipal();
    Assert.notNull(principal, "当前用户未登录或登录状态已失效");
    Assert.hasText(principal.getUserNo(), "当前用户编号不存在");

    // 第二步：从租户上下文读取租户，不接受客户端传入的租户替代。
    String tenantId = TenantIdHolder.getTenantId(); 

    // 第三步：转换为模块内部强类型上下文，供本次业务链路复用。
    return CurrentOperator.builder()
        .userNo(principal.getUserNo())
        .userName(principal.getUserName())
        .tenantId(tenantId)
        .roles(principal.getAuthRoles())
        .build();
}
```

`CurrentOperator` 是 Service 内部对象，不直接作为前端返回值。角色集合只用于服务端权限判断。离线任务和消息消费没有登录上下文时，必须由专门的系统操作者组件或明确参数提供身份，并在日志中可追踪，禁止在 `principal == null` 时自动填充 `admin` 或 `SYSTEM`。

## Redis 临时文件上传、确认入库与下载

### 工程依据与目标流程

可参考现有整改模块的真实链路：

- `rectification/controller/RectificationController.java`：`/upload`、`/downLoad/{fileId}`。
- `rectification/service/impl/RectificationServiceImpl.java`：`uploadFile`、`downLoad`、`saveRectificationResultDetail`。
- `rectification/pojo/vo/RectificationFileInfoVo.java`：文件信息强类型对象。

现有代码只作为工程接入依据。新代码还必须补齐租户/上传人校验、文件安全校验、try-with-resources、事务提交后清理缓存和过期文件补偿。

标准生命周期：

```text
上传：MultipartFile
  -> 校验文件
  -> 生成 fileId
  -> 写入底层存储
  -> 强类型临时元数据写 Redis（TTL）
  -> 返回 fileId 和公开元数据，不返回真实路径

确认：业务提交携带 fileIds
  -> 批量解析 Redis/数据库文件信息
  -> 校验租户、上传人、状态和业务归属
  -> 批量写数据库元数据与业务关联
  -> 数据库事务提交成功后删除 Redis Key

下载：客户端只传 fileId
  -> Redis 临时信息优先、数据库正式信息兜底
  -> 校验租户与访问权限
  -> 服务端解析真实存储信息
  -> try-with-resources 流式下载
```

### 强类型对象

Redis 中保存内部对象，接口只返回公开对象。二者必须分开，避免序列化时意外暴露真实路径：

```java
@Data
@Builder
@ApiModel(value = "临时文件内部信息", description = "仅服务端和Redis使用")
public class TemporaryFileInfo {

    @ApiModelProperty(value = "文件ID", required = true)
    private String fileId;

    @ApiModelProperty(value = "原文件名", required = true)
    private String fileName;

    @ApiModelProperty(value = "真实存储定位信息", required = true, hidden = true)
    private String storageKey;

    @ApiModelProperty(value = "文件大小", required = true)
    private Long fileSize;

    @ApiModelProperty(value = "MIME类型", required = true)
    private String contentType;

    @ApiModelProperty(value = "租户ID", required = true, hidden = true)
    private String tenantId;

    @ApiModelProperty(value = "上传人编号", required = true, hidden = true)
    private String uploaderUserNo;

    @ApiModelProperty(value = "临时状态", required = true, hidden = true)
    private String state;
}

@Data
@Builder
@ApiModel(value = "文件上传结果", description = "返回给客户端的公开文件信息")
public class FileUploadVo {

    @NotBlank(message = "文件ID不能为空")
    @ApiModelProperty(value = "文件ID", required = true)
    private String fileId;

    @ApiModelProperty(value = "原文件名", required = true)
    private String fileName;

    @ApiModelProperty(value = "文件大小", required = true)
    private Long fileSize;

    @ApiModelProperty(value = "MIME类型", required = true)
    private String contentType;
}

@Data
@ApiModel(value = "文件确认入参", description = "客户确认业务数据时提交的文件ID")
public class FileConfirmVo {

    @NotEmpty(message = "文件ID列表不能为空")
    @ApiModelProperty(value = "文件ID列表", required = true)
    private List<@NotBlank(message = "文件ID不能为空") String> fileIds;
}
```

正式文件实体 `BusinessFile` 至少保存 `ID`、业务归属 ID、文件名、大小、MIME、真实存储定位信息、租户、上传人、创建时间和状态。表字段遵循模块统一的大写命名规则；真实存储定位信息只能由服务端从临时对象复制。

### Redis Key 和序列化

```java
private static final String TEMP_FILE_KEY_PREFIX = "AUDIT:TEMP_FILE:";
private static final Duration TEMP_FILE_TTL = Duration.ofHours(24L);

/**
 * 构建带租户隔离的临时文件缓存Key。
 *
 * @param tenantId 租户ID
 * @param fileId 文件ID
 * @return Redis缓存Key
 */
private String buildTemporaryFileKey(String tenantId, String fileId) {
    // 使用固定业务命名空间、租户和文件ID共同隔离缓存。
    return TEMP_FILE_KEY_PREFIX + tenantId + ":" + fileId;
}
```

Redis 值可以使用 JSON，但必须序列化/反序列化为 `TemporaryFileInfo`，不能用 `JSONObject`、`Map<String, Object>` 作为数据传输模型。

### 上传接口和服务

```java
/**
 * 上传文件到临时存储并返回公开文件信息。
 *
 * @param file 待上传文件
 * @return 文件上传结果
 */
@PostMapping("/files/upload")
@ApiOperation(value = "上传临时文件")
public Result<FileUploadVo> upload(@RequestPart("file") MultipartFile file) {
    // 将文件交给Service完成校验、存储和Redis暂存。
    return new Result<>(temporaryFileService.upload(file));
}

/**
 * 上传并暂存文件元数据。
 *
 * @param file 待上传文件
 * @return 不包含真实存储信息的上传结果
 */
@Override
public FileUploadVo upload(MultipartFile file) {
    // 第一步：读取可信用户和租户，并校验空文件、大小、文件名、扩展名和MIME白名单。
    CurrentOperator operator = requireCurrentOperator();
    fileSecurityValidator.validate(file);

    // 第二步：生成文件ID并保存到受控底层存储；存储组件负责路径规范化，禁止拼接客户端路径。
    String fileId = idGenerator.getId("AUDIT_TEMP_FILE");
    StoredFile storedFile = fileStorageService.store(fileId, file);

    // 第三步：构建强类型内部元数据并写入带TTL的Redis。
    TemporaryFileInfo temporaryFile = TemporaryFileInfo.builder()
        .fileId(fileId)
        .fileName(storedFile.getOriginalFileName())
        .storageKey(storedFile.getStorageKey())
        .fileSize(storedFile.getFileSize())
        .contentType(storedFile.getContentType())
        .tenantId(operator.getTenantId())
        .uploaderUserNo(operator.getUserNo())
        .state("TEMPORARY")
        .build();
    String cacheKey = buildTemporaryFileKey(operator.getTenantId(), fileId);
    redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(temporaryFile), TEMP_FILE_TTL);

    // 第四步：转换成公开VO，只返回ID和展示所需元数据。
    return FileUploadVo.builder()
        .fileId(temporaryFile.getFileId())
        .fileName(temporaryFile.getFileName())
        .fileSize(temporaryFile.getFileSize())
        .contentType(temporaryFile.getContentType())
        .build();
}
```

如果底层存储成功但 Redis 写入失败，上传方法必须删除刚写入的底层临时文件或登记补偿任务，不能留下永久孤儿文件。

### 客户确认后入库

业务新增/修改 VO 携带 `List<String> fileIds`。确认方法必须一次批量查询数据库中已正式存在的文件，剩余 ID 再读取 Redis；不得对每个 ID 发起单条数据库查询。Redis 可用 pipeline/multiGet，或封装批量临时文件读取方法。

```java
/**
 * 确认临时文件并建立正式业务关联。
 *
 * @param businessId 业务主键
 * @param confirmVo 文件确认入参
 */
@Override
@Transactional(rollbackFor = Exception.class)
public void confirmFiles(String businessId, FileConfirmVo confirmVo) {
    // 第一步：读取可信上下文，并对文件ID去重后批量解析正式和临时文件。
    CurrentOperator operator = requireCurrentOperator();
    List<String> fileIds = confirmVo.getFileIds().stream().distinct().collect(Collectors.toList());
    List<BusinessFile> existingFiles = businessFileDao.selectByIds(fileIds, operator.getTenantId());
    List<TemporaryFileInfo> temporaryFiles = temporaryFileRepository.findMissing(
        fileIds,
        existingFiles,
        operator.getTenantId()
    );

    // 第二步：校验租户、上传人、临时状态、文件存在性和当前业务访问权限。
    temporaryFiles.forEach(file -> file.assertConfirmableBy(operator));
    businessPermissionService.assertWritable(businessId, operator);

    // 第三步：一次申请所需主键并批量写入正式元数据和业务关联。
    List<String> ids = idGenerator.getIdList("AUDIT_BUSINESS_FILE", temporaryFiles.size());
    List<BusinessFile> files = BusinessFile.createBatch(
        ids,
        businessId,
        temporaryFiles,
        operator,
        new Timestamp(System.currentTimeMillis())
    );
    businessFileDao.insertBatch(files);

    // 第四步：注册事务提交后的Redis清理；事务回滚时保留临时信息供客户重试。
    afterCommitExecutor.execute(() -> temporaryFileRepository.deleteBatch(temporaryFiles));
}
```

`afterCommitExecutor` 必须基于 Spring 事务同步机制，在 `afterCommit` 阶段执行。不能在数据库提交前删除 Redis Key。删除缓存失败时记录可重试任务；底层文件已成为正式文件，不应随临时缓存删除。

### 按文件 ID 下载

```java
/**
 * 按文件ID下载文件。
 *
 * @param fileId 文件ID
 * @param response HTTP响应
 * @throws IOException 文件流读写失败时抛出
 */
@GetMapping("/files/{fileId}/download")
@ApiOperation(value = "下载文件")
public void download(
    @PathVariable("fileId") @NotBlank String fileId,
    HttpServletResponse response
) throws IOException {
    // 下载接口只接收文件ID，真实存储信息由Service解析。
    temporaryFileService.download(fileId, response);
}

/**
 * 解析文件真实存储信息并流式下载。
 *
 * @param fileId 文件ID
 * @param response HTTP响应
 * @throws IOException 文件流读写失败时抛出
 */
@Override
public void download(String fileId, HttpServletResponse response) throws IOException {
    // 第一步：读取可信上下文，直接读取Redis值；缓存未命中时批量能力之外可按主键查询正式文件。
    CurrentOperator operator = requireCurrentOperator();
    DownloadableFile file = temporaryFileRepository.find(fileId, operator.getTenantId())
        .map(DownloadableFile::fromTemporary)
        .orElseGet(() -> businessFileService.requireDownloadable(fileId, operator));

    // 第二步：校验租户、上传人或正式业务访问权限，并确认底层文件存在。
    file.assertDownloadableBy(operator);
    StoredFileResource resource = fileStorageService.open(file.getStorageKey());
    Assert.isTrue(resource.exists(), "文件内容不存在或已被清理");

    // 第三步：仅使用服务端元数据设置响应头，并以流方式写出文件内容。
    response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
    response.setContentLengthLong(resource.getContentLength());
    ContentDisposition disposition = ContentDisposition.attachment()
        .filename(file.getFileName(), StandardCharsets.UTF_8)
        .build();
    response.setHeader(HttpHeaders.CONTENT_DISPOSITION, disposition.toString());
    try (InputStream inputStream = resource.getInputStream();
         ServletOutputStream outputStream = response.getOutputStream()) {
        IOUtils.copy(inputStream, outputStream);
        outputStream.flush();
    }
}
```

不能先调用 `hasKey` 再 `get`，这会产生竞态和额外网络往返；直接 `get` 并判断空值。临时文件通常只允许同租户上传人下载，正式文件按业务授权下载。若业务允许同租户共享临时文件，必须把该规则显式实现为权限策略，不能只校验文件 ID。

### 清理与补偿

- Redis TTL 到期不等于底层文件自动删除；必须有定时清理任务或存储生命周期策略清理未确认文件。
- 确认入库后 Redis 清理失败，应重试清理缓存，但不能误删正式底层文件。
- 数据库事务无法回滚已经完成的磁盘/对象存储操作；上传、确认和清理都要设计幂等与补偿。
- 文件 ID 必须不可枚举或下载接口必须始终做完整授权；仅知道 ID 不代表具有下载权限。
- 日志只记录文件 ID、业务 ID和必要审计信息，不记录真实路径、访问密钥或文件正文。

---

## AuthCenter Feign 使用

```java
List<SysDictionaryItemDto> items = authCenterFeignClient.getDictItems("DICT_CODE").getBody();
```

---

## 多租户数据隔离

- 查询和写入所需租户统一取自 `TenantIdHolder.getTenantId()`，不得直接采信请求 VO 中的租户。
- DAO 查询条件、更新条件和删除条件都必须包含租户隔离；只在查询结果出来后做 Java 校验不足以防止越权更新。
- `onlyTenantDataFlag`：1=只查本租户，0=查全部（仅限已有且经过授权的接口，不能由普通客户端任意控制）。

---

## 分页查询（PageHelper）

```java
// Java层（如实现分页）
PageHelper.startPage(pageVo.getPageNum(), pageVo.getPageSize());
Page<Xxx> page = (Page<Xxx>) xxxDao.selectPage(pageVo);
return new PageListResult<>(page);
```

> XML 中禁止写 LIMIT/ROWNUM/TOP，一律由 PageHelper 自动处理分页逻辑。

---

## MyBatis XML Mapper 位置

```
src/main/resources/mapper/{module}/
├── XxxMapper.xml
└── ...
```
