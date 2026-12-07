import { defineComponent, computed, watch } from "vue";
import { useTheme } from "@/projects/report-dashboard/utils/useTheme";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export default defineComponent({
  name: "EChartsColor",
  props: {
    modelValue: {
      type: Array,
      default: () => ({
        enable: false,
        colors: [],
      }),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const { finalTheme, getThemeProp } = useTheme();
    const predefine = ref<string[]>([]);

    const val = computed<any>({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const handleChange = (v) => {
      if (v && val.value.colors?.length === 0) {
        val.value.colors = [...getThemeProp("colors")];
      }
    };

    watch(
      () => finalTheme.value,
      () => {
        predefine.value = getThemeProp("colors");
      },
      { immediate: true },
    );

    return () => {
      return (
        <div class="echarts-color-setter">
          <div>
            <kui-switch
              size="small"
              v-model={val.value.enable}
              active-text={t("reportDashboard.setters.echartsColors.custom")}
              inactive-text={t("reportDashboard.setters.echartsColors.followTheme")}
              onChange={handleChange}
            />
          </div>
          {!!val.value.enable && (
            <div>
              {val.value.colors.map((_color, index) => (
                <el-color-picker
                  class="echarts-color-setter-item"
                  v-model={val.value.colors[index]}
                  show-alpha={true}
                  predefine={predefine.value}
                  size="small"
                />
              ))}
            </div>
          )}
        </div>
      );
    };
  },
});
