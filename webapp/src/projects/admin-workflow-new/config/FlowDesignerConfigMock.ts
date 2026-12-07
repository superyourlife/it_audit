import { Config } from "./FlowDesignerConfig";
import { h } from "vue";
import CallbackApiForm from "./slots/CallbackApiForm";
export const useFlowDesignerConfig = () => {
  const CONFIG = {
    global: {
      bizProcessStartCallback: {
        extendTypes: [
          {
            label: "Api",
            value: "api",
          },
        ],
        extendModel: {
          api: {
            api: "",
            apiParam: {},
          },
        },
        getDisplayText: function (type, model) {
          return `${type}-${JSON.stringify(model.api)}-${JSON.stringify(model.apiParam)}`;
        },
        extendForm: (callbackType) => h(CallbackApiForm, { callbackType }),
      },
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
