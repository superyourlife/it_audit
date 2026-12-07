import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../utils";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../kui-wf-form-item";
import { useFormItemState } from "../../utils"
export default defineComponent({
  name: "KuiWfNumber",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请输入",
    },
    min: {
      type: Number,
    },
    max: {
      type: Number,
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    controls: {
      type: Boolean,
      default: true,
    },
    controlsPosition: {
      type: String,
      default: "",
    },
    step: {
      type: Number,
      default: 1,
    },
    stepStrictly: {
      type: Boolean,
      default: true,
    },
    precision: Number,
    valueOnClear: Number,
    textAlign: {
      type: String,
      default: "center",
    },
    // isLabelVisible: Boolean,
    // labelPosition: {
    //   type: String,
    //   default: "right",
    // },
  },
  setup(props, { attrs }) {
    const { isDisabled } = useFormItemState(props);

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-number
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
       
          disabled={isDisabled.value}
        ></kui-number>
      </kui-wf-form-item>
    );
  },
});
