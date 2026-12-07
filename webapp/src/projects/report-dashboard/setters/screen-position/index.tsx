import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export default defineComponent({
  name: "ScreenPosition",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    return () => {
      return (
        <div class="bi-sp">
          <div class="bi-sp-row">
            <span>{t("reportDashboard.settingsPane.screenPosition.positionTitle")}</span>
            <kui-number
              v-model={val.value.x}
              min={0}
              size="small"
              style="flex: 1; margin-right: 12px"
              placeholder={t("reportDashboard.settingsPane.screenPosition.xPlaceholder")}
            />
            <kui-number
              v-model={val.value.y}
              min={0}
              size="small"
              style="flex: 1"
              placeholder={t("reportDashboard.settingsPane.screenPosition.yPlaceholder")}
            />
          </div>
          <div class="bi-sp-row">
            <span>{t("reportDashboard.settingsPane.screenPosition.sizeTitle")}</span>
            <kui-number
              v-model={val.value.w}
              min={0}
              size="small"
              style="flex: 1; margin-right: 12px"
              placeholder={t("reportDashboard.settingsPane.screenPosition.widthPlaceholder")}
            />
            <kui-number
              v-model={val.value.h}
              min={0}
              size="small"
              width={80}
              style="flex: 1"
              placeholder={t("reportDashboard.settingsPane.screenPosition.heightPlaceholder")}
            />
          </div>
        </div>
      );
    };
  },
});
