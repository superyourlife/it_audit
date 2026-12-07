import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfCascader",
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
    options: {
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
    childrenKey: {
      type: String,
      default: "children",
    },
    showAllLevels: {
      type: Boolean,
      default: true,
    },
    filterable: Boolean,
  },
  setup(props, { attrs }) {
    const cascaderProps = computed(() => ({
      label: props.labelKey,
      value: props.valueKey,
      children: props.childrenKey,
    }));

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-cascader
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          props={cascaderProps.value}
        ></kui-cascader>
      </kui-wf-form-item>
    );
  },
});
