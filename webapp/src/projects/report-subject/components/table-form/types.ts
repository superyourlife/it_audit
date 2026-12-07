import type { PropType } from "vue";

export enum allActions {
  addChild = "addChild",
  add = "add",
  del = "del",
}

export interface IEmptyDynamicAction {
  text: string;
  key?: string;
  type?: string;
  click?: () => void;
}

export const jsonParamEmits = Object.keys(allActions);

export const jsonParamProps = {
  /**
   * 列项
   * prop: 列key true
   * label: 列名 true
   * width: 列项的宽度
   * mold: 编辑框类型，默认input
   * props: 编辑框属性
   * events: 编辑框事件
   */
  items: {
    type: Array as PropType<Record<string, any>[]>,
    required: true,
  },
  height: {
    type: [String, Number],
  },
  width: {
    type: [String, Number],
  },
  actionsWidth: {
    type: Number,
    default: 220,
  },
  maxBtnNum: {
    type: Number,
    default: 2,
  },
  data: {
    type: Array,
    required: true,
    default: [],
  },
  disabledActions: {
    type: Array as PropType<allActions[]>,
    default: () => [],
  },
  customActions: {
    type: Array as PropType<Record<string, any>[]>,
    default: () => [],
  },
  showActions: {
    type: Boolean,
    default: true,
  },
  emptyDynamicActions: {
    type: Array as PropType<IEmptyDynamicAction[]>,
    default: () => [],
  },
  // children key
  childrenKey: {
    type: String,
    default: "children",
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  readonly: {
    type: Boolean,
    default: false,
  },
};
