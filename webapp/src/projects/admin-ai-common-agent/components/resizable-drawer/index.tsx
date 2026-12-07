import { defineComponent, ref, onMounted, onBeforeUnmount } from "vue";
import resizeHandleImg from "../../images/resize-handle.svg";
import logoImg from "../../images/lightlogo.svg";
import rivetImg from "../../images/rivet.svg";
import { throttle } from "lodash-es";
import { globalBus, parseWidthValue } from "../../utils";
import { EOpenMode } from "../../assist";
import { useAppStoreWithOut } from "@szkingdom.koca/template/store";
import AgentMain from "../agent-main";
import config from "../../config";

import "./index.scss";

export default defineComponent({
  name: "ResizableDrawer",
  setup() {
    // 获取环境变量中的抽屉配置
    const TOP_MARGIN = config.drawer.topMargin;
    const DEFAULT_WIDTH = config.drawer.defaultWidth;
    const MIN_WIDTH = config.drawer.minWidth || "500px";
    const MAX_WIDTH = config.drawer.maxWidth;
    const THEME = config.theme;
    const appStore = useAppStoreWithOut();

    const { drawerVisible } = inject("AGENT_CONTEXT") as {
      drawerVisible: Ref<Boolean>;
    };

    const drawerWidth = ref(parseWidthValue(DEFAULT_WIDTH));
    const isDraggingDrawer = ref(false);

    function setOpenMode() {
      localStorage.setItem("AI_ASSIST_OPEN_MODE", EOpenMode.SIDER);

      appStore.updateRightSiderWidth(drawerWidth.value);
      drawerVisible.value = false;
    }

    function close() {
      drawerVisible.value = false;
    }
    /**
     * 获取最小宽度（像素值）
     * @returns {number} 最小宽度像素值
     */
    function getMinWidth(): number {
      return parseWidthValue(MIN_WIDTH);
    }

    /**
     * 获取最大宽度（像素值）
     * @returns {number} 最大宽度像素值
     */
    function getMaxWidth(): number {
      return parseWidthValue(MAX_WIDTH);
    }

    /**
     * 处理图标鼠标移动事件
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const handleMouseMove = (e: MouseEvent) => {
      if (isDraggingDrawer.value) {
        // 调整抽屉宽度，应用最小和最大宽度限制
        const newWidth = window.innerWidth - e.clientX;
        drawerWidth.value = Math.max(getMinWidth(), Math.min(getMaxWidth(), newWidth));
      }
    };

    // 为覆盖层添加一次性鼠标松开事件监听器
    const removeOverlay = () => {
      const existingOverlay = document.getElementById("drawer-resize-overlay");
      if (existingOverlay) {
        document.body.removeChild(existingOverlay);
      }
    };

    /**
     * 处理抽屉拖拽条鼠标按下事件
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const handleDrawerResizeStart = (e: MouseEvent) => {
      isDraggingDrawer.value = true;
      document.body.style.userSelect = "none";
      e.preventDefault();

      // 创建一个透明覆盖层，防止鼠标事件被iframe捕获
      const overlay = document.createElement("div");
      overlay.id = "drawer-resize-overlay";
      overlay.style.position = "fixed";
      overlay.style.top = "0";
      overlay.style.left = "0";
      overlay.style.width = "100%";
      overlay.style.height = "100%";
      overlay.style.zIndex = "10001"; // 确保比抽屉的z-index高
      overlay.style.cursor = "ew-resize";
      overlay.style.backgroundColor = "transparent"; // 确保覆盖层是透明的
      document.body.appendChild(overlay);

      // 为覆盖层添加一次性鼠标松开事件监听器
      const __removeOverlay = () => {
        removeOverlay();
        document.removeEventListener("mouseup", __removeOverlay);
      };

      document.addEventListener("mouseup", __removeOverlay, { once: true });
    };

    /**
     * 处理鼠标松开事件
     */
    const handleMouseUp = () => {
      isDraggingDrawer.value = false;
      document.body.style.userSelect = "";
    };

    /**
     * 处理窗口大小变化事件
     */
    const handleWindowResize = () => {
      // 当窗口大小变化时，重新计算抽屉宽度，确保它仍然在有效范围内
      // 如果当前宽度超过了新的最大宽度，则调整为最大宽度
      const maxWidth = getMaxWidth();
      if (drawerWidth.value > maxWidth) {
        drawerWidth.value = maxWidth;
      }

      // 确保不小于最小宽度
      const minWidth = getMinWidth();
      if (drawerWidth.value < minWidth) {
        drawerWidth.value = minWidth;
      }
    };

    // 使用节流函数包装窗口大小变化事件处理函数
    const throttledWindowResize = throttle(handleWindowResize, 60); // 100ms节流

    // 添加和移除全局事件监听器
    onMounted(() => {
      document.addEventListener("mousemove", handleMouseMove);
      document.addEventListener("mouseup", handleMouseUp);
      document.addEventListener("mouseleave", handleMouseUp);

      // 添加窗口大小变化事件监听器（使用节流后的函数）
      window.addEventListener("resize", throttledWindowResize);

      // 初始化抽屉宽度
      drawerWidth.value = parseWidthValue(DEFAULT_WIDTH);
    });

    onBeforeUnmount(() => {
      document.removeEventListener("mousemove", handleMouseMove);
      document.removeEventListener("mouseup", handleMouseUp);
      document.removeEventListener("mouseleave", handleMouseUp);
      // 移除窗口大小变化事件监听器
      window.removeEventListener("resize", throttledWindowResize);

      // 确保移除任何可能存在的覆盖层
      removeOverlay();
    });

    globalBus.on("drawer-open", (width: number) => {
      drawerWidth.value = width;
      drawerVisible.value = true;
    });

    return () => (
      <div
        class={`ai-agent-drawer ${drawerVisible.value ? "visible" : ""} ${THEME}`}
        style={{
          width: `${drawerWidth.value}px`,
          height: `calc(100% - ${TOP_MARGIN})`,
          top: TOP_MARGIN, // 设置抽屉顶部边距
          "--agent-drawer-width": `${drawerWidth.value}px`,
        }}
      >
        {/* 拖拽条 */}
        <div class="drawer-resize-handle" onMousedown={handleDrawerResizeStart}>
          <img src={resizeHandleImg} alt="" />
          <img src={resizeHandleImg} alt="" />
        </div>

        {/* 抽屉内容 */}
        <div class="drawer-content">
          <div class="drawer-header">
            <h3>
              <img src={logoImg} alt="" />
              {config.title}
            </h3>
            <div class="btns">
              <img src={rivetImg} alt="" onClick={() => setOpenMode()} />
              <div class="close-button" onClick={close}>
                ×
              </div>
            </div>
          </div>
          <div class="drawer-body">
            {/* 这里可以放置抽屉的内容 */}

            <AgentMain />
          </div>
        </div>
      </div>
    );
  },
});
