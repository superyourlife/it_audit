import { defineComponent, computed, ref } from "vue";
import { ArrowDown } from "@szkingdom.koca/icons-vue";

export default defineComponent({
  name: "DropSelect",
  props: {
    options: {
      type: Array,
      default: () => [],
    },
    modelValue: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const _modelValue = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const currentLabel = computed(() => {
      return (props.options as any).find((item) => item.value === _modelValue.value)?.label;
    });

    const handleCommand = (value) => {
      _modelValue.value = value;
    };

    const panelVis = ref(false);
    const handleVisibleChange = (visible) => {
      panelVis.value = visible;
    };

    return () => (
      <kui-dropdown
        class="drop-select"
        trigger="click"
        items={props.options}
        onCommand={handleCommand}
        onVisibleChange={handleVisibleChange}
      >
        <span class="drop-select_trigger">
          {currentLabel.value}
          <kui-icon class={{ "is-reverse": panelVis.value }}>
            <ArrowDown />
          </kui-icon>
        </span>
      </kui-dropdown>
    );
  },
});
