import { useTooltipStoreWithOut } from "/@/projects/report-renderer/store/modules/Tooltip";
import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "Tooltip",
  setup() {
    const store = useTooltipStoreWithOut();
    const style = computed(() => {
      return {
        top: store.position.y,
        left: store.position.x,
      };
    });

    return () => {
      return (
        store.visible && (
          <div class="tooltip-menu" style={style.value}>
            <div class="tip-content">{store.tipContent}</div>
          </div>
        )
      );
    };
  },
});
