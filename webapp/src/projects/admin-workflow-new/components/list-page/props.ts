export const props = {
  data: {
    type: Array,
    default: () => [],
  },
  items: {
    type: Array,
    default: () => [],
  },
  rowKey: {
    type: String,
    default: "id",
  },
  formProp: {
    type: Object,
    default: null,
  },
  headerTitle: {
    type: String,
    default: "",
  },
  selectable: {
    type: Boolean,
    default: false,
  },
  autoQuery: {
    type: Boolean,
    default: true,
  },
  queryUrl: {
    required: true,
    type: String,
  },
  queryParams: {
    type: Object,
    default: () => ({}),
  },
  beforeQuery: {
    type: Function,
    default: undefined,
  },
  btns: {
    type: Array,
    default: () => [],
  },
  showPageHeader: {
    type: Boolean,
    default: true,
  },
  transData: {
    type: Function,
    default: undefined,
  },
};

export const emits = [
  "query",
  "current-change",
  "selection-change",
  "size-change",
  "update:list-data",
  "expand",
];
