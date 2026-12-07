# 集成说明

## 前端集成

【流程管理】模块分为新版和旧版本，新版本使用vue3开发，未来我们也主要针对新版【流程管理】进行迭代和维护，对于旧版本，只做有限度的Bug修复。

基于 `vue3` 和 `@szkingdom.koca/template` 搭建的项目直接通过 `@szkingdom.koca/cli` 脚手架工具将源码引入到项目中。

对于没有使用 `vue3` 框架的项目也可以通过iframe等其他方式引入。

### 新版流程管理的集成方式

#### 通过 kc 脚手架集成

- 要求：项目基于 koca-template 创建（以6.0版本举例，建议使用集成时的最新版本）

  - 相关依赖版本：

    

    ```
    {
      "dependencies": {
        "@szkingdom.koca.pro/json-editor": "5.3.0",
        "@szkingdom.koca.pro/process-designer": "6.0.0",
        "@szkingdom.koca.pro/richtext": "5.3.0",
        "@szkingdom.koca/icons-vue": "5.3.0",
        "@szkingdom.koca/lowcode-engine": "6.0.0",
        "@szkingdom.koca/template": "6.0.0",
        "@szkingdom.koca/ui": "6.0.0",
        "vue": "3.4.19",
        "vue-router": "4.4.3"
      },
      devDependencies: {
        "@szkingdom.koca/bundler-vite": "6.0.0",
        "@szkingdom.koca/eslint-config": "5.0.0",
        "vite": "5.4.2",
      }
    }
    ```

- 步骤：

  1. 通过 `kc create` 命令，创建一个koca工程，选择 `admin-workflow-new` 模块，生成的工程下的`${project}/src/projects` 下的目录，，将这些目录移动到项目中

     

     ```
     - admin-message [消息推送]
     - admin-workflow-new [工作流的核心页面]
     - workflow-adaptor [工作流部分功能的适配器，可以不用]
     - workflow-card [工作流运行时流程详情的卡片]
     - workflow-mobile [移动端工作流卡片，没有移动端需求可以不要]
     ```

  2. 将 `${project}/src/router/routes/admin-workflow-new.ts` 文件移动到项目中对应位置

  3. 目标项目的 `vite.config.ts` 文件改造，需要配置前端应用的多入口

     

     ```
     rollupOptions: {
       input: {
         entry: resolve(__dirname, "index.html"),
           /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */
           card: resolve(__dirname, "card.html"),
             /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
       },
     },
     ```

  4. 引入 public 下 lowcode 文件夹或在项目执行下面命令

     

     ```
     > pnpm install // 安装项目依赖
     > pnpm cp-lowcode // 将低码渲染引擎复制到 public/lowcode 文件夹
     ```

#### 通过 kc add 集成

- 要求：项目基于 koca-template 创建
- 步骤
  1. 在目标项目的根目录下，执行 `kc add` ，替代**【通过 kc 脚手架集成】**的第一步
  2. 后续参考**【通过 kc 脚手架集成】**

#### 非 `@szkingdom.koca/template` 搭建的项目

