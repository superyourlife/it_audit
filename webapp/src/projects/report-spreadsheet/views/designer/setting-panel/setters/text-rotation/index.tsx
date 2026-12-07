import { defineComponent } from "vue";
import { debounce } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export const TextRotationSetter = defineComponent({
  name: "TextRotationSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();

    const directionType = ref();
    const valSetter = debounce((val) => {
      emit("update:modelValue", val);
      emit("change", val);
    });
    const val = computed({
      get() {
        return props.modelValue;
      },
      set: valSetter,
    });

    const TEXT_ROTATE_CHILDREN = [
      {
        label: t("menu.textRotate.none"),
        icon: "NoRotationSingle",
        value: 0,
      },
      {
        label: t("menu.textRotate.angleUp"),
        icon: "LeftRotationFortyFiveDegreesSingle",
        value: -45,
      },
      {
        label: t("menu.textRotate.angleDown"),
        icon: "RightRotationFortyFiveDegreesSingle",
        value: 45,
      },
      {
        label: t("menu.textRotate.vertical"),
        icon: "VerticalTextSingle",
        value: 90,
      },
      {
        label: t("menu.textRotate.verticalReverse"),
        icon: "VerticalTextSingle",
        value: -90,
      },
    ];

    const handleDirectionTypeChange = (value: number) => {
      val.value = value;
    };

    return () => {
      return (
        <div class="text-direction-setter">
          <kui-select
            v-model={directionType.value}
            options={TEXT_ROTATE_CHILDREN}
            size="small"
            onChange={handleDirectionTypeChange}
          />
          <kui-slider
            v-model={val.value}
            show-input
            min={-90}
            max={90}
            step={10}
            size="small"
            input-size="small"
            show-input-controls={false}
            marks={{
              "-90": "-90°",
              0: "0°",
              90: "90°",
            }}
          />
        </div>
      );
    };
  },
});
