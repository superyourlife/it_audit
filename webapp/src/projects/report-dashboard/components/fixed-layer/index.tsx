import { defineComponent, h, computed, nextTick, PropType } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { cloneDeep } from "lodash-es";
import { Up, Down, ArrowUp, ArrowDown } from "@szkingdom.koca/icons-vue";
import { VueDraggable } from "vue-draggable-plus";
import { DisplayIcon } from "@/projects/report-dashboard/components/display-icon";
import { useCompConfig } from "@/projects/report-dashboard/utils/components";
import "./index.scss";

export default defineComponent({
  name: "FixedLayer",
  props: {
    layout: {
      type: Array as PropType<any>,
      default: () => [],
    },
    pickId: {
      type: String,
      default: "",
    },
  },
  emits: ["pick", "update:layout"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const { getCompConfig } = useCompConfig();
    const val = computed<any[]>({
      get() {
        return props.layout;
      },
      set(v) {
        emit("update:layout", v);
      },
    });

    const items = computed(() => {
      return [
        {
          label: t("reportDashboard.designerLayout.layerPanel.top"),
          icon: Up,
          onClick: (i) => {
            changeSequence(i.i, "top");
          },
        },
        {
          label: t("reportDashboard.designerLayout.layerPanel.bottom"),
          icon: Down,
          onClick: (i) => {
            changeSequence(i.i, "bottom");
          },
        },
        {
          label: t("reportDashboard.designerLayout.layerPanel.up"),
          icon: ArrowUp,
          onClick: (i) => {
            changeSequence(i.i, "up");
          },
        },
        {
          label: t("reportDashboard.designerLayout.layerPanel.down"),
          icon: ArrowDown,
          onClick: (i) => {
            changeSequence(i.i, "down");
          },
        },
      ];
    });

    const changeSequence = (id, sequenceType) => {
      const currentArray = cloneDeep([...val.value]);
      const targetIndex = currentArray.findIndex((item) => item.i === id);

      if (targetIndex === -1) return;

      const targetItem = currentArray[targetIndex];

      switch (sequenceType) {
        case "top": // 置顶 - 移动到数组首位
          currentArray.splice(targetIndex, 1);
          currentArray.unshift(targetItem);
          break;
        case "bottom": // 置底 - 移动到数组末位
          currentArray.splice(targetIndex, 1);
          currentArray.push(targetItem);
          break;
        case "up": // 上移 - 向前移动一位
          if (targetIndex > 0) {
            currentArray.splice(targetIndex, 1);
            currentArray.splice(targetIndex - 1, 0, targetItem);
          }
          break;
        case "down": // 下移 - 向后移动一位
          if (targetIndex < currentArray.length - 1) {
            currentArray.splice(targetIndex, 1);
            currentArray.splice(targetIndex + 1, 0, targetItem);
          }
          break;
      }

      val.value = setZIndex(currentArray);
    };

    const handleDragEnd = () => {
      nextTick(() => {
        setZIndex(val.value);
      });
    };

    const setZIndex = (target) => {
      let maxZIndex = target.length;
      target.forEach((item) => {
        item.z = maxZIndex--;
      });
      return target;
    };

    const handleSelect = (item) => {
      emit("pick", item);
    };

    return () => {
      return (
        <div class="grid-designer-components-layer">
          <VueDraggable
            v-model={val.value}
            class="layer-list"
            group="layer"
            animation={200}
            onEnd={handleDragEnd}
          >
            {!val.value.length && (
              <kui-empty
                key="empty"
                empty-text={t("reportDashboard.designerLayout.layerPanel.empty")}
                image={true}
              />
            )}
            {val.value.map((i: any) => {
              const isSelected = props.pickId === i.i;
              return (
                <div
                  key={i.i}
                  class={`layer-item ${isSelected ? "selected" : ""}`}
                  onClick={() => handleSelect(i)}
                >
                  <DisplayIcon class="layer-item-icon" componentType={i.config.componentType} />
                  <span style="margin-right: auto">
                    {i.layerTitle ||
                      i?.config?.title ||
                      getCompConfig(i.config?.componentType)?.label ||
                      ""}
                  </span>
                  <div class="layer-item-toolbar">
                    {items.value.map((item: any) => (
                      <kui-tooltip key={item.label} content={item.label} placement="top">
                        <kui-icon
                          color="darkgray"
                          style="margin: 0 6px"
                          onClick={(e) => {
                            e.stopPropagation();
                            item.onClick(i);
                          }}
                        >
                          {h(item.icon)}
                        </kui-icon>
                      </kui-tooltip>
                    ))}
                  </div>
                </div>
              );
            })}
          </VueDraggable>
        </div>
      );
    };
  },
});
