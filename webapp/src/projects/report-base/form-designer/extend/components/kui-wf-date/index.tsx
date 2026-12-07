import { defineComponent } from "vue";
import styles from "./index.module.scss";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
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
      default: "请选择日期",
    },
    type: {
      type: String,
      default: "date",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    startPlaceholder: String,
    endPlaceholder: String,
    format: {
      type: String,
      default: "YYYY-MM-DD",
    },
    valueFormat: {
      type: String,
      default: "YYYYMMDD",
    },
    unlinkPanels: Boolean,
    prefixIcon: String,
    max: String,
    min: String,
    disabledDate: Function,
    iconFloat: {
      type: String,
      default: "left",
    },
  },
  setup(props, { attrs }) {
    return () => (
      <kui-wf-form-item
        class={[styles["wf-date"], ...attrs.class]}
        {...pick(props, Object.keys(KuiWfFormItemProps))}
      >
        <kui-date
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          style={{ width: "100%" }}
        ></kui-date>
      </kui-wf-form-item>
    );
  },
});
