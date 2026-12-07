import { onBeforeUnmount } from "vue";
import hotkeys from "hotkeys-js";

/**
 * 绑定快捷键到命令处理函数
 * @param handleCommand 命令处理函数
 */
export const useHotKeys = (handleCommand) => {
  // 定义快捷键列表，包含原有快捷键和新增的方向键
  const keys = ["backspace", "ctrl+c,cmd+c", "ctrl+v,cmd+v", "up", "down", "left", "right"];

  // 绑定快捷键
  keys.forEach((key) => hotkeys(key, () => handleCommand(key)));

  // 组件卸载前解绑快捷键
  onBeforeUnmount(() => {
    keys.forEach((key) => hotkeys.unbind(key));
  });
};
