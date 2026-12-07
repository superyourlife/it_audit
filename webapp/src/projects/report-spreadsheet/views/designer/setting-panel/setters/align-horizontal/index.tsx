import { defineComponent } from "vue";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { HorizontalAlign } from "@univerjs/core";
import { SelectableButton } from "../../../components/selectable-button";
import "./index.scss";

export const TextAlignHorizontalSetter = defineComponent({
  name: "TextAlignHorizontalSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
        emit("change", val);
      },
    });

    const HORIZONTAL_ALIGN_CHILDREN = [
      {
        label: t("align.left"),
        icon: "align-left",
        value: HorizontalAlign.LEFT,
      },
      {
        label: t("align.center"),
        icon: "align-center",
        value: HorizontalAlign.CENTER,
      },
      {
        label: t("align.right"),
        icon: "align-right",
        value: HorizontalAlign.RIGHT,
      },
    ];

    return () => {
      return (
        <div class="text-align-horizontal-setter">
          {HORIZONTAL_ALIGN_CHILDREN.map((item) => {
            return (
              <SelectableButton
                class="align-item"
                selected={val.value === item.value}
                onClick={() => (val.value = item.value)}
              >
                <SvgIcon name={item.icon} />
              </SelectableButton>
            );
          })}
        </div>
      );
    };
  },
});
