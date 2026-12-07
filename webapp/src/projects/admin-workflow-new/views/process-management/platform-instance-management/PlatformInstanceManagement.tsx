import { defineComponent } from "vue";
import InterventionBase from "../intervention/intervention-base";
export default defineComponent({
  name: "PlatformInstanceManagement",
  components: {
    InterventionBase,
  },
  setup() {
    return () => <intervention-base isAdmin={true}></intervention-base>;
  },
});
