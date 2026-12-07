# 仪表盘知识

本文件用于说明 `report-dashboard` 模块中可用的图表组件的配置结构与类型。

## 组件类型枚举以及使用场景

- **BiText**：文本 — 添加标题、说明或注释等静态文本。
- **BiStats**：指标卡 — 突出展示单个关键指标（KPI）。
- **BiStatsTrend**：趋势指标 — 展示指标及其趋势（环比/同比）。
- **BiTable**：表格 — 以表格形式展示明细数据。
- **KuiVeBar**：条形图 — 对比不同分类的数值。
- **KuiVeBar|stack**：堆叠条形图 — 展示各分类的分项叠加。
- **KuiVeBar|percentStack**：百分比堆叠条形图 — 展示分类的占比堆叠。
- **KuiVeHistogram**：柱状图 — 对比不同分类的数值。
- **KuiVeHistogram|stack**：堆叠柱状图 — 展示分项叠加的柱状图。
- **KuiVeHistogram|percentStack**：百分比堆叠柱状图 — 展示分类占比的堆叠柱状图。
- **KuiVeHistogram|combine**：组合图 — 同时显示柱状与折线以对比与趋势。
- **KuiVeLine**：折线图 — 展示时间序列趋势。
- **KuiVeLine|area**：面积图 — 以面积强调趋势变化。
- **KuiVeLine|stackArea**：堆叠面积图 — 展示分项趋势叠加。
- **KuiVeLine|percentStackArea**：百分比堆叠面积图 — 展示各项占比的趋势。
- **KuiVePie**：饼图 — 展示各分类占比。
- **KuiVePie|rose**：玫瑰图 — 用半径表现占比变化。
- **KuiVeRing**：环形图 — 类饼图，中心可展示总数。
- **KuiVeMap**：地图 — 展示地理维度的分布或密度。
- **KuiVeScatter**：散点图 — 识别量值之间的关系或聚类。
- **KuiVeWordcloud**：词云 — 展示词频或权重分布。
- **BiProgress**：进度条 — 展示目标完成度百分比。

类型定义如下：

```typescript
type ComponentType =
  | "BiText"
  | "BiStats"
  | "BiStatsTrend"
  | "KuiVeLine"
  | "KuiVeLine|area"
  | "KuiVeLine|stackArea"
  | "KuiVeLine|percentStackArea"
  | "KuiVeHistogram|combine"
  | "KuiVeHistogram"
  | "KuiVeHistogram|stack"
  | "KuiVeHistogram|percentStack"
  | "KuiVeBar"
  | "KuiVeBar|stack"
  | "KuiVeBar|percentStack"
  | "KuiVePie"
  | "KuiVePie|rose"
  | "KuiVeRing"
  | "BiTable"
  | "KuiVeMap"
  | "KuiVeScatter"
  | "KuiVeWordcloud"
  | "BiProgress"
```

注意，`|`竖线只是一个特殊的分隔字符，并没有运算逻辑，例如：

+ 玫瑰图的componentType为`KuiVePie|rose`
+ 面积图的componentType为`KuiVeLine|area`

## 数据结构说明

一个bi图表的完整数据结构由`BasicChartConfig`和`DataConfig`以及图表自身的属性组合构成

## 核心类型定义

