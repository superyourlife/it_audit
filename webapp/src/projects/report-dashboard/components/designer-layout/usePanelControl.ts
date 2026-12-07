import { computed, ref, Ref, ComputedRef } from "vue";

/**
 * 面板配置项接口
 */
export interface PanelItem {
  /** 面板标签 */
  label: string;
  /** 面板值/标识符 */
  value: string;
  /** 面板分组 */
  group?: string;
  /** 是否禁用 */
  disabled?: boolean;
  /** 子标题渲染函数 */
  subTitle?: () => any;
  /** 是否为左侧面板 */
  left?: boolean;
  /** 是否隐藏按钮 */
  hideBtn?: boolean;
  /** 是否隐藏头部 */
  hideHeader?: boolean;
  /** 面板宽度 */
  width?: number;
}

/**
 * 面板控制状态接口
 */
export interface PanelControlState {
  [key: string]: boolean;
}

/**
 * usePanelControl Hook 返回值接口
 */
export interface UsePanelControlReturn {
  /** 面板控制状态 */
  panelsControl: Ref<PanelControlState>;
  /** 面板配置列表 */
  panels: ComputedRef<PanelItem[]>;
  /** 切换面板显示状态的方法 */
  handleTogglePanel: (key: string, nextState: boolean) => void;
}

/**
 * 面板控制 Hook
 * 用于管理设计器右侧面板的显示/隐藏状态
 *
 * @param panelItems - 面板配置项数组
 * @param initialState - 初始面板状态
 * @returns 面板控制相关的状态和方法
 */
export function usePanelControl(
  panelItems: () => PanelItem[],
  initialState: PanelControlState = {},
): UsePanelControlReturn {
  /**
   * 面板控制状态
   * 记录每个面板的显示/隐藏状态
   */
  const panelsControl = ref<PanelControlState>({
    ...initialState,
  });

  /**
   * 面板配置列表
   * 过滤掉值为 false 的面板项
   */
  const panels = computed(() => {
    return panelItems().filter(Boolean);
  });

  /**
   * 切换面板显示状态
   * 确保同一分组下的面板不会同时打开
   *
   * @param key - 面板标识符
   * @param nextState - 下一个状态（true: 显示, false: 隐藏）
   */
  const handleTogglePanel = (key: string, nextState: boolean) => {
    panelsControl.value[key] = nextState;

    // 保证同一分组下的面板不会同时打开
    if (nextState) {
      const group = panels.value.find((i) => i.value === key)?.group;
      if (group) {
        panels.value
          .filter((i) => i.group === group && i.value !== key)
          .forEach((item) => {
            panelsControl.value[item.value] = false;
          });
      }
    }
  };

  return {
    panelsControl,
    panels,
    handleTogglePanel,
  };
}