这种方式，需要创建出一个KOCA项目，通过iframe方式在工作项目中集成该KOCA项目，集成方式参考：[【KOCA文档】](http://koca.szkingdom.com:8888/frame/frame/scenario/嵌入第三方平台)

#### 【流程管理】前端页面

- 流程开发
  - 流程开发
    - 流程图模板：/admin-workflow-new/views/runManagement/ProcessTemplate.vue
  - 流程方案配置：/admin-workflow-new/views/config/ProcessConfig.vue
  - 流程运行管理
    - 发起流程：/admin-workflow-new/views/runManagement/Launch.vue
    - 我的待办：/admin-workflow-new/views/runManagement/Backlog.vue
    - 草稿箱：/admin-workflow-new/views/runManagement/Draft.vue
    - 我的已办：/admin-workflow-new/views/runManagement/HaveDone.vue
    - 我的发起：/admin-workflow-new/views/runManagement/MyApplyList.vue
    - 抄送：/admin-workflow-new/views/runManagement/MyDuplicate.vue
- 工作流表单
  - 工作流表单管理：/admin-workflow-new/views/page-manage/index.tsx

------

### 老版本流程管理的集成方式

使用KOCA脚手架1.5以上版本构建项目，勾选流程管理模块或全量选择模块



```
kc create '项目名称'
选择流程管理模块（默认已勾选）
```

已有项目引入流程管理模块：

在系统菜单管理中添加流程管理模块，然后添加子菜单

Koca流程管理路径：（注意加载类型选择html页面）

- 流程开发
  - 流程图
    - 流程图模板：external/workflow/index.html#/workflow/processDev/flowChart/template
    - 流程图实例：external/workflow/index.html#/workflow/processDev/flowChart/instance
  - 业务对象设计：external/workflow/index.html#/workflow/processDev/bizObj
  - 表单页面
    - 表单页面模板：external/workflow/index.html#/workflow/processDev/formPage/template
    - 表单页面实例：external/workflow/index.html#/workflow/processDev/formPage/instance
  - 接口管理：external/workflow/index.html#/workflow/processDev/bean
- 流程方案配置：external/workflow/index.html#/workflow/processSolution
- 流程运行管理
  - 发起流程：external/workflow/index.html#/workflow/processRun/processStart
  - 待办事项：external/workflow/index.html#/workflow/processRun/processTodo
  - 草稿箱：external/workflow/index.html#/workflow/processRun/processDrafts
  - 我的已办：external/workflow/index.html#/workflow/processRun/processFinished
  - 我的申请：external/workflow/index.html#/workflow/processRun/processApplied
  - 流程代理：external/workflow/index.html#/workflow/processRun/processAgent
  - 抄送事项：external/workflow/index.html#/workflow/processRun/processCarbonCopy
- 流程监控
  - 流程实例监控：external/workflow/index.html#/workflow/monitor/processInstanceMonitor
  - 任务实例监控：external/workflow/index.html#/workflow/monitor/taskInstanceMonitor

## pom依赖

### 流程管理基本依赖

*注意：5.2.0版本开始，流程管理组件底层支持flowable或者camunda，原坐标仍依赖flowable，可正常使用。

基本依赖包含流程管理功能代码、对接需要实现的接口定义和其默认实现。



```
flowable引擎
<dependency>
   <groupId>com.szkingdom.koca.admin</groupId>
   <artifactId>koca-admin-workflow-boot-starter</artifactId>
</dependency>

camunda引擎
<dependency>
   <groupId>com.szkingdom.koca.admin</groupId>
   <artifactId>koca-admin-workflow-boot-starter-camunda</artifactId>
</dependency>
```

对接需要实现的接口, 详细接口说明定义见[工作流Module适配](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/component/Admin_Workflow_Adapter/Component_Details/Module_Adapter_API/README.html)

- com.szkingdom.workflow.service.adapter.GroupService 获取流程运行各个阶段的用户信息
- com.szkingdom.workflow.service.adapter.CommonParamProvider 获取当前登录账者用户

### 流程管理依赖使用

例如，koca中使用工作流依赖如下，除了工作流基本依赖外，额外依赖user包，用于获取对接koca用户信息及登录用户。



```
<dependency>
<groupId>com.szkingdom.koca.admin</groupId>
<artifactId>koca-admin-workflow-boot-starter</artifactId>
</dependency>

<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-user</artifactId>
</dependency>
```

GroupService 和 CommonParamProvider 对接实现接口如下:



```
@Component("koca-workflow-commonparam-provider")
public class KocaCommonParamProvider implements CommonParamProvider {
   //... 省略
}
```



```
public class KocaGroupServiceImpl implements GroupService {
    //...省略
}
```

对于koca用户可直接使用已经使用的工作流对koca的适配包，可直接使用如下依赖包，里面已经包含适配层的实现：



```
<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-workflow-adapter</artifactId>
</dependency>
```

如果想使用camunda引擎，可在适配包基础上排除flowable包，额外引入camunda包，如下：



```
<dependency>
            <groupId>com.szkingdom.koca.admin</groupId>
            <artifactId>koca-admin-workflow-adapter</artifactId>
            <exclusions>
                <exclusion>
                    <groupId>com.szkingdom.koca.admin</groupId>
                    <artifactId>koca-admin-workflow-flowable-engine</artifactId>
                </exclusion>
            </exclusions>
        </dependency>
        <dependency>
            <groupId>com.szkingdom.koca.admin</groupId>
            <artifactId>koca-admin-workflow-camunda-engine</artifactId>
        </dependency>
```

## 配置说明



```
spring:
  liquibase:
    enabled: false # 关闭liquibase 解决由于liquibase启动报错问题 2.4.2-RELEASE 版本已在程序中主动关闭，无需再写配置关闭
    
workflow:
  useFormProperty: false # 打开开始节点和用户任务节点的流程变量功能，默认关闭，打开以后，开始节点处配置的流程变量会全部转化为运行时流程变量，并设置相应的默认值；开始节点配置的流程变量为流程运行过程中全量流程变量，不允许再设置其他流程变量；用户任务配置的流程变量会覆盖运行时流程变量；用户传参的流程变量将会覆盖在节点出配置的流程变量值。
  result-convert:
    enabled: false # 默认值为false 为true代表将接口数据按照koca协议进行返回
  candidateGroupAdditionalUser: false #默认为true，为false为在设置完成人为候选组的时候，候选组里面的人不会额外插入库，会导致候选组里面的人查询与与自己相关的流程时不再查询到该记录，不需要该查询的业务建议设置为false.
  asyncExecutorActivate: true #关闭后台定时任务 默认值为true 默认打开

koca:
  mybatis:
    page-advisor: execution(* com.szkingdom..*dao..*(..)) || execution(* com.szkingdom..*mapper..*(..)) || || execution (* com.yourproject..*mapper..*(..))
  #配置mybatis对应的扫描点（新版工作流引用表单模块需加）

mybatis:
  configuration:
    map-underscore-to-camel-case: true #配置mybatis印射关系（新版工作流引用表单模块需加）
    call-setters-on-nulls: true
    
pagehelper:
  pageSizeZero: true # pagehelper配置，使原分页接口支持列表查询（新版工作流需加）
```

## 数据库脚本

导入数据库脚本，创建数据表

执行db文件夹下 **admin_workflow** 模块的脚本。该模块下的脚本分为camunda、common、flowable三部分，底层使用flowable，则执行common和flowable两部分脚本；若底层使用camunda，则执行common和camunda两部分脚本。

## 老版流程管理升级

该模块主要说明旧版流程管理如何升级到新版流程管理。

版本说明：

- 旧版流程管理：指KOCA 4.4.0版本及及以前（即workflow-boot-starter 2.5.8-RELEASE版本及以前）
- 新版流程管理：指KOCA 4.6.0版本及以后（即koca-admin-workflow-boot-starter 4.6.0 版本即以后）

问题说明及解决方案：流程管理升级至新版本后，主要存在两处无法兼容的地方。

- 流程图展示问题：新版流程图使用antvX6绘制,老版流程图使用的是bpmn，两者绘图的数据结构不一致且无法兼容。 处理方案：流程图展示问题通过数据区分，使用不同的页面进行展示
- 原流程管理的表单模块：原流程管理的表单分为系统表单和url表单，这块内容已在新版流程管理中废弃，而新版流程管理使用的是低码模块的表单页面，两者无法兼容。 处理方案：对于原流程管理中的系统表单，不再进行兼容，原流程管理的url表单，在新版流程管理中进行支持

总结及建议：

- 不兼容：
  - 老版系统表单不能使用
- 兼容：
  - 老版流程模板正常使用
  - 老版流程模板方案正常使用（流程方案中若之前有选中某流程模板，该字段不再正确显示，因为老版流程模板实例不再继续使用（该菜单已被屏蔽，不再使用）,但不影响使用）
  - 老版流程图正常使用
  - 其余未说明功能均正常使用
- 建议：升级流程版本后，老版流程数据勿继续修改，有新功能直接另建流程，使用新版流程管理。

**开发说明：** 为兼容老版流程图，V5.0.0版本开始，新版流程管理前端在创建流程图模板时和流程方案时，额外添加了字段标识，用以进行数据区分。分为流程模板和流程方案两张表。

- 流程模板`ACT_RE_MODEL`：原`META_INFO_`字段存储说明，先将其数据修改为json结构，若为新版流程图，则对应存储数据为`{"paintTool":"antvx6","desc":"XXXX(说明)"}`,如下：

![06](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/use001.BLkIxHir.png)

即新版流程管理且版本V5.0.0以前的新版流程数据需处理，对应oracle的执行sql如下，其它数据库请根据对应语法进行处理：



```
-- META_INFO_不为null时
UPDATE ACT_RE_MODEL SET META_INFO_ = '{"paintTool":"antvx6","desc":"' || META_INFO_ || '"}' WHERE ID_ IN ('36e1f6eb-9598-11ee-855b-525400eb0bcb');
-- META_INFO_为null时
UPDATE ACT_RE_MODEL SET META_INFO_ = '{"paintTool":"antvx6"}' WHERE ID_ IN ('945574fd-9598-11ee-855b-525400eb0bcb');
```

- 流程方案`KWK_PROCDEF_SOLUTION`:增加了PAINT_TOOL_字段，若为新版流程图，对应字段值为`antvx6`,如下：

![06](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/use002.qzP4FxXL.png)

即新版流程管理且版本V5.0.0以前的新版流程数据需处理，对应sql如下：



```
UPDATE KWK_PROCDEF_SOLUTION SET PAINT_TOOL_ ='antvx6' WHERE ID_ IN ('215414ca-9598-11ee-855b-525400eb0bcb');
```

## flowable流程引擎切换至camunda

### 切换步骤

1、脚本执行：参照数据库脚本内容，将原flowable表删除，重新执行camunda脚本。

2、坐标切换：排除原依赖中`koca-admin-workflow-flowable-engine`坐标，额外引入`koca-admin-workflow-camunda-engine`坐标。

说明：

- 切换底层引擎后，使用方式不受影响。
- 涉及到删除了部分表，原历史数据不存在。
- 两种引擎存在表冲突，不可同时使用存在。

### 包结构说明

本次切换涉及workflow-core包的拆包重构，对照关系如下：

| 新包内容说明       | 新包坐标                                 | 旧包坐标                         | 变动说明                 |
| :----------------- | :--------------------------------------- | :------------------------------- | :----------------------- |
| model包            | koca-admin-workflow-model                | workflow-core                    | 将model从core包拆出      |
| 适配层接口         | koca-admin-workflow-adapter              | workflow-core                    | 将适配层接口从core包拆出 |
| 引擎基础包         | koca-admin-workflow-engine-core          | workflow-core                    | 将该部分从core包拆出     |
| flowable引擎适配包 | koca-admin-workflow-flowable-engine      | workflow-core                    | 将该部分从core包拆出     |
| camunda引擎适配包  | koca-admin-workflow-camunda-engine       | 无                               | 新增camunda适配          |
| 设计态service      | koca-admin-workflow-design-service       | workflow-core                    | 将该部分从core包拆出     |
| 运行态service      | koca-admin-workflow-runtime-service      | workflow-core                    | 将该部分从core包拆出     |
| 设计态rest         | koca-admin-workflow-design-rest          | workflow-core                    | 将该部分从core包拆出     |
| 运行态rest         | koca-admin-workflow-runtime-rest         | workflow-core                    | 将该部分从core包拆出     |
| 自动配置           | koca-admin-workflow-autoconfig           | workflow-core                    | 将该部分从core包拆出     |
| flowable starter   | koca-admin-workflow-boot-starter         | koca-admin-workflow-boot-starter | 保持一致                 |
| camunda starter    | koca-admin-workflow-boot-starter-camunda | 无                               | 新增camunda starter      |



# 案例代码

## 一、发起流程

描述：在设计完（考勤异常）流程方案并发布后，实际运行流程时，需要调用发起流程接口。

接口地址：**/biz/process/start**

请求方式：**POST**

关键参数：流程方案标识"bizType"（必填）、业务主键"bizKey"（必填）、

specificBizDataMap是指具体流程数据，必须包含键值**bizType、bizKey**，参数说明如下：

- bizKey: 业务主键，必填，可以是订单号，工单号等指定业务信息的主键。
- bizType: 流程方案标识，必填，流程方案设计时定义，如 AbnormalAttendance(考勤异常流程)。bizKey和bizType共同决定唯一一个流程实例。
- bizName: 流程名称，非必填，不填时会有默认名。
- 搜索keys：非必填，是跟流程设计相关的参数，根据实际设计的流程添加，在流程方案配置处的自定义key数据确定。

variable是流程变量，是流程运行中涉及的参数，影响运行中流程的走向，作用在具体的单个业务。（比如：下个节点流转的判断参数）。

请求案例1：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	}
}
```

请求案例2：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	},
	"variable":{
	"name":"张三",
	"reason":"生病请假"
	}
}
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": {
    "processInstanceId": "eaaa3280-ecc0-11ea-8f3f-721ce78b944e",
    "processInstanceName": "AbnormalAttendance-考勤异常申报流程-123-2020-09-02 10:06:32",
    "businessKey": "考勤异常申报流程0902",
    "processDefinitionKey": "AbnormalAttendance",
    "status": "running",
    "variable": {
      "bizProcessEndCallback": "callbackImpl",
      "insertBizIndexData": "true",
      "bizProcessStartCallback": "callbackImpl",
      "bizNodeRunDefaultCallback": "callbackImpl",
      "reason": "生病请假",
      "name": "张三"
    },
    "taskNodes": [
      {
        "name": "提交申请",
        "approver": "applicant",
        "candidateUsers": [],
        "candidateGroups": [],
        "cc": false,
        "revocation": false,
        "assistStrategy": "",
        "rejectStrategy": "",
        "rejected": false,
        "handover": false,
        "rollbackStrategy": "",
        "assisted": false,
        "countersignStrategy": "",
        "customConfig": ""
      }
    ]
  }
}
```

