---
name: law-module-java
description: 在 koca-server-it-audit 项目的 com.szkingdom.audit.module 包下的任意业务模块（如 law、audit、task 等）新增功能、修改业务逻辑、扩展接口。包含 Controller、Service、ServiceImpl、Dao、Pojo、kocavo（VO对象）等各层的编码规范和代码模板，以及 DDD 充血模型、强类型数据传输、方法注释、用户与租户上下文、文件上传暂存确认下载、数据校验、批量查询优化、SQL通用性等强制规范。当用户需要在任意业务模块下新增接口、修改业务逻辑、扩展功能时使用此 skill。
---

# koca-server-it-audit 业务模块 Java 开发指南

> 本规范适用于 `com.szkingdom.audit.module` 下所有业务模块（law、audit、task、baseline 等），以下示例用 `Xxx` 作为模块/实体占位符，开发时替换为对应名称。

---

## 模块通用目录结构

```
{module}/
├── controller/      # REST接口层
├── dao/             # MyBatis数据访问接口
├── feign/           # 远程调用
├── pojo/            # 领域对象
│   ├── kocavo/      # 入参VO（AddVo/ModifyVo/DelVo/PageVo/QueryVo）
│   ├── vo/          # 查询返回VO
│   ├── query/       # 复杂查询入参
│   └── constant/    # 枚举常量
└── service/
    ├── XxxService.java
    └── impl/XxxServiceImpl.java
```

---

## 强制开发规范

### 规范1：面向对象开发

- 业务逻辑**封装在对象方法中**，不要在 Service 里写面向过程的大段流程代码
- 相关数据与行为放在同一个类中，避免「贫血模型」（只有 getter/setter 的数据包）
- Service 之间通过接口调用，不直接 `new` 具体实现类

### 规范2：DDD 充血模型

**领域实体（pojo）应当承载业务行为**，而不仅是数据容器。将与实体强相关的逻辑写成实体的静态工厂方法或实例方法：

```java
// ✅ 正确：充血模型，实体自己知道如何构建自身
public class XxxEntity {
    /**
     * 从新增入参创建实体并初始化审计字段。
     *
     * @param addVo 新增入参
     * @param userId 当前用户编号
     * @param idGenerator 主键生成器
     * @return 初始化后的实体
     */
    public static XxxEntity createFrom(XxxAddVo addVo, String userId, IdGenerator idGenerator) {
        // 第一步：校验创建实体所需的核心字段。
        Assert.hasText(addVo.getName(), "名称不能为空");

        // 第二步：复制业务属性并生成主键。
        XxxEntity entity = new XxxEntity();
        BeanUtils.copyProperties(addVo, entity);
        entity.setId(idGenerator.nextId());

        // 第三步：初始化状态及创建审计信息。
        entity.setCreatedUserNo(userId);
        entity.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        entity.setState("1"); // 默认生效
        return entity;
    }

    /**
     * 应用修改内容并更新审计字段。
     *
     * @param modifyVo 修改入参
     * @param userId 当前用户编号
     */
    public void updateFrom(XxxModifyVo modifyVo, String userId) {
        // 第一步：校验目标主键并复制允许修改的属性。
        Assert.hasText(modifyVo.getId(), "主键不能为空");
        BeanUtils.copyProperties(modifyVo, this);

        // 第二步：补齐修改审计信息。
        this.setModifiedUserNo(userId);
        this.setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    /** 将实体标记为已删除。 */
    public void markDeleted() {
        // 将业务状态切换为删除状态，保留历史记录。
        this.setState("0");
    }

    /**
     * 判断实体是否有效。
     *
     * @return true表示有效，false表示无效
     */
    public boolean isActive() {
        // 统一按业务有效状态编码判断。
        return "1".equals(this.state);
    }
}

// ✅ Service 调用实体工厂方法，保持 Service 简洁
/**
 * 新增业务对象。
 *
 * @param addVo 新增入参
 * @return 新增影响行数
 */
@Override
@Transactional(rollbackFor = Exception.class)
public Integer add(XxxAddVo addVo) {
    // 第一步：获取当前操作用户。
    TrustedPrincipal principal = AuthContextHolder.getPrincipal();

    // 第二步：由领域实体完成创建和初始化。
    XxxEntity entity = XxxEntity.createFrom(addVo, principal.getUserNo(), idGenerator);

    // 第三步：持久化实体并返回影响行数。
    return xxxDao.insert(entity) ? 1 : 0;
}
```

