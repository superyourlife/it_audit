# Report BI 知识库

## 1. 组件使用场景

### 即席查询 (Ad-hoc Query)
**场景描述**：
即席查询主要用于灵活的数据明细查询场景。用户可以根据业务需求，自主选择需要展示的字段，设置复杂的筛选条件，并对结果进行排序或冻结特定列。
**适用情况**：
- 需要查看原始明细数据列表。
- 需要对海量数据进行多条件组合筛选。
- 需要导出明细数据进行二次处理。

### 数据透视 (Pivot Table)
**场景描述**：
数据透视主要用于多维数据的汇总分析场景。用户通过拖拽的方式，将维度字段放置在行或列，将指标字段放置在数值区域，从而生成交叉报表，快速洞察数据规律。
**适用情况**：
- 需要按不同维度（如地区、时间、产品）对数据进行分组汇总。
- 需要查看数据的统计结果（如销售额总和、平均客单价）。
- 需要进行多层级的下钻分析。

---

## 2. 配置 TS 定义

以下定义基于 `src/projects/report-bi/types/index.ts`。

### 核心配置 (ISchema)
报表的整体配置结构，区分了即席查询和数据透视两种类型。

```typescript
export interface ISchema {
  /** 报表唯一标识 */
  id: string;
  /** 
   * 报表类型 
   * - AD_HOC: 即席查询
   * - PIVOT_TABLE: 数据透视
   */
  biType: "AD_HOC" | "PIVOT_TABLE";
  /** 版本号，用于兼容性处理 (e.g., "v1") */
  version: string;
  /** 元数据配置 */
  meta: {
    /** 列配置（主要用于即席查询，定义展示的列） */
    columns: IField[];
    /** 行配置（主要用于数据透视，定义行维度） */
    rows: IField[];
    /** 指标列表（主要用于数据透视，定义数值指标） */
    measureList: IField[];
    /** 数据集信息 */
    dataset: {
      id: string;
      name: string;
    };
    /** 筛选表单配置 (通常为序列化的配置字符串) */
    filterForm: string;
    /** 其他高级设置 (键值对)，包含以下常用配置项：
     * 
     * 对于数据透视表 (PIVOT_TABLE)：
     * - indicatorsAsCol: boolean (指标是否作为列展示)
     * - widthMode: "standard" | "adaptive" | "autoWidth" (宽度模式)
     * - corner.titleOnDimension: "column" | "row" | "all" | "none" (角头标题设置)
     * - rowStyle: object (行头样式)
     * - colStyle: object (列头样式)
     * - bodyStyle: object (数据区域样式)
     * - totals.row.showGrandTotals: boolean (是否显示总计行)
     * - totals.row.grandTotalLabel: string (自定义总计行文本)
     * - totals.row.showSubTotals: boolean (是否显示小计行)
     * - totals.row.subTotalLabel: string (自定义小计行文本)
     * - showDropDown: boolean (是否显示下拉按钮)
     * - rowIndex: boolean (是否显示行索引)
     * - conditionRules: IConditionRule[] (条件格式规则)
     * - redirectRules: IRedirectConfig[] (跳转规则)
     * 
     * 对于即席查询 (AD_HOC)：
     * - widthMode: "standard" | "adaptive" | "autoWidth" (宽度模式)
     * - colStyle: object (列头样式)
     * - bodyStyle: object (数据区域样式)
     * - showDropDown: boolean (是否显示下拉按钮)
     * - rowIndex: boolean (是否显示行索引)
     * - conditionRules: IConditionRule[] (条件格式规则)
     * - redirectRules: IRedirectConfig[] (跳转规则)
     * - pagination.enable: boolean (是否启用分页)
     * - pagination.pageSize: number (每页条数)
     * - pagination.paginateByParams: boolean (是否通过参数分页)
     * - pagination.filedCurrentPage: string (当前页参数字段)
     * - pagination.fieldPageSize: string (每页条数参数字段)
     */
    settings: Record<string, any>;
  };
}
```

### 字段配置 (IField)
定义维度或指标的具体属性。

```typescript
export interface IField {
  /** 字段唯一标识 */
  id: string;
  /** 
   * 字段类别
   * - METRIC: 指标 (数值型，可聚合)
   * - DIMENSION: 维度 (描述型，用于分组)
   */
  fieldCategory: "METRIC" | "DIMENSION";
  /** 字段名称 (显示名) */
  fieldName: string;
  /** 字段数据类型 (e.g., string, number, date) */
  fieldType: string;
  
  // --- 维度特定配置 ---
  
  /** 
   * 排序方式
   * - ASC: 升序
   * - DESC: 降序
   */
  sort?: "ASC" | "DESC";
  /** 
   * 固定列位置 (冻结列)
   * - left: 左侧固定
   * - right: 右侧固定
   */
  fixed?: "left" | "right";
  
  // --- 指标特定配置 ---
  
  /** 
   * 汇总方式
   * - sum: 求和
   * - max: 最大值
   * - min: 最小值
   * - avg: 平均值
   * - count: 计数
   */
  summarize?: "sum" | "max" | "min" | "avg" | "count";
  
  /** 其他动态属性 */
  [p: string]: any;
}
```

