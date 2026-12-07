import { defineComponent } from "vue";
import kuiWfProcessDataField from "../kui-wf-process-data-field";

export default defineComponent({
  name: "KuiWfProcessInstanceId",
  components: { kuiWfProcessDataField },
  props: {
    width: {
      type: String,
      default: "50%",
    },
    label: {
      type: String,
      default: "流程属性",
    },
  },
  setup(props) {
    return () => <kui-wf-process-data-field {...props}></kui-wf-process-data-field>;
  },
});