**响应参数**

| 参数名称   | 参数说明 | 类型              | schema            |
| :--------- | :------- | :---------------- | :---------------- |
| code       |          | integer(int32)    | integer(int32)    |
| message    |          | string            |                   |
| resultData |          | ProcessInstanceVO | ProcessInstanceVO |

**schema属性说明**

**ProcessInstanceVO**

| 参数名称             | 参数说明                                                     | 类型   | schema   |
| :------------------- | :----------------------------------------------------------- | :----- | :------- |
| businessKey          | 业务编号,对应bizKey的值                                      | string |          |
| processDefinitionKey | 流程对应key，对应bizType的值                                 | string |          |
| processInstanceId    | 流程实例Id                                                   | string |          |
| processInstanceName  | 流程实例名称，若有传bizName，则跟bizName对应，没有就是一个默认值 | string |          |
| status               | 运行状态(completed：已结束；pending：挂起中；running：运行中) | string |          |
| taskNodes            | 待办任务信息                                                 | array  | TaskNode |
| variable             | 流程变量，里面包含参数variable中全部的数据。                 | object |          |

**TaskNode**

| 参数名称            | 参数说明                                                   | 类型       | schema |
| :------------------ | :--------------------------------------------------------- | :--------- | :----- |
| approver            | 审批人，其中审批人、候选用户、候选组三个字段只会有一个有值 | string     |        |
| candidateUsers      | 候选用户                                                   | string列表 |        |
| candidateGroups     | 候选组                                                     | string列表 |        |
| assistStrategy      | 任务结点的协助策略                                         | string     |        |
| assisted            | 当前任务是否为协助生成的任务                               | boolean    |        |
| cc                  | 任务结点是否能够抄送                                       | boolean    |        |
| countersignStrategy | 当前节点是否为会签结点以及会签策略                         | string     |        |
| handover            | 任务节点是否能够移交                                       | boolean    |        |
| name                | 节点名称（任务名称）                                       | string     |        |
| rejectStrategy      | 任务结点驳回策略                                           | string     |        |
| rejected            | 当前任务是否为被驳回到开始的任务                           | boolean    |        |
| revocation          | 是否能进行撤回操作(默认false)                              | boolean    |        |
| rollbackStrategy    | 任务节点退回策略                                           | string     |        |
| customConfig        | 自定义配置，为对应节点处”自定义配置“的值                   | string     |        |

