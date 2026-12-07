import { defineComponent, ref } from "vue";
import { DisplayIcon } from "../display-icon";
import useCustomComponentsGroup from "@/projects/report-dashboard/extend/customComponentsGroup";
import { useDrag } from "./useDrag";
import "./index.scss";

export default defineComponent({
  props: {
    switchOnly: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { attrs, emit, expose }) {
    const { basicGroups, panelGroups } = useCustomComponentsGroup();
    const curTab = ref(panelGroups.value?.[0]?.tabCode);

    // 使用拖拽hooks
    const { handleMouseDown } = useDrag<string>({
      onDragStart: (data) => {
        emit("dragStart", data);
      },
      onDragMove: (data) => {
        emit("dragMove", data);
      },
      onDragEnd: (data) => {
        emit("dragEnd", data);
      },
    });

    const getComponentName = ({ componentType }) => {
      try {
        let target;
        panelGroups.value.forEach((group) => {
          group.groups.forEach((g) =>
            g.components.forEach((comp: any) => {
              if (comp?.value === componentType) {
                target = comp.label;
              }
            }),
          );
        });
        return target;
      } catch (e) {
        return "";
      }
    };

    const renderGroups = (list: any[]) => {
      return list.map((item) => (
        <div class="bi-components-list-group">
          <div class="group-title">{item.groupName}</div>
          <div class="group-list">
            {(item.components || []).map((component) => (
              <div
                class="group-item"
                onClick={() => emit("pick", component.value)}
                onMousedown={(event) => handleMouseDown(event, { ...component })}
              >
                <DisplayIcon componentType={component.value} />
                <kui-tooltip effect="dark" content={component.label} placement="bottom">
                  <div class="item-label">{component.label}</div>
                </kui-tooltip>
              </div>
            ))}
          </div>
        </div>
      ));
    };

    expose({
      getComponentName,
    });

    return () => {
      return (
        <div class={["bi-components-list", props.switchOnly && "extra-padding"]} {...attrs}>
          {props.switchOnly ? (
            renderGroups(basicGroups.value)
          ) : (
            <kui-tabs v-model={curTab.value}>
              {panelGroups.value.map((tabConfig) => (
                <kui-tab-pane label={tabConfig.tabName} name={tabConfig.tabCode}>
                  {renderGroups(tabConfig.groups)}
                </kui-tab-pane>
              ))}
            </kui-tabs>
          )}
        </div>
      );
    };
  },
});
