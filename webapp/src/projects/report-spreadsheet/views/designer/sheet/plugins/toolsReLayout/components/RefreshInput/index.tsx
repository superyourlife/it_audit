import { defineComponent, ref } from "vue";
import { RefreshInputProps } from "./props";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { presetRefresh } from "/@/projects/report-spreadsheet/constant/preview";
import { Check } from "@szkingdom.koca/icons-vue";
import "./index.scss";

const RefreshInput = defineComponent({
  name: "RefreshInput",
  props: RefreshInputProps,
  setup(props) {
    const { t } = useI18n();
    const inputRef = ref();
    const model = ref(100);
    const unit = ref("s");
    const isCustom = ref(false);
    const stopPropagation = (e) => {
      e.stopPropagation();
    };
    onMounted(() => {
      inputRef.value?.focus();
    });
    watch(
      () => props.value,
      () => {
        if (props.value == "none") {
          model.value = 0;
          unit.value = "s";
        } else {
          model.value = parseFloat(props.value);
          unit.value = props.value.charAt(props.value.length - 1);
          isCustom.value = presetRefresh.findIndex((i) => i.value == props.value) == -1;
        }
      },
      {
        immediate: true,
      },
    );

    const options = [
      {
        label: t("menu.autoRefresh.second"),
        value: "s",
      },
      {
        label: t("menu.autoRefresh.minute"),
        value: "m",
      },
      {
        label: t("menu.autoRefresh.hour"),
        value: "h",
      },
    ];
    const handleChange = (val) => {
      if (!val) {
        props.onChange?.("none");
      } else {
        props.onChange?.(`${val}${unit.value}`);
      }
    };
    const handleUnitChange = (val) => {
      if (!model.value) {
        props.onChange?.("none");
      } else {
        props.onChange?.(`${model.value}${val}`);
      }
    };
    return () => {
      return (
        <div class="auto-refresh" onClick={stopPropagation}>
          {isCustom.value && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <kui-number
            ref={inputRef}
            v-model={model.value}
            width="80"
            controls={false}
            onChange={handleChange}
            size="small"
          ></kui-number>
          <kui-select
            v-model={unit.value}
            options={options}
            width="60"
            onChange={handleUnitChange}
            onClick={stopPropagation}
            teleported={false}
            size="small"
          ></kui-select>
        </div>
      );
    };
  },
});

export { RefreshInput, RefreshInputProps };