效果：

产生了一个正在运行的流程实例，该实例与业务主键"考勤异常申报流程0902"相关联，业务类型对应了设计的流程方案表示考勤异常申报流程。

## 二、流程查询

描述：实际运行流程时，查询指定流程需要调用流程查询接口。

接口地址：**/biz/query**

请求方式：POST

关键参数：流程方案标识"bizType"、业务主键"bizKey"。

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	}
}
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": {
    "pageNum": 1,
    "pageSize": 10,
    "total": 7,
    "pages": 1,
    "dataList": [
      {
        "bizKey": "考勤异常申报流程0902",
        "bizType": "AbnormalAttendance",
        "bizName": "",
        "bizDescription": "",
        "procInstId": "eaaa3280-ecc0-11ea-8f3f-721ce78b944e",
        "procInstStatus": 1,
        "createTime": "2020-09-02T02:06:32.000+0000",
        "keyDataEntities": []
      },
        ......
    ]
  }
}
```

效果：对业务主键"考勤异常申报流程090114"进行查询。

### （一）根据传入的业务数据查询（业务数据配置）

在流程设计时，在属性面板勾选**“添加业务索引”**并设计索引值。

![picture11](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture11._h7t5PHc.png)

![picture10](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture10.DVc6V5k2.png)

配置好流程后，可以根据索引来对业务进行控制。

发起业务索引演示流程



```
{
  "specificBizDataMap": {
	"bizKey":"业务索引演示流程",
	"bizType":"JudgmentFlow",
  "a":"a1a",
  "b":"b2a",
  "c":"c3a"
	}
}
```

返回中多出了



```
 "variable": {
      "insertBizIndexData": "true",
      "bizIndexDataKeys": "a,b,c"
    }
```

根据业务索引查询流程



```
{
	"keyDataList":[{
		"key":"a",
		"value":"a1a",
		"valueOperation":"EQUAL"
	}]
}
```

得到返回数据



```
{
  "code": 200,
  "message": "OK",
  "resultData": {
    "pageNum": 1,
    "pageSize": 10,
    "total": 1,
    "pages": 1,
    "dataList": [
      {
        "bizKey": "业务索引演示流程",
        "bizType": "JudgmentFlow",
        "bizName": "",
        "bizDescription": "",
        "procInstId": "bca733e1-ed8c-11ea-8f99-721ce78b944e",
        "procInstStatus": 1,
        "createTime": "2020-09-03T02:25:30.000+0000",
        "keyDataEntities": [
          {
            "bizKey": "业务索引演示流程",
            "key": "a",
            "value": "a1a",
            "procInstId": "bca733e1-ed8c-11ea-8f99-721ce78b944e"
          },
          {
            "bizKey": "业务索引演示流程",
            "key": "b",
            "value": "b2a",
            "procInstId": "bca733e1-ed8c-11ea-8f99-721ce78b944e"
          },
          {
            "bizKey": "业务索引演示流程",
            "key": "c",
            "value": "c3a",
            "procInstId": "bca733e1-ed8c-11ea-8f99-721ce78b944e"
          }
        ]
      }
    ]
  }
}
```

## 三、流程运行

### （一）节点审批

描述：对当前节点进行审批。

![shenpi](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/shenpi.Xv-NQUwH.png)

接口地址：**/biz/node/complete**

请求方式：POST

请求参数包含两个Map对象，specificBizDataMap和variable，说明：

specificBizDataMap是指具体流程数据，必须包含键值**bizType、bizKey**，参数说明如下：

- bizKey: 业务主键，必填。
- bizType: 流程方案标识，必填。
- comment: 审批意见，非必填。
- activityId：节点id，非必填，在当前流程实例有多个待办任务时，通过节点id判断当前要审批的是哪个待办任务。

variable是流程变量，是流程运行中涉及的参数，影响运行中流程的走向，作用在具体的单个业务。（比如：下个节点流转的判断参数）。

**后续审批场景补充中请求均为该接口**

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	},
	"variable":{}
}
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": {
    "processInstanceId": "eaaa3280-ecc0-11ea-8f3f-721ce78b944e",
    "processInstanceName": "AbnormalAttendance-考勤异常申报流程-123-2020-09-02 10:06:32",
    "businessKey": "考勤异常申报流程0902",
    "processDefinitionKey": "AbnormalAttendance",
    "status": "running",
    "variable": {
      "bizProcessEndCallback": "callbackImpl",
      "insertBizIndexData": "true",
      "bizProcessStartCallback": "callbackImpl",
      "bizNodeRunDefaultCallback": "callbackImpl"
    },
    "taskNodes": [
      {
        "name": "二级部门经理审批",
        "approver": "secondaryManager",
        "cc": false,
        "revocation": false,
        "assistStrategy": "",
        "rejectStrategy": "",
        "rejected": false,
        "handover": false,
        "rollbackStrategy": "",
        "assisted": false,
        "countersignStrategy": ""
      }
    ]
  }
}
```

效果：

对指定节点进行审批，流程进行到下一步。