### 规范3：数据校验（入参与查询结果均需校验）

**入参校验**：
```java
// 方式一：Spring Validation（推荐，Controller层）
@NotBlank(message = "名称不能为空")
private String name;

@NotNull(message = "类型不能为空")
private Integer type;

// Controller 启用
public Result<Integer> addXxx(@RequestBody @Validated XxxAddVo addVo) { ... }

// 方式二：业务代码中手动断言（Service/Entity层）
Assert.hasText(addVo.getId(), "主键不能为空");
Assert.notNull(addVo.getType(), "类型不能为空");
if (CollectionUtils.isEmpty(ids)) {
    return Collections.emptyList();
}
```

**查询结果校验**：
```java
// 修改/删除前必须查询确认数据存在
XxxEntity existing = xxxDao.selectByPrimaryKey(modifyVo.getId());
Assert.notNull(existing, "数据不存在，ID: " + modifyVo.getId());
Assert.isTrue(existing.isActive(), "数据已失效，不允许修改");
```

### 规范4：数据传输和展示必须使用强类型对象

- Controller 的请求和响应、Service 接口参数和返回值、远程调用契约以及页面展示数据必须使用明确的 Entity、Query、DTO、VO 或枚举。
- 禁止使用 `Map<String, Object>`、原始 `Map`、JSON 对象或键值动态资源结构代替业务请求对象、响应对象和展示对象。
- 禁止通过字符串键名承载稳定业务字段；稳定字段必须声明为具名属性，并添加 Swagger 和 Bean Validation 注解。
- `Map` 并非全面禁用：在方法内部进行计算、分组、索引、缓存、去重、图算法或批量关联时，可以使用带完整泛型的 `Map<K, V>`。
- 内部算法使用的 `Map` 不得直接越过 Controller、Service 或远程调用边界返回；离开计算过程前必须转换为强类型对象。

```java
// ❌ 错误：用Map作为接口传输和页面展示结构
public Result<Map<String, Object>> queryDetail(String id) {
    return new Result<>(detailService.queryDetail(id));
}

// ✅ 正确：接口边界使用强类型VO
public Result<XxxDetailVo> queryDetail(XxxIdVo idVo) {
    return new Result<>(xxxService.queryDetail(idVo.getId()));
}

// ✅ 正确：计算过程使用Map建立索引，最终仍返回强类型VO
Map<String, Related> relatedIndex = relatedList.stream()
    .collect(Collectors.toMap(Related::getId, Function.identity()));
List<XxxVo> result = buildTypedResult(items, relatedIndex);
```

### 规范5：每个方法必须有方法头注释和方法体步骤注释

- 所有手写方法都必须写 JavaDoc，包括 Controller、Service、ServiceImpl、Dao、Entity、VO 中的 `public`、`protected`、`private`、静态方法和领域行为方法。
- JavaDoc 至少说明方法用途；有参数和返回值时必须写 `@param`、`@return`，会抛出明确业务异常时写 `@throws`。
- 方法体必须写业务意图或执行步骤注释，不能只在方法头写一句后让读者猜流程。
- 包含两个及以上业务步骤的方法，按“第一步、第二步、第三步”标明顺序，像说明“把大象放进冰箱需要几步”一样明确。
- 注释必须解释业务目的、规则或步骤，禁止使用“赋值”“调用方法”“开始循环”等重复代码字面的无效注释。
- Lombok 自动生成的 getter、setter、构造方法不需要另写注释；覆写方法仍需在实现处写 JavaDoc，不能仅依赖接口注释。

```java
/**
 * 修改业务对象并校验并发版本。
 *
 * @param modifyVo 修改入参
 * @throws IllegalArgumentException 数据不存在、已失效或版本冲突时抛出
 */
@Override
@Transactional(rollbackFor = Exception.class)
public void modify(XxxModifyVo modifyVo) {
    // 第一步：查询当前数据，确认目标存在且仍可修改。
    Xxx existing = xxxDao.selectByPrimaryKey(modifyVo.getId());
    Assert.notNull(existing, "数据不存在");
    Assert.isTrue(existing.isActive(), "数据已失效，不允许修改");

    // 第二步：由领域对象应用本次变更并补齐审计信息。
    existing.updateFrom(modifyVo, currentUserNo());

    // 第三步：按乐观锁版本更新，防止覆盖其他用户的修改。
    Assert.isTrue(xxxDao.update(existing) == 1, "数据已被其他用户修改，请刷新后重试");
}
```

