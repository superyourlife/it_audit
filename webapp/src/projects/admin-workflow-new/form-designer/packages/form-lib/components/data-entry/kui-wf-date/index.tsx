import { defineComponent, computed } from "vue";
import styles from "./index.module.scss";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { pick, omit } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { isMobile } from "../../../../form-lib/utils/env";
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
    const iconFloat = computed(() => (isMobile ? "right" : props.iconFloat));
    const prefixIcon = computed(() => (isMobile ? undefined : props.prefixIcon));

    return () => (
      <kui-wf-form-item
        class={[styles["wf-date"], ...attrs.class]}
        {...pick(props, Object.keys(KuiWfFormItemProps))}
      >
        <kui-date
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          prefix-icon={prefixIcon.value}
          icon-float={iconFloat.value}
          style={{ width: "100%" }}
        ></kui-date>
      </kui-wf-form-item>
    );
  },
});