审批完成时添加审批意见：需要在specificBizDataMap中添加comment数据，标识审批意见内容：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance",
	"comment":"我是添加的审批意见，哈哈哈哈"
	}
}
```

### （二）任务移交

描述：将当前任务节点移交给指定用户。

![yijiao](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/yijiao.Bvw_P5jU.png)

接口地址：**/biz/node/handover**

请求方式：POST

请求参数包含Map对象，specificBizDataMap，说明：

specificBizDataMap是指具体流程数据，里面的key说明如下：

- bizKey: 业务主键，必填。
- bizType: 流程方案标识，必填。
- assignUserId: 移交的人，必填。
- comment: 意见，非必填。
- activityId：节点id，非必填，在当前流程实例有多个待办任务时，通过节点id判断当前要审批的是哪个待办任务。

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"assignUserId":"secondaryManager",
	"bizType":"AbnormalAttendance"
	}
}
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": {
    "processInstanceId": "eaaa3280-ecc0-11ea-8f3f-721ce78b944e",
    "processInstanceName": "AbnormalAttendance-考勤异常申报流程-123-2020-09-02 10:06:32",
    "businessKey": "考勤异常申报流程0902",
    "processDefinitionKey": "AbnormalAttendance",
    "status": "running",
    "variable": {
      "bizProcessEndCallback": "callbackImpl",
      "insertBizIndexData": "true",
      "bizProcessStartCallback": "callbackImpl",
      "bizNodeRunDefaultCallback": "callbackImpl"
    },
    "taskNodes": [
      {
        "name": "一级部门经理审批",
        "approver": "secondaryManager",
        "cc": false,
        "revocation": false,
        "assistStrategy": "",
        "rejectStrategy": "",
        "rejected": false,
        "handover": false,
        "rollbackStrategy": "",
        "assisted": false,
        "countersignStrategy": ""
      }
    ]
  }
}
```

效果：

将当前任务移交给指定用户处理。（由一级部门经理firstlevelManager移交给二级部门经理secondaryManager）

![picture01](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture01.C-ryxAyo.png)

### （三）驳回

描述：驳回可以有三种情况：

1.重新按顺序走流程，重新开始跑流程。

2.跳转到驳回节点，驳回到某一节点，该节点处理完返回给驳回处处理。

3.自定义跳转节点，驳回到某一节点，然后从该节点继续进行流程。

三种情况传递的节点Id是同一类型，根据驳回的位置获取到该处的Id即可（根据流程设计得到对应Id，具体是流程设计的json文件中的model/childShapes/resourceId）。

![bohui](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/bohui.3ZzFopwt.png)

此处是较为通用的驳回到指定节点。

接口地址：**/biz/node/reject**

请求方式：POST

关键参数：流程方案标识"bizType"、业务主键"bizKey"，驳回到节点的Id（"rejectSubmitActId":"sid-A7187B71-AB17-498A-AA00-1C36F32B9FC8"，指的是本考勤异常申报流程中的二级经理审批）

specificBizDataMap是指具体流程数据，必须包含键值**bizType、bizKey**，参数说明如下：

- bizKey: 业务主键，必填。
- bizType: 流程方案标识，必填。
- comment: 意见，非必填。

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	}
}
```



```
"rejectSubmitActId":"sid-A7187B71-AB17-498A-AA00-1C36F32B9FC8"
```

返回数据：同上移交

效果：驳回到指定节点（注意要驳回到可驳回的节点，如果没有可驳回的节点则会由错误，此处流程进行到一级经理时可驳回到二级经理，但在二级经理时无法驳回）

![picture02](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture02.BKUNWqB5.png)

驳回时添加审批意见：需要在specificBizDataMap中添加comment数据，标识审批意见内容：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance",
	"comment":"我是要添加的审批意见"
	}
}
```

### （四）撤回

描述：撤回到指定节点。

![chehui](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/chehui.LT8q_Bne.png)

接口地址：**/biz/node/revoke**

请求方式：POST

关键参数：流程方案标识"bizType"、业务主键"bizKey"

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	}
}
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": null
}
```

效果：根据流程设计的撤回到设计的节点，此处返回上一节点。

### （五）退回

描述: 退回到上一个结点或者指定结点

![tuihui](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/tuihui.B3GJBAaR.png)

接口地址：**/biz/node/rollback**

请求方式：POST

关键参数：流程方案标识"bizType"、业务主键"bizKey"、返回到的节点的名称"desActivityId"、返回附带信息"msg"

specificBizDataMap是指具体流程数据，必须包含键值**bizType、bizKey**，参数说明如下：

- bizKey: 业务主键，必填。
- bizType: 流程方案标识，必填。
- activityId: 节点id，非必填，当前有多个待办时，回退哪个分支的待办。

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance"
	}
}
```

若策略配置的是直接退回到上一步,desActivityId直接传null



```
"desActivityId":"提交申请"

"msg":"1111"
```

返回数据：



```
{
  "code": 200,
  "message": "OK",
  "resultData": null
}
```

效果：根据流程设计的回调到设计的节点，此处返回上一节点。

### （六）串行协助

描述: A串行协助B后，由B进行审批，B审批完成后后，节点的审批人变为A。

![xiezhu](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/xiezhu.DZOQDulW.png)

接口地址：**/biz/node/serialAssist**

请求方式：POST

关键参数：流程方案标识"bizType"、业务主键"bizKey"、串行协助人"assistant"

specificBizDataMap是指具体流程数据，参数说明如下：

- bizKey: 业务主键，必填。
- bizType: 流程方案标识，必填。
- assistant：协助人，必填。
- comment: 审批意见，非必填。

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"考勤异常申报流程0902",
	"bizType":"AbnormalAttendance",
	"assistant":"456"
	}
}
```

返回数据： 同上移交

## 四、回调

描述：在流程运行过程中的回调某业务逻辑,实现业务需求。

### （一）bean回调

使用回调过程如下:

- 添加对应的bean：

![picture12](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture12.MFgNnLSf.png)

- 进行节点配置：

![picture03](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture03.Nzx28z1p.png)

对于单个结点的回调结点,可以在结点出额外配置,在全局配置和单个结点都配置的情况下,以单个结点配置为准:

![image-20200903142136279](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/image-20200903142136279.tI3guP_T.png)

- 对应后台代码需要有对应的bean,如下：



```
@Service("callbackImpl")
public class CallbackImpl implements BizNodeRunCallback, BizProcessStartCallback,
    BizProcessEndCallback {

    private final static Logger LOG = LoggerFactory.getLogger(CallbackImpl.class);

    @Override
    public void callback(ProcessInstanceVO processInstanceVO, Map<String, Object>
        specificBizDataMap) {
        LOG.info("结点扭转回调成功");

    }

    @Override
    public String callback(Map<String, Object> specificBizDataMap) {
        LOG.info("流程发起回调成功");
        return "默认:" + System.currentTimeMillis();
    }

    @Override
    public void callback(ProcessInstanceVO processInstanceVO) {
        LOG.info("流程结束回调成功");
    }
}
```

通过上述配置可以在流程运行过程中嵌入业务逻辑.对应的实现接口为:

流程运行时回调接口定义:



```
public interface BizNodeRunCallback {

