import { defineComponent } from "vue";
import kuiWfProcessDataField from "../kui-wf-process-data-field";

export default defineComponent({
  name: "KuiWfProcessStartUser",
  components: { kuiWfProcessDataField },
  props: {
    width: {
      type: String,
      default: "100%",
    },
    label: {
      type: String,
      default: "流程发起人",
    },
  },
  setup(props) {
    return () => <kui-wf-process-data-field {...props}></kui-wf-process-data-field>;
  },
});
