import { defineComponent, ref, computed } from "vue";
import ComponentsList from "/@/projects/report-dashboard/components/components-list";
import { DisplayIcon } from "@/projects/report-dashboard/components/display-icon";
import { useCompConfig } from "/@/projects/report-dashboard/utils/components";
import "./index.scss";

export default defineComponent({
  name: "SwitchComponent",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const showList = ref(false);
    const { compConfig } = useCompConfig(computed(() => props.modelValue));

    const handlePick = (componentType) => {
      emit("update:modelValue", componentType);
      showList.value = false;
    };

    return () => {
      return (
        <div class="switch-component">
          <el-popover
            placement="left"
            trigger="click"
            v-model:visible={showList.value}
            popper-class="switch-component-popper"
          >
            {{
              reference: () => {
                return (
                  <div class="switch-component-trigger">
                    <DisplayIcon componentType={props.modelValue}></DisplayIcon>
                    <div>{compConfig.value?.label}</div>
                  </div>
                );
              },
              default: () => <ComponentsList switchOnly={true} onPick={handlePick} />,
            }}
          </el-popover>
        </div>
      );
    };
  },
});
