import { ref, onUnmounted } from "vue";

export interface DragEventData {
  transferData: any;
  startX?: number;
  startY?: number;
  deltaX?: number;
  deltaY?: number;
  // 拖拽时记录相对于视口的坐标
  x: number;
  y: number;
  // 拖拽时记录相对于滚动容器的坐标
  relativeX?: number;
  relativeY?: number;
}

export interface DragCallbacks {
  onDragStart?: (data: DragEventData) => void;
  onDragMove?: (data: DragEventData) => void;
  onDragEnd?: (data: DragEventData) => void;
}

export function useDrag(callbacks: DragCallbacks = {}) {
  // 拖拽状态
  const isDragging = ref(false);
  const dragTransferData = ref<any>(null);
  const startPosition = ref({ x: 0, y: 0 });
  let scrollContainer: any;

  // 鼠标按下开始拖拽
  const handleMouseDown = (event: MouseEvent, transferData: any) => {
    isDragging.value = true;
    dragTransferData.value = transferData;
    startPosition.value = { x: event.clientX, y: event.clientY };
    // 通过类选择器获取网格设计器的滚动容器元素, 这个容器在grid-renderer组件中定义，具有overflow-y: auto样式
    scrollContainer = document.querySelector(".grid-designer-layout");

    // 添加全局鼠标事件监听
    document.addEventListener("mousemove", handleMouseMove);
    document.addEventListener("mouseup", handleMouseUp);

    // 阻止默认行为
    event.preventDefault();

    // 触发拖拽开始回调
    callbacks.onDragStart?.({
      transferData,
      x: event.clientX,
      y: event.clientY,
      startX: event.clientX,
      startY: event.clientY,
    });
  };

  // 鼠标移动时更新坐标
  const handleMouseMove = (event: MouseEvent) => {
    if (!isDragging.value || !dragTransferData.value) return;

    // 计算相对于滚动容器的坐标
    let relativeX = event.clientX;
    let relativeY = event.clientY;
    if (scrollContainer) {
      const containerRect = scrollContainer.getBoundingClientRect();
      // 计算相对于容器的坐标，考虑滚动偏移量
      // 这样可以正确处理容器有滚动条时的Y坐标计算
      relativeX = event.clientX - containerRect.left + scrollContainer.scrollLeft;
      relativeY = event.clientY - containerRect.top + scrollContainer.scrollTop;
    }

    // 触发拖拽移动回调
    callbacks.onDragMove?.({
      transferData: dragTransferData.value,
      x: event.clientX,
      y: event.clientY,
      startX: startPosition.value.x,
      startY: startPosition.value.y,
      deltaX: event.clientX - startPosition.value.x,
      deltaY: event.clientY - startPosition.value.y,
      relativeX,
      relativeY,
    });
  };

  // 鼠标释放结束拖拽
  const handleMouseUp = (event: MouseEvent) => {
    if (!isDragging.value || !dragTransferData.value) return;

    // 触发拖拽结束回调
    callbacks.onDragEnd?.({
      transferData: dragTransferData.value,
      x: event.clientX,
      y: event.clientY,
      startX: startPosition.value.x,
      startY: startPosition.value.y,
      deltaX: event.clientX - startPosition.value.x,
      deltaY: event.clientY - startPosition.value.y,
    });

    // 清理状态
    isDragging.value = false;
    dragTransferData.value = null;

    // 移除全局事件监听
    document.removeEventListener("mousemove", handleMouseMove);
    document.removeEventListener("mouseup", handleMouseUp);
  };

  // 组件卸载时清理事件监听
  onUnmounted(() => {
    scrollContainer = null;
    document.removeEventListener("mousemove", handleMouseMove);
    document.removeEventListener("mouseup", handleMouseUp);
  });

  return {
    isDragging,
    dragTransferData,
    handleMouseDown,
  };
}
