import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export default defineComponent({
  name: "AutoRefresh",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const options = [
      {
        label: t("reportDashboard.setters.autoRefresh.minute"),
        value: "min",
      },
      {
        label: t("reportDashboard.setters.autoRefresh.second"),
        value: "sec",
      },
    ];
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const handleChange = (v) => {
      if (v) {
        val.value.time = 5;
        val.value.unit = "min";
      }
    };

    return () => {
      return (
        <div class="auto-refresh-setter">
          <kui-checkbox
            size="small"
            modelValue={!!val.value.enable}
            onUpdate:modelValue={(v) => (val.value.enable = !!v)}
            onChange={handleChange}
          >
            {t("reportDashboard.settingsPane.data.autoRefresh")}
          </kui-checkbox>
          {!!val.value.enable && (
            <>
              <kui-number
                style="width: 60px; margin: 0 10px"
                size="small"
                v-model={val.value.time}
                min={val.value.unit === "sec" ? 5 : 1}
              />
              <kui-select
                style="width: 50px"
                size="small"
                v-model={val.value.unit}
                options={options}
              />
            </>
          )}
        </div>
      );
    };
  },
});
