import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfRadio",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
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
    dict: {
      type: String,
      default: "",
    },
    // 普通的radio或者button，组件没有支持
    // type: {
    //   type: String,
    //   default: "default",
    // },
    // isLabelVisible: Boolean,
    // labelPosition: {
    //   type: String,
    //   default: "right",
    // },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-radio-group
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
        ></kui-radio-group>
      </kui-wf-form-item>
    );
  },
});
