import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { defineComponent } from "vue";
import { isSelectSingleCell, rowColZeroBasedToExcelAddress } from "../../../sheet/utils";
import { useSettingContext } from "../../context";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export const RangeSelectSetter = defineComponent({
  name: "RangeSelectSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit, attrs, slots }) {
    const context = useSettingContext();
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
    watch(
      () => context.parentCell,
      (nv) => {
        const range = nv[0];
        const { worksheet } = context.univerAPI.getActiveSheet();
        if (context.isPickCell && range && isSelectSingleCell(range, worksheet)) {
          context.isPickCell = false;
          val.value = rowColZeroBasedToExcelAddress(range.startRow, range.startColumn);
        }
      },
      {
        immediate: true,
      },
    );

    const selectCell = () => {
      context.isPickCell = true;
    };

    const onFocus = () => {
      context.isPickCell = false;
    };

    return () => {
      return (
        <kui-input
          v-model={val.value}
          class={["range-select-setter", { "is-selecting": context.isPickCell }]}
          placeholder={t("attr.expand.rangeSelector")}
          size="small"
          onFocus={onFocus}
        >
          {{
            append() {
              return (
                <div class="svg-icon" onClick={selectCell}>
                  <SvgIcon name="select" />
                </div>
              );
            },
          }}
        </kui-input>
      );
    };
  },
});
