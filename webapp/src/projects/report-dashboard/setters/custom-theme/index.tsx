import { defineComponent, ref, watch, inject } from "vue";
import { ElMessageBox } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { generateTheme } from "@/projects/report-dashboard/utils";
import { emitForceRender } from "@/projects/report-dashboard/utils/useEvents";
import { useTheme } from "@/projects/report-dashboard/utils/useTheme";
import "./index.scss";

interface ICustomTheme {
  enable?: boolean;
  config?: any;
}

export default defineComponent({
  name: "CustomTheme",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const handleOpenCodeDialog = inject<any>("handleOpenCodeDialog");
    const { currentTheme } = useTheme();
    const val = ref<ICustomTheme>(props.modelValue as any);

    const options = [
      { label: t("reportDashboard.setters.customTheme.pageBgColor"), value: "rendererBgColor" },
      {
        label: t("reportDashboard.setters.customTheme.componentBgColor"),
        value: "backgroundColor",
      },
      { label: t("reportDashboard.setters.customTheme.borderColor"), value: "borderColor" },
      { label: t("reportDashboard.setters.customTheme.shadowColor"), value: "shadowColor" },
      {
        label: t("reportDashboard.setters.customTheme.primaryFontColor"),
        value: "primaryFontColor",
      },
      {
        label: t("reportDashboard.setters.customTheme.secondaryFontColor"),
        value: "secondaryFontColor",
      },
      {
        label: t("reportDashboard.setters.customTheme.hoverBgColor"),
        value: "hoverBackgroundColor",
      },
      {
        label: t("reportDashboard.setters.customTheme.axisLabelFontColor"),
        value: "axisLabelFontColor",
      },
      { label: t("reportDashboard.setters.customTheme.axisDomainColor"), value: "axisDomainColor" },
      { label: t("reportDashboard.setters.customTheme.axisGridColor"), value: "axisGridColor" },
      { label: t("reportDashboard.setters.customTheme.mapAreaColor"), value: "mapAreaColor" },
      {
        label: t("reportDashboard.setters.customTheme.mapHighlightColor"),
        value: "mapHighlightAreaColor",
      },
      { label: t("reportDashboard.setters.customTheme.mapBorderColor"), value: "mapBorderColor" },
      { label: t("reportDashboard.setters.customTheme.overlayBgColor"), value: "overlayBgColor" },
    ];

    const handleEnable = (v) => {
      if (v && !Object.keys(val.value.config || {}).length) {
        val.value.config = JSON.parse(JSON.stringify(currentTheme.value));
      }
      if (!v) {
        ElMessageBox.confirm(
          t("reportDashboard.setters.customTheme.disableWarning"),
          t("reportDashboard.settingsPane.backgroundSelect.deleteWarningTitle"),
          {
            confirmButtonText: t("reportDashboard.settingsPane.backgroundSelect.confirm"),
            cancelButtonText: t("reportDashboard.settingsPane.backgroundSelect.cancel"),
            type: "warning",
          },
        ).then(() => {
          val.value.enable = false;
          delete val.value.config;
        });
      } else {
        val.value.enable = true;
      }
    };

    const toSchemaConfig = () => {
      const code = generateTheme(val.value.config, t);
      handleOpenCodeDialog?.(code);
    };

    watch(
      () => val.value,
      () => {
        emit("update:modelValue", {
          ...val.value,
        });
        emitForceRender("designer");
      },
      {
        deep: true,
      },
    );

    return () => {
      const predefine = currentTheme.value?.colors || [];
      return (
        <div>
          <div class="bi-setter-item">
            <kui-checkbox
              modelValue={!!val.value.enable}
              onUpdate:modelValue={handleEnable}
              size="small"
              style="width: 100%"
            >
              {t("reportDashboard.setters.customTheme.enable")}
            </kui-checkbox>
          </div>

          {!!val.value.enable && !!Object.keys(val.value.config || {}).length && (
            <>
              <div class="bi-setter-item">
                <div class="bi-setter-item__header">
                  <span>{t("reportDashboard.setters.customTheme.themeColors")}</span>
                </div>
                <div class="bi-setter-item__content">
                  {val.value.config.colors.map((_color, index) => (
                    <el-color-picker
                      class="echarts-color-setter-item"
                      v-model={val.value.config.colors[index]}
                      show-alpha={true}
                      predefine={predefine}
                      size="small"
                    />
                  ))}
                </div>
              </div>
              {!!Object.keys(val.value.config.palette).length && (
                <div class="custom-theme-grid">
                  {options.map((item) => {
                    return (
                      <div class="bi-setter-item">
                        <div class="bi-setter-item__header">
                          <span>{item.label}</span>
                        </div>
                        <div class="bi-setter-item__content">
                          <el-color-picker
                            class="echarts-color-setter-item"
                            v-model={val.value.config.palette[item.value]}
                            show-alpha={true}
                            predefine={predefine}
                            size="small"
                          />
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
              <kui-button type="default" style="width: 100%" size="small" onClick={toSchemaConfig}>
                {t("reportDashboard.setters.customTheme.exportConfig")}
              </kui-button>
            </>
          )}
        </div>
      );
    };
  },
});
