/**
 * BI 组件通用 Props
 * 包含所有可能的 props，组件可根据需要使用其中的字段
 */
export const biComponentProps = {
  id: {
    type: String,
    default: "",
  },
  config: {
    type: Object,
    default: () => ({}),
  },
  isDesign: {
    type: Boolean,
    default: false,
  },
  width: {
    type: Number,
    default: 0,
  },
  height: {
    type: Number,
    default: 0,
  },
  selfVars: {
    type: Object,
    default: () => ({}),
  },
  loading: {
    type: Boolean,
    default: false,
  },
};
