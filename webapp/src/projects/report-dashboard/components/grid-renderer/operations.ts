import { cloneDeep } from "lodash-es";
import { customAlphabet } from "nanoid";

const nanoid = customAlphabet("1234567890abcdef", 10);

const STASH_KEY = "__copyItem";

export interface IGridRect {
  x: number;
  y: number;
  w: number;
  h: number;
}

/**
 * 网格设计器操作集合
 * 集中管理删除、复制、粘贴等操作
 */
export const useGridOperations = (layout, emit, callbacks?: any) => {
  /**
   * 删除指定ID的项目
   * @param id 要删除的项目ID
   */
  const deleteItem = (id) => {
    if (!id) return;
    callbacks?.onDelete(id);
    layout.value = layout.value.filter((i) => i.i !== id);
  };

  /**
   * 复制指定ID的项目到剪贴板
   * @param id 要复制的项目ID
   */
  const copyItem = (id) => {
    if (!id) return;
    const item = layout.value.find((i) => i.i === id);
    if (item) {
      localStorage.setItem(STASH_KEY, JSON.stringify(item));
    }
  };

  /**
   * 从剪贴板粘贴项目到指定ID项目附近
   * @param id 目标位置项目ID
   */
  const pasteItem = (id, offsetX = 0, offsetY = 0) => {
    const copyData = localStorage.getItem(STASH_KEY);
    if (!copyData) return;

    const nearItem = layout.value.find((i) => i.i === id);
    if (!nearItem) return;

    const r = JSON.parse(copyData);
    const newItem = {
      ...r,
      i: nanoid(),
      x: nearItem.x + offsetX,
      y: nearItem.y + offsetY,
    };
    adjustZIndexIfNeed(newItem);
    layout.value.unshift(newItem);
  };

  const addItem = (componentType, defaultConfig: IGridRect, title: string, defaultOptions = {}) => {
    const newItem: any = {
      show: true,
      i: nanoid(),
      config: {
        title: title,
        componentType,
        ...cloneDeep(defaultOptions || {}),
      },
    };
    Object.assign(newItem, { y: 100 }, defaultConfig);
    adjustZIndexIfNeed(newItem);
    layout.value.unshift(newItem);
    return newItem;
  };

  const updateItem = (id, config) => {
    const t = layout.value.find((i) => i.i === id);
    if (!t) return;
    Object.assign(t, config);
  };

  // 大屏新增节点：保持其层级在最顶层
  const adjustZIndexIfNeed = (o) => {
    if (callbacks?.enableZOnAdd) {
      const maxZ = Math.max(...layout.value.map((i) => i.z || 0), 0);
      o.z = maxZ + 1;
    }
  };

  /**
   * 微调元素位置
   * @param id 元素ID
   * @param direction 方向：up, down, left, right
   * @param step 移动步长，默认1px
   */
  const adjustPosition = (id, direction, step = 1) => {
    const item = layout.value.find((i) => i.i === id);
    if (!item) return;

    const newPosition = { ...item };

    switch (direction) {
      case "up":
        newPosition.y = Math.max(0, item.y - step);
        break;
      case "down":
        newPosition.y = item.y + step;
        break;
      case "left":
        newPosition.x = Math.max(0, item.x - step);
        break;
      case "right":
        newPosition.x = item.x + step;
        break;
    }

    updateItem(id, { x: newPosition.x, y: newPosition.y });
  };

  /**
   * 处理命令（快捷键或菜单命令）
   * @param cmd 命令名称
   * @param id 操作的项目ID
   */
  const handleCommand = (cmd, id) => {
    if (!id) return;

    if (cmd === "backspace" || cmd === "delete") {
      deleteItem(id);
    } else if (cmd === "ctrl+c,cmd+c") {
      copyItem(id);
    } else if (cmd === "ctrl+v,cmd+v") {
      pasteItem(id);
    } else if (cmd === "copy") {
      copyItem(id);
      pasteItem(id);
    } else if (["up", "down", "left", "right"].includes(cmd)) {
      callbacks?.onMove(id, cmd);
    }
  };

  const adjustSize = (id, position = {}) => {
    const t = layout.value.find((i) => i.i === id);
    if (!t || t._d) {
      console.debug("存在 _d 用户自定义缩放标识，不再自动调整大小");
      return;
    }
    updateItem(id, position);
    callbacks?.onAdjustSize?.();
  };

  return {
    deleteItem,
    copyItem,
    pasteItem,
    addItem,
    updateItem,
    adjustSize,
    handleCommand,
    adjustPosition,
  };
};
