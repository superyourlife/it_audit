import { defineComponent, computed } from "vue";
import "./index.scss";

export default defineComponent({
  name: "ProcessStatusTag",
  props: {
    status: {
      type: [String, Number],
      required: true,
    },
    label: {
      type: String,
      default: "",
    },
    type: {
      type: String,
      default: "default",
    },
    enumObj: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const statusObj = computed(() => {
      return props.enumObj[props.status];
    });

    return () => (
      <div class={["process-status-tag", statusObj.value.type]}>
        {/* <div class="status-icon">
          {<i class={[statusObj.value.icon, statusObj.value.class]}></i>}
        </div> */}
        <span class="status-label">{statusObj.value.text}</span>
      </div>
    );
  },
});
