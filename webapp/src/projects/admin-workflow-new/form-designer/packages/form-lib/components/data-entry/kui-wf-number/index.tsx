import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { isMobile } from "../../../../form-lib/utils/env";
import { useFormItemState } from "../../../hooks/use-linkage";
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

    const controlsPosition = computed(() => (isMobile ? "" : props.controlsPosition));
    const textAlign = computed(() => (isMobile ? "center" : props.textAlign));

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
      >
        <kui-number
          {...omit(attrs, ["class"])}
          {...omit(props, Object.keys(OnlyFormItemPropKeys))}
          controls-position={controlsPosition.value}
          text-align={textAlign.value}
          disabled={isDisabled.value}
        ></kui-number>
      </kui-wf-form-item>
    );
  },
});
