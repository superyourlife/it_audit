import { Swap } from "@szkingdom.koca/icons-vue";
import { querySysParamList } from "../apis";
import { ParamsType } from "../utils/param";
import ExpressionInput from "../components/expression-input";

export function useSysParams() {
  const sysParamList = ref([]);

  const initSysParamList = async () => {
    const { data } = await querySysParamList();
    sysParamList.value = data.map((item) => {
      return {
        ...item,
        code: `\$\$${item.paramName}`,
        name: item.description,
        leaf: true,
      };
    });
  };

  onMounted(() => {
    initSysParamList();
  });

  return {
    sysParamList,
  };
}
export function useItemRender() {
  const renderParamCon = (item, model, treeData?, loadTree?, scope?) => {
    if (item.bind) {
      return (
        <kui-tree-select
          size="small"
          data={treeData}
          v-model={model[item.prop]}
          node-key="code"
          value-key="code"
          lazy={!!loadTree}
          load={loadTree}
          clearable
          props={{
            label: "name",
            isLeaf: "leaf",
          }}
        ></kui-tree-select>
      );
    }
    switch (item.paramType) {
      case ParamsType.TEXT:
        return (
          <kui-input v-model={model[item.prop]} size="small" width="100%" clearable></kui-input>
        );
      case ParamsType.BOOLEAN:
        if (model[item.prop] == "") {
          model[item.prop] = false;
        }
        return <kui-switch v-model={model[item.prop]} size="small"></kui-switch>;
      case ParamsType.INTEGER:
        return (
          <kui-number
            v-model={model[item.prop]}
            step={1}
            step-strictly
            clearable
            controls-position="right"
            width="100%"
            size="small"
          />
        );
      case ParamsType.NUMBER:
        return (
          <kui-number
            v-model={model[item.prop]}
            controls-position="right"
            size="small"
            clearable
            width="100%"
          />
        );
      case ParamsType.DATE:
        return (
          <kui-date
            v-model={model[item.prop]}
            type="date"
            clearable
            format={item.format || "YYYY-MM-DD"}
            width="100%"
            size="small"
          />
        );
      case ParamsType.OBJECT:
        return (
          <kui-json-editor
            v-model={model[item.prop]}
            type="json"
            height="200"
            width="100%"
          ></kui-json-editor>
        );
      case ParamsType.ARRAY:
        return (
          <kui-json-editor
            v-model={model[item.prop]}
            type="json"
            height="100"
            width="100%"
          ></kui-json-editor>
        );
      case ParamsType.EXPR:
        return (
          <ExpressionInput
            v-model={model[item.prop]}
            showDataSubject={item.showDataSubject}
            scope={scope}
          ></ExpressionInput>
        );
      default:
        return <kui-input v-model={model[item.prop]} size="small" width="100%"></kui-input>;
    }
  };

  const renderItem = (item, model, treeData, configForm?, loadTree?) => {
    return (
      <div style="display:flex;align-items:center;justify-content:space-between;width:100%;">
        {renderParamCon(item, model, treeData, loadTree)}
        <kui-tooltip content="点击切换输入方式">
          <kui-icon
            onClick={() => {
              item.bind = !item.bind;
              model[item.prop] = "";
              configForm?.value.clearValidate();
            }}
            style={{ color: item.bind ? "#0066ff" : "", marginLeft: "12px", cursor: "pointer" }}
          >
            <Swap />
          </kui-icon>
        </kui-tooltip>
      </div>
    );
  };

  return {
    renderItem,
    renderParamCon,
  };
}
