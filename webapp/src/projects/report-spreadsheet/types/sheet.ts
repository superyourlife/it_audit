import {
  IWorkbookData,
  IWorksheetData,
  ICellData,
  IColumnData,
  IRowData,
  BooleanNumber,
} from "@univerjs/presets";
import { IKocaPageHeader } from "./page";

// https://reference.univer.ai/@univerjs/core/interfaces/IWorkbookData
// https://reference.univer.ai/@univerjs/core/interfaces/IWorksheetData
// https://reference.univer.ai/@univerjs/core/interfaces/ICellData

export interface IKocaCellData extends ICellData {
  custom?: {
    expand?: "h" | "v" | ""; // 横向or纵向扩展, 或不扩展
    v?: string; // 扩展单元格，字段code， sid.fieldCode;
    leftParentType?: "" | "default" | "custom"; // 左父格类型
    topParentType?: "" | "default" | "custom"; // 上父格类型
    leftParentCell?: string; // 需要扩展sheet-interceptor A1
    topParentCell?: string;
    slashHeader?: {
      text: string; // 竖线（|）分隔
      orientation: "tl" | "rb";
      lightFont?: string; // 字体文件
      boldFont?: string; // 粗体字体文件
    };
    sort?: {
      // 扩展列排序
      sortOrders: "asc" | "desc";
    };
    dataTransfer?: {
      type: "dict";
      dictType: "dataSubject" | "systemDict" | "custom";
      sid?: number; // 数据主题id
      dictCode?: string; // 字典代码
      data?: Array<Record<string, any>>; // 自定义数据
      valueKey?: string;
      labelKey?: string;
    };
  };
}

export interface IKocaColumnData extends IColumnData {
  custom?: {
    // sortable?: BooleanNumber; //表头排序 TODO
    repeatHeader?: BooleanNumber; // 重复标题列
    repeatFooter?: BooleanNumber; // 重复结尾列
    colPagiBefore?: BooleanNumber; // 列前分页
    colPagiAfter?: BooleanNumber; // 列后分页
  };
}

export interface IKocaRowData extends IRowData {
  custom?: {
    repeatHeader?: BooleanNumber; // 重复标题行
    repeatFooter?: BooleanNumber; // 重复结尾行
    rowPagiBefore?: BooleanNumber; // 行前分页
    rowPagiAfter?: BooleanNumber; // 行后分页
  };
}

export interface IKocaQueryParam {
  name: string;
  code: string;
  type?: string;
  defaultValue?: string | number;
  v?: string | number;
}

export interface IKocaDataSubject {
  name: string;
  id: string; // 数据主题唯一标识
  params: Array<IKocaQueryParam>; // 参数
}

export interface IKocaWorkbookData extends IWorkbookData {
  custom: {
    engineVersion: string; // 模板引擎版本
    type: "list" | "group"; // 表单类型： 清单表 or 分组表；
    remotePagi?: "none" | number; // 是否后端分页: 不分页/pageSize
    autoQuery: BooleanNumber; // 自动查询
    refresh?: string; // "none": 不刷新， "1s": 1秒
    params?: Array<IKocaQueryParam>;
    export?: {
      common?: {
        watermark?: boolean; // 是否导出水印
        passwordEnabled?: boolean; // 文件加密保护
        password?: string; // 需要加密
        encode?: string;// 编码方式
      };
      excel?: {
        xls: boolean;
        xlsx: boolean;
        block: boolean; // 导出分片
        blockSize?: number;
      };
      pdf?: {
        enabled: boolean;
        combine: boolean;
        lightFont: string;
        boldFont: string;
      };
      dbf?: boolean;
      wps?: boolean;
      txt?: {
        enable: boolean;
        separator: string;
      };
      csv?: boolean;
    };
    // 签章
    signature?: {
      enabled: BooleanNumber; // 是否启用签章
      name: string;
      type: number; // 类型： 1每页，2尾页，3骑缝；
      position: number; // 位置： 1固定位置，2压线,3顶部，4中部，5底部；
      paddingRight: number; // 右边距
      paddingBottom: number; // 底边距
      rotate: number; //旋转
      side?: "left" | "right";
      minWidth: number; // 最小宽度
    };
    dataSubject: Array<IKocaDataSubject>;
    watermark?: {
      enabled: BooleanNumber;
      content: string;
      spacingX: number;
      spacingY: number;
      rotate: number;
      fontSize: number;
      color: string;
      opacity: number;
    };
    position?: "left" | "center"; // 显示位置
    mode?: "excel" | "pdf"; // 展示模式
    toolbar?: {
      position: "t" | "b"; // 显示位置： 顶部/底部
      items: Array<IKocaMenuItem>; // 按钮
    };
    formSchema?: string; // 查询表单元数据
  };
}

export interface IKocaMenuItem {
  function: "Pagi" | "Export" | "Print" | "ModeSwitch" | "Custom"; // 功能组件： 分页，导出，打印，模式切换，自定义
  icon?: string;
  label?: string;
  config?: any;
}

export interface IKocaWorksheetData extends IWorksheetData {
  custom: {
    page?: {
      break?: BooleanNumber;
      presetSize?: string; // 预制纸张 A4
      width?: number;
      height?: number;
      orientation: "h" | "v";
      presetPadding?: string; // 预设页边距 常规，宽，窄
      paddingTop?: number;
      paddingLeft?: number;
      paddingRight?: number;
      paddingBottom?: number;
      scale?: "none" | "allPage" | "allRow" | "allCol" | number; // 页面缩放：无缩放| 所有行列显示在一页 | 所有行显示在一页 | 所有列显示在一页 | 比例值 0.8
      header?: {
        default: IKocaPageHeader;
        first?: IKocaPageHeader;
        last?: IKocaPageHeader;
        even?: IKocaPageHeader;
        odd?: IKocaPageHeader;
      };
      footer?: {
        default: IKocaPageHeader;
        first?: IKocaPageHeader;
        last?: IKocaPageHeader;
        even?: IKocaPageHeader;
        odd?: IKocaPageHeader;
      };
      order: "colFirst" | "rowFirst"; // 分页顺序： 先列后行 or 先行后列
    };
    background?: {
      image?: string; // 背景图片， base64 or url
      renderType?: "default" | "repeat" | "contain" | "cover"; // 渲染方式： 默认，平铺，适应，拉伸
      opacity?: number;
    };
    stripe: {
      enabled: BooleanNumber;
      color: string;
      preset: string; // 内置样式
    }; // 斑马纹
  };
}