    /**
     * 回调
     *
     * @param processInstanceVO  流程实例信息参数
     * @param specificBizDataMap 业务数据
     */
    void callback(final ProcessInstanceVO processInstanceVO, Map<String, Object> specificBizDataMap);
}
```

流程开始时回调接口定义:



```
public interface BizProcessStartCallback {

    /**
     * 回调
     *
     * @param specificBizDataMap 业务参数
     * @return bizKey
     */
    String callback(Map<String, Object> specificBizDataMap);
}
```

流程结束时回调接口定义:



```
public interface BizProcessEndCallback {

    /**
     * 回调
     *
     * @param processInstanceVO 流程实例信息参数
     */
    void callback(ProcessInstanceVO processInstanceVO);
}
```

### （二）url回调

V 5.0.0版本开始，回调除了配置bean外，还支持配置回调url。

对应远程请求的client类如下：



```
public interface WorkflowClient {
    /**
     * result.getCode()为Result.SUCCESSFUL代表成功。
     *
     */
    @PostMapping
    Result<Object> executeUrlCallback(URI baseUri, @RequestBody Object params,
        @RequestHeader Map<String, String> headers);

}
```

据上服务端接口规则如下：

- POST请求
- 实际入参为`com.szkingdom.workflow.model.callback.UrlCallbackRequest`，需用对象进行接收。

请求参数数据结构如下：



```
@ApiModel("url回调入参")
public class UrlCallbackRequest {

    @ApiModelProperty("流程方案配置的参数")
    private Map<String, String> param;

    @ApiModelProperty("流程实例信息")
    private ProcessInstanceVO processInstanceVO;

    @ApiModelProperty("流程方案配置的参数")
    private Map<String, Object> specificBizDataMap;
}
```

请求参数json如下：



```
{
    "param":{
        "name":"张三"
    },
    "processInstanceVO":{
        "processInstanceId":"85ae44e5-a3b6-11ee-a10c-acde48001122",
        "processInstanceName":"gga-gga-系统管理员-2023-12-26 14:18:01",
        "businessKey":"22322qw",
        "processDefinitionKey":"gga",
        "status":"completed",
        "variable":{
            "struct":"1",
            "bizNodeRunDefaultCallbackType":"url",
            "completeFirstUserTask":"true",
            "data":"1",
            "defaultFormId":"0db795f2-52d9-11ee-bdc9-acde48001122",
            "bizNodeRunDefaultCallback":"{\"url\":\"http://localhost:9090/test\",\"param\":{\"name\":\"张三\"},\"head\":null}",
            "tid":"1"
        },
        "taskNodes":[

        ],
        "callbackActivityId":"sid-6E3C18CF-A73B-4222-920D-8946A69321CF"
    },
    "specificBizDataMap":{
        "bizKey":"22322qw",
        "bizType":"gga"
    }
}
```

- 出参为`com.szkingdom.koca.core.protocol.Result`，result.getCode()为Result.SUCCESSFUL代表成功

服务端接口示例：



```
@RestController("/test")
public class WorkflowClientController {

    @PostMapping
    public Result<Object> executeUrlCallback(@RequestBody Object params, HttpServletRequest request) {
        return new Result<>();
    }
}
```

### （三）回调扩展

除了支持url、bean回调外，回调支持进行扩展，实现步骤如下：

实现接口ProcessCallbackHandler接口并将其注册成bean。



```
public interface ProcessCallbackHandler<T> {

    /**
     * 优先级，如果想覆盖系统提供的策略，注册一个相同 type 的 bean，并且将优先级设置为较高即可
     *
     * @return 优先级
     */
    default int getPriority() {
        return Integer.MAX_VALUE;
    }

    /**
     * 返回 bean url email 等回调类型编码
     * @return 类型
     */
    String type();

    /**
     * 生成回调配置
     * @param configJson 配置 json
     * @return 回调配置
     */
    CallbackConfig<T> generate(String configJson);

    /**
     * 处理结束回调，除了传入 config 以外，还需传入流程实例
     * @param config 回调配置
     * @param processInstanceVO 流程实例
     */
    void endHandle(CallbackConfig<T> config, ProcessInstanceVO processInstanceVO);

    /**
     * 处理回调，除了传入 config 以外，还需传入流程实例
     * @param config 回调配置
     * @param param 启动参数
     * @return businessKey
     */
    String startHandle(CallbackConfig<T> config, BizProcessStartParam param);

    /**
     * 处理回调，除了传入 config 以外，还需传入流程实例
     * @param config 回调配置
     * @param processInstanceVO 流程实例
     * @param param 运行参数
     */
    void runHandle(CallbackConfig<T> config, ProcessInstanceVO processInstanceVO, BizNodeRunParam param);

}
```

### （四）事件扩展

在节点策略操作内部，像审批、退回等涉及到流程状态变化的操作，有回调可以用户业务扩展，对于像抄送操作，增加了事件扩展。在流程引擎内部，通过下面方式抛出了对应事件：



```
 applicationEventPublisher.publishEvent(
            new CcOperationEvent(userId, task.getProcessInstanceId(), taskId, ccUserIds));
```

用户可通过监听该操作进行业务扩展，如下所示监听代码：



```
    // 监听抄送事件
    @EventListener
    public void handleCustomEvent(CcOperationEvent event) {
        // 处理事件
    }

    // 监听全部操作事件
    @EventListener
    public void handleCustomEvent(AbstractOperationEvent event) {
        // 处理事件
    }
