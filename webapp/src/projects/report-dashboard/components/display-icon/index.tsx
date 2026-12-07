import { computed, defineComponent } from "vue";
import { Project } from "@szkingdom.koca/icons-vue";
import { useCompConfig, AssetsMap } from "../../utils/components";
import "./index.scss";

export const DisplayIcon = defineComponent({
  name: "DisplayIcon",
  props: {
    componentType: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { compConfig } = useCompConfig(computed(() => props.componentType));

    return () => {
      return (
        <div class="display-icon">
          {compConfig.value?.icon ? (
            <img class="icon-wrapper" src={AssetsMap[compConfig.value.icon]} />
          ) : compConfig.value?.position ? (
            <div class="icon-wrapper">
              <div class="icon" style={{ backgroundPosition: compConfig.value?.position }}></div>
            </div>
          ) : (
            <kui-icon class="icon-fallback">
              <Project />
            </kui-icon>
          )}
        </div>
      );
    };
  },
});
