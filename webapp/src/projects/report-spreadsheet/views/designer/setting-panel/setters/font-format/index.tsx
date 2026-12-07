import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { defineComponent, type Ref } from "vue";
import { BooleanNumber } from "@univerjs/presets";
import { BaselineOffset } from "@univerjs/core";
import "./index.scss";
import { SelectableButton } from "../../../components/selectable-button";

export interface IFontFormat {
  bl: BooleanNumber;
  it: BooleanNumber;
  ul: {
    s: BooleanNumber;
  };
  st: {
    s: BooleanNumber;
  };
  cl: {
    rgb: string;
  };
  va?: BaselineOffset;
  bg?: {
    rgb: string;
  };
}

export const FontFormatSetter = defineComponent({
  name: "FontFormatSetter",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    showBg: {
      type: Boolean,
      default: false,
    },
    showVa: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const val = ref() as Ref<IFontFormat>;
    const colorPickerRef = ref<any>();

    const toggleBold = () => {
      val.value.bl = val.value.bl === 1 ? 0 : 1;

      emit("update:modelValue", val.value);
      emit("change", "bl", val.value.bl);
    };

    const toggleItalic = () => {
      val.value.it = val.value.it === 1 ? 0 : 1;

      emit("update:modelValue", val.value);
      emit("change", "it", val.value.it);
    };

    const toggleUnderline = () => {
      if (!val.value.ul) {
        val.value.ul = {
          s: 1,
        };
      } else {
        val.value.ul.s = val.value.ul.s === 1 ? 0 : 1;
      }

      emit("update:modelValue", val.value);
      emit("change", "ul", val.value.ul);
    };

    const toggleStrikeThrough = () => {
      if (!val.value.st) {
        val.value.st = {
          s: 1,
        };
      } else {
        val.value.st.s = val.value.st.s === 1 ? 0 : 1;
      }

      emit("update:modelValue", val.value);
      emit("change", "st", val.value.st);
    };

    const handleTextColorChange = (color) => {
      if (!val.value.cl) {
        val.value.cl = {
          rgb: color,
        };
      } else {
        val.value.cl.rgb = color;
      }

      emit("update:modelValue", val.value);
      emit("change", "cl", val.value.cl);
    };

    const handleBackgroundChange = (color) => {
      if (!val.value.bg) {
        val.value.bg = {
          rgb: color,
        };
      } else {
        val.value.bg.rgb = color;
      }

      emit("update:modelValue", val.value);
      emit("change", "bg", val.value.bg);
    };


    watch(
      () => props.modelValue,
      (newVal: IFontFormat) => {
        val.value = newVal;
      },
      {
        immediate: true,
      },
    );

    return () => {
      const isBold = val.value.bl === 1;
      const isItalic = val.value.it === 1;
      const isUnderline = val.value.ul?.s === 1;
      const isStrikeThrough = val.value.st?.s === 1;

      return (
        <div class="rs-font-format-setter">
          <SelectableButton class="format-item" selected={isBold} onClick={toggleBold}>
            <SvgIcon name="bold-single" />
          </SelectableButton>

          <SelectableButton class="format-item" selected={isItalic} onClick={toggleItalic}>
            <SvgIcon name="italic-single" />
          </SelectableButton>

          <SelectableButton class="format-item" selected={isUnderline} onClick={toggleUnderline}>
            <SvgIcon name="underline-single" />
          </SelectableButton>
          <SelectableButton
            class="format-item"
            selected={isStrikeThrough}
            onClick={toggleStrikeThrough}
          >
            <SvgIcon name="strikethrough-single" />
          </SelectableButton>
          {/* TODO trigger */}
          <el-color-picker
            ref={colorPickerRef}
            model-value={val.value.cl?.rgb}
            class="text-color-picker"
            show-alpha={false}
            color-format="rgb"
            size="small"
            onChange={handleTextColorChange}
          />

          {props.showBg && (
            <el-color-picker
              model-value={val.value.bg?.rgb}
              class="text-color-picker"
              show-alpha={false}
              color-format="rgb"
              size="small"
              onChange={handleBackgroundChange}
            />
          )}

          {props.showVa && (
            <SelectableButton
              class="format-item"
              selected={false}
              onClick={() => handleBaselineOffset(BaselineOffset.SUPERSCRIPT)}
            >
              <SvgIcon name="superscript" />
            </SelectableButton>
          )}

          {props.showVa && (
            <SelectableButton
              class="format-item"
              selected={false}
              onClick={() => handleBaselineOffset(BaselineOffset.SUBSCRIPT)}
            >
              <SvgIcon name="subscript" />
            </SelectableButton>
          )}
        </div>
      );
    };
  },
});
