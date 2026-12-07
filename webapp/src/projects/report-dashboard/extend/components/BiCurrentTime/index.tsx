import { defineComponent, onMounted, onBeforeUnmount, ref } from "vue";
import dayjs from "dayjs";
import { formatStyle } from "@/projects/report-dashboard/utils";
import { biComponentProps } from "../../../utils/commonProps";
import "./index.scss";

export default defineComponent({
  name: "BiCurrentTime",
  props: biComponentProps,
  setup(props) {
    const time = ref(dayjs().format(props.config?.format || "YYYY-MM-DD HH:mm:ss"));
    let timer: any = null;

    onMounted(() => {
      timer = setInterval(() => {
        time.value = dayjs().format(props.config?.format || "YYYY-MM-DD HH:mm:ss");
      }, 1000);
    });

    onBeforeUnmount(() => {
      clearInterval(timer);
    });

    return () => {
      return (
        <div
          class="bi-current-time"
          style={{
            height: `${props.height}px`,
            width: `${props.width}px`,
            fontFamily: "Lets go digital",
            ...formatStyle(props.config.textStyle),
          }}
        >
          <div style="width: 100%">{time.value}</div>
        </div>
      );
    };
  },
});
