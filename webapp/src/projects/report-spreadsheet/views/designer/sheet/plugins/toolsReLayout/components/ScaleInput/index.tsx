import { defineComponent, ref } from "vue";
import { isNumber } from "lodash-es";
import { ScaleInputProps } from "./props";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Check } from "@szkingdom.koca/icons-vue";
import "./index.scss";

const ScaleInput = defineComponent({
  name: "ScaleInput",
  props: ScaleInputProps,
  setup(props) {
    const { t } = useI18n();
    const inputRef = ref();
    const model = ref(100);
    const stopPropagation = (e) => {
      e.stopPropagation();
    };
    watch(
      () => props.value,
      () => {
        if (isNumber(props.value)) {
          model.value = props.value;
        } else {
          model.value = 100;
        }
        inputRef.value?.focus();
      },
      {
        immediate: true,
      },
    );
    const handleChange = (val) => {
      props.onChange?.(val);
    };
    return () => {
      return (
        <div class="page-scale" onClick={stopPropagation}>
          {isNumber(props.value) && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <span>{t("menu.page.scale.ratio")}</span>
          <kui-number
            ref={inputRef}
            v-model={model.value}
            width="80"
            onChange={handleChange}
            size="small"
            controls={false}
          ></kui-number>
          <span>%</span>
        </div>
      );
    };
  },
});

export { ScaleInput, ScaleInputProps };
