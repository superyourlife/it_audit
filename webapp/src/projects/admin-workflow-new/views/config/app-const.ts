/** 全局常量定义 */

/**
 * 系统客户版本号
 */
export enum AppCustNoEnum {
  STD = 'STD', // 标准版
}

/**
 * 按钮通用属性key
 */
export enum BtnPropsEnum {
  TEXT = 'label',
  TYPE = 'type',
  ICON = 'icon',
}

/**
 * 常用按钮属性的对应key值
 */
export enum PropsKeyEnum {
  CONFIG = 'config',
  DEFAULT = '*',
  ADD = 'add',
  UPD = 'upd',
  DEL = 'dle',
  VIEW = 'view',
  COPY = 'copy',
  ADD_ICON = 'add_icon',
  UPD_ICON = 'UPD',
  DEL_ICON = 'DEL',

  IMP = 'imp',
  QRY = 'qry',
  RELEASE = 'release',
  BACK = 'back',
  CANCEL = 'cancel',
  RESET = 'reset',
  SUBMIT = 'submit',
  CONFIRM = 'confirm',
  SAVE = 'save',
  PASS = 'pass',
  REFUSE = 'refuse',
  UPLOAD = 'upload',
}
/**
 * 操作类型
 */
export enum ActionEnum {
  ADD = 'A', // 增加
  UPDATE = 'U', // 修改
  COPY = 'C', // 复制
  DELETE = 'D', // 删除
  REVIEW = 'R', // 复核
  REVIEW_VIEW = 'RV', // 复核查看
  REVIEW_EDIT = 'RE', // 复核编辑
  VIEW = 'V', // 查看
  PASS = 'P', // 复核通过
  NOPASS = 'N', // 复核不通过
  NUll = '', // 空值
}
// 按钮常用属性
const CONST_PROPS: Map<
  PropsKeyEnum,
  Record<BtnPropsEnum | string, any>
> = new Map([
  [
    PropsKeyEnum.CONFIG,
    {
      // 分页工具条默认值
      PAGE_TOOLBAR_DEFAULT_SIZE: 20,
      // 分页选项列表默认值
      PAGE_TOOLBAR_SIZE_OPTS: [10, 20, 50, 100],
    },
  ],
  [
    PropsKeyEnum.DEFAULT,
    {
      [BtnPropsEnum.TEXT]: '',
      [BtnPropsEnum.TYPE]: '',
      [BtnPropsEnum.ICON]: '',
    },
  ],
  [
    PropsKeyEnum.ADD,
    {
      [BtnPropsEnum.TEXT]: '新建',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-plus',
    },
  ],
  [
    PropsKeyEnum.UPD,
    {
      [BtnPropsEnum.TEXT]: '修改',
      [BtnPropsEnum.TYPE]: '',
      [BtnPropsEnum.ICON]: '',
    },
  ],
  [
    PropsKeyEnum.DEL,
    {
      [BtnPropsEnum.TEXT]: '删除',
      [BtnPropsEnum.TYPE]: 'danger',
      [BtnPropsEnum.ICON]: 'kui-icon-delete',
    },
  ],
  [
    PropsKeyEnum.VIEW,
    {
      [BtnPropsEnum.TEXT]: '查看',
      [BtnPropsEnum.TYPE]: '',
      [BtnPropsEnum.ICON]: '',
    },
  ],
  [
    PropsKeyEnum.COPY,
    {
      [BtnPropsEnum.TEXT]: '复制',
      [BtnPropsEnum.TYPE]: '',
      [BtnPropsEnum.ICON]: '',
    },
  ],
  // 图标新建
  [
    PropsKeyEnum.ADD_ICON,
    {
      [BtnPropsEnum.TEXT]: '',
      [BtnPropsEnum.TYPE]: 'text',
      [BtnPropsEnum.ICON]: 'kui-icon-circle-plus-outline',
    },
  ],
  // 图标修改
  [
    PropsKeyEnum.UPD_ICON,
    {
      [BtnPropsEnum.TEXT]: '',
      [BtnPropsEnum.TYPE]: 'text',
      [BtnPropsEnum.ICON]: 'kui-icon-edit',
    },
  ],
  // 图标删除
  [
    PropsKeyEnum.DEL_ICON,
    {
      [BtnPropsEnum.TEXT]: '',
      [BtnPropsEnum.TYPE]: 'text',
      [BtnPropsEnum.ICON]: 'kui-icon-remove-outline',
    },
  ],
  [
    PropsKeyEnum.IMP,
    {
      [BtnPropsEnum.TEXT]: '导入',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-download',
    },
  ],
  [
    PropsKeyEnum.QRY,
    {
      [BtnPropsEnum.TEXT]: '查询',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-search',
    },
  ],
  [
    PropsKeyEnum.RELEASE,
    {
      [BtnPropsEnum.TEXT]: '发布',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-position',
    },
  ],
  [
    PropsKeyEnum.BACK,
    {
      [BtnPropsEnum.TEXT]: '返回',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-back',
    },
  ],
  [
    PropsKeyEnum.CANCEL,
    {
      [BtnPropsEnum.TEXT]: '取消',
      [BtnPropsEnum.TYPE]: null,
      [BtnPropsEnum.ICON]: 'kui-icon-refresh-left',
    },
  ],
  [
    PropsKeyEnum.RESET,
    {
      [BtnPropsEnum.TEXT]: '重置',
      [BtnPropsEnum.TYPE]: null,
      [BtnPropsEnum.ICON]: 'kui-icon-refresh-left',
    },
  ],
  [
    PropsKeyEnum.SUBMIT,
    {
      [BtnPropsEnum.TEXT]: '提交',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-check',
    },
  ],
  [
    PropsKeyEnum.CONFIRM,
    {
      [BtnPropsEnum.TEXT]: '确定',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-check',
    },
  ],
  [
    PropsKeyEnum.SAVE,
    {
      [BtnPropsEnum.TEXT]: '保存',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-check',
    },
  ],
  [
    PropsKeyEnum.PASS,
    {
      [BtnPropsEnum.TEXT]: '复核通过',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-check',
    },
  ],
  [
    PropsKeyEnum.REFUSE,
    {
      [BtnPropsEnum.TEXT]: '复核不通过',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-close',
    },
  ],
  [
    PropsKeyEnum.UPLOAD,
    {
      [BtnPropsEnum.TEXT]: '上传',
      [BtnPropsEnum.TYPE]: 'primary',
      [BtnPropsEnum.ICON]: 'kui-icon-upload',
    },
  ],
])

/**
 * @description: 获取常量属性
 * @param {PropsKeyEnum} key
 * @param {*} extProps 扩展属性，可覆盖之前存在属性
 * @returns {*}
 */
export const GET_CONST_PROPS = (key: PropsKeyEnum, extProps = {}) => {
  if (CONST_PROPS.has(key)) {
    return {
      ...CONST_PROPS.get(key),
      text: CONST_PROPS.get(key)[BtnPropsEnum.TEXT], // text属性，兼容 kui btn 按钮配置
      ...extProps,
    }
  } else {
    console.warn('未找到关键词【%s】，请检查入参！', key)
    return CONST_PROPS.get(PropsKeyEnum.DEFAULT)
  }
}
