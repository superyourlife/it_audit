import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
export default defineComponent({
  name: "KuiWfTextarea",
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
    rows: {
      type: Number,
      default: 2,
    },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-input
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          type={"textarea"}
          showWordLimit={!!props.maxlength}
        ></kui-input>
      </kui-wf-form-item>
    );
  },
});
