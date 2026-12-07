import { defineComponent } from "vue";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { VerticalAlign } from "@univerjs/core";
import { SelectableButton } from "../../../components/selectable-button";
import "./index.scss";

export const TextAlignVerticalSetter = defineComponent({
  name: "TextAlignVerticalSetter",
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

    const VERTICAL_ALIGN_CHILDREN = [
      {
        label: t("align.top"),
        icon: "align-top",
        value: VerticalAlign.TOP,
      },
      {
        label: t("align.middle"),
        icon: "align-middle",
        value: VerticalAlign.MIDDLE,
      },
      {
        label: t("align.bottom"),
        icon: "align-bottom",
        value: VerticalAlign.BOTTOM,
      },
    ];

    return () => {
      return (
        <div class="text-align-vertical-setter">
          {VERTICAL_ALIGN_CHILDREN.map((item) => {
            return (
              <SelectableButton
                selected={val.value === item.value}
                onClick={() => (val.value = item.value)}
                class="align-item"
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
