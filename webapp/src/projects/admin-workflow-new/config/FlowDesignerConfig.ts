type BizCallback = {
  extendTypes: [];
  extendModel: Record<string, any>;
  getDisplayText: (model: Object) => string;
};
export type Config = {
  global: {
    bizProcessStartCallback: BizCallback;
  };
  manualNode: {
    assign_groups: {
      // 最近选择人的缓存前缀
      storageKey?: string;
      // 是否显示最近选择
      showLatest?: boolean;
      // 扩展tab
      extendTabs?: {
        // tab名称
        name: string;
        // tab id
        id: string;
        // tab图标
        itemIcon?: string;
        // 列表类型
        listType: "pageList" | "tree";
        // 是否自动查询数据
        remote?: boolean;
        // 自定义tab内容
        slot?: any;
      }[];
    };
    biz_node_run_callback: any;
  };
};

export const useFlowDesignerConfig = () => {
  const CONFIG = {
    global: {
      bizProcessStartCallback: {},
      bizProcessEndCallback: {},
      biz_node_run_callback: {},
      bizNodeRunDefaultCallback: {},
    },
    manualNode: {
      biz_node_run_callback: {},
    },
  } as unknown as Config;

  function getConfigByProp(prop: string) {
    if (!prop) {
      return CONFIG;
    }
    const propArr = prop.split(".");
    let propConfig = CONFIG;
    while (propArr.length) {
      if (!propConfig) {
        throw Error(`${prop} 的配置对象路径错误`);
      }
      propConfig = propConfig[propArr.shift()!];
    }
    return propConfig ?? {};
  }

  return { FLOW_DESIGNER_CONFIG: CONFIG, getConfigByProp };
};

export const bpmnShapeCompatibleData = {
  bounds: { lowerRight: { x: 0, y: 0 }, upperLeft: { x: 0, y: 0 } },
  childShapes: [],
  dockers: [
    { x: 0, y: 0 },
    { x: 0, y: 0 },
  ],
}