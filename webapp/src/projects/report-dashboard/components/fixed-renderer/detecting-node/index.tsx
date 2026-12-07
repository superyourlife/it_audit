import {
  defineComponent,
  ref,
  shallowRef,
  watch,
  nextTick,
  computed,
  onMounted,
  onBeforeUnmount,
} from "vue";
import { useMousePressed, useEventListener } from "@vueuse/core";
import { transform } from "../sketch-ruler/utils";
import "./index.scss";
import { CopyDocument, Delete } from "@element-plus/icons-vue";
import useSupportLine from "./supportLine";

export default defineComponent({
  props: {
    sketchRef: {
      type: Object,
      default: null,
    },
    parentState: {
      type: Object,
      default: () => ({}),
    },
    renderLocateLine: {
      type: Function,
      default: () => {},
    },
    setDynamicReferenceLine: {
      type: Function,
      default: () => {},
    },
    scaleCanvas: {
      type: Function,
      default: () => {},
    },
    activeId: {
      type: String,
      default: "",
    },
    layout: {
      type: Object,
      default: () => [],
    },
  },
  emits: ["move", "delete", "copy"],
  setup(props, { emit }) {
    const dirs = ["s", "n", "w", "e", "sw", "se", "nw", "ne"];
    const { pressed } = useMousePressed();
    const borderStyle = ref<Record<string, any>>({
      display: "none",
      top: 0,
      left: 0,
      width: 0,
      height: 0,
    });

    // 获取当前选中元素的坐标信息
    const currentElementPosition = computed(() => {
      if (!props.activeId || !props.layout) return null;
      const currentElement = props.layout.find((item: any) => item.i === props.activeId);
      if (!currentElement) return null;
      return {
        x: currentElement.x,
        y: currentElement.y,
        w: currentElement.w,
        h: currentElement.h,
      };
    });

    const { compare, attach } = useSupportLine(
      computed(() => props.parentState.scale),
      computed(() => props.layout),
    );
    const detectingNode = shallowRef<any>(null);
    let lastE: any = null;
    let dir: any = null;
    let lastStyle: any = null;
    let isMouseDown = false;

    const positionCalculate = () => {
      if (!props.sketchRef || !props.activeId) {
        borderStyle.value.display = "none";
        return;
      }
      const parentRect = (props.sketchRef as HTMLElement).getBoundingClientRect();
      const detectingDom = document.getElementById(props.activeId);
      detectingNode.value = detectingDom;
      const curRect = detectingDom!.getBoundingClientRect();
      borderStyle.value.width = `${curRect.width}px`;
      borderStyle.value.height = `${curRect.height}px`;
      borderStyle.value.top = `${curRect.top - parentRect.top}px`;
      borderStyle.value.left = `${curRect.left - parentRect.left}px`;
      borderStyle.value.display = "block";
    };

    const setNodeStyle = (style) => {
      // 保证尺寸为整数
      const formatStyle: any = ["top", "left", "width", "height"].reduce((o, key) => {
        o[key] = Number(style[key].toFixed(0));
        return o;
      }, {});
      // 添加缩放标记
      if (dir !== "m") {
        formatStyle._d = true;
      }
      emit("move", {
        ...formatStyle,
        id: props.activeId,
      });
    };

    const handleMousedown = (e, direction) => {
      isMouseDown = true;
      lastE = e;
      dir = direction;
      if (direction !== "m") {
        props.parentState.isResize = true;
      }
      props.renderLocateLine(
        true,
        {
          x: parseInt(borderStyle.value.left),
          y: parseInt(borderStyle.value.top),
        },
        false,
      );
    };

    const handleMouseup = () => {
      if (!isMouseDown) return;
      isMouseDown = false;
      props.parentState.isResize = false;
    };

    useEventListener(window, "mousemove", (e) => {
      if (!pressed.value || !lastE) return;
      const style = transform(
        dir,
        document.getElementById(props.activeId!)!,
        lastE,
        e,
        props.parentState.scale,
      );
      setNodeStyle(style);
      props.setDynamicReferenceLine(compare(style, props.activeId));
      nextTick(() => {
        props.renderLocateLine(
          true,
          {
            x: parseInt(borderStyle.value.left),
            y: parseInt(borderStyle.value.top),
          },
          false,
        );
      });
      lastE = e;
      lastStyle = style;
    });

    watch(
      () => pressed.value,
      (val) => {
        // mouseup
        if (!val && lastE) {
          // 辅助线吸附
          if (props.parentState.openAssistLine && lastStyle) {
            setNodeStyle(
              attach(
                lastStyle,
                props.parentState.leftRulerReferenceCtx.lines,
                props.parentState.topRulerReferenceCtx.lines,
              ),
            );
          }
          lastE = null;
          dir = null;
          lastStyle = null;
          props.renderLocateLine(false);
          // 一定延时后，隐藏动态辅助线：提示已经对齐
          setTimeout(() => {
            props.setDynamicReferenceLine([]);
          }, 300);
        }
      },
    );

    const copyNode = () => {
      emit("copy", props.activeId);
    };

    const deleteNode = () => {
      emit("delete", props.activeId);
    };

    watch(
      [
        () => props.parentState.scrollTop,
        () => props.parentState.scrollLeft,
        () => props.parentState.scale,
        () => props.activeId,
      ],
      () => {
        nextTick(positionCalculate);
      },
    );

    watch(
      () => currentElementPosition.value,
      (v) => {
        if (!v) return;
        nextTick(positionCalculate);
      },
    );

    onMounted(() => {
      window.addEventListener("mouseup", handleMouseup);
    });

    onBeforeUnmount(() => {
      window.removeEventListener("mouseup", handleMouseup);
      lastE = null;
    });

    return () => {
      if (!props.activeId) {
        return null;
      }
      return (
        <div class="lc-absolute-border-detecting" style={borderStyle.value}>
          {dirs.map((dir) => (
            <div
              class={`prevent_detecting lc-absolute-border-detecting-port port_${dir}`}
              onMousedown={(e) => handleMousedown(e, dir)}
            ></div>
          ))}
          <div
            class="prevent_detecting lc-absolute-border-detecting-port port_move"
            onMousedown={(e) => handleMousedown(e, "m")}
            onWheel={(e) => props.scaleCanvas(e)}
          ></div>
          <div class="prevent_detecting lc-absolute-border-detecting-toolbar">
            <span>
              x: {currentElementPosition.value?.x} y: {currentElementPosition.value?.y}
            </span>
            <el-icon onClick={copyNode} class="prevent_detecting">
              <CopyDocument />
            </el-icon>
            <el-icon onClick={deleteNode}>
              <Delete />
            </el-icon>
          </div>
        </div>
      );
    };
  },
});