```typescript
interface BasicChartConfig {
  title?: string;     // 标题
  subTitle?: string;  // 副标题
  biView?: {
    hideHeader?: boolean;   // 隐藏标题栏
    hidePadding?: boolean;  // 隐藏内边距
  };
}

interface DataConfig {
  dimensions?: IField[]; // 维度字段列表
  measures?: IField[];   // 指标字段列表
  pivots?: IField[];     // 透视字段列表（类似于groupBy）
  drillList?: IField[];  // 下钻字段列表
  limit?: number;        // 数据条数限制
  interval?: AutoRefreshConfig; // 自动刷新配置
  customParams?: CustomParamsConfig; // 过滤查询参数，用于后端过滤
  mockData?: any;        // 模拟数据
}

interface IField {
  id: string;           // 字段ID
  fieldCategory: "METRIC" | "DIMENSION"; // 字段类别：指标 | 维度
  fieldName: string;    // 字段名
  fieldType: string;    // 字段类型
  sort?: "ASC" | "DESC"; // 排序方式：升序 | 降序
  fixed?: "left" | "right"; // 固定列（表格使用）：左固定 | 右固定
  summarize?: "sum" | "max" | "min" | "avg" | "count"; // 聚合方式：求和 | 最大 | 最小 | 平均 | 计数
  formatter?: FormatterConfig; // 格式化配置
  [p: string]: any;
}

interface AutoRefreshConfig {
  enable: boolean;      // 是否启用自动刷新
  time?: number;        // 刷新间隔数值
  unit?: "min" | "sec"; // 时间单位：分 | 秒
}

interface CustomParamsConfig {
  enable: boolean;      // 是否启用过滤参数
  data: CustomParamItem[]; // 参数列表
}

interface CustomParamItem {
  id: string;           // 参数ID
  operator: string;     // 操作符 (e.g., "=", ">", "in", "between")
  value: string | number; // 参数值
  value1?: string | number; // 第二个参数值 (用于 'between' 操作符)
  label?: string;       // 参数标签
  type?: string;        // 值类型 (e.g., "LITERAL")
}

interface FormatterConfig {
  type: "text" | "date" | "number"; // 格式化类型
  prefix?: string;                  // 前缀
  suffix?: string;                  // 后缀

  // 当 type 为 "date" 时有效
  format?: string;                  // 日期格式模板，默认 "YYYY-MM-DD"
  isTimeStamp?: boolean;            // 是否为时间戳（true则先转数值再格式化）

  // 当 type 为 "number" 时有效
  precision?: number;               // 小数位数，默认 2
  isThousands?: boolean;            // 是否启用千分位分隔符
  ratio?: number;                   // 缩放指数 n，值将除以 10^n。默认 1 (除以10)
}

interface EChartsLegendConfig {
  show: boolean;    // 是否显示图例
  orient: "horizontal" | "vertical"; // 布局朝向：水平 | 垂直
  top: number | string;     // 顶部距离
  left: number | string;    // 左侧距离
  bottom?: number | string; // 底部距离
  right?: number | string;  // 右侧距离
  textStyle?: StyleSettingsConfig; // 图例文本样式
}

interface StyleSettingsConfig {
  fontSize?: number;    // 字号
  lineHeight?: number;  // 行高
  fontWeight?: "normal" | "bold";   // 字重：正常 | 加粗
  fontStyle?: "normal" | "italic";  // 字体样式：正常 | 斜体
  textAlign?: "left" | "center" | "right"; // 对齐方式：左 | 居中 | 右
  color?: string;       // 字体颜色
}
```

## BI图表自身属性

下面列出各个图表自身的属性，通常用于修改样式

### BiProgress（进度条）
组合：`DataConfig` + `BiProgressProperties`

```typescript
interface BiProgressProperties {
  componentType: "BiProgress";
  type?: "line" | "circle" | "dashboard"; // 进度条类型：直线 | 环形 | 仪表盘
  color?: string;       // 进度条颜色
  strokeWidth?: number; // 进度条线宽
  strokeLinecap?: "butt" | "round" | "square"; // 端点形状：平角 | 圆角 | 方角
  showTitle?: boolean;  // 是否显示标题
  titleStyle?: StyleSettingsConfig; // 标题样式
  showSubTitle?: boolean; // 是否显示副标题
  subTitleStyle?: StyleSettingsConfig; // 副标题样式
  showPercentage?: boolean; // 是否显示百分比数值
  textInside?: boolean; // 文字是否内置（仅直线类型有效）
  precision?: number;   // 数值精度（小数位数）
}
```

### BiStats（指标卡）
组合：`DataConfig` + `BiStatsProperties`

```typescript
interface BiStatsProperties {
  componentType: "BiStats";
  divider?: "none" | "border" | "background"; // 分割样式：无 | 边框 | 背景色
  colors?: EChartsColorConfig; // 颜色配置（用于背景色模式）
  colNum?: number;      // 列数
  minHeight?: number;   // 最小卡片高度
  gap?: number;         // 卡片间隙
  showDimension?: boolean; // 是否显示维度标签
  showMeasure?: boolean;   // 是否显示指标数值
  defaultVal?: string;     // 空值默认显示内容
  dimensionStyle?: StyleSettingsConfig; // 维度文本样式
  measureStyle?: StyleSettingsConfig;   // 指标文本样式
  measureValueStyle?: StyleSettingsConfig; // 指标数值样式（通常与measureStyle合并使用）
  enableIcon?: boolean; // 是否启用图标
  iconSize?: number;    // 图标大小
  iconType?: "light" | "pure"; // 图标类型：亮色 | 纯色
  icons?: IconConfig;   // 图标列表配置
  bg?: {
    list: BackgroundConfig; // 背景图列表
    backgroundSize?: "cover" | "contain" | "auto"; // 背景尺寸
    backgroundPosition?: string; // 背景位置
  };
}
```