```

完成首个任务：

![picture13](data:image/png;base64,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)

在流程配置时勾选，则流程发起后，第一个节点自动完成，从第二个节点开始审批。

## 五、审批场景补充

### （一）审批（根据条件跳转）

设计流程如下图所示：

![picture04](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture04.BHuOmNjI.png)

此流程涉及两个网关，根据传入的流程变量确定流程运行的节点走向，点击流转线设置跳转条件。

![picture07](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture07.C-BplQEY.png)

![picture08](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture08.CnyIvIAN.png)

![picture05](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture05.BrWAQcPR.png)

两个网关设置跳转条件，根据"judgment"确定下一个运行的节点。judgment为0则是"紧急"与"通过"，judgment为1则是"不紧急"与"不通过"

请求案例：



```
{
  "specificBizDataMap": {
	"bizKey":"JudgmentFlow00003",
	"bizType":"JudgmentFlow"
	},
   "variable": {
        "judgment":1
        }
}
```

两次审批"judgment"都为1效果：

![picture09](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/picture09.PJWJ1PU6.png)

流程进行到该判断条件下确定的节点。

### （二）审批 (动态指定后续审批人员或角色)

要动态指定审批人或角色，有两种方式：

- 完成人设置为表达式 （详情见：本页面的 其它 -> 表达式配置 -> 用户任务完成人表达式设置）
- 完成人设置为变量,如下图，assigneeUser是一个流程变量，需要在流程运行过程中进行设置，流程运转到该节点时候，会自动把该节点完成人设置成该标量代表的实际值。

![user_variable](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/user_variable.BLW7EaOg.png)

### （三）审批 (会签)

会签节点配置：

![countersign](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/countersign.C46uIFVV.png)

节点会签这里选择任何一个会签策略，当前节点会变成会签节点，会签策略如下：

- 一票否决：全部的人都通过了流程才会往下走
- 少数服从多数：大于等于0.5 的人通过了流程会往下走

完成人设置：

- 完成人设置多个候选人，则每个候选人都会生成一个用户任务
- 完成人设置多个候选组，则所有候选组下的所有人都会生成一个用户任务

分组会签：只有完成人是候选组的时候分组会签才有效果。如果完成人是候选组，并且勾选分组会签，那么会有几个分组，就会有几个用户任务，同一个分组里面的人看到的都是同一个用户任务。

### （四）任务监听

自定义监听可以通过继承TaskPreListener或TaskAfterListener来实现。

然后在流程开发的Bean管理中添加

![listener_bean](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/listener_bean.CI01DVF6.png)

配置好bean后，在流程图设计时，可以在节点处添加前置监听与后置监听

![listener_add](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/listener_add.CTFonRsC.png)

# 其它

## 一、工作流流程图使用

流程图组件使用说明： 流程图渲染组件由后台提供图形数据，前端负责渲染，渲染工具为processImage.js 案例如下（具体可参考index.html内容）：

[附件](http://koca.szkingdom.com/docs/downloads/v2.0.0/Components/Secondary_Development_Components/Admin_Workflow_Adapter/ProcessImage.zip)

[附件v2](http://koca.szkingdom.com/docs/downloads/v2.0.0/Components/Secondary_Development_Components/Admin_Workflow_Adapter/ProcessImage_v2.zip)

注:附件v2在原来基础上，支持节点名称配置为变量，流程示例图显示为实际运行中任务名



```
<!-- 通过调用/workflow/coordinate/processInstance 获取，也可以自定义，必须 -->
    var imageData = {}; 
<!-- 通过调用 /workflow/task/instanceDiagramData 获取，可以自定义，可选 -->
    var hotAreaData = []; 
    var processImage =  new ProcessImage('divId', 'processImage', imageData, hotAreaData);
    processImage.generateImage();
```

详细说明：

- 实例化流程图对象说明： var processImage = new ProcessImage('processImageParent', 'processImage', imageData, hotAreaData, width, height, isShowHotArea);

参数说明：

| 参数名称           | 参数说明                                 |
| :----------------- | :--------------------------------------- |
| processImageParent | 渲染流程图的父元素id                     |
| processImage       | 渲染的流程图id                           |
| imageData          | 流程图数据                               |
| hotAreaData        | 区域热点数据（可选参数，默认为[]）       |
| width              | 流程图宽度（可选参数，默认后端返回宽度） |
| height             | 流程图高度（可选参数，默认后端返回高度） |
| isShowHotAreaL     | 是否显示区域热点（可选参数,默认为false） |

- 调用生成流程图方法：processImage.generateImage();
- 流程图数据配置示例：(参考调用/workflow/coordinate/processInstance(查看流程图位置坐标)接口)



```
  var imageData = {
    "processGraphicVos": [ //流程图数据
      {
        "activityGraphicVos": [  //各节点数据
          {
            "id": "sid-5DE36ADC-7359-4130-BA25-00EA62BF3B51",  //开始节点
            "name": "",  //节点名称
            "type": "startEvent", //节点类型
            "graphicInfo": {  //节点坐标(以节点左上角定位)和大小
              "x": 81.6875,
              "y": 57,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",  //多实例类型：''(无)，'parallel'(并行)，'sequential'(串行)
            "pass": "notPass"  //节点状态：''(未通过节点)，'passed'(已通过节点)，'passing'（当前节点）
          },
          // ...
        ],
        "flowGraphicVos": [  //节点之间箭头数据
          'id': 'sid-F72A36E3-2750-4314-AC0A-870080D8AC5A',
            'name': null,
            'graphicInfos': [
              {
                'x': 194,    //箭头开始坐标
                'y': 173
              },
              {
                'x': 239,   //箭头结束坐标
                'y': 173
              }
            ],
            'pass': 'passed',
            'default': false  //是否是默认跳线
          },
        ],
        "textAnnotationGraphicVos": [  //文本关联数据
          {
            "id": "sid-C4D88728-F8FA-4831-85DC-9E11A128BCE1",
            "graphicInfo": {  //坐标(以左上角定位)和大小
              "x": 1135.6875,
              "y": 561,
              "height": 50,
              "width": 100
            },
            "text": "文本关联"  //文本关联内容
          }
        ],
        "associationGraphicVos": [  //连接文本关联数据虚线
          {
            "id": "sid-38F29761-E334-4D5C-968A-F8248B66175F",
            "graphicInfos": [
              {
                "x": 791.6875,  //起始坐标
                "y": 334.5482233502538
              },
              {
                "x": 1135.6875,  //结束坐标
                "y": 586
              }
            ]
          }
        ]
      }
    ],
    "canvasSize": {  //流程图画布大小
      "x": 1281.375,
      "y": 650
    }
  }
}
```

- 区域热点数据配置示例：(参考调用/workflow/task/instanceDiagramData(获取流程运行数据)接口)



```
var hotAreaData =[
 {
   'flowNodeId': 'sid-A75CC13A-6847-4EC9-AB18-1E5B930CBAEA', //节点Id
   'ccUsers': [  //节点抄送人
     '超级管理员'
   ],
   'handlers': [  //节点处理人
     '彭帅'
   ],
 },
 {
   'flowNodeId': 'sid-7F8267A0-E64A-4FD8-BE73-F9FAEB020873',
   'handlers': [
     '超级管理员'
   ],
 },
]
```

## 二、认证用户适配处理

认证信息适配就是要实现CommonParamProvider接口，用于工作流代码获取认证信息

### （一）koca中适配案例

koca中可通过AuthContextHolder获取认证信息，对应代码如下：



```
@Component("koca-workflow-commonparam-provider")
public class KocaCommonParamProvider implements CommonParamProvider {
  public KocaCommonParamProvider() {
  }

