import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, type Ref, type PropType } from "vue";
import "./index.scss";

export interface IFontBase {
  ff: string;
  fs: number;
}

export const FontBaseSetter = defineComponent({
  name: "FontBaseSetter",
  props: {
    modelValue: {
      type: Object as PropType<IFontBase>,
      default: () => [],
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = ref() as Ref<IFontBase>;

    // 来自@univerjs/ui
    const FONT_FAMILY_LIST = computed(() => {
      return [
        {
          label: t("menu.fontFamily.Arial"),
          value: "Arial",
        },
        {
          label: t("menu.fontFamily.TimesNewRoman"),
          value: "Times New Roman",
        },
        {
          label: t("menu.fontFamily.Tahoma"),
          value: "Tahoma",
        },
        {
          label: t("menu.fontFamily.Verdana"),
          value: "Verdana",
        },
        {
          label: t("menu.fontFamily.MicrosoftYaHei"),
          value: "Microsoft YaHei",
        },
        {
          label: t("menu.fontFamily.SimSun"),
          value: "SimSun",
        },
        {
          label: t("menu.fontFamily.SimHei"),
          value: "SimHei",
        },
        {
          label: t("menu.fontFamily.Kaiti"),
          value: "Kaiti",
        },
        {
          label: t("menu.fontFamily.FangSong"),
          value: "FangSong",
        },
        {
          label: t("menu.fontFamily.NSimSun"),
          value: "NSimSun",
        },
        {
          label: t("menu.fontFamily.STXinwei"),
          value: "STXinwei",
        },
        {
          label: t("menu.fontFamily.STXingkai"),
          value: "STXingkai",
        },
        {
          label: t("menu.fontFamily.STLiti"),
          value: "STLiti",
        },
      ];
    });

    watch(
      () => val.value,
      (val) => {
        emit("update:modelValue", val);
        emit("change", val);
      },
      {
        deep: true,
      },
    );

    const handleFontFamilyChange = (fontFamily) => {
      emit("update:modelValue", val.value);
      emit("change", "ff", fontFamily);
    };

    const handleFontSizeChange = (fontSize) => {
      emit("update:modelValue", val.value);
      emit("change", "fs", fontSize);
    };

    watch(
      () => props.modelValue,
      (newVal: IFontBase) => {
        val.value = newVal;
      },
      {
        immediate: true,
      },
    );

    return () => {
      return (
        <div class="rs-font-base-setter">
          <kui-select
            v-model={val.value.ff}
            options={FONT_FAMILY_LIST.value}
            size="small"
            class="font-family"
            onChange={handleFontFamilyChange}
            width="60%"
          />
          <kui-number
            v-model={val.value.fs}
            controls-position="right"
            size="small"
            class="font-size"
            width="40%"
            onChange={handleFontSizeChange}
          />
        </div>
      );
    };
  },
});
