import { defineComponent, ref } from "vue";
import { ArrowLeft, ArrowRight } from "@element-plus/icons-vue";
import "./index.scss";

export default defineComponent({
  name: "DesignerLayout",
  props: {
    title: {
      type: String,
      default: "",
    },
    subTitle: {
      type: String,
      default: "",
    },
    loading: {
      type: Boolean,
      default: false,
    },
    panels: {
      type: Array,
      default: () => [],
    },
    panelsControl: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["toggle"],
  setup(props, { slots, emit }) {
    const handleToggle = (panelValue) => {
      emit("toggle", panelValue, !props.panelsControl[panelValue]);
    };

    const leftCollapsed = ref(false);

    const toggleLeftCollapsed = () => {
      leftCollapsed.value = !leftCollapsed.value;
    };

    const renderLeftContainer = () => {
      return (
        <div class={["designer-layout__content__left", leftCollapsed.value && "collapsed"]}>
          <div class="left-toggle" role="button" onClick={toggleLeftCollapsed}>
            <el-icon class="toggle-half">
              {leftCollapsed.value ? <ArrowRight /> : <ArrowLeft />}
            </el-icon>
          </div>
          <div class="left-content">
            <kui-splitpanes horizontal>
              {props.panels
                .filter((i) => !!i.left)
                .map((i) => {
                  return <kui-pane>{renderPanel(i)}</kui-pane>;
                })}
            </kui-splitpanes>
          </div>
        </div>
      );
    };

    const renderPanel = (panel) => {
      const height = panel.hideHeader ? "100%" : "calc(100% - 44px)";
      return (
        <div
          key={panel.value}
          class={["designer-panel", `panel_${panel.value}`]}
          style={{ width: `${panel.width}px` }}
          v-show={props.panelsControl[panel.value]}
        >
          {!panel.hideHeader && (
            <div class="designer-panel-header">
              <span>{panel.label}</span>
              {panel?.subTitle?.()}
              {!panel.hideBtn && (
                <el-button
                  class="designer-panel-header-hide"
                  icon={panel.left ? ArrowLeft : ArrowRight}
                  size="small"
                  circle
                  onClick={() => handleToggle(panel.value)}
                />
              )}
            </div>
          )}
          <div class="designer-panel-content" style={{ height }}>
            {slots[panel.value]?.()}
          </div>
        </div>
      );
    };

    return () => {
      const hasPanels = !!props.panels.length;
      return (
        <div class="designer-layout" v-loading={props.loading}>
          <div class="designer-layout__header">
            {slots.fullHeader ? (
              slots.fullHeader()
            ) : (
              <>
                <div class="designer-layout__header_title">
                  <span>{props.title}</span>
                  <span class="sub-title">{props.subTitle}</span>
                </div>
                <div class="designer-layout__header_btn">{slots.header?.()}</div>
              </>
            )}
          </div>
          <div class="designer-layout__content">
            {renderLeftContainer()}
            <div class="designer-layout__content__main">
              <div class="content-wrapper">{slots.default?.()}</div>
            </div>
            {props.panels.filter((i) => !i.left).map(renderPanel)}
            {hasPanels && (
              <div class="designer-layout__content__right">
                {props.panels
                  .filter((i) => !i.hideBtn)
                  .map((panel: any) => {
                    return (
                      <div
                        key={panel.value}
                        class={[
                          "button-item",
                          !!props.panelsControl[panel.value] && "checked",
                          panel.disabled && "disabled",
                        ]}
                        onClick={() => handleToggle(panel.value)}
                      >
                        {panel.label}
                      </div>
                    );
                  })}
              </div>
            )}
          </div>
        </div>
      );
    };
  },
});
