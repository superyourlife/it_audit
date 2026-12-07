import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfCheckbox",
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
    min: {
      type: Number,
      default: 0,
    },
    max: {
      type: Number,
      default: 99,
    },
    isButton: Boolean,
    // isLabelVisible: Boolean,
    // labelPosition: {
    //   type: String,
    //   default: "right",
    // },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        {...pick(attrs, ["class"])}
        {...pick(props, Object.keys(KuiWfFormItemProps))}
      >
        <kui-checkbox-group
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
        ></kui-checkbox-group>
      </kui-wf-form-item>
    );
  },
});
