import { RedoCommandId, UndoCommandId } from "@univerjs/core";
export function useListener(univerAPI, callback) {
  let disposable: any = null;

  onMounted(() => {
    disposable = univerAPI.onCommandExecuted((command) => {
      if (command.id == UndoCommandId || command.id == RedoCommandId) {
        // 撤销重做，重新初始化
        callback?.();
      }
    });
  });

  onUnmounted(() => {
    disposable?.dispose();
  });
}
