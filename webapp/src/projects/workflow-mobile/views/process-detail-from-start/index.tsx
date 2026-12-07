import { defineComponent } from "vue";
import ProcessDetailCom from "../../components/process-detail-com";
export default defineComponent({
  name: "ProcessDetailFromStart",
  components: { ProcessDetailCom },
  setup() {
    // return () => <process-detail-com></process-detail-com>;
    return () => <h1>Start</h1>;
  },
});
