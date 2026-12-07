import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
  useReportSubject,
} from "../../utils";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../kui-wf-form-item";

export default defineComponent({
  name: "KuiWfSelect",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请选择",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    options: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    dict: {
      type: String,
      default: "",
    },
    multiple: {
      type: Boolean,
      default: false,
    },
    multipleLimit: Number,
    filterable: {
      type: Boolean,
      default: false,
    },
    collapseTags: Boolean,
    collapseTagsTooltip: Boolean,
    autoSelect: Boolean,
    fitInputWidth: Boolean,
    allowCreate: Boolean,
    remote: Boolean,
    remoteMethod: Function,
    remoteDelay: Number,
    noMatchText: String,
    noDataText: String,
    useVirtual: Boolean,
    checkAll: Boolean,
    checkAllBtnPosition: String,
    formatSelectOption: Function,
    reportSubjectConfig: Object,
    adaptiveTags: Boolean,
  },
  setup(props, { attrs }) {
    const { options } = useReportSubject(props, "reportSubjectConfig", "options");
    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-select
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          options={options.value}
        ></kui-select>
      </kui-wf-form-item>
    );
  },
});
