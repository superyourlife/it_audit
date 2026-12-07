---
trigger: always_on
---

## 任务执行模式
1. 默认使用精简执行模式：直接定位问题、实施最小必要修改、运行聚焦验证，并按规范形成一次提交。
2. 默认不生成设计文档、详细实施计划或多轮过程文档，除非任务本身确实需要或用户明确要求。
3. 默认不使用多代理逐任务开发、逐项审查或多轮复审；只有用户明确要求“完整设计”“多代理”“逐项审查”等重量级流程时才启用。
4. 已确认的构建基线问题只记录和验证一次，后续不重复执行相同的失败检查。
5. 在不影响正确性、安全性和用户明确要求的前提下，优先减少不必要的工具调用、等待、状态播报和上下文消耗。

## 数据库相关规范
1. 数据库脚本变更**必须**使用project-db-scripts skill获取脚本规范，数据库相关操作**必须**使用koca-cnp-database skill获取KOCA数据库操作相关文档。
2. 数据库脚本自增主键**必须**使用koca-cnp-database skill的主键生成器，**不允许**使用数据库自带的自增主键，数据库表的ID在没有特别说明时，**默认**使用uuid。
3. 非自增的主键字段、唯一键字段**必须**在新增和编辑时做唯一性检查，如果检查不通过需要抛出异常，异常定义**必须**使用koca-exception-error-code skill。
4. 自增主键对应的KEY**不允许**在代码中写死，**必须**在常量类DbIdConstants中声明。
5. 所有主表都**必须**包含创建和更新信息：created_by、created_at、updated_by、updated_at，**必须**使用koca-cnp-security-certification skill获取当前登录用户信息来填充created_by或updated_by。
6. 为了兼容不同数据库之间日期时间类型的差异，所有时间相关的字段数据存储类型都为**必须**为String类型，长度为32，代码中接收和传递的格式为`YYYY-MM-dd HH:mm:ss`。
7. 在没有指定数据库类型时，数据库初始化脚本**默认**使用mysql语法，但SQL脚本**只能**使用标准SQL语法或KOCA异构数据库兼容兼容方案，**避免**使用Mysql特殊语法和函数。
8. **不允许**将枚举作为字典核字典项插入到数据库中，**除非**特殊指定。

## 代码规范
1. 每次任务都**必须**使用koca-cnp-standard skill获取项目标准规范。
3. 每个java类都**必须**在文件最前添加如下版权信息：
  ```java
  /*
   * <p>文件名称: ${当前文件类名}.java</p>
   * <p>项目描述: KOCA 金证云原生平台 ${当前pom中的版本号去掉后缀，比如：`1.0-SNAPSHOT->1.0`}</p>
   * <p>公司名称: 深圳市金证科技股份有限公司</p>
   * <p>版权所有: (C) 2019-2020</p>
   */
  ```
4. BEX 接口的api**必须**使用驼峰：queryUserPageList✅，query-user-page-list❌，query_user_page_list❌
5. BEX 接口的api**必须**唯一，格式为${动作：query/create/select/list/delete/update/modify等}${领域：user/sysParam/org/issue/role/room/store等}${补充：pageList/withDetail/batch/tree/all}。
6. 所有Vo类名都**必须**以Vo结尾，所有entity类名都**必须**以Entity结尾，所有Mapper类名都**必须**以Mapper结尾。

## 参数校验规范
2. 接口入参和出参**只要有**字段、校验规则、序列化等差异，就**不允许**复用，同一个参数**不允许**使用group区分场景校验。
3. Service实现类方法中**必须**首先使用 util 子包中的 ValidUtil 完成参数校验，参数校验时**不允许**新增自定义校验注解，**除非**是身份证号、ISBN、数据库记录等需要计算/查询的场景才可以新增自定义检验注解，其他场景用Jakarta validation/Hibernate validation自带注解即可，可以用正则的**直接**用@Pattern注解。
4. **除非**特殊指定，**不允许**修改CommonResultMessage和CommonException，不同领域**必须**独立维护异常和异常消息；公共领域的异常code为100000，新增领域时需要递增前三位，如101000、102000...110000、111000...200000、201000...，先到先得，领域code范围**不得**重复，领域内的异常code也**不得**重复。
5. 参数校验的异常消息(message)**不需要**使用国际化，直接用中文即可。
