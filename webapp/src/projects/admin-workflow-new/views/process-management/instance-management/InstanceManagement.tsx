import { defineComponent } from "vue";
import InterventionBase from "../intervention/intervention-base";
export default defineComponent({
  name: "InstanceManagement",
  components: {
    InterventionBase,
  },
  setup() {
    return () => <intervention-base></intervention-base>;
  },
});
