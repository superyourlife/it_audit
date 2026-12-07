import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfNumberFormat",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请输入",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    type: {
      type: String,
      default: "thousands",
    },
    min: {
      type: Number,
    },
    max: {
      type: Number,
    },
    precision: Number,
    padZero: Boolean,
    showChineseNum: Boolean,
    showChineseNumTooltip: Boolean,
    colorList: Array,
    textAlign: {
      type: String,
      default: "left",
    },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-number-format
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
        ></kui-number-format>
      </kui-wf-form-item>
    );
  },
});