### 规范6：禁止在循环中查询或生成ID

**批量场景必须一次性查询；允许在计算过程中使用 Map 做内存关联，但最终传输和展示仍须转换为强类型对象**：

```java
// ❌ 错误：N+1 查询，严重性能问题
for (String id : ids) {
    Xxx item = xxxDao.selectByPrimaryKey(id);   // 循环查DB
    item.setRelatedName(relatedDao.selectById(item.getRelatedId()).getName()); // 再查
}

// ✅ 正确：一次性批量查询，用 Map 做内存关联
List<Xxx> list = xxxDao.selectByIds(ids);  // 一次批量查

List<String> relatedIds = list.stream()
    .map(Xxx::getRelatedId)
    .filter(StringUtils::isNotBlank)
    .distinct()
    .collect(Collectors.toList());

Map<String, Related> relatedMap = relatedDao.selectByIds(relatedIds)
    .stream()
    .collect(Collectors.toMap(Related::getId, Function.identity()));

list.forEach(item -> {
    Related related = relatedMap.get(item.getRelatedId());
    if (related != null) {
        item.setRelatedName(related.getName());
    }
});

// ✅ 批量生成ID：一次申请完整ID列表，再在内存中赋值
List<String> ids = idGenerator.getIdList("XXX_ENTITY", addVos.size());
List<XxxEntity> entities = new ArrayList<>();
for (int index = 0; index < addVos.size(); index++) {
    entities.add(XxxEntity.createFrom(addVos.get(index), ids.get(index), userNo));
}
xxxDao.insertBatch(entities);
```

### 规范7：SQL 必须跨数据库兼容

禁止使用任何特定数据库的语法和函数，必须使用标准 SQL：

| 禁止 | 替代方案 |
|------|----------|
| `NOW()` (MySQL) / `SYSDATE` (Oracle) | 在 Java 层传入 `new Timestamp(System.currentTimeMillis())` |
| `IFNULL(a, b)` (MySQL) | `CASE WHEN a IS NULL THEN b ELSE a END` 或 `COALESCE(a, b)` |
| `NVL(a, b)` (Oracle) | `COALESCE(a, b)` |
| `LIMIT n` (MySQL) | 使用 PageHelper 分页，不在 XML 写 LIMIT |
| `ROWNUM` (Oracle) | 使用 PageHelper 分页 |
| `ISNULL()` (SQL Server) | `COALESCE(a, b)` |
| `AUTO_INCREMENT` (MySQL) | 通过 Java `IdGenerator` 生成ID |
| `CONCAT_WS` / `GROUP_CONCAT` | 在 Java 层处理字符串拼接 |
| `DATE_FORMAT()` (MySQL) | 在 Java 层格式化日期，传字符串 |

**MyBatis XML 写法规范**：
```xml
<!-- ✅ 标准写法 -->
<if test="name != null and name != ''">
  AND NAME LIKE CONCAT('%', #{name}, '%')
</if>

<!-- ✅ 空值判断用 COALESCE -->
SELECT COALESCE(FIELD_A, '') AS fieldA FROM TABLE_XXX

<!-- ❌ 禁止 -->
AND CREATE_TIME >= NOW() - INTERVAL 7 DAY  <!-- MySQL专属 -->
AND ROWNUM <= 10                            <!-- Oracle专属 -->
```

### 规范8：复用已有方法，不重复造轮子

- 新增业务逻辑前，先检查同模块或 common 模块是否已有实现
- 跨模块功能通过注入对方 **Service 接口** 调用，不直接调用 Dao
- 相似批量操作提取为 `private` 辅助方法或工具类
- 不要在 `ServiceImpl` 中重复实现已有 Service 的功能

```java
// ✅ 复用已有 Service
@Autowired
private LawChapterService lawChapterService;  // 调用章节Service，不操作章节Dao

// ✅ 提取重复逻辑为私有方法
private List<XxxLink> buildLinks(List<String> userIds, String parentId, String userNo) {
    return userIds.stream().map(userId -> {
        XxxLink link = new XxxLink();
        link.setId(idGenerator.nextId());
        link.setParentId(parentId);
        link.setUserId(userId);
        link.setCreatedUserNo(userNo);
        link.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        return link;
    }).collect(Collectors.toList());
}
```

### 规范9：当前用户和租户必须从可信上下文获取

