import { computed, defineComponent, nextTick, ref, shallowRef, watch, provide } from "vue";
import { KuiGridItem, KuiGridLayout } from "@szkingdom.koca.pro/grid-layout";
import "@szkingdom.koca.pro/grid-layout/dist/es/style.css";
import BiView from "../bi-view";
import BiTabView from "../bi-tab-view";
import BiCombineView from "../bi-combine-view";
import { useHotKeys } from "./useHotKeys";
import { useGridOperations } from "./operations";
import { useDragAndDrop } from "./useDnd";
import { formatStyle, getUrl, replaceStr } from "../../utils";
import { loadTheme } from "@/projects/report-dashboard/utils/useTheme";
import { disabledResizeComp } from "/@/projects/report-dashboard/utils/const";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import "./index.scss";

export default defineComponent({
  name: "GridRenderer",
  props: {
    layout: {
      type: Array,
      default: () => [],
    },
    settings: {
      type: Object,
      default: () => ({}),
    },
    isDesign: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:layout", "detailDesign", "nodeChange"],
  setup(props, { emit, attrs, slots, expose }) {
    const showOverlay = ref(false);
    const themeAttachRef = ref<any>(null);
    const activeId = ref("");
    const compRefs = shallowRef({});
    const varsStore = useVarsStoreWithOut();

    const layout = computed<any[]>({
      get() {
        return props.layout;
      },
      set(v) {
        emit("update:layout", v);
      },
    });

    // 使用集中管理的网格操作
    const { handleCommand, addItem, updateItem, adjustSize } = useGridOperations(layout, emit, {
      onDelete(id) {
        setActive(null);
        // 尝试调用对应id组件的delete函数执行清理动作
        compRefs.value[id]?.onDelete?.(id);
      },
      // 调整尺寸后，需要调用gridLayout实例的resizeHandler进行坐标更新
      onAdjustSize() {
        gridLayout.value.eventBus.emit("resizeEvent");
      },
    });

    // 处理拖拽事件
    const {
      gridLayout,
      gridWrapperRef,
      handleComponentDragStart,
      handleComponentDragMove,
      handleComponentDragEnd,
    } = useDragAndDrop({
      layout,
      addItem,
      updateItem,
    });

    // 仅在设计态绑定快捷键
    // 组件本身在渲染态/设计态都会使用，例如RdPageWrapper组件时便会出现自身嵌套的情况
    if (props.isDesign) {
      useHotKeys((cmd) => {
        handleCommand(cmd, activeId.value);
      });
    }

    const toggleOverlay = (visible) => {
      showOverlay.value = visible;
    };

    const handleResized = (id) => {
      // 添加缩放过的标识，不再进行自适应大小处理
      updateItem(id, { _d: true });
      toggleOverlay(false);
    };

    const setActive = (item) => {
      toggleOverlay(false);
      activeId.value = item?.i;
      emit("nodeChange", item);
    };

    const handleBiViewOperate = ({ id, type }) => {
      if (type === "detail") {
        emit("detailDesign", id);
        return;
      }
      handleCommand(type, id);
    };

    const resetActive = (e) => {
      if (e.target === e.currentTarget) {
        setActive(null);
      }
    };

    const setBackground = () => {
      const result: string[] = [];
      if (props.settings.topBg?.enable && props.settings.topBg?.imgCode) {
        result.push(`url("${getUrl(props.settings.topBg?.imgCode)}") top/100% no-repeat`);
      }
      if (props.settings.bottomBg?.enable && props.settings.bottomBg?.imgCode) {
        result.push(`url("${getUrl(props.settings.bottomBg?.imgCode)}") bottom/100% no-repeat`);
      }
      result.push("var(--bi-renderer-bg-color)");
      return result.join(",");
    };

    watch(
      () => props.settings.theme,
      () => {
        // theme变化会forceRender一下，等到dom处理完毕再load
        nextTick(() => {
          loadTheme(props.settings, themeAttachRef.value);
        });
      },
      { immediate: true },
    );

    expose({
      handleComponentDragStart,
      handleComponentDragMove,
      handleComponentDragEnd,
    });

    provide("adjustSize", adjustSize);

    return () => {
      const gap = props.settings.margin ?? 10;
      const colNum = props.settings.colNum ?? 12;
      const rowHeight = props.settings.rowHeight ?? 30;
      const background = setBackground();

      return (
        <div
          class={["grid-designer", !props.isDesign && "render-mode"]}
          style={{ background }}
          ref={themeAttachRef}
        >
          {props.isDesign && (
            <>
              {/* 辅助列 Overlay */}
              <div
                class="grid-designer-overlay"
                style={{
                  gap: `${gap}px`,
                  padding: `0 ${gap}px`,
                  gridTemplateColumns: `repeat(${colNum}, 1fr)`,
                }}
                v-show={showOverlay.value}
              >
                {Array.from({ length: colNum }).map((_, idx) => (
                  <div class="grid-designer-overlay-column" key={idx}></div>
                ))}
              </div>
            </>
          )}
          {/* 网格布局 */}
          <div
            class={["grid-designer-layout", props.isDesign && "design-mode"]}
            ref={gridWrapperRef}
            onClick={resetActive}
          >
            {!!props.settings.title?.enable && (
              <div
                class={["grid-render-header", props.settings.hideTitleBg && "no-title-bg"]}
                style={{ padding: `${gap}px`, margin: `${gap}px ${gap}px 0` }}
              >
                <div class="title" style={formatStyle(props.settings.title?.style || {})}>
                  {replaceStr(props.settings.title?.text || "", varsStore.getAllVars)}
                </div>
                {!!props.settings.subTitle?.enable && (
                  <div class="sub-title" style={formatStyle(props.settings.subTitle?.style || {})}>
                    {replaceStr(props.settings.subTitle?.text || "", varsStore.getAllVars)}
                  </div>
                )}
              </div>
            )}
            {slots?.layoutTop?.({ settings: props.settings, isDesign: props.isDesign })}

            <KuiGridLayout
              v-model:layout={layout.value}
              layout={layout.value}
              col-num={colNum}
              row-height={rowHeight}
              is-draggable={props.isDesign}
              is-resizable={props.isDesign}
              is-bounded={false}
              vertical-compact={true}
              use-css-transforms={false}
              ref={gridLayout}
              margin={[gap, gap]}
              class="grid-layout-wrap"
              onClick={resetActive}
              {...attrs}
            >
              {layout.value.map((item) => (
                <KuiGridItem
                  v-show={item.show}
                  key={item.i}
                  x={item.x}
                  y={item.y}
                  w={item.w}
                  h={item.h}
                  i={item.i}
                  onResize={() => toggleOverlay(true)}
                  onResized={() => handleResized(item.i)}
                  onMove={() => toggleOverlay(true)}
                  onMoved={() => toggleOverlay(false)}
                  drag-allow-from=".vue-draggable-handle"
                  is-resizable={
                    props.isDesign && !disabledResizeComp.has(item.config?.componentType)
                  }
                  class={[item.i === "drop" ? "dummy-drop-holder" : ""]}
                >
                  {item.i === "drop" ? (
                    <div class="drag-placeholder"></div>
                  ) : item.config?.componentType === "BiTab" ? (
                    <BiTabView
                      scene="bi"
                      ref={(v) => (compRefs.value[item.i] = v)}
                      isDesign={props.isDesign}
                      config={item.config}
                      id={item.i}
                      onClick={() => setActive(item)}
                      active={item.i === activeId.value}
                      class={[
                        "grid-designer-item",
                        props.isDesign && item.i === activeId.value ? "active" : "",
                      ]}
                    />
                  ) : item.config?.componentType === "BiCombine" ? (
                    <BiCombineView
                      scene="bi"
                      ref={(v) => (compRefs.value[item.i] = v)}
                      isDesign={props.isDesign}
                      config={item.config}
                      id={item.i}
                      onClick={() => setActive(item)}
                      active={item.i === activeId.value}
                      class={[
                        "grid-designer-item",
                        props.isDesign && item.i === activeId.value ? "active" : "",
                      ]}
                    />
                  ) : (
                    <BiView
                      scene="bi"
                      ref={(v) => (compRefs.value[item.i] = v)}
                      isDesign={props.isDesign}
                      config={item.config}
                      id={item.i}
                      onClick={() => setActive(item)}
                      active={item.i === activeId.value}
                      class={[
                        "grid-designer-item",
                        props.isDesign && item.i === activeId.value ? "active" : "",
                      ]}
                      onOperate={handleBiViewOperate}
                    />
                  )}
                </KuiGridItem>
              ))}
            </KuiGridLayout>
          </div>
        </div>
      );
    };
  },
});
