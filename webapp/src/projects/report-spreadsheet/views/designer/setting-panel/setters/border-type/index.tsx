import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import { SelectableButton } from "../../../components/selectable-button";
import "./index.scss";

export const BorderTypeSetter = defineComponent({
  name: "BorderTypeSetter",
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

    const BORDER_LINE_CHILDREN = [
      {
        label: t("borderLine.borderTop"),
        icon: "up-border",
        value: "top",
      },
      {
        label: t("borderLine.borderBottom"),
        icon: "down-border",
        value: "bottom",
      },
      {
        label: t("borderLine.borderLeft"),
        icon: "left-border",
        value: "left",
      },
      {
        label: t("borderLine.borderRight"),
        icon: "right-border",
        value: "right",
      },
      {
        label: t("borderLine.borderNone"),
        icon: "no-border-single",
        value: "none",
      },
      {
        label: t("borderLine.borderAll"),
        icon: "all-border-single",
        value: "all",
      },
      {
        label: t("borderLine.borderOutside"),
        icon: "outer-border",
        value: "outside",
      },
      {
        label: t("borderLine.borderInside"),
        icon: "inner-border",
        value: "inside",
      },
      {
        label: t("borderLine.borderHorizontal"),
        icon: "horizontal-border",
        value: "horizontal",
      },
      {
        label: t("borderLine.borderVertical"),
        icon: "vertical-border",
        value: "vertical",
      },
    ];

    return () => {
      return (
        <div class="border-type-setter">
          {BORDER_LINE_CHILDREN.map((item) => {
            return (
              <SelectableButton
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
