import { onBeforeRouteLeave, onBeforeRouteUpdate } from "vue-router";

export function useAutosave(saveFunction) {
  const task = async () => {
    try {
      await saveFunction?.();
    } catch (e) {
      // ignore
    }
  };
  onBeforeRouteLeave(() => {
    task();
  });

  onBeforeRouteUpdate(async (to, from, next) => {
    await task();
    next();
  });
}
