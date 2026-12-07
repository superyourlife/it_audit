import { defineComponent, inject } from "vue";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { KuiWfFormItemProps } from "../../../config/index";
import { pick } from "lodash-es";
export default defineComponent({
  name: "KuiWfProcessDataField",
  components: { KuiWfFormItem },
  props: {
    ...KuiWfFormItemProps,
    tips: {
      type: String,
      default: "",
    },
    field: {
      type: String,
      required: true,
    },
  },
  setup(props, attrs) {
    const ctx = inject("$LC_CTX_KEY$");

    const processFieldVal = computed(() => ctx.state?.__PROCESS_INFO__?.[props.field]);

    return () => (
      <kui-wf-form-item {...pick(props, ["labelWidth", "label", "width"])}>
        <div>{processFieldVal.value ?? "--"}</div>
        {/* {props.tips ? <kui-tips tips={props.tips}></kui-tips> : null} */}
      </kui-wf-form-item>
    );
  },
});
