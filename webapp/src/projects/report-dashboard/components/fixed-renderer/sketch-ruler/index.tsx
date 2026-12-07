import { defineComponent, ref, watch, reactive, computed } from "vue";
import { debounce } from "lodash-es";
import { Unite, Lock, Unlock } from "@szkingdom.koca/icons-vue";
import { Close, ZoomIn, ZoomOut } from "@element-plus/icons-vue";
import { useElementSize } from "@vueuse/core";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { drawRuler, useScale, realSizeToScaleSize, scaleSizeToRealSize } from "./utils";
import "./index.scss";

// 标尺高度，不支持配置
const RULER_HEIGHT = 18;
// 0轴前的距离，不支持配置
const START_OFFSET = 0;

export const SketchRuler = defineComponent({
  props: {
    scrollWidth: {
      type: Number,
      default: 5000,
    },
    scrollHeight: {
      type: Number,
      default: 5000,
    },
    pageWidth: {
      type: Number,
      default: 1920,
    },
    pageHeight: {
      type: Number,
      default: 1080,
    },
    defaultScale: {
      type: Number,
      default: 0.2,
    },
    defaultReference: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { slots, expose }) {
    const { t } = useI18n();
    const sketchRef = ref();
    const topRulerRef = ref<HTMLCanvasElement>();
    const leftRulerRef = ref<HTMLCanvasElement>();
    const { width: viewportWidth, height: viewportHeight } = useElementSize(
      computed(() => sketchRef.value?.parentNode),
    );
    const state = reactive<Record<string, any>>({
      // 是否正在拖动
      isMoving: false,
      // 是否正在缩放
      isResize: false,
      // 画布本身是否可移动、缩放
      canvasMoveAndScale: false,
      x: 0,
      y: 0,
      // 缩放
      scale: props.defaultScale,
      // 偏移量
      scrollLeft: RULER_HEIGHT + START_OFFSET,
      scrollTop: RULER_HEIGHT + START_OFFSET,
      // 参考线开关、横纵参考线绘制
      openAssistLine: true,
      topRulerReferenceCtx: {
        style: {
          display: "none",
          left: 0,
        },
        label: "",
        lines: [],
      },
      leftRulerReferenceCtx: {
        style: {
          display: "none",
          top: 0,
        },
        label: "",
        lines: [],
      },
      // 定位线
      locateCtx: {
        visible: false,
        showPosition: true,
        x: 0,
        y: 0,
      },
      // 动态参考线
      dynamicReferenceLine: [],
    });
    const { getNextScale, getPrevScale, scaleLabel } = useScale(props.defaultScale);

    const sketchStyle = computed(() => {
      return {
        width: `${props.scrollWidth}px`,
        height: `${props.scrollHeight}px`,
      };
    });
    const wrapperStyle = computed(() => {
      return {
        // sketch-wrapper经过scale后，相关属性都需要经过scale转换回一个未缩放的值
        transform: `scale(${state.scale})`,
        left: `${state.scrollLeft - START_OFFSET}px`,
        top: `${state.scrollTop - START_OFFSET}px`,
        cursor: state.canvasMoveAndScale ? (state.isMoving ? "grabbing" : "grab") : "unset",
      };
    });
    const startOffsetInScaleZone = computed(() => {
      return scaleSizeToRealSize(START_OFFSET, state.scale);
    });
    const rendererStyle = computed(() => {
      return {
        left: `${startOffsetInScaleZone.value}px`,
        top: `${startOffsetInScaleZone.value}px`,
        pointerEvents: state.locateCtx.visible || state.canvasMoveAndScale ? "none" : "unset",
      };
    });
    // 避免scrollLeft/scrollTop越界，边界为：
    // [内容宽度 - (视口宽度 - RULER_HEIGHT), basicOffset]
    const maxScrollOffset = computed(() => {
      return RULER_HEIGHT + START_OFFSET;
    });
    const minScrollLeft = computed(() => {
      return Math.min(
        maxScrollOffset.value,
        -(realSizeToScaleSize(props.scrollWidth, state.scale) - viewportWidth.value + RULER_HEIGHT),
      );
    });
    const minScrollTop = computed(() => {
      return Math.min(
        maxScrollOffset.value,
        -(
          realSizeToScaleSize(props.scrollHeight, state.scale) -
          viewportHeight.value +
          RULER_HEIGHT
        ),
      );
    });
    const topRulerStyle = computed(() => {
      return {
        top: 0,
        left: `${state.scrollLeft}px`,
      };
    });
    const leftRulerStyle = computed(() => {
      return {
        top: `${state.scrollTop}px`,
        left: 0,
      };
    });
    const locatePos = computed(() => {
      return {
        x: scaleSizeToRealSize(state.locateCtx.x - state.scrollLeft, state.scale),
        y: scaleSizeToRealSize(state.locateCtx.y - state.scrollTop, state.scale),
      };
    });

    const setupRuler = debounce(() => {
      drawRuler(
        "top",
        topRulerRef.value as HTMLCanvasElement,
        state.scale,
        props.scrollWidth,
        RULER_HEIGHT,
      );
      drawRuler(
        "left",
        leftRulerRef.value as HTMLCanvasElement,
        state.scale,
        props.scrollHeight,
        RULER_HEIGHT,
      );
    });

    const updateScrollPosition = (scrollLeft: number, scrollTop: number) => {
      state.scrollLeft = Math.min(Math.max(minScrollLeft.value, scrollLeft), maxScrollOffset.value);
      state.scrollTop = Math.min(Math.max(minScrollTop.value, scrollTop), maxScrollOffset.value);
    };

    let lastE: MouseEvent | null = null;

    const handleMouseDown = (e) => {
      if (!state.canvasMoveAndScale) return;
      state.isMoving = true;
      state.x = e.clientX;
      state.y = e.clientY;
      lastE = e;
    };

    const handleMouseMove = debounce((e) => {
      if (state.isResize) {
        return;
      }
      state.locateCtx.x =
        realSizeToScaleSize(e.offsetX, state.scale) - (START_OFFSET - state.scrollLeft);
      state.locateCtx.y =
        realSizeToScaleSize(e.offsetY, state.scale) - (START_OFFSET - state.scrollTop);
      if (!state.isMoving) return;
      const deltaX = realSizeToScaleSize(e.offsetX - lastE!.offsetX, state.scale);
      const deltaY = realSizeToScaleSize(e.offsetY - lastE!.offsetY, state.scale);
      updateScrollPosition(state.scrollLeft + deltaX, state.scrollTop + deltaY);
    }, 8);

    const handleMouseUp = () => {
      state.isMoving = false;
      state.locateCtx.visible = false;
    };

    const scaleCanvas = (e: WheelEvent, forceScale = false) => {
      if (!state.canvasMoveAndScale && !forceScale) return;
      const prevScale = state.scale;
      // 滚轮向前：放大
      if (e.deltaY < 0) {
        state.scale = getNextScale();
      } else if (e.deltaY > 0) {
        state.scale = getPrevScale();
      }
      // 实现以鼠标位置为中心调整缩放效果
      if (e.pageX && e.pageY) {
        const { left, top } = sketchRef.value.getBoundingClientRect();
        // 计算坐标位置
        const posX = (e.pageX - left - state.scrollLeft) / prevScale;
        const posY = (e.pageY - top - state.scrollTop) / prevScale;
        // 缩放过程中，posX保持不变，scrollLeft改变，存在公式：
        // (L - newScrollLeft) / newScale = posX
        const newScrollLeft = e.pageX - left - state.scale * posX;
        const newScrollTop = e.pageY - top - state.scale * posY;
        updateScrollPosition(newScrollLeft, newScrollTop);
      }
    };

    const handleToggleAssist = () => {
      state.openAssistLine = !state.openAssistLine;
    };

    const handleRulerMouseMove = (e, position) => {
      if (position === "top") {
        state.topRulerReferenceCtx.style = {
          display: "block",
          left: `${e.offsetX + state.scrollLeft}px`,
        };
        state.topRulerReferenceCtx.label = scaleSizeToRealSize(e.offsetX, state.scale);
      } else {
        state.leftRulerReferenceCtx.style = {
          display: "block",
          top: `${e.offsetY + state.scrollTop}px`,
        };
        state.leftRulerReferenceCtx.label = scaleSizeToRealSize(e.offsetY, state.scale);
      }
    };

    const handleRulerMouseLeave = (_, position) => {
      if (position === "top") {
        state.topRulerReferenceCtx.style.display = "none";
      } else {
        state.leftRulerReferenceCtx.style.display = "none";
      }
    };
    const handleAddReference = (position) => {
      if (!state.openAssistLine) return;
      if (position === "top") {
        state.topRulerReferenceCtx.lines.push(state.topRulerReferenceCtx.label);
      } else {
        state.leftRulerReferenceCtx.lines.push(state.leftRulerReferenceCtx.label);
      }
    };

    const getReferenceLineStyles = (logicList, key) => {
      if (!state.openAssistLine) return [];
      return logicList.map((logicPosition) => ({
        label: logicPosition,
        style: {
          display: "block",
          [key]: `${
            realSizeToScaleSize(logicPosition, state.scale) +
            (key === "top" ? state.scrollTop : state.scrollLeft)
          }px`,
        },
      }));
    };

    const removeReferenceLine = (position, item) => {
      if (position === "top") {
        state.topRulerReferenceCtx.lines = state.topRulerReferenceCtx.lines.filter(
          (i) => i !== item.label,
        );
      } else {
        state.leftRulerReferenceCtx.lines = state.leftRulerReferenceCtx.lines.filter(
          (i) => i !== item.label,
        );
      }
    };

    const renderLocateLine = (val, newLocate, showPosition = true) => {
      state.locateCtx.visible = !!val;
      state.locateCtx.showPosition = showPosition;
      if (newLocate) {
        state.locateCtx.x = newLocate.x;
        state.locateCtx.y = newLocate.y;
      }
      return {
        x: locatePos.value.x,
        y: locatePos.value.y,
      };
    };
    const setDynamicReferenceLine = (list) => {
      state.dynamicReferenceLine = list.map((i) => ({
        position: "absolute",
        [`${!i.width ? "borderRight" : "borderBottom"}`]: "1px dashed #0066ff",
        [`${!i.width ? "height" : "width"}`]: `${realSizeToScaleSize(
          !i.width ? i.height : i.width,
          state.scale,
        )}px`,
        left: `${realSizeToScaleSize(i.left, state.scale) + state.scrollLeft}px`,
        top: `${realSizeToScaleSize(i.top, state.scale) + state.scrollTop}px`,
      }));
    };

    const handleEditReference = (target, index, e) => {
      const val = parseInt(e.target.innerHTML);
      if (Number.isNaN(val)) return;
      target[index] = val;
    };

    const toggleDragOnly = () => {
      state.canvasMoveAndScale = !state.canvasMoveAndScale;
    };

    watch(
      [() => props.scrollWidth, () => props.scrollHeight, () => state.scale],
      () => {
        setupRuler();
        updateScrollPosition(state.scrollLeft, state.scrollTop);
      },
      { immediate: true },
    );

    watch(
      () => props.defaultReference,
      () => {
        if (props.defaultReference.top?.length) {
          state.topRulerReferenceCtx.lines = props.defaultReference.top;
        }
        if (props.defaultReference.left?.length) {
          state.leftRulerReferenceCtx.lines = props.defaultReference.left;
        }
      },
      { immediate: true },
    );

    expose({
      getReferenceData() {
        return {
          top: state.topRulerReferenceCtx.lines,
          left: state.leftRulerReferenceCtx.lines,
        };
      },
    });

    return () => {
      return (
        <div class="lc-sketch" ref={sketchRef} style={sketchStyle.value}>
          <div class="lc-sketch-backdrop"></div>
          <div
            class="lc-sketch-wrapper"
            onMousedown={handleMouseDown}
            onMousemove={handleMouseMove}
            onMouseup={handleMouseUp}
            onMouseleave={handleMouseUp}
            onWheel={scaleCanvas}
            style={wrapperStyle.value}
          >
            {slots?.default?.({
              renderLocateLine,
              rendererStyle: rendererStyle.value,
              pageHeight: props.pageHeight,
              pageWidth: props.pageWidth,
            })}
          </div>

          <canvas
            class="lc-sketch-ruler top"
            style={topRulerStyle.value}
            ref={topRulerRef}
            onMousemove={(e) => handleRulerMouseMove(e, "top")}
            onMouseleave={(e) => handleRulerMouseLeave(e, "top")}
            onClick={() => handleAddReference("top")}
          />
          <canvas
            class="lc-sketch-ruler left"
            ref={leftRulerRef}
            style={leftRulerStyle.value}
            onMousemove={(e) => handleRulerMouseMove(e, "left")}
            onMouseleave={(e) => handleRulerMouseLeave(e, "left")}
            onClick={() => handleAddReference("left")}
          />
          <div class="lc-sketch-reference left" style={state.leftRulerReferenceCtx.style}>
            <div class="lc-sketch-reference-value">{state.leftRulerReferenceCtx.label}</div>
          </div>
          <div class="lc-sketch-reference top" style={state.topRulerReferenceCtx.style}>
            <div class="lc-sketch-reference-value">{state.topRulerReferenceCtx.label}</div>
          </div>
          {getReferenceLineStyles(state.topRulerReferenceCtx.lines, "left").map((item, index) => {
            return (
              <div class="lc-sketch-reference top fixed-line" style={item.style}>
                <div
                  class="lc-sketch-reference-value"
                  contenteditable
                  onBlur={(e) => handleEditReference(state.topRulerReferenceCtx.lines, index, e)}
                >
                  {item.label}
                </div>
                <el-icon
                  class="lc-sketch-reference-delete"
                  onClick={() => removeReferenceLine("top", item)}
                >
                  <Close />
                </el-icon>
              </div>
            );
          })}
          {getReferenceLineStyles(state.leftRulerReferenceCtx.lines, "top").map((item, index) => {
            return (
              <div class="lc-sketch-reference left fixed-line" style={item.style}>
                <div
                  class="lc-sketch-reference-value"
                  contenteditable
                  onBlur={(e) => handleEditReference(state.leftRulerReferenceCtx.lines, index, e)}
                >
                  {item.label}
                </div>
                <el-icon
                  class="lc-sketch-reference-delete"
                  onClick={() => removeReferenceLine("left", item)}
                >
                  <Close />
                </el-icon>
              </div>
            );
          })}
          {state.locateCtx.visible && (
            <>
              <div
                class="lc-sketch-locate-line vertical"
                style={{ left: `${state.locateCtx.x}px`, height: `${state.locateCtx.y}px` }}
              ></div>
              <div
                class="lc-sketch-locate-line horizontal"
                style={{ top: `${state.locateCtx.y}px`, width: `${state.locateCtx.x}px` }}
              ></div>
              {state.locateCtx.showPosition && (
                <div
                  class="lc-sketch-locate-line-value"
                  style={{ top: `${state.locateCtx.y}px`, left: `${state.locateCtx.x}px` }}
                >
                  {locatePos.value.x} {locatePos.value.y}
                </div>
              )}
            </>
          )}
          {state.dynamicReferenceLine.map((item) => (
            <div style={item}></div>
          ))}
          {slots?.extend?.({
            pos: state.locateCtx,
            sketchRef: sketchRef.value,
            parentState: state,
            locatePos: locatePos.value,
            renderLocateLine,
            setDynamicReferenceLine,
            scaleCanvas,
          })}
          <div
            class="lc-sketch-scale-toolbar"
            style={{ left: `${viewportWidth.value}px`, top: `${viewportHeight.value}px` }}
          >
            <kui-tooltip content={t('reportDashboard.sketchRuler.zoomOut')} placement="top">
              <el-icon
                size={14}
                onClick={() => scaleCanvas({ deltaY: 1 } as WheelEvent, true)}
                class="lc-sketch-scale-toolbar-icon"
              >
                <ZoomOut />
              </el-icon>
            </kui-tooltip>
            <div class="lc-sketch-scale-toolbar-label">{scaleLabel.value}</div>
            <kui-tooltip content={t('reportDashboard.sketchRuler.zoomIn')} placement="top">
              <el-icon
                size={14}
                onClick={() => scaleCanvas({ deltaY: -1 } as WheelEvent, true)}
                class="lc-sketch-scale-toolbar-icon"
              >
                <ZoomIn />
              </el-icon>
            </kui-tooltip>
            <el-divider direction="vertical" />
            <kui-tooltip
              content={state.canvasMoveAndScale ? t('reportDashboard.sketchRuler.freeCanvas') : t('reportDashboard.sketchRuler.lockCanvas')}
              placement="top"
            >
              <el-icon
                size={14}
                color={state.canvasMoveAndScale ? "#0066ff" : ""}
                class={["lc-sketch-scale-toolbar-icon", state.canvasMoveAndScale && "icon-checked"]}
                onClick={toggleDragOnly}
              >
                {state.canvasMoveAndScale ? <Unlock /> : <Lock />}
              </el-icon>
            </kui-tooltip>
            <el-divider direction="vertical" />
            <kui-tooltip
              content={state.openAssistLine ? t('reportDashboard.sketchRuler.enableAssistLine') : t('reportDashboard.sketchRuler.disableAssistLine')}
              placement="top"
            >
              <el-icon
                size={14}
                class="lc-sketch-scale-toolbar-icon"
                onClick={handleToggleAssist}
                color={state.openAssistLine ? "#0066ff" : ""}
              >
                <Unite />
              </el-icon>
            </kui-tooltip>
          </div>
        </div>
      );
    };
  },
});
