import { ref } from "vue";

// rowHeight * h + (h - 1) * margin = px
export function pxToH(px, rowHeight = 30, marginY = 10) {
  return Math.ceil((px + marginY) / (rowHeight + marginY));
}

export function useDragAndDrop({ layout, updateItem, addItem }: any) {
  const dragItem = ref<any>({});
  const gridLayout = ref<any>(null);
  const gridWrapperRef = ref<any>(null);
  const gridWrapperRect = ref<any>(null);
  const COL_NUM = 12;

  const isMouseInGrid = (data) => {
    if (!gridWrapperRef.value || !gridWrapperRect.value) return { inGrid: false, parentRect: null };
    const parentRect = gridWrapperRect.value;
    return {
      parentRect,
      // data.y超过parentRect.bottom也视作在范围内
      // && data.y < parentRect.bottom,
      inGrid: data.x > parentRect.left && data.x < parentRect.right && data.y > parentRect.top,
    };
  };

  const handleComponentDragStart = (data: any) => {
    document.documentElement.style.cursor = "grab";
    dragItem.value = {
      x: 0,
      y: 0,
      w: data.transferData.rect?.w || 4,
      h: data.transferData.rect?.h || 6,
      componentType: data.transferData.value,
      chartName: data.transferData.label,
      defaultConfig: data.transferData.defaultConfig,
    };
    if (gridWrapperRef.value) {
      gridWrapperRect.value = gridWrapperRef.value.getBoundingClientRect();
    }
  };

  const handleComponentDragMove = (data: any) => {
    document.documentElement.style.cursor = "grabbing";
    const { parentRect } = isMouseInGrid(data);
    // 计算网格位置
    const relativeX = data.x - parentRect.left;
    // 优先使用relativeY坐标（考虑了滚动偏移），如果不存在则使用原来的计算方式
    const relativeY =
      data.relativeY !== undefined ? data.relativeY - parentRect.top : data.y - parentRect.top;

    const colWidth = parentRect.width / COL_NUM;
    const newX = Math.max(
      0,
      Math.min(Math.floor(relativeX / colWidth), COL_NUM - dragItem.value.w),
    );
    const newY = pxToH(relativeY);
    // 只有当位置真正改变时才更新
    if (dragItem.value.x !== newX || dragItem.value.y !== newY) {
      dragItem.value.x = newX;
      dragItem.value.y = newY;
      // 直接修改drop元素的位置和显示状态
      updateItem("drop", {
        x: newX,
        // y: newY,
        w: dragItem.value.w,
        h: dragItem.value.h,
        show: true,
      });
    }
    gridLayout.value.dragEvent("dragstart", "drop", newX, newY, dragItem.value.h, dragItem.value.w);
  };

  const handleComponentDragEnd = (data: any) => {
    document.documentElement.style.cursor = "";
    const drop = { ...layout.value.find((i) => i.i === "drop") };
    updateItem("drop", {
      x: 0,
      y: 0,
      w: 0,
      h: 0,
      show: false,
    });
    gridLayout.value.dragEvent("dragend", "drop", 0, 0, 0, 0);
    if (isMouseInGrid(data).inGrid) {
      // 添加新组件，使用拖拽位置
      // 备注：GridLayout组件内部实现：当存在相同y值的元素时，x值较小的元素会先被渲染，x较大的元素会后被渲染，导致Y值再次更新，拖动没有在指定的位置上
      addItem(
        dragItem.value.componentType,
        {
          x: drop.x,
          y: drop.y,
          h: dragItem.value?.h || 6,
          w: dragItem.value?.w || 4,
        },
        dragItem.value.chartName,
        dragItem.value.defaultConfig,
      );
    }
    dragItem.value = {};
    gridWrapperRect.value = null;
  };

  return {
    gridLayout,
    gridWrapperRef,
    handleComponentDragStart,
    handleComponentDragMove,
    handleComponentDragEnd,
  };
}
