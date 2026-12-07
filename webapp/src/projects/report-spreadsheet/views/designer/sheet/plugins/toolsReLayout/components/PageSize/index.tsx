import { defineComponent, ref } from "vue";
import { isNumber } from "lodash-es";
import { PagiSizeProps } from "./props";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Check } from "@szkingdom.koca/icons-vue";
import "./index.scss";

const PagiSize = defineComponent({
  name: "PagiSize",
  props: PagiSizeProps,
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
        if (isNumber(props.value?.pageSize)) {
          model.value = props.value?.pageSize;
        } else {
          model.value = 0;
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
        <div class="page-size" onClick={stopPropagation}>
          {isNumber(props.value?.pageSize) && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <kui-number
            ref={inputRef}
            v-model={model.value}
            width="100"
            onChange={handleChange}
            controls={false}
            size="small"
          ></kui-number>
          <span>{t("menu.pagi.size")}</span>
        </div>
      );
    };
  },
});

export { PagiSize, PagiSizeProps };
