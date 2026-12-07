import { ElMessage } from "element-plus";
import { defineComponent, reactive, ref } from "vue";
import "./index.scss";
import { operatorOptions, translateRules as trans } from "./utils/queryBuilder";
import { isArray } from "lodash-es";
import { getNodeByProp } from "./utils/tree";
import { useSysOptions } from "../../hooks/useSysFields";

export default defineComponent({
  name: "QueryBuilder",
  props: {
    fields: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    maxDepth: {
      type: Number,
      default: () => 3,
    },
    draggable: {
      type: Boolean,
      default: () => true,
    },
  },
  setup(props, { expose }) {
    let index = 1;
    const treeRef = ref();
    const { sysOptions } = useSysOptions();

    const operatorValues = {
      between: 2,
      not_between: 2,
      is_empty: 0,
      is_not_empty: 0,
      is_null: 0,
      is_not_null: 0,
    };

    const state = reactive({
      treeData: [
        {
          id: 0,
          depth: 1,
          label: "root group",
          type: "root-group",
          not: false,
          condition: "AND",
          children: [],
        },
      ],
    });

    const allowDrop = (draggingNode, dropNode, type) => {
      if (type === "inner") {
        if (dropNode.data.depth >= props.maxDepth && draggingNode.data.type === "group") {
          return false;
        }
        return dropNode.data.type === "root-group" || dropNode.data.type === "group";
      } else if (type === "prev" || type === "next") {
        return dropNode.data.type !== "root-group";
      }
      return true;
    };

    const nodeDrop = (draggingNode, dropNode, type) => {
      if (type === "inner") {
        draggingNode.data.depth = dropNode.data.depth + 1;
      } else {
        draggingNode.data.depth = dropNode.data.depth;
      }
    };

    const operatorChange = (value, data) => {
      const values = operatorValues[value];
      if (values === undefined) {
        data.values = 1;
      } else {
        data.values = values;
      }
    };

    // 系统变量建议搜索
    const fetchSystemSuggest = (queryString: string, cb: any) => {
      cb(
        sysOptions.value.filter((item: any) => {
          if (queryString && queryString !== "null") {
            return item.value.indexOf(queryString) !== -1 || item.label.indexOf(queryString) !== -1;
          }
          return item;
        }),
      );
    };

    const throwMaxDepthError = () => {
      const msg = `分组允许的最大深度不能超过${props.maxDepth}`;
      ElMessage({ message: msg, type: "warning" });
      throw msg;
    };

    const handleAdd = (data, type) => {
      if (data.type === "group" || data.type === "root-group") {
        let newNode;
        const depth = data.depth + 1;
        if (type === "group") {
          if (depth > props.maxDepth) {
            throwMaxDepthError();
          }
          newNode = { id: index, depth, type, not: false, condition: "AND" };
        } else {
          newNode = { id: index, depth, type, field: "", operator: "", value1: null, value2: null, values: 0 };
        }
        if (!data.children) {
          data["children"] = [];
        }
        data.children.push(newNode);
        index++;
      }
    };

    const handleDelete = (data) => {
      treeRef.value?.remove(data);
    };

    // 渲染输入组件
    const renderInputComp = (data: any, valueKey: string) => {
      const field: any = getNodeByProp(props.fields, props.valueKey, data.field);
      if (field) {
        let component = field.component || "input";
        let moldProps: any = { dict: field.dataDictCode };
        if (!component.startsWith("kui-")) {
          component = "kui-" + component;
        }
        if (component === "kui-input") {
          component = "kui-autocomplete";
          moldProps = {
            clearable: true,
            "default-first-option": true,
            placeholder: "请输入或选择系统值",
            "fetch-suggestions": fetchSystemSuggest,
            slots: {
              default({ item }: any) {
                return (
                  <div>
                    <span>
                      {item.label ? `${item.label}-` : ""}
                      {item.value}
                    </span>
                  </div>
                );
              },
            },
          };
        }
        return (
          <kui-prop
            tag={component}
            prop={{ modelValue: data[valueKey], ...moldProps }}
            class="gap"
            style={{ minWidth: "150px" }}
            onUpdate:modelValue={(val) => (data[valueKey] = val)}
          ></kui-prop>
        );
      }
    };

    const renderContent = (_h: any, { data }: any) => {
      return (
        <div class="custom-tree-node">
          <span class="filter">
            {(data.type === "root-group" || data.type === "group") && (
              <kui-checkbox-button v-model={data.not} label="NOT" style="margin-left: 10px">
                NOT
              </kui-checkbox-button>
            )}
            {(data.type === "root-group" || data.type === "group") && (
              <kui-radio-group v-model={data.condition}>
                <kui-radio-button label="AND" value="AND"></kui-radio-button>
                <kui-radio-button label="OR" value="OR"></kui-radio-button>
              </kui-radio-group>
            )}
            {data.type === "single" && (
              <kui-tree-select
                v-model={data.field}
                placeholder="---"
                data={props.fields}
                labelKey={props.labelKey}
                valueKey={props.valueKey}
                onChange={() => {
                  state.treeData = [...state.treeData];
                }}
              ></kui-tree-select>
            )}
            {data.type === "single" && (
              <kui-select
                v-model={data.operator}
                placeholder="---"
                options={operatorOptions}
                class="gap"
                onChange={(value: any) => operatorChange(value, data)}
              ></kui-select>
            )}
            {data.type === "single" && data.values > 0 && renderInputComp(data, "value1")}
            {data.type === "single" && data.values > 1 && renderInputComp(data, "value2")}
          </span>
          <span>
            <kui-button-group>
              {(data.type === "root-group" || data.type === "group") && data.depth < props.maxDepth && (
                <kui-button icon="kui-icon-plus" type="primary" onClick={() => handleAdd(data, "group")}>
                  添加分组
                </kui-button>
              )}
              {(data.type === "root-group" || data.type === "group") && (
                <kui-button icon="kui-icon-plus" type="primary" onClick={() => handleAdd(data, "single")}>
                  添加条件
                </kui-button>
              )}
              {(data.type === "group" || data.type === "single") && (
                <kui-button icon="kui-icon-delete" type="danger" onClick={() => handleDelete(data)}>
                  删除
                </kui-button>
              )}
            </kui-button-group>
          </span>
        </div>
      );
    };

    const reset = () => {
      state.treeData[0].children = [];
    };

    const resetIdAndDepth = (rules: any[], parentDepth: number) => {
      return rules.map((rule) => {
        index++;
        if (rule.condition) {
          return {
            ...rule,
            id: index + "",
            depth: parentDepth + 1,
            type: "group",
            children: resetIdAndDepth(rule.rules, parentDepth + 1),
          };
        } else {
          return {
            ...rule,
            id: index + "",
            depth: parentDepth + 1,
            values: rule.value === null ? 0 : isArray(rule.value) ? 2 : 1,
            value1: isArray(rule.value) ? rule.value[0] : rule.value,
            value2: isArray(rule.value) ? rule.value[1] : rule.value,
            type: "single",
          };
        }
      });
    };

    const setRules = (rules: any) => {
      const node = {
        id: 0,
        depth: 1,
        label: "root group",
        type: "root-group",
        not: rules?.not || false,
        condition: rules?.condition || "AND",
        children: resetIdAndDepth(rules?.rules || [], 1),
      };
      state.treeData = [node];
    };

    const getRules = () => {
      const rules: any = {};
      if (state.treeData[0].children && state.treeData[0].children.length > 0) {
        rules.condition = state.treeData[0].condition;
        rules.not = state.treeData[0].not;
        rules.rules = [];
        for (let i = 0; i < state.treeData[0].children.length; i++) {
          generateRules(rules, state.treeData[0].children[i]);
        }
      }
      return rules;
    };

    const generateRules = (parent: any, node: any) => {
      if (node.type === "root-group" || node.type === "group") {
        const group = { condition: node.condition, not: node.not, rules: [] };
        parent.rules.push(group);
        for (let i = 0; i < node.children.length; i++) {
          generateRules(group, node.children[i]);
        }
      } else {
        const { operator, values } = node;
        let value;
        if (values === 0) {
          value = null;
        } else if (values === 1) {
          value = node.value1;
        } else {
          value = [node.value1, node.value2];
        }
        parent.rules.push({ field: node.field, operator, value });
      }
    };

    const translateRules = () => {
      return trans(getRules(), props.fields, sysOptions.value);
    };

    expose({ reset, setRules, getRules, translateRules });

    return () => {
      const { draggable } = props;
      return (
        <kui-tree
          ref={treeRef}
          data={state.treeData}
          draggable={draggable}
          default-expand-all
          expand-on-click-node={false}
          nodeKey="id"
          allow-drop={allowDrop}
          onNodeDrop={nodeDrop}
          renderContent={renderContent}
          class="query-builder"
        ></kui-tree>
      );
    };
  },
});
