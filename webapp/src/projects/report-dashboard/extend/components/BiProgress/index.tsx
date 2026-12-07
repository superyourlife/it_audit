import { defineComponent, computed } from "vue";
import NP from "number-precision";
import { useBiProvider } from "@/projects/report-dashboard/utils/useBiProvider";
import { formatStyle } from "@/projects/report-dashboard/utils";
import { biComponentProps } from "../../../utils/commonProps";
import "./index.scss";

export default defineComponent({
  name: "BiProgress",
  props: biComponentProps,
  setup(props, { emit, expose }) {
    const { data } = useBiProvider(
      props,
      { emit, expose },
      {
        showLoading: false,
      },
    );

    const progressProps = computed(() => {
      const { rows = [], columns = [] } = data.value;
      const o: any = {
        color: props.config.color,
        type: props.config.type,
        strokeWidth: props.config.strokeWidth,
        strokeLinecap: props.config.strokeLinecap,
        class: ["bi-progress", props.config.type],
        textInside: props.config.textInside,
        percentage: 0,
      };
      if (o.type === "circle") {
        o.width = Math.min(props.width, props.height);
      }
      const noValidData =
        !rows.length ||
        columns.length < 2 ||
        isNaN(+rows[0][columns[1]]) ||
        isNaN(+rows[0][columns[2]]);
      if (!noValidData) {
        o.percentage = +NP.round(
          NP.divide(rows[0][columns[1]] * 100, rows[0][columns[2]]),
          props.config.precision as any,
        );
        o.title = `${columns[1]}/${columns[2]}`;
        o.subTitle = props.config.showPercentage
          ? `${o.percentage}%`
          : `${rows[0][columns[1]]}/${rows[0][columns[2]]}`;
      }
      return o;
    });

    return () => {
      return (
        <el-progress
          {...progressProps.value}
          style={{
            height: `${props.height}px`,
            width: `${props.width}px`,
          }}
        >
          {{
            default: () => {
              return (
                <div class="bi-progress-content">
                  {props.config.showTitle && (
                    <span
                      class="bi-progress-title"
                      style={{ ...formatStyle(props.config.titleStyle) }}
                    >
                      {progressProps.value.title}
                    </span>
                  )}
                  {props.config.showSubTitle && (
                    <span
                      class="bi-progress-subtitle"
                      style={{ ...formatStyle(props.config.subTitleStyle) }}
                    >
                      {progressProps.value.subTitle}
                    </span>
                  )}
                </div>
              );
            },
          }}
        </el-progress>
      );
    };
  },
});
