import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { pick, omit } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfAuto",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    label: {
      type: String,
      default: "请输入",
    },
    prop: {
      type: String,
      default: "",
    },
    tips: {
      type: String,
      default: "",
    },
    placeholder: {
      type: String,
      default: "请输入",
    },
    width: {
      type: String,
      default: "50%",
    },
    minlength: {
      type: Number,
    },
    maxlength: {
      type: Number,
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    suffixIcon: String,
    prefixIcon: String,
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
        <kui-autocomplete
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
        ></kui-autocomplete>
      </kui-wf-form-item>
    );
  },
});
