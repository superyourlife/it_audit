import { defineComponent, defineAsyncComponent } from "vue";
export default defineComponent({
  name: "ProcessDetail",
  components: {
    PROCESS_DETAIL_FROM_START: defineAsyncComponent(() => import("../process-detail-from-start")),
  },
  setup() {
    return () => <component is={"PROCESS_DETAIL_FROM_START"} />;
  },
});