  public IUser getCurrentUser(HttpServletRequest request) {
    final TrustedPrincipal user = AuthContextHolder.getPrincipal();
    return null == user ? null : new IUser() {
      public String getUserName() {
        return user.getUserName();
      }

      public String getUserId() {
        return user.getUserNo();
      }
    };
  }
}
```

### （二）任意request信息适配

也可以直接在请求中携带唯一识别信息，用作认证用户。

如以下请求：url中添加userName和userId参数，并做为认证用户，对应的请求和代码如下：



```
curl -X GET "http://localhost:9090/workflow/history/bizProInstanceTasks?bizKey=wqwqqw&bizType=username&userName=abc&userId=1" -H "accept: */*"
```



```
@Component("workflow-commonparam-provider-test")
public class CommonParamProviderTest implements CommonParamProvider {

    public IUser getCurrentUser(HttpServletRequest request) {

        Map<String,String[]> parameterMap = request.getParameterMap();
        return new IUser() {
            public String getUserName() {
                return StringUtils.join(parameterMap.get("userName"));
            }

            public String getUserId() {
                return StringUtils.join(parameterMap.get("userId"));
            }
        };
    }
}
```

## 三、表达式配置

### （一）排他网关表达式设置

#### 1. 简单判断

int是数字类型的流程变量 : ${int >= 4},${int <=4},${int ==4 },$

![excludegateway_int](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/excludegateway_int.DST1h2IP.png)

string是字符串类型流程变量：${string eq 'abc'}, ${string == 'abc'},${string != 'abc'} 字符串需要用单引号或者双引号 引起来。

### （二）服务任务表达式设置

表达式${CreditApplyUpdateTask.archive(execution)}说明：

- CreditApplyUpdateTask : 对应后台代码的spring bean,能够在springContext中获取
- 方法archive对应该spring bean的一个后台方法
- 入参execution是流程执行的实体,提供获取流程变量的方法

![servicetask_expression](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/servicetask_expression.DnYWkTEt.png)

#### 服务任务中调用bex

在服务任务中提供后台调用bex功能的支持，需配置指定表达式${serviceTaskCallBexBean.doService(execution)}。说明：

- serviceTaskCallBexBean：是后台调用bex的一个专门的spring bean。
- 调用具体bex的参数为服务任务处设置的类的字段的值。
- 调用具体是哪个bex为服务任务处设置的说明的值。

![servicetask_bex_expression](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/servicetask_bex_expression.D5iQxG-a.png)

如果要使用该功能，需要额外添加koca-bex和koca-client依赖。



```
        <dependency>
            <groupId>com.szkingdom.koca.base</groupId>
            <artifactId>koca-bex</artifactId>
        </dependency>
        <dependency>
            <groupId>com.szkingdom.koca.base</groupId>
            <artifactId>koca-client</artifactId>
        </dependency>
```

### （三）用户任务完成人表达式设置

有些情况可能需要根据当前节点配置和前面的流程变量来设置完成人，对于这种情况，完成人可以设置为表达式。

![user_expression](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/user_expression.BxlGTTW6.png)

对应的后台代码 如下:



```
@Service
public class Test {
  public List<String> getRoleUserIds(DelegateExecution execution, String role) {
    // 获取流程变量
//    execution.getVariable()
    // 通过流程变量和入参获取候选人
    return Arrays.asList("1", "2");
  }
}
```

返回值是用户列表还是角色需要和流程配置的完成人角色相对应：

![user_expression](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/user_expression_setting.BaQRamYX.png)

传给后台的role参数除了是常量外，也可以是流程变量，比如：${test.getRoleUserIds(execution,roleVar)},其中 roleVar是一个流程变量,变量值会传给对应表达式。![user_expression1](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/user_expression1.BgtuArnX.png)

### （四）用户任务名设置为表达式

有些情况下，需要用户任务名为非固定，可以通过传参来动态生成人物名。如下，name是一个流程变量。

![username_variable](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/username_variable.B5J4g7Zj.png)

name传参数值为{"name":哈哈哈哈"}，最终生成的用户任务名为"哈哈哈哈"，如下:

![username_task](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/username_task.DN3DR4bM.png)

运行时流程图显示为实际任务名:

![username_run](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/username_run.TAGZ6wcX.png)

若name变量没有传值，则最终生成的任务名为:$

## 四、监听器、回调列表数据添加

首先需要在bean管理添加对应的bean（详细操作见工作流使用手册）。![bean_add](https://koca.szkingdom.com/docs/KOCA-Runtime/KOCA-Runtime/7.0.1/assets/bean_add.DeRhUJTt.png)

- beanId：java spring 容器中的beanId
- beanName：展示的名
- 类型：对应在监听器列表、回调列表等列表处的展示

其中，各个类型的bean必须继承或实现对应的类或者接口，否则会添加失败。具体的类型和java抽象的对应关系如下：



```
public enum BeanType {
        /**
         * 其它
         */
        OTHER(0, "其它", Object.class),
        /**
         * 任务监听器
         */
        TASK_LISTENER(1, "任务监听器", TaskListener.class),
        /**
         * 用户任务过期时间延时接口
         */
        USER_TASK_DELAY_DUE_DATE_SERVICE(2, "用户任务过期时间延时接口", AbstractUserTaskDelayDueDateService.class),
        /**
         * 会签用户自定义设置接口
         */
        COUNTERSIGN_USER_SERVICE(3, "会签用户自定义设置接口", AbstractCountersignUserService.class),

        /**
         * 流程发起时的回调接口
         */
        BIZ_PROCESS_START_CALLBACK(4, "流程发起时的回调接口", BizProcessStartCallback.class),
        /**
         * 流程结束时的回调接口
         */
        BIZ_PROCESS_END_CALLBACK(5, "流程结束时的回调接口", BizProcessEndCallback.class),
        /**
         * 流程运行过程中结点运行(扭转)时的回调接口
         */
        BIZ_NODE_RUN_CALLBACK(6, "流程运行过程中结点运行(扭转)时的回调接口", BizNodeRunCallback.class);
}
```







