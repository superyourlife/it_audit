import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../utils";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../kui-wf-form-item";
export default defineComponent({
  name: "KuiWfTreeSelect",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请选择",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    data: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    showCheckbox: Boolean,
    checkStrictly: Boolean,
    checkOnClickNode: {
      type: Boolean,
      default: true,
    },
    multiple: Boolean,
    checkAll: Boolean,
    filterable: Boolean,
        collapseTag: Boolean,
    adaptiveTags: Boolean,
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-tree-select
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
        ></kui-tree-select>
      </kui-wf-form-item>
    );
  },
});
