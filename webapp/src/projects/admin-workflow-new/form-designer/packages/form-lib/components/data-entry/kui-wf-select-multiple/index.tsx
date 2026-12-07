import { defineComponent } from "vue";
import KuiWfSelect from "../kui-wf-select";
export default defineComponent({
  name: "KuiWfSelectMultiple",
  components: { KuiWfSelect },
  setup(_, { attrs }) {
    return () => <kui-wf-select {...attrs}></kui-wf-select>;
  },
});
