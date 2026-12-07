import { defineComponent, reactive, ref, onMounted, onBeforeUnmount, type Ref } from "vue";
import lightlogoImg from "../../images/lightlogo.svg";
import darklogoImg from "../../images/darklogo.svg";
import robotImg from "../../images/robot.png";
import { throttle } from "lodash-es";
import { EOpenMode } from "../../assist";
import { useAppStoreWithOut } from "@szkingdom.koca/template/store";
import config from "../../config";
import "./styles.scss";

export default defineComponent({
  name: "TriggerIcon",
  setup() {
    const THEME = config.theme;
    const isLight = THEME === "default";

    const { drawerVisible } = inject("AGENT_CONTEXT") as { drawerVisible: Ref<boolean> };
    const appStore = useAppStoreWithOut();

    // 图标位置状态 - 初始化为右下角位置
    const iconPosition = reactive({
      x: 0, // 将在 onMounted 中设置
      y: 0, // 将在 onMounted 中设置
    });

    const isDraggingIcon = ref(false);
    const isDraggingDrawer = ref(false);
    const longPressTimer = ref<number | null>(null);

    // 添加一个标志来跟踪是否发生了拖拽
    const wasDragged = ref(false);
    // 添加一个标志来控制是否应用过渡效果
    const applyTransition = ref(false);
    // 添加一个状态来跟踪图标是否被吸附到边缘
    const isSnapped = ref(false);
    // 添加一个状态来跟踪图标是否被悬停
    const isHovered = ref(false);
    // 跟踪图标是吸附在左侧还是右侧
    const snapSide = ref<"left" | "right" | null>(null);
    // 添加提示气泡状态
    const showTipBubble = ref(false);

    // 添加一个变量来存储图标与右侧边缘的初始距离
    const initialDistanceFromRight = ref(0);
    const initialDistanceFromBottom = ref(0);

    const openAIAgent = () => {
      const openMode = localStorage.getItem("AI_ASSIST_OPEN_MODE") || config.defaultOpenMode;

      if (openMode === EOpenMode.SIDER) {
        appStore.updateRightSiderWidth(1000);
      } else {
        drawerVisible.value = true;
      }
    };

    /**
     * 检查用户是否是首次访问
     * @returns {boolean} 是否是首次访问
     */
    const checkFirstVisit = (): boolean => {
      const hasVisited = localStorage.getItem("aiAgentVisited");
      return !hasVisited;
    };

    /**
     * 标记用户已访问
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const markAsVisited = (e: MouseEvent) => {
      // 阻止事件冒泡
      e.stopPropagation();

      localStorage.setItem("aiAgentVisited", "true");
      showTipBubble.value = false;
    };

    /**
     * 处理图标鼠标按下事件
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const handleIconMouseDown = (e: MouseEvent) => {
      // 如果提示气泡还在显示，则不允许拖动
      if (showTipBubble.value) {
        return;
      }

      // 阻止事件冒泡，避免影响提示气泡
      e.stopPropagation();

      // 启动长按计时器
      longPressTimer.value = window.setTimeout(() => {
        isDraggingIcon.value = true;
        document.body.style.userSelect = "none";
      }, 100); // 200ms长按触发拖拽
    };

    /**
     * 处理图标鼠标移动事件
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const handleMouseMove = (e: MouseEvent) => {
      if (isDraggingIcon.value) {
        // 标记发生了拖拽
        wasDragged.value = true;

        // 更新图标位置，直接使用鼠标位置减去图标一半的尺寸来居中
        iconPosition.x = Math.max(0, Math.min(window.innerWidth - 60, e.clientX - 30));
        iconPosition.y = Math.max(0, Math.min(window.innerHeight - 60, e.clientY - 30));

        // 在拖动过程中禁用过渡效果
        applyTransition.value = false;
      }
    };

    /**
     * 处理鼠标松开事件
     */
    const handleMouseUp = () => {
      if (longPressTimer.value) {
        clearTimeout(longPressTimer.value);
        longPressTimer.value = null;
      }

      // 如果正在拖拽图标，检查是否需要吸附
      if (isDraggingIcon.value) {
        // 启用过渡效果
        applyTransition.value = true;

        // 检查并应用吸附效果
        if (iconPosition.x < 150) {
          // 左侧吸附：图标左边缘距离窗口左边缘小于150px
          iconPosition.x = 0;
          isSnapped.value = true;
          snapSide.value = "left";
        } else if (iconPosition.x + 60 > window.innerWidth - 150) {
          // 右侧吸附：图标右边缘距离窗口右边缘小于150px
          iconPosition.x = window.innerWidth - 60;
          isSnapped.value = true;
          snapSide.value = "right";
        } else {
          isSnapped.value = false;
          snapSide.value = null;

          // 更新初始距离
          initialDistanceFromRight.value = window.innerWidth - iconPosition.x;
          initialDistanceFromBottom.value = window.innerHeight - iconPosition.y;
        }
      }

      isDraggingIcon.value = false;
      isDraggingDrawer.value = false;
      document.body.style.userSelect = "";

      // 在鼠标松开后重置拖拽标志，但不立即重置，以便点击事件可以检查它
      setTimeout(() => {
        wasDragged.value = false;
      }, 0);
    };

    /**
     * 处理图标点击事件
     * @param {MouseEvent} e - 鼠标事件对象
     */
    const handleIconClick = (e: MouseEvent) => {
      // 如果提示气泡还在显示，则不允许点击
      if (showTipBubble.value) {
        return;
      }

      // 阻止事件冒泡，避免影响提示气泡
      e.stopPropagation();

      // 只有在没有拖拽时才打开抽屉
      if (!wasDragged.value) {
        openAIAgent();
      }
    };

    /**
     * 处理图标鼠标进入事件
     */
    const handleIconMouseEnter = () => {
      isHovered.value = true;
    };

    /**
     * 处理图标鼠标离开事件
     */
    const handleIconMouseLeave = () => {
      isHovered.value = false;
    };

    /**
     * 处理窗口大小变化事件
     */
    const handleWindowResize = () => {
      // 如果图标被吸附在右侧，则保持右侧吸附
      if (isSnapped.value && snapSide.value === "right") {
        iconPosition.x = window.innerWidth - 60;
      }
      // 如果图标被吸附在左侧，则保持左侧吸附
      else if (isSnapped.value && snapSide.value === "left") {
        iconPosition.x = 0;
      }
      // 否则保持与右侧边缘的初始距离不变
      else {
        // 保持与右侧的初始距离不变，但确保不超出视口
        iconPosition.x = Math.max(0, window.innerWidth - initialDistanceFromRight.value);
        // 确保不超出右侧边界
        iconPosition.x = Math.min(iconPosition.x, window.innerWidth - 60);
      }

      // 保持与底部的初始距离不变，但确保不超出视口
      iconPosition.y = Math.max(0, window.innerHeight - initialDistanceFromBottom.value);
      // 确保不超出底部边界
      iconPosition.y = Math.min(iconPosition.y, window.innerHeight - 60);
    };

    // 使用节流函数包装窗口大小变化事件处理函数
    const throttledWindowResize = throttle(handleWindowResize, 60); // 100ms节流

    onBeforeMount(() => {
      // 设置初始位置在右下角，距离上方约70%
      iconPosition.x = window.innerWidth - 80; // 距离右侧 80px
      iconPosition.y = window.innerHeight * 0.7; // 距离上方 70%

      // 记录初始距离
      initialDistanceFromRight.value = window.innerWidth - iconPosition.x;
      initialDistanceFromBottom.value = window.innerHeight - iconPosition.y;
    });
    // 添加和移除全局事件监听器
    onMounted(() => {
      document.addEventListener("mousemove", handleMouseMove);
      document.addEventListener("mouseup", handleMouseUp);
      document.addEventListener("mouseleave", handleMouseUp);

      // 添加窗口大小变化事件监听器（使用节流后的函数）
      window.addEventListener("resize", throttledWindowResize);

      // 检查是否是首次访问
      showTipBubble.value = checkFirstVisit();
    });

    onBeforeUnmount(() => {
      document.removeEventListener("mousemove", handleMouseMove);
      document.removeEventListener("mouseup", handleMouseUp);
      document.removeEventListener("mouseleave", handleMouseUp);
      // 移除窗口大小变化事件监听器
      window.removeEventListener("resize", throttledWindowResize);
    });

    return () => (
      <div class="ai-agent-trigger">
        {/* 可拖拽图标 */}
        <div
          class={`ai-agent-icon ${isSnapped.value ? "snapped" : ""} ${snapSide.value || ""}`}
          style={{
            left: `${iconPosition.x}px`,
            top: `${iconPosition.y}px`,
            transition:
              isDraggingIcon.value && !applyTransition.value
                ? "none"
                : "all 0.5s cubic-bezier(0.25, 0.1, 0.25, 1)",
            transform:
              isSnapped.value && !isHovered.value
                ? snapSide.value === "left"
                  ? "translateX(-50%)"
                  : "translateX(50%)"
                : "translateX(0)",
          }}
          onMousedown={handleIconMouseDown}
          onClick={handleIconClick}
          onMouseenter={handleIconMouseEnter}
          onMouseleave={handleIconMouseLeave}
        >
          {/* 机器人图标 */}
          <div class="robot-icon">
            <img src={isLight ? lightlogoImg : darklogoImg} draggable={false} />
          </div>
        </div>

        {/* 提示气泡 */}
        {showTipBubble.value && (
          <div
            class="ai-agent-tip-bubble"
            style={{
              left: `${iconPosition.x - 420}px`,
              top: `${iconPosition.y - 10}px`,
              transition:
                isDraggingIcon.value && !applyTransition.value ? "none" : "left 0.5s, top 0.5s",
            }}
          >
            <div class="tip-bubble-content">
              <div class="header">
                <div class="tip-bubble-title">{config.title}&nbsp;·&nbsp;</div>
                <div class="tip-bubble-description"> 金证AI 智能助手</div>
              </div>
              <div class="main">
                <div class="left">
                  <img src={robotImg} alt="" />
                </div>
                <div class="right">
                  <div class="tip-bubble-description">
                    AI 智能业务问答，助您业务办理更加高效快捷，快来体验一下吧！
                  </div>
                  <div class="tip-bubble-button-wrapper">
                    <button class="tip-bubble-button" onClick={markAsVisited}>
                      我知道了
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    );
  },
});