### BiStatsTrend（趋势指标）
组合：`DataConfig` + `BiStatsTrendProperties`

```typescript
interface BiStatsTrendProperties {
  componentType: "BiStatsTrend";
  chartType?: "KuiVeLine" | "KuiVeHistogram" | "KuiVeLine|area"; // 趋势图类型
  divider?: "none" | "border" | "background"; // 分割样式
  colors?: EChartsColorConfig; // 颜色配置
  colNum?: number;      // 列数
  minHeight?: number;   // 最小卡片高度
  gap?: number;         // 卡片间隙
  measureStyle?: StyleSettingsConfig; // 指标文本样式
  measureValueStyle?: StyleSettingsConfig; // 指标数值样式
  enableIcon?: boolean; // 是否启用图标
  iconSize?: number;    // 图标大小
  iconType?: "light" | "pure"; // 图标类型
  icons?: IconConfig;   // 图标列表
  bg?: {
    list: BackgroundConfig; // 背景图列表
    backgroundSize?: "cover" | "contain" | "auto";
    backgroundPosition?: string;
  };
}
```

### BiTable（表格）
组合：`DataConfig` + `BiTableProperties`

```typescript
interface BiTableProperties {
  componentType: "BiTable";
  useVirtual?: boolean; // 是否开启虚拟滚动
  stripe?: boolean;     // 是否开启斑马纹
  border?: boolean;     // 是否显示边框
  size?: "large" | "default" | "small"; // 表格尺寸
  showIndex?: boolean;  // 是否显示序号列
  items?: any[];        // 列配置项
  pagi?: {
    enable?: boolean;   // 是否启用分页
    pageSize?: number;  // 每页显示条数
    layout?: string;    // 分页组件布局
  };
}
```

### BiText（文本）
组合：`BasicChartConfig` + `BiTextProperties`

```typescript
interface BiTextProperties {
  componentType: "BiText";
  text?: string;        // 文本内容
  textStyle?: StyleSettingsConfig; // 文本样式
  enableIcon?: boolean; // 是否启用图标
  iconSize?: number;    // 图标大小
  iconType?: "light" | "pure"; // 图标类型
  icons?: IconConfig;   // 图标配置
}
```

### KuiVeBar（条形/柱状）
组合：`DataConfig` + `KuiVeBarProperties`
（亦适用于：`KuiVeBar|percentStack`、`KuiVeBar|stack`、`KuiVeHistogram`、`KuiVeHistogram|percentStack`、`KuiVeHistogram|stack`）

```typescript
interface KuiVeBarProperties {
  componentType: "KuiVeBar" | "KuiVeBar|percentStack" | "KuiVeBar|stack" | "KuiVeHistogram" | "KuiVeHistogram|percentStack" | "KuiVeHistogram|stack";
  series?: {
    barWidth?: number;    // 柱条宽度
    itemStyle?: {
      borderRadius?: number; // 柱条圆角
    };
  };
}
```

### KuiVeHistogram|combine（组合图）
组合：`DataConfig` + `KuiVeHistogramCombineProperties`

```typescript
interface KuiVeHistogramCombineProperties {
  componentType: "KuiVeHistogram|combine";
  seriesLine?: {
    smooth?: boolean;     // 是否为平滑曲线
    lineStyle?: {
      type?: "solid" | "dashed" | "dotted"; // 线条类型：实线 | 虚线 | 点线
      width?: number;     // 线条宽度
    };
    showSymbol?: boolean; // 是否显示数据点
    connectNulls?: boolean; // 是否连接空数据点
  };
  series?: {
    barWidth?: number;    // 柱条宽度
    itemStyle?: {
      borderRadius?: number; // 柱条圆角
    };
  };
}
```

### KuiVeLine（折线/面积）
组合：`DataConfig` + `KuiVeLineProperties`
（亦适用于：`KuiVeLine|area`、`KuiVeLine|percentStackArea`、`KuiVeLine|stackArea`）

```typescript
interface KuiVeLineProperties {
  componentType: "KuiVeLine" | "KuiVeLine|area" | "KuiVeLine|percentStackArea" | "KuiVeLine|stackArea";
  series?: {
    smooth?: boolean;     // 是否为平滑曲线
    lineStyle?: {
      type?: "solid" | "dashed" | "dotted"; // 线条类型
      width?: number;     // 线条宽度
    };
    showSymbol?: boolean; // 是否显示数据点
    connectNulls?: boolean; // 是否连接空数据点
  };
}
```

