import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import AlignCenter from "/@/assets/icons/align-center.svg";
import AlignLeft from "/@/assets/icons/align-left.svg";
import AlignRight from "/@/assets/icons/align-right.svg";
import FontBold from "/@/assets/icons/bold.svg";
import FontItalic from "/@/assets/icons/italic.svg";
import "./index.scss";

const iconMap = {
  left: AlignLeft,
  center: AlignCenter,
  right: AlignRight,
};

export default defineComponent({
  name: "StyleSettings",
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
        <div class="style-settings">
          <div class="style-settings-row">
            <kui-input-number
              v-model={val.value.fontSize}
              controls={false}
              size="small"
              placeholder={t("reportBi.settingsPane.styleSettings.fontSize")}
              width="160px"
              style="margin-right: auto;"
              min={12}
            />
            <el-color-picker v-model={val.value.color} size="small" title={t("reportBi.settingsPane.styleSettings.fontColor")} />
          </div>
          <div class="style-settings-row">
            <div
              class={["style-btn-item", val.value.fontWeight === "bold" && "active"]}
              onClick={() => {
                val.value.fontWeight = val.value.fontWeight === "bold" ? "normal" : "bold";
              }}
            >
              <kui-svg-icon data={FontBold} style="width: 14px; height: 14px;" />
            </div>
            <div
              class={["style-btn-item", val.value.fontStyle === "italic" && "active"]}
              onClick={() => {
                val.value.fontStyle = val.value.fontStyle === "italic" ? "normal" : "italic";
              }}
            >
              <kui-svg-icon data={FontItalic} style="width: 14px; height: 14px;" />
            </div>
            {["left", "center", "right"].map((item) => {
              return (
                <div
                  class={["style-btn-item", item === val.value.textAlign && "active"]}
                  onClick={() => (val.value.textAlign = item)}
                >
                  <kui-svg-icon data={iconMap[item]} style="width: 14px; height: 14px;" />
                </div>
              );
            })}
          </div>
          <div class="style-settings-row">
            <kui-input-number
              v-model={val.value.lineHeight}
              controls={false}
              size="small"
              placeholder={t("reportBi.settingsPane.styleSettings.lineHeight")}
              width="160px"
              style="margin-right: auto;"
              min={12}
            />
            <el-color-picker v-model={val.value.bgColor} size="small" title={t("reportBi.settingsPane.styleSettings.backgroundColor")} />
          </div>
        </div>
      );
    };
  },
});
