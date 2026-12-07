import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { pick, omit } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { useFormItemState } from "../../../hooks/use-linkage";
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
