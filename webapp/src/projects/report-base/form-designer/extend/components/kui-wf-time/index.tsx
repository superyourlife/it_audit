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
  name: "KuiWfTime",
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
    startPlaceholder: {
      type: String,
      default: "开始时间",
    },
    endPlaceholder: {
      type: String,
      default: "结束时间",
    },
    isRange: {
      type: Boolean,
      default: false,
    },
    unlinkPanels: Boolean,
    prefixIcon: String,
    iconFloat: {
      type: String,
      default: "left",
    },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        class={styles["wf-time"]}
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-time
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          style={{ width: "100%" }}
        ></kui-time>
      </kui-wf-form-item>
    );
  },
});