### KuiVeMap（地图）
组合：`DataConfig` + `KuiVeMapProperties`

```typescript
interface KuiVeMapProperties {
  componentType: "KuiVeMap";
  series?: any;         // 地图系列配置
  is3D?: boolean;       // 是否启用3D模式
  viewControl?: {       // 3D视角控制
    distance?: number;  // 视距
    alpha?: number;     // 视角绕 x 轴，即上下旋转的角度
  };
}
```

### KuiVePie（饼图/玫瑰图）
组合：`DataConfig` + `KuiVePieProperties`
（亦适用于：`KuiVePie|rose`）

```typescript
interface KuiVePieProperties {
  componentType: "KuiVePie" | "KuiVePie|rose";
  series?: {
    radius?: [number, number]; // 半径范围 [内径, 外径]
    ringCenterText?: string;   // 中心文本
    ringCenterTextStyle?: StyleSettingsConfig; // 中心文本样式
  };
}
```

### KuiVeRing（环形图）
组合：`DataConfig` + `KuiVeRingProperties`

```typescript
interface KuiVeRingProperties {
  componentType: "KuiVeRing";
  series?: {
    radius?: [number, number]; // 半径范围 [内径, 外径]
    ringWidth?: number;   // 环宽
    ringCenterText?: string;   // 中心文本
    ringCenterTextStyle?: StyleSettingsConfig; // 中心文本样式
  };
}
```

### KuiVeScatter（散点图）
组合：`DataConfig` + `KuiVeScatterProperties`

```typescript
interface KuiVeScatterProperties {
  componentType: "KuiVeScatter";
  series?: any;         // 散点系列配置
}
```

### KuiVeWordcloud（词云）

```typescript
interface KuiVeWordcloudProperties {
  componentType: "KuiVeWordcloud";
  series?: any;         // 词云系列配置
}
```

## 配置示例 Few Shot

### 如何配置标题区域

参考类型`BasicChartConfig`，在对应字段下添加`title`或者`subTitle`属性，例如将标题设置为"测试标题"，将副标题设置为"测试副标题"

```json
{
  "title": "测试标题",
  "subTitle": "测试副标题"
}
```

### 如何配置数据格式化需求

参考类型`FormatterConfig`，在对应字段下添加`formatter`属性，例如

+ 金额保留两位小数，添加前缀为元

```json
{
  "measures": [
    {
      "id": "mockFieldIdB",
      "fieldName": "金额",
      "fieldCategory": "METRIC",
      "formatter": {
        "type": "number",
        "format": "YYYY-MM-DD"
      }
    }
  ]
}
```

+ 时间格式化为YYYY-MM-DD格式

```json
{
  "dimensions": [
    {
      "id": "mockFieldIdB",
      "fieldName": "时间",
      "fieldCategory": "DIMENSION",
      "formatter": {
        "type": "date",
        "precision": 2,
        "prefix": "元"
      }
    }
  ]
}
```

### 如何限制数据返回条数

参考类型`DataConfig`，在对外层添加`limit`属性，例如限制数量为100条：

```json
{
  "limit": 100
}
```

### 如何设置数据刷新时间

参考类型`DataConfig`，在对外层添加`interval`属性，例如开启5秒刷新：

```json
{
  "interval": {
    "enable": true,
    "time": 5,
    "unit": "sec"
  }
}
```

### 如何设置图例

参考类型`EChartsLegendConfig`，默认将图例展示在顶部

+ 不展示图例配置方式为

```json
{
  "legend": {
    "show": false
  }
}
```

+ 图例展示在顶部配置方式为

```json
{
  "legend": {
    "show": true,
    "orient": "horizontal",
    "top": 0,
    "left": "center"
  }
}
```

+ 图例展示在右侧配置方式为

```json
{
  "legend": {
    "show": true,
    "orient": "vertical",
    "right": 0,
    "top": "middle"
  }
}
```

+ 图例展示在底部配置方式为

```json
{
  "legend": {
    "show": true,
    "orient": "horizontal",
    "bottom": 0,
    "left": "center"
  }
}
```

+ 图例展示在左侧配置方式为

```json
{
  "legend": {
    "show": true,
    "orient": "vertical",
    "left": 0,
    "top": "middle"
  }
}
```

### 如何配置过滤参数

参考类型`DataConfig.CustomParamsConfig`, 在外层添加`customParams`属性。

例如添加过滤参数：名称中包含奔驰。

