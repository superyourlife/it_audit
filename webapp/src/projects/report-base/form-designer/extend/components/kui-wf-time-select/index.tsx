import { defineComponent } from "vue";
import styles from "./index.module.scss";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../utils";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../kui-wf-form-item";
export default defineComponent({
  name: "KuiWfTimeSelect",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请选择时间",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    start: {
      type: String,
    },
    end: {
      type: String,
    },
    step: {
      type: String,
    },
    format: String,
    editable: Boolean,
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        class={styles["wf-time"]}
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-time-select
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          style={{ width: "100%" }}
        ></kui-time-select>
      </kui-wf-form-item>
    );
  },
});
