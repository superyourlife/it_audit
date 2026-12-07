import { computed, defineComponent, nextTick, ref, watch } from "vue";
import { useGridOperations } from "@/projects/report-dashboard/components/grid-renderer/operations";
import { useHotKeys } from "@/projects/report-dashboard/components/grid-renderer/useHotKeys";
import { loadTheme } from "@/projects/report-dashboard/utils/useTheme";
import { SketchRuler } from "./sketch-ruler";
import DragGhost from "./drag-ghost";
import DetectingNode from "./detecting-node";
import BiView from "@/projects/report-dashboard/components/bi-view";
import { getUrl } from "@/projects/report-dashboard/utils";
import "./index.scss";
import { useElementSize } from "@vueuse/core";

// 计算高度
const htoPx = (h) => 40 * h - 10;

export default defineComponent({
  name: "AbsoluteDesigner",
  props: {
    isDesign: {
      type: Boolean,
      default: false,
    },
    settings: {
      type: Object,
      default: () => ({}),
    },
    layout: {
      type: Array,
      default: () => [],
    },
    dashboardMeta: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:layout", "nodeChange"],
  setup(props, { emit, expose, slots }) {
    const hostRef = ref<any>(null);
    const rulerRef = ref();
    const containerRef = ref(null);
    const dragTarget = ref<any>(null);
    const activeId = ref<any>("");
    const layout = computed<any[]>({
      get() {
        return props.layout;
      },
      set(v) {
        emit("update:layout", v);
      },
    });
    let locate: any = null;

    // 使用集中管理的网格操作
    const {
      handleCommand,
      addItem,
      updateItem,
      deleteItem,
      copyItem,
      pasteItem,
      adjustSize,
      adjustPosition,
    } = useGridOperations(layout, emit, {
      enableZOnAdd: true,
      onDelete(id) {
        if (activeId.value === id) {
          activeId.value = null;
        }
      },
      onMove: (...arg) => {
        adjustPosition(...arg);
      },
    });

    // 仅在设计态绑定快捷键
    // 组件本身在渲染态/设计态都会使用，例如RdPageWrapper组件时便会出现自身嵌套的情况
    if (props.isDesign) {
      useHotKeys((cmd) => {
        handleCommand(cmd, activeId.value);
      });
    }

    const setActive = (e, item, ...args) => {
      if (e) {
        e.stopPropagation();
      }
      activeId.value = item?.i;
      emit("nodeChange", item, ...args);
    };

    const resetActive = (e) => {
      // 确保复制、拖动、缩放元素后不会丢失选中状态
      if (
        !e.target?.classList?.contains?.("prevent_detecting") &&
        !e.target?.parentNode?.classList?.contains?.("prevent_detecting")
      ) {
        activeId.value = null;
        emit("nodeChange", null);
      }
    };

    const handleComponentDragStart = (data) => {
      dragTarget.value = data.transferData;
    };
    const handleComponentDragMove = (data) => {
      dragTarget.value = data.transferData;
    };
    const handleComponentDragEnd = () => {
      const item = addItem(
        dragTarget.value.value,
        {
          x: locate.x,
          y: locate.y,
          w:
            dragTarget.value.fixedRect?.w ||
            (dragTarget.value.rect?.w ? htoPx(dragTarget.value.rect.w) : 360),
          h:
            dragTarget.value.fixedRect?.h ||
            (dragTarget.value.rect?.h ? htoPx(dragTarget.value.rect.h) + 30 : 360),
        },
        dragTarget.value.label,
        dragTarget.value.defaultConfig,
      );
      dragTarget.value = null;
      setActive(null, item);
    };

    watch(
      () => props.settings.theme,
      () => {
        // theme变化会forceRender一下，等到dom处理完毕再load
        nextTick(() => {
          loadTheme(
            props.settings,
            props.isDesign ? containerRef.value : hostRef.value?.parentNode,
          );
        });
      },
      { immediate: true },
    );

    const handleMove = ({ id, _d, ...style }) => {
      const o: any = {
        x: style.left,
        y: style.top,
        w: style.width,
        h: style.height,
      };
      if (_d) {
        o._d = true;
      }
      updateItem(id, o);
    };
    const setBackground = () => {
      if (props.settings.bg?.enable && props.settings.bg?.imgCode) {
        return `url("${getUrl(props.settings.bg?.imgCode)}")`;
      }
      return "";
    };

    const handleCopy = (id) => {
      copyItem(id);
      pasteItem(id, 100, 100);
    };

    // 运行态自适应缩放：根据父容器尺寸等比缩放并居中
    const { width: hostWidth, height: hostHeight } = useElementSize(hostRef);

    const runtimeScale = computed(() => {
      const baseW = props.dashboardMeta?.width ?? 1920;
      const baseH = props.dashboardMeta?.height ?? 1080;
      const w = hostWidth.value || baseW;
      const h = hostHeight.value || baseH;
      const sw = w / baseW;
      const sh = h / baseH;
      return Math.min(sw, sh);
    });

    const runtimeStyle = computed(() => {
      const baseW = props.dashboardMeta?.width ?? 1920;
      const baseH = props.dashboardMeta?.height ?? 1080;
      const s = runtimeScale.value || 1;
      const left = ((hostWidth.value || baseW) - baseW * s) / 2;
      const top = ((hostHeight.value || baseH) - baseH * s) / 2;
      return {
        position: "absolute",
        transform: `scale(${s})`,
        transformOrigin: "left top",
        left: `${Math.max(left, 0)}px`,
        top: `${Math.max(top, 0)}px`,
      };
    });

    const renderContent = (p) => {
      return (
        <div
          ref={props.isDesign ? null : containerRef}
          class="absolute-renderer"
          style={{
            position: "absolute",
            width: `${props.dashboardMeta.width}px`,
            height: `${props.dashboardMeta.height}px`,
            backgroundImage: setBackground(),
            backgroundRepeat: "no-repeat",
            backgroundSize: "cover",
            backgroundColor: `${props.settings.bgColor}`,
            // 设计态从 SketchRuler 传入 rendererStyle，运行态从 runtimeStyle 传入
            ...p.rendererStyle,
          }}
        >
          {slots?.layoutTop?.({ settings: props.settings, isDesign: props.isDesign })}
          {props.layout.map((i: any) => {
            const style = {
              position: "absolute",
              top: `${i.y}px`,
              left: `${i.x}px`,
              width: `${i.w}px`,
              height: `${i.h}px`,
              zIndex: i.z ?? 0,
            };
            return (
              <div style={style} onClick={(e) => setActive(e, i)} id={i.i} key={i.i}>
                <BiView scene="screen" isDesign={props.isDesign} config={i.config} id={i.i} />
              </div>
            );
          })}
          {slots.default?.()}
        </div>
      );
    };

    expose({
      handleComponentDragStart,
      handleComponentDragMove,
      handleComponentDragEnd,
      getExtraSettings: () => {
        return rulerRef.value.getReferenceData();
      },
      setActive,
    });

    provide("adjustSize", (id, rect) => {
      adjustSize(id, {
        w: htoPx(rect.w),
        h: htoPx(rect.h),
      });
    });

    return () => {
      if (!props.isDesign) {
        return (
          <div
            ref={hostRef}
            style={{
              position: "relative",
              width: "100%",
              minHeight: "100%",
              overflow: "hidden",
              backgroundColor: "var(--bi-renderer-bg-color)",
            }}
          >
            {renderContent({ rendererStyle: runtimeStyle.value })}
          </div>
        );
      }
      return (
        <div class="absolute-designer" ref={containerRef}>
          <div class="absolute-designer-canvas">
            <SketchRuler
              ref={rulerRef}
              scrollWidth={5000}
              scrollHeight={5000}
              defaultScale={props.dashboardMeta.defaultScale}
              pageWidth={props.dashboardMeta.width}
              pageHeight={props.dashboardMeta.height}
              onClick={resetActive}
              defaultReference={props.settings?.design?.reference}
            >
              {{
                default(p) {
                  return renderContent(p);
                },
                extend(p) {
                  locate = p.locatePos;
                  return (
                    <>
                      <DetectingNode
                        {...p}
                        activeId={activeId.value}
                        onMove={handleMove}
                        layout={layout.value}
                        onDelete={deleteItem}
                        onCopy={handleCopy}
                      />
                      <DragGhost {...p} dragTarget={dragTarget.value} />
                    </>
                  );
                },
              }}
            </SketchRuler>
          </div>
        </div>
      );
    };
  },
});
