import { defineComponent } from "vue";
import KuiWfTreeSelect from "../kui-wf-tree-select";
export default defineComponent({
  name: "KuiWfTreeSelectMultiple",
  components: { KuiWfTreeSelect },
  setup(_, { attrs }) {
    return () => <kui-wf-tree-select {...attrs} multiple></kui-wf-tree-select>;
  },
});
