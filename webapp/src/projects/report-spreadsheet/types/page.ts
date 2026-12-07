import { BooleanNumber, IStyleData } from "@univerjs/presets";

export interface IKocaPageHeaderElement {
  // 类型枚举: 文本，公式，当前页数，总页数，日期（v是格式化），时间（v是格式化规则），换行标识
  type: "text" | "formula" | "cur_page" | "total_page" | "date" | "time" | "br";
  // 纯文本值，变量比如$${xxx}
  v?: string;
  // 公式
  f?: string;
  // 样式：ff, fs, color
  s?: Nullable<IStyleData>;
}

export interface IKocaPageHeaderArea {
  elements?: Array<IKocaPageHeaderElement>;
  background?: {
    color: string;
  };
}

export interface IKocaPageHeader {
  enable: BooleanNumber; // 启用
  height: number;
  left?: IKocaPageHeaderArea;
  center?: IKocaPageHeaderArea;
  right?: IKocaPageHeaderArea;
}
