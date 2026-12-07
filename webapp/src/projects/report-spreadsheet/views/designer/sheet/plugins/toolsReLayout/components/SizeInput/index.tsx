import { defineComponent, ref, reactive } from "vue";
import { SizeInputProps } from "./props";
import { Check } from "@szkingdom.koca/icons-vue";
import "./index.scss";

const SizeInput = defineComponent({
  name: "SizeInput",
  props: SizeInputProps,
  setup(props) {
    const inputRef = ref();
    const model = reactive({
      width: 0,
      height: 0,
      custom: false,
    });
    const stopPropagation = (e) => {
      e.stopPropagation();
    };
    watch(
      () => props.value,
      () => {
        model.width = props.value?.width;
        model.height = props.value?.height;
        model.custom = props.value?.presetSize == "custom";
        inputRef.value?.focus();
      },
      {
        immediate: true,
      },
    );
    const handleWChange = (val) => {
      if (val && model.height) {
        props.onChange?.({
          ...model,
          width: val,
        });
      }
    };
    const handleHChange = (val) => {
      if (val && model.width) {
        props.onChange?.({
          ...model,
          height: val,
        });
      }
    };
    return () => {
      return (
        <div class="page-size-input" onClick={stopPropagation}>
          {model.custom && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <kui-number
            ref={inputRef}
            v-model={model.width}
            width="60"
            onChange={handleWChange}
            size="small"
            controls={false}
          ></kui-number>
          <span>X</span>
          <kui-number
            v-model={model.height}
            width="60"
            onChange={handleHChange}
            size="small"
            controls={false}
          ></kui-number>
          <span>mm</span>
        </div>
      );
    };
  },
});

export { SizeInput, SizeInputProps };
