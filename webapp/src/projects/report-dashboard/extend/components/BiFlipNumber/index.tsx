import { defineComponent, computed } from "vue";
import { useBiProvider } from "@/projects/report-dashboard/utils/useBiProvider";
import { formatStyle } from "@/projects/report-dashboard/utils";
import { biComponentProps } from "../../../utils/commonProps";
import Flip from "./Flip";
import "./index.scss";

export default defineComponent({
  name: "BiFlipNumber",
  props: biComponentProps,
  setup(props, { emit, expose }) {
    const { data } = useBiProvider(
      props,
      { emit, expose },
      {
        showLoading: false,
      },
    );

    const val = computed(() => {
      const r = data.value.rows;
      if (!r?.length) return 0;
      return Number(r[r.length - 1][data.value.columns[1]]).toFixed(0);
    });

    return () => {
      return (
        <div
          class="bi-flip-number"
          style={{
            height: `${props.height}px`,
            width: `${props.width}px`,
            ...formatStyle(props.config.textStyle),
          }}
        >
          <Flip
            modelValue={val.value}
            digitNumber={props.config.digitNumber}
            style={{
              "--flip-bg-color": props.config.bgColor || "#000000",
              "--flip-gap": `${props.config.digitGap || 6}px`,
              "--flip-color": props.config.color || "#ffffff",
            }}
          />
        </div>
      );
    };
  },
});
