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

export interface IParam {
  id: string; // 系统参数会是空字符串
  paramName: string;
  description: string;
  defaultValue: string;
  isSystemParam: "TRUE" | "FALSE";
  required: "0" | "1";
  paramType: string;
}

export interface ISetter {
  label: string;
  prop?: string; // nest写法
  setter: string;
  setterProps?: Record<string, any>;
  defaultValue?: any;
  children?: ISetter[]; // ObjectSetter专属
  onShow?: (model: any) => boolean; // 条件展示
}

export interface IConditionRule {
  op: string;
  val: string;
  color: string;
  bgColor?: string;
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

export interface ISchema {
  id: string;
  biType: "AD_HOC" | "PIVOT_TABLE";
  // 版本，用于后续处理不同元数据版本之间的兼容情况，v1
  version: string;
  meta: {
    columns: IField[];
    rows: IField[];
    measureList: IField[];
    dataset: {
      id: string;
      name: string;
    };
    filterForm: string;
    settings: Record<string, any>;
  };
}
