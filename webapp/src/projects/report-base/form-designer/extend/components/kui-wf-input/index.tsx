import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
  useFormItemState
} from "../../utils";
import { pick, omit } from "lodash-es";
import KuiWfFormItem from "../kui-wf-form-item";
export default defineComponent({
  name: "KuiWfInput",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请输入",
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
    const { isDisabled } = useFormItemState(props);

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-input
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          disabled={isDisabled.value}
        ></kui-input>
      </kui-wf-form-item>
    );
  },
});
