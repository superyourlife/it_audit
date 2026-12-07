import { onBeforeUnmount } from "vue";
import mittLib from "mitt";

export const EVENT_SEARCH = "EVENT_SEARCH" as const;
export const FORCE_RENDER = "FORCE_RENDER" as const;
export const UPDATE_CHART = "UPDATE_CHART" as const;
export const REFRESH_CHART = "REFRESH_CHART" as const;

export type SearchEvent = { type: typeof EVENT_SEARCH; data: unknown };
export type ForceRenderEvent = { type: typeof FORCE_RENDER; data?: unknown };
export type UpdateChartEvent = { type: typeof UPDATE_CHART; data?: unknown };
export type RefreshChartEvent = { type: typeof REFRESH_CHART; data?: unknown };

export type BiEventPayload = SearchEvent | ForceRenderEvent | UpdateChartEvent | RefreshChartEvent;

export type BiEventHandlers = {
  handleSearch?: (data: SearchEvent["data"]) => void | Promise<void>;
  forceRender?: (data: ForceRenderEvent["data"]) => void;
  updateChart?: (data: UpdateChartEvent["data"]) => void;
  refreshChart?: (data: RefreshChartEvent["data"]) => void;
};

// 事件通道：以组件/页面id作为 eventName，payload 内部再细分 type
export const mitt = mittLib<Record<string, BiEventPayload>>();

export const emitSearch = (target: string, data: SearchEvent["data"]) =>
  mitt.emit(target, { type: EVENT_SEARCH, data });

export const emitForceRender = (target: string) => {
  // TODO: setting设置了300ms debounce，所以这里需要一个更久的延迟
  setTimeout(() => {
    mitt.emit(target, { type: FORCE_RENDER });
  }, 333);
};

export const emitUpdateChart = (target: string) => mitt.emit(target, { type: UPDATE_CHART });

export const emitRefreshChart = (target: string) => mitt.emit(target, { type: REFRESH_CHART });

export const useEvents = (id: string, handlers?: BiEventHandlers) => {
  const handleEvent = (event: BiEventPayload) => {
    switch (event.type) {
      case EVENT_SEARCH:
        handlers?.handleSearch?.(event.data);
        break;
      case FORCE_RENDER:
        handlers?.forceRender?.(event.data);
        break;
      case UPDATE_CHART:
        handlers?.updateChart?.(event.data);
        break;
      case REFRESH_CHART:
        handlers?.refreshChart?.(event.data);
        break;
    }
  };

  mitt.on(id, handleEvent);

  onBeforeUnmount(() => {
    mitt.off(id, handleEvent);
  });
};