- 当前登录用户统一通过 `AuthContextHolder.getPrincipal()` 获取，租户统一通过 `TenantIdHolder.getTenantId()` 获取。
- 创建人、修改人、上传人、所属租户和角色权限不得信任前端传值；前端即使传入也不得直接落库或参与授权判断。
- 认证业务中 `TrustedPrincipal` 或租户为空时必须抛出明确异常，禁止静默使用 `admin`、`SYSTEM` 或其他默认身份。
- 只有明确的定时任务、消息消费等系统任务可以使用系统身份，并由专用组件或调用参数显式提供，不能伪装成当前登录用户。
- 在 Service 业务边界读取一次用户和租户信息，再以明确参数传给领域方法，避免深层方法反复读取线程上下文。
- 需要角色权限时使用 `TrustedPrincipal.getAuthRoles()` 或框架授权能力，禁止由客户端角色列表决定权限。

详细用法和强类型上下文示例见 [reference.md 的“当前用户与租户上下文”](reference.md#当前用户与租户上下文)。

### 规范10：文件必须按“临时上传、确认入库、按ID下载”管理

- 上传接口接收 `MultipartFile`，完成文件安全校验、生成文件 ID、写入底层存储，并将强类型临时文件元数据序列化到 Redis，设置明确 TTL。
- 上传响应只返回文件 ID、原文件名、大小、类型和临时状态；禁止返回真实磁盘路径、对象存储 Key、桶名或内部访问地址。
- 客户确认业务数据时只提交文件 ID；Service 必须校验文件存在、租户、上传人、临时状态及业务归属，再将文件元数据和业务关联写入数据库。
- 数据库事务成功后再删除 Redis 临时 Key。入库失败时保留临时信息供重试，并通过定时清理或补偿机制处理过期的底层文件。
- 下载接口只接收文件 ID。服务端按“Redis 临时信息优先、数据库正式信息兜底”解析真实存储信息，完成租户和访问权限校验后流式输出。
- 客户端传入的文件路径、存储 Key、文件名或 MIME 类型不得作为定位文件和授权的可信依据。
- 文件名、扩展名、MIME、大小、空文件和路径穿越必须校验；下载流必须使用 try-with-resources，响应文件名必须安全编码。
- Redis Key 必须包含业务命名空间和租户隔离信息，临时对象还必须保存上传人并在确认和下载时复核。

完整生命周期、强类型对象和 Controller/Service 模板见 [reference.md 的“Redis 临时文件上传、确认入库与下载”](reference.md#redis-临时文件上传确认入库与下载)。

### 规范11：JDK 17 编码规则

- 项目编译和运行基线统一为 JDK 17；新增代码只能使用 JDK 17 正式特性，禁止启用 preview 特性，禁止提交依赖更高 JDK 的语法或 API。
- 优先使用 JDK 17 能提升可读性和类型安全的正式特性，包括 `instanceof` 模式匹配、switch 表达式、文本块和局部变量类型推断；简单写法更清晰时保留原写法，禁止为了“现代化”机械改造。
- `record` 仅用于不可变、纯数据的内部 DTO、查询投影或值对象。MyBatis 实体、含 `createFrom()` / `updateFrom()` / 状态迁移的充血模型、依赖无参构造或 Setter 的框架对象禁止改成 `record`。
- `sealed` 仅用于子类型集合稳定且完全由当前模块控制的领域层次；插件扩展点、跨模块 SPI 和需要 Spring 动态扩展的接口不得封闭。
- 不可变列表可以使用 `Stream.toList()`；后续需要增删时继续使用 `Collectors.toList()` 或显式收集到 `ArrayList`。禁止假设 `Stream.toList()` 的结果可变。
- 新增的纯业务时间优先按语义选择 `LocalDate`、`LocalDateTime` 或 `Instant`；现有数据库、Excel 和接口契约中的 `Timestamp` 保持不变，只在边界集中转换，禁止无业务依据批量替换。
- `Optional<T>` 仅用于明确表达“查询结果可能不存在”的返回值；禁止作为 Entity、DTO、VO 字段、方法参数或集合元素。集合查询返回空集合，不返回 `null` 或 `Optional<List<T>>`。
- Stream 流水线只能执行无副作用的内存计算；数据库查询、远程调用、ID 生成、逐条写入和复杂状态迁移不得放入 Stream。
- 禁止使用 `sun.*`、`com.sun.*` 等 JDK 内部 API。JAXB、Activation 等 JDK 17 不再内置的能力必须声明显式依赖，不得用内部实现替代。
- 遇到强封装导致的反射访问问题时，优先升级或修正依赖；确需 `--add-opens` 时必须限制到具体模块和包，并记录原因，禁止全量开放。

---

## 文件头注释（必须）

```java
/*
 * <p>文件名称: XxxXxx.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
```

---

## 各层代码模板

### 实体类（充血模型）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value=" Xxx对象", description="表描述")
public class Xxx {
    @ApiModelProperty(value = "主键")
    private String id;
    // ... 业务字段 ...
    @ApiModelProperty(value = "状态: 0删除 1生效 2失效 3历史版本")
    private String state;
    @ApiModelProperty(value = "创建人") 
    private String createdUserNo;
    @ExcelDateFormat 
    private Timestamp gmtCreated;
    @ApiModelProperty(value = "更新人")
    private String modifiedUserNo;
    @ExcelDateFormat 
    private Timestamp gmtModified;
    @ApiModelProperty(value = "乐观锁") 
    private Integer revision;

    /** 静态工厂：从AddVo创建实体（充血模型） */
    public static Xxx createFrom(XxxAddVo addVo, String userId, IdGenerator idGenerator) {
        Assert.hasText(addVo.getXxx(), "xxx不能为空");
        Xxx entity = new Xxx();
        BeanUtils.copyProperties(addVo, entity);
        entity.setId(idGenerator.nextId());
        entity.setCreatedUserNo(userId);
        entity.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        entity.setState("1");
        return entity;
    }

    /** 实例方法：应用修改（充血模型） */
    public void updateFrom(XxxModifyVo modifyVo, String userId) {
        BeanUtils.copyProperties(modifyVo, this);
        this.setModifiedUserNo(userId);
        this.setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public boolean isActive() { return "1".equals(this.state); }

    //ManualAddContentB
    //ManualAddContentE
}
```

> 时间字段格式注解（含日期的业务字段必加）：
> ```java
> @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
> @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
> @ExcelDateFormat
> private Timestamp xxxTime;
> ```

### Controller 层

```java
@RestController("xxxController")
@RequestMapping("/xxx")
@Api(tags = "表描述")
@Validated
public class XxxController {
    @Autowired private XxxService xxxService;

    @PostMapping("/add")
    @ApiOperation(value = "增 addXxx", notes = "")
    public Result<Integer> addXxx(@RequestBody @Validated XxxAddVo addVo) {
        return new Result<>(xxxService.add(addVo));
    }

    @DeleteMapping("/delete")
    @ApiOperation(value = "删 deleteXxx", notes = "")
    public Result<String> deleteXxx(@RequestBody XxxDelVo delVo) {
        xxxService.remove(delVo);
        return new Result<>();
    }

    @PutMapping("/modify")
    @ApiOperation(value = "改 modifyXxx", notes = "")
    public Result<String> modifyXxx(@RequestBody @Validated XxxModifyVo modifyVo) {
        xxxService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/queryByPrimaryKey")
    @ApiOperation(value = "查询通过id queryByPrimaryKeyXxx", notes = "")
    public Result<Xxx> queryByPrimaryKey(@RequestBody String id) {
        Result<Xxx> result = new Result<>(xxxService.queryByPrimaryKey(id));
        result.setMsg("成功");
        return result;
    }

    @PostMapping("/query")
    @ApiOperation(value = "查 queryXxx", notes = "")
    public ListResult<Xxx> queryXxx(@RequestBody XxxQueryVo queryVo) {
        return new ListResult<>(xxxService.queryAll(queryVo));
    }

    @PostMapping("/queryPage")
    @ApiOperation(value = "分页查 queryXxxPage", notes = "")
    public PageListResult<Xxx> queryXxxPage(@RequestBody XxxPageVo pageVo) {
        PageListResult<Xxx> result = xxxService.queryPage(pageVo);
        result.setMsg("成功");
        return result;
    }
}
```

**Controller 注意事项**：
- 需要当前用户：`TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();`
- 需要租户ID：`queryVo.setTenantId(TenantIdHolder.getTenantId());`

### Service 接口层

```java
/**
 * 对表XXX服务接口定义。
 * @author Administrator
 * @version 1.0.0, 2024/07/10
 */
public interface XxxService {
    /**
     * 新增业务对象。
     *
     * @param addVo 新增入参
     * @return 新增影响行数
     */
    Integer add(XxxAddVo addVo);
    /**
     * 修改业务对象，修改前校验数据存在且可用。
     *
     * @param modifyVo 修改入参
     */
    void modify(XxxModifyVo modifyVo);
    /**
     * 删除业务对象。
     *
     * @param delVo 删除入参
     */
    void remove(XxxDelVo delVo);
    /**
     * 根据主键查询业务对象。
     *
     * @param id 主键
     * @return 业务对象
     */
    Xxx queryByPrimaryKey(String id);
    /**
     * 批量根据主键查询业务对象，禁止在循环中调用单条查询。
     *
     * @param ids 主键集合
     * @return 业务对象集合
     */
    List<Xxx> queryByIds(List<String> ids);
    /**
     * 按条件查询业务对象。
     *
     * @param queryVo 查询条件
     * @return 业务对象集合
     */
    List<Xxx> queryAll(XxxQueryVo queryVo);
    /**
     * 分页查询业务对象。
     *
     * @param pageVo 分页条件
     * @return 分页结果
     */
    PageListResult<Xxx> queryPage(XxxPageVo pageVo);
}
```

### ServiceImpl 实现层

```java
@Service("xxxService")
public class XxxServiceImpl implements XxxService {

    @Resource private IdGenerator idGenerator;
    @Resource private XxxDao xxxDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer add(XxxAddVo addVo) {
        // 规范3：入参校验 + 规范2：充血模型工厂方法
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Xxx entity = Xxx.createFrom(addVo, principal.getUserNo(), idGenerator);
        return xxxDao.insert(entity) ? 1 : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(XxxModifyVo modifyVo) {
        // 规范3：修改前校验数据存在且可用
        Xxx existing = xxxDao.selectByPrimaryKey(modifyVo.getId());
        Assert.notNull(existing, "数据不存在");
        Assert.isTrue(existing.isActive(), "数据已失效，不允许修改");
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        // 规范2：充血模型，更新逻辑在实体内
        existing.updateFrom(modifyVo, principal.getUserNo());
        xxxDao.update(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(XxxDelVo delVo) {
        Assert.hasText(delVo.getId(), "主键不能为空");
        xxxDao.delete(delVo);
    }

    @Override
    public Xxx queryByPrimaryKey(String id) {
        Assert.hasText(id, "主键不能为空");
        return xxxDao.selectByPrimaryKey(id);
    }

    @Override
    public List<Xxx> queryByIds(List<String> ids) {
        // 规范6：批量查询
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return xxxDao.selectByIds(ids);
    }

    @Override
    public List<Xxx> queryAll(XxxQueryVo queryVo) {
        return xxxDao.selectAll(queryVo);
    }

    @Override
    public PageListResult<Xxx> queryPage(XxxPageVo pageVo) {
        PageHelper.startPage(pageVo.getPageNum(), pageVo.getPageSize());
        Page<Xxx> page = (Page<Xxx>) xxxDao.selectPage(pageVo);
        return new PageListResult<>(page);
    }
}
```

### Dao 接口层

```java
public interface XxxDao {
    /** 根据主键查询业务对象。 */
    Xxx selectByPrimaryKey(@Param("id") String id);
    /** 批量查询业务对象。 */
    List<Xxx> selectByIds(@Param("ids") List<String> ids);
    /** 新增业务对象。 */
    boolean insert(Xxx xxx);
    /** 按乐观锁版本更新业务对象。 */
    boolean update(Xxx xxx);
    /** 删除业务对象。 */
    boolean delete(XxxDelVo delVo);
    /** 批量新增业务对象。 */
    Integer insertBatch(List<Xxx> list);
    /** 批量更新业务对象。 */
    void updateBatch(List<Xxx> list);
    /** 批量删除业务对象。 */
    void deleteBatch(List<Xxx> list);
    /** 分页查询业务对象。 */
    List<Xxx> selectPage(XxxPageVo pageVo);
    /** 按条件查询业务对象。 */
    List<Xxx> selectAll(XxxQueryVo queryVo);
}
```

**对应 Mapper XML 批量查询片段（规范7：跨库兼容）**：
```xml
<select id="selectByIds" resultType="com.szkingdom.audit.module.{module}.pojo.Xxx">
    SELECT * FROM TB_XXX
    WHERE ID IN
    <foreach collection="ids" item="id" open="(" separator="," close=")">
        #{id}
    </foreach>
</select>
```

### kocavo 入参VO

```java
@Data
@ApiModel("新增对象")
public class XxxAddVo {
    @NotBlank(message = "xxx不能为空")
    @ApiModelProperty(value = "字段说明", required = true)
    private String xxx;
}

@Data
@ApiModel("修改对象")
public class XxxModifyVo {
    @NotBlank(message = "主键不能为空")
    @ApiModelProperty(value = "主键", required = true)
    private String id;
}

@Data
@ApiModel("删除对象")
public class XxxDelVo {
    @NotBlank(message = "主键不能为空")
    @ApiModelProperty(value = "主键", required = true)
    private String id;
}

@Data
@ApiModel("分页查询对象")
public class XxxPageVo {
    @ApiModelProperty(value = "页码")
    private Integer pageNum = 1;
    @ApiModelProperty(value = "每页数量")
    private Integer pageSize = 10;
}
```

---

## 常用返回类型

| 场景 | 返回类型 |
|------|----------|
| 单个对象 | `Result<T>` |
| 列表 | `ListResult<T>` |
| 分页列表 | `PageListResult<T>` |
| 无返回体 | `Result<String>`，`return new Result<>()` |
| 增（返回行数）| `Result<Integer>` |

---

## 关键依赖（按需注入）

```java
@Resource 
private IdGenerator idGenerator;                        // ID生成
@Resource 
private RedisTemplate<String, String> redisTemplate;    // 缓存
@Autowired 
AuthCenterFeignClient authCenterFeignClient;            // Feign远程
TrustedPrincipal principal = AuthContextHolder.getPrincipal();    // 当前用户
String tenantId = TenantIdHolder.getTenantId();                   // 租户ID
```

---

## 开发检查清单

- [ ] **规范1**：业务逻辑封装·在对象方法中，Service 保持简洁
- [ ] **规范2**：实体类包含 `createFrom()` 工厂方法和 `updateFrom()` 实例方法
- [ ] **规范3**：Controller 的写操作 VO 加 `@Validated`；Service 修改前查库校验数据存在且有效
- [ ] **规范4**：Controller、Service、远程调用和展示边界均使用强类型对象，没有用 Map 或动态键值结构代替 DTO/VO
- [ ] **规范4**：Map 仅用于方法内部计算、算法、索引或批量关联，并在离开计算边界前转换为强类型对象
- [ ] **规范5**：每个手写方法均有 JavaDoc，参数、返回值和异常说明完整
- [ ] **规范5**：方法体有业务意图注释；多步骤业务流程按“第一步、第二步……”标明执行顺序
- [ ] **规范6**：无循环查询、循环生成ID和循环提交；批量场景一次查询、一次申请ID、批量写入
- [ ] **规范7**：XML 中无 `NOW()` / `LIMIT` / `ROWNUM` 等数据库专属语法，因为需要适配多个数据库
- [ ] **规范8**：没有重复实现已有 Service 的功能，复杂重复逻辑提取为私有方法
- [ ] **规范9**：用户、租户和角色均来自可信上下文，不采信前端审计字段，认证上下文为空时没有默认管理员兜底
- [ ] **规范10**：上传只返回文件ID和公开元数据；确认后才入库；下载仅凭文件ID解析真实存储信息并执行权限校验
- [ ] **规范10**：临时文件 Redis Key 和对象包含租户、上传人及 TTL；事务成功后清缓存，失败可重试，过期底层文件有清理或补偿方案
- [ ] 跨资源调用使用对方 Service 接口，不直接调用对方 DAO
- [ ] 写操作事务边界完整；批量操作使用批量方法，数据量大时按明确分批策略处理
- [ ] 文件头注释完整
- [ ] 事务方法加 `@Transactional(rollbackFor = Exception.class)`
- [ ] 实体类时间字段加 `@ExcelDateFormat`
- [ ] pojo 末尾保留 `//ManualAddContentB` 和 `//ManualAddContentE`

- [ ] **规范11**：编译与运行基线为 JDK 17，未使用 preview、更高版本 API 或 JDK 内部 API
- [ ] **规范11**：未将充血模型、MyBatis 实体或依赖无参构造/Setter 的对象机械改成 `record`
- [ ] **规范11**：`Stream.toList()`、时间 API、`Optional`、模式匹配和 switch 表达式均符合适用边界

## 详细参考资料

- 完整模块接口索引见：[reference.md](reference.md)
