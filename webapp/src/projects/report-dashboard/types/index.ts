export interface IField {
  id: string;
  fieldCategory: "METRIC" | "DIMENSION";
  fieldName: string;
  fieldType: string;
  // 字段基础上拓展配置
  // 维度
  sort?: "ASC" | "DESC";
  fixed?: "left" | "right";
  // 指标
  summarize?: "sum" | "max" | "min" | "avg" | "count";

  [p: string]: any;
}

export interface IBiFormItem {
  label: string;
  prop: string;
  // 输入框类型
  mold: "select" | "input" | "number" | "date";
  // select数据来源
  bi_sourceType?: "dataset" | "manual" | "dict";
  // 数据来源为manual
  bi_options?: string;
  // 数据原来为dataset
  bi_dataset?: string;
  bi_valueField?: string;
  bi_labelField?: string;
  // 表单默认值
  bi_defaultVal?: string;
  // 数据来源为字典
  dict?: string;
  // 联动配置: Map<联动id，联动字段>
  controls: Record<string, string>;

  [p: string]: any;
}

export interface IParam {
  id: string; // 系统参数会是空字符串
  paramName: string;
  description: string;
  defaultValue: string;
  isSystemParam: "TRUE" | "FALSE";
  required: "0" | "1";
  paramType: string;
}

export interface IComponentMaterial {
  props: (ISetter | false)[];
  defaultValue: any;
}

export interface ISetter {
  label: string;
  prop?: string; // nest写法
  tips?: string; // tooltip提示
  setter: any;
  setterProps?: Record<string, any>;
  defaultValue?: any;
  children?: ISetter[]; // ObjectSetter专属
  onShow?: (model: any) => boolean; // 条件展示
  width?: string;
  ignoreProp?: boolean; // 忽略prop配置，从model上读取/设置值
}

export interface IConditionRule {
  op: string;
  val: string;
  color: string;
  bgColor: string;
}

export interface IRedirectConfig {
  id: string;
  type: "internal" | "external";
  openType: "_blank" | "_koca";
  targetUrl: string;
  params: {
    type: "value" | "ref";
    name: string;
    val: string;
  }[];
}

export interface ILayoutItem {
  // 组件唯一标识
  i: string;
  // 组件在网格/大屏中的位置
  x: number;
  y: number;
  // 组件在网格/大屏中的宽高
  w: number;
  h: number;
  // 组件在大屏中的层级
  z?: number;
  // 组件在大屏中的图层展示文本
  layerTitle?: string;
  // 组件在网格中的展示状态
  show?: boolean;
  // 组件在网格中的所属父节点，用于展开收起场景
  _p?: string;
  // 组件在网格中处于收起状态时，临时记录收起前的宽高尺寸信息
  _x?: number;
  _y?: number;
  _w?: number;
  _h?: number;
  // 组件在网格/大屏中的是否缩放标记节点，用于避免自动调整大小覆盖用户缩放结果
  _d?: boolean;
  // 组件配置
  config: {
    componentType: string; // 组件类型
    [p: string]: any; // 组件属性
  };
  [p: string]: any;
}

export interface IComponentGroup {
  groupName: string;
  components: IComponentGroupItem[];
}

export interface IComponentConfig {
  label: string;
  value: string;
  // 在grid设计器中的默认宽高
  rect?: {
    w: number;
    h: number;
  };
  // 在绝对定位设计器中的默认宽高
  fixedRect?: {
    w: number;
    h: number;
  };
  // 组件是否隐藏empty状态：默认组件会在没有配置数据集维度的情况下展示empty状态
  hideEmpty?: boolean;
  // 是否显示数据面板
  dataPanel?: boolean;
  // 默认配置
  defaultConfig?: Record<string, any>;
  // 图标icon名称或者背景图位置
  icon?: string;
  position?: string;

  [p: string]: any;
}

type IComponentGroupItem = false | IComponentConfig;

/**
 * 主题配置相关类型定义
 */
export interface IThemePalette {
  // 背景色：用于图表背景
  backgroundColor: string;
  // 图表边框色: 用于图表边框颜色、指标卡片分割线颜色
  borderColor: string;
  // 页面背景颜色
  rendererBgColor: string;
  // 辅助网格背景色：仪表盘设计器拖动时辅助网格的背景颜色
  overlayBgColor: string;
  // 阴影颜色：用于浮层、滑块等阴影颜色
  shadowColor: string;
  // 浮层背景区域颜色：用于浮层的背景区域颜色（可选）
  popupBackgroundColor?: string;
  // 主要字色：颜色和背景色差异最大的字色，用于最显要的信息展示
  primaryFontColor: string;
  // 次要字色：颜色和背景色差异较小的字色，用于次要的信息展示。比如图例、轴标题
  secondaryFontColor: string;
  // 轴标签字色：轴标签字色
  axisLabelFontColor: string;
  // 轴网格线颜色
  axisGridColor: string;
  // 轴线颜色
  axisDomainColor: string;
  // 地图区域颜色
  mapAreaColor: string;
  // 地图高亮颜色
  mapHighlightAreaColor: string;
  // 地图边框颜色
  mapBorderColor: string;
  // Element UI 遮罩层颜色（可选）
  "--el-mask-color"?: string;
  // 鼠标 Hover 背景颜色
  hoverBackgroundColor: string;
  // 表格头部背景色
  tableHeaderBgColor: string;
  // 表格头部字体颜色
  tableHeaderFontColor: string;
  [p: string]: any;
}

/**
 * 主题配置
 */
export interface ITheme {
  // 主题名称
  name: string;
  // 主题值
  value: string;
  // 数据色板：在图表中用于区分数据组的离散色板，也通常用于区分图例项
  colors: string[];
  // 调色板配置
  palette: IThemePalette;
}