```json
{
  "customParams": {
    "enable": true,
    "data": [
      {
        "_k_idx": "1764751823426_0",
        "_k_isEdit": true,
        "id": "fieldId",
        "operator": "contains",
        "value": "奔驰",
        "label": "名称",
        "type": "LITERAL"
      }
    ]
  }
}
```

例如添加过滤参数：薪资大于1000小于10000

```json
{
  "customParams": {
    "enable": true,
    "data": [
      {
        "_k_idx": "1764751823426_0",
        "_k_isEdit": true,
        "id": "薪资Id",
        "operator": "greater",
        "value": 1000,
        "label": "薪资",
        "type": "LITERAL"
      },
      {
        "_k_idx": "1764751823427_0",
        "_k_isEdit": true,
        "id": "薪资Id",
        "operator": "less",
        "value": 10000,
        "label": "薪资",
        "type": "LITERAL"
      }
    ]
  }
}
```

operator有如下枚举值

```js
[
  { label: "等于", value: "equal" },
  { label: "不等于", value: "not_equal" },
  { label: "大于", value: "greater" },
  { label: "大于等于", value: "greater_or_equal" },
  { label: "小于", value: "less" },
  { label: "小于等于", value: "less_or_equal" },
  { label: "在列表中", value: "in" },
  { label: "不在列表中", value: "not_in" },
  { label: "包含", value: "contains" },
  { label: "不包含", value: "not_contains" },
  { label: "为空", value: "is_null" },
  { label: "不为空", value: "is_not_null" },
];
```

### 组件自定义元数据设置

将饼图中心文字设置为 “测试文字”

```json
{
  "title": "部门平均工资",
  "componentType": "KuiVePie",
  "limit": 50,
  "interval": {},
  "customParams": {},
  "mockData": {},
  "legend": {},
  "showDataZoom": "N",
  "redirects": [],
  "controls": {},
  "datasetId": "mockId",
  "datasetName": "mockName",
  "dimensions": [
    {
      "id": "mockFieldIdA",
      "fieldName": "mockFieldIdA",
      "fieldCategory": "DIMENSION"
    }
  ],
  "measures": [
    {
      "id": "mockFieldIdB",
      "fieldName": "金额",
      "fieldCategory": "METRIC"
    }
  ],
  "series": {
    "ringCenterText": "测试文字"
  }
}
```

### 「TopN / 前几名」语义解析规则

1. 常见语义 

当用户语句出现以下关键词时，需要自动触发 排序 + limit：

+ “前几名”
+ “前 3 名”、“前五名”、“Top5”、“Top 10”
+ “最高的几个”
+ “最低的几个”
+ “排名靠前的”
+ “排名靠后的”
+ “最受欢迎的”
+ “销量最高的前几名”
+ “工资最高的前 10 个岗位”
+ “涨幅最大的几天”

2. 默认排序指标规则

当用户表达“前几名”但 未明确指定排序指标 时：

+ 若只有一个指标 → 用此指标排序
+ 若有多个指标 → 优先选与语义最相关的指标

3. 排序方向规则

根据语义识别自动判断排序方式：

+ DESC（从大到小）：前、Top、最高、最大、销量最好、工资最高
+ ASC（从小到大）：最低、最小、排名靠后

4. Limit 规则

+ 自然语言中指定数量时： “前 3 名” → LIMIT = 3 ，“Top10” → LIMIT = 10
+ 未指定数量时，默认10


例如：工资最高的5个人

```json
{
  "limit": 5,
  "measures": [
    {
      "id": "工资Id",
      "fieldName": "工资",
      "fieldCategory": "METRIC",
      "sort": "DESC"
    }
  ]
}
```

### pivots 属性配置规则

在图表语义中，pivots 表示需要展开为「多个系列（series）」的维度。

换句话说：
pivots = 分组维度
dimensions = 横轴维度
measures = 数值指标

适用图表类型：

+ 折线图（常见：多条线进行趋势比较）
+ 柱状图（常见：分组柱状 / 堆叠柱状）

常见例子：

1. **若语句出现“趋势”，则时间维度作为横轴，对比对象作为pivots**

“比较不同城市各月的用电量趋势”：则横轴为月份，pivots为城市，指标为用电量

2. **若语句意图比较不同分组的表现，则比较对象作为pivots**

“比较不同品类的月度销量”：则横轴为月份，pivots为品类，指标为销量
“按性别对比不同部门的平均薪资”：横轴为部门，pivots为性别，指标为平均薪资