### 参数配置 (IParam)
定义报表查询时使用的参数。

```typescript
export interface IParam {
  /** 参数ID (系统参数可能为空字符串) */
  id: string;
  /** 参数名称 */
  paramName: string;
  /** 参数描述 */
  description: string;
  /** 默认值 */
  defaultValue: string;
  /** 
   * 是否为系统参数
   * - TRUE: 是
   * - FALSE: 否
   */
  isSystemParam: "TRUE" | "FALSE";
  /** 
   * 是否必填
   * - 0: 非必填
   * - 1: 必填
   */
  required: "0" | "1";
  /** 参数类型 */
  paramType: string;
}
```

### 跳转配置 (IRedirectConfig)
定义点击报表内容时的跳转行为。

```typescript
export interface IRedirectConfig {
  /** 配置ID */
  id: string;
  /** 
   * 跳转类型
   * - internal: 系统内部路由跳转
   * - external: 外部链接跳转
   */
  type: "internal" | "external";
  /** 
   * 打开方式
   * - _blank: 新窗口打开
   * - _koca: 内部容器/Tab打开
   */
  openType: "_blank" | "_koca";
  /** 目标URL */
  targetUrl: string;
  /** 传递的参数列表 */
  params: {
    /** 
     * 参数值来源类型
     * - value: 固定值
     * - ref: 引用当前行/上下文的字段值
     */
    type: "value" | "ref";
    /** 参数名 */
    name: string;
    /** 参数值 (如果是 ref 类型，则为字段名) */
    val: string;
  }[];
}
```

例如：携带姓名参数跳转到外部链接

```
[
  {
    "id": "6ee7df9222984af9820b420c533f11b5",
    "type": "external",
    "openType": "_blank",
    "targetUrl": "http://www.baidu.com",
    "params": [
      {
        "val": "6ee7df9222984af9820b420c533f11b5",
        "_k_isEdit": true,
        "_k_idx": "1766023687406_0",
        "name": "p",
        "type": "ref"
      }
    ]
  }
]
```

### 条件格式规则 (IConditionRule)
定义数据的高亮显示规则。

```typescript
export interface IConditionRule {
  /** 操作符 (e.g., ">", "<", "between") */
  op: string;
  /** 比较值 */
  val: string;
  /** 文本颜色 (Hex code or CSS color) */
  color: string;
  /** 背景颜色 (Hex code or CSS color) */
  bgColor?: string;
}
```

`op`可选值以及含义如下:

+ `EQUAL`: 等于
+ `NOT_EQUAL`: 不等于
+ `LESS`: 小于
+ `LESS_OR_EQUAL`: 小于等于
+ `GREATER`: 大于
+ `GREATER_OR_EQUAL`: 大于等于
+ `IS_EMPTY`: 为空
+ `IS_NOT_EMPTY`: 不为空

使用示例:

1. 高亮显示销售额大于10000的单元格:
   ```json
   {
     "op": "GREATER",
     "val": "10000",
     "color": "rgb(255, 0, 0)"
   }
   ```

2. 标记为空的客户名称:
   ```json
   {
     "op": "IS_EMPTY",
     "val": "",
     "color": "rgb(255, 0, 0)"
   }
   ```

3. 突出显示状态不等于"已完成"的订单:
   ```json
   {
     "op": "NOT_EQUAL",
     "val": "已完成",
     "color": "rgb(255, 0, 0)"
   }
   ```

### 设置器配置 (ISetter)
用于构建配置面板的 UI 设置器。

```typescript
export interface ISetter {
  /** 显示标签 */
  label: string;
  /** 绑定的属性路径 (支持嵌套，如 "style.color") */
  prop?: string;
  /** 设置器组件名称 */
  setter: string;
  /** 传递给设置器组件的 props */
  setterProps?: Record<string, any>;
  /** 默认值 */
  defaultValue?: any;
  /** 子设置器 (用于对象类型的设置器) */
  children?: ISetter[];
  /** 
   * 条件展示函数
   * @param model 当前配置模型
   * @returns 是否展示
   */
  onShow?: (model: any) => boolean;
}
```
