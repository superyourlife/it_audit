import { defineComponent, ref } from "vue";
import { findNodeByProp } from "./utils";
import { NodeTypes, LogicGroupTypes, OperatorTypes } from "./constants";
import "./index.scss";
import { isEmpty } from "lodash";
import { isArray, isObject } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";

let idIndex = 1;

const mapOperatorToType = {
  BETWEEN: OperatorTypes.BINARY,
  NOT_BETWEEN: OperatorTypes.BINARY,
  IS_EMPTY: OperatorTypes.NONE,
  IS_NOT_EMPTY: OperatorTypes.NONE,
  IS_NULL: OperatorTypes.NONE,
  IS_NOT_NULL: OperatorTypes.NONE,
};

export const transToBackendShape = (node, params = [] as any[]) => {
  const _shapeValue = (value) => {
    const allParamNames = params.map((i) => i.paramName);

    let processedValue = value;
    // 处理字符串和数字的逻辑
    if (typeof value === "string") {
      // 使用正则匹配各种引号（半角双引号、半角单引号、全角双引号、全角单引号）
      const quotedStringRegex = /^(["'""''「」『』])(.*)\1$/;
      const match = value.match(quotedStringRegex);

      if (match) {
        // 被引号包裹，去掉引号作为字符串处理
        processedValue = match[2];
      } else {
        // 没有引号，尝试转换为数字
        const numValue = Number(value);
        if (!isNaN(numValue) && isFinite(numValue)) {
          processedValue = numValue;
        }
      }
    }

    // 检查是否为参数类型
    if (allParamNames.includes(value)) {
      return { type: "PARAM", processedValue };
    }

    return { type: "LITERAL", value: processedValue };
  };

  if (!node) return;

  if (node.type === NodeTypes.LOGIC_GROUP) {
    const group = {
      condition: node.condition,
      not: node.not,
      rules: [] as any[],
    };
    for (let i = 0; i < node.children.length; i++) {
      const child = transToBackendShape(node.children[i], params);
      group.rules.push(child);
    }
    return group;
  } else if (node.type === NodeTypes.CONDITION) {
    const { field, operator, operatorType, value1, value2 } = node;

    let value;
    if (operatorType === OperatorTypes.NONE) {
      value = null;
    } else if (operatorType === OperatorTypes.UNARY) {
      value = _shapeValue(value1);
    } else {
      value = [value1, value2].map(_shapeValue);
    }
    return {
      field,
      operator,
      value: value,
    };
  }
};

export const transToFrontendShape = (node) => {
  if (!node) return;
  const isLogicGroup = !!node.rules;

  if (isLogicGroup) {
    const group = {
      id: idIndex++,
      type: NodeTypes.LOGIC_GROUP,
      not: node.not,
      condition: node.condition,
      children: [] as any[],
    };
    for (let i = 0; i < node.rules.length; i++) {
      const child = transToFrontendShape(node.rules[i]);
      group.children.push(child);
    }
    return group;
  } else {
    const condition = {
      id: idIndex++,
      type: NodeTypes.CONDITION,
      field: node.field,
      operator: node.operator,
      operatorType: mapOperatorToType[node.operator] ?? OperatorTypes.UNARY,
      value1: "",
      value2: "",
    };

    if (isArray(node.value)) {
      condition.value1 = node.value[0]?.value;
      condition.value2 = node.value[1]?.value;
    } else if (isObject(node.value)) {
      condition.value1 = node.value.value;
    }

    return condition;
  }
};

export default defineComponent({
  name: "ConditionQuery",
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
    draggable: {
      type: Boolean,
      default: true,
    },
    modelValue: {
      type: Array,
      default: () => [] as any[],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const treeRef = ref();
    const params: any = inject("PARAMS");
    const DICTS: any = inject("DICTS");

    const treeData = computed({
      get() {
        return props.modelValue as any[];
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const init = () => {
      const DUMMY_ROOT = {
        id: 0,
        isRoot: true,
        type: NodeTypes.LOGIC_GROUP,
        not: false,
        condition: LogicGroupTypes.AND,
        children: [],
      };

      if (isEmpty(treeData.value)) {
        treeData.value = [DUMMY_ROOT];
      } else {
        treeData.value[0].isRoot = true;
      }
    };

    const operatorChange = (value, data) => {
      const operatorType = mapOperatorToType[value];

      if (operatorType == undefined) {
        data.operatorType = OperatorTypes.UNARY;
      } else {
        data.operatorType = operatorType;
      }
    };

    const handleAdd = (type: NodeTypes, data, node) => {
      let newNode;

      if (type === NodeTypes.LOGIC_GROUP) {
        newNode = {
          id: idIndex++,
          type: type,
          not: false,
          condition: LogicGroupTypes.AND,
        };
      } else {
        newNode = {
          id: idIndex++,
          type: type,
          field: "",
          operator: "",
          operatorType: OperatorTypes.NONE,
          value1: "",
          value2: "",
        };
      }
      if (!data.children) {
        data["children"] = [];
      }
      data.children.push(newNode);
    };

    const handleDelete = (data) => {
      treeRef.value?.remove(data);
    };

    const allowDrop = (_, dropNode, type) => {
      if (type === "inner") {
        return dropNode.data.type === NodeTypes.LOGIC_GROUP;
      } else if (type === "prev" || type === "next") {
        return !dropNode.data.isRoot;
      }
      return true;
    };

    const reset = () => {
      init();
    };

    const getQuery = () => {
      return transToBackendShape((treeData.value as any)[0]);
    };

    watch(
      () => treeData.value,
      () => {
        init();
      },
      {
        immediate: true,
      }
    );

    expose({
      reset,
      getQuery,
    });

    const renderContent = (h, { data, node }) => {
      const isRoot = !!data.isRoot;
      const isGroup = data.type === NodeTypes.LOGIC_GROUP;
      const isCondition = data.type === NodeTypes.CONDITION;
      const isUnary = isCondition && data.operatorType === OperatorTypes.UNARY;
      const isBinary = isCondition && data.operatorType === OperatorTypes.BINARY;

      return (
        <div class="custom-tree-node">
          <div class="filter">
            {isGroup && (
              <>
                <kui-checkbox-button
                  v-model={data.not}
                  label={true}
                  size="small"
                  class="not-checkbox"
                >
                  NOT
                </kui-checkbox-button>
                <kui-radio-group
                  v-model={data.condition}
                  size="small"
                >
                  <kui-radio-button
                    label="AND"
                    value="AND"
                  ></kui-radio-button>
                  <kui-radio-button
                    label="OR"
                    value="OR"
                  ></kui-radio-button>
                </kui-radio-group>
              </>
            )}

            {isCondition && (
              <>
                <kui-tree-select
                  v-model={data.field}
                  placeholder="---"
                  data={props.fields}
                  labelKey={props.labelKey}
                  valueKey={props.valueKey}
                  width={200}
                ></kui-tree-select>
                <kui-select
                  v-model={data.operator}
                  placeholder="---"
                  options={DICTS.value?.["FIELD_OPERATOR"] || []}
                  class="gap operator"
                  width={100}
                  onChange={(value) => operatorChange(value, data)}
                ></kui-select>
                {}
              </>
            )}

            {(isUnary || isBinary) && renderOperatorValue(data, "value1")}
            {isBinary && renderOperatorValue(data, "value2")}
          </div>
          <div>
            <kui-button-group>
              {isGroup && (
                <kui-button
                  icon="kui-icon-plus"
                  type="default"
                  size="small"
                  onClick={() => handleAdd(NodeTypes.LOGIC_GROUP, data, node)}
                >
                  {t("reportSubject.conditionQuery.addGroup")}
                </kui-button>
              )}

              {isGroup && (
                <kui-button
                  icon="kui-icon-plus"
                  type="primary"
                  size="small"
                  onClick={() => handleAdd(NodeTypes.CONDITION, data, "single")}
                >
                  {t("reportSubject.conditionQuery.addCondition")}
                </kui-button>
              )}
              {!isRoot && (
                <kui-button
                  icon="kui-icon-delete"
                  type="danger"
                  size="small"
                  onClick={() => handleDelete(data)}
                ></kui-button>
              )}
            </kui-button-group>
          </div>
        </div>
      );
    };

    const renderOperatorValue = (data, valueKey) => {
      const field: any = findNodeByProp(props.fields, props.valueKey, data.field);

      if (field) {
        let component = "kui-autocomplete";
        let moldProps = {
          "label-key": "paramName",
          "value-key": "paramName",
          placeholder: t("reportSubject.conditionQuery.systemValuePlaceholder"),
          "fetch-suggestions": (queryString: string, cb: any) => {
            if (!queryString) return cb(params.value || []);
            const results = (params.value || []).filter((i) => i.paramName === queryString);
            cb(results);
          },
          clearable: true,
          width: 200,
        };

        return (
          <kui-prop
            tag={component}
            v-model={data[valueKey]}
            class="operator-value"
            prop={{ ...moldProps }}
          />
        );
      }
    };

    return () => {
      return (
        <kui-tree
          ref={treeRef}
          class="condition-query"
          data={treeData.value}
          nodeKey="id"
          default-expand-all
          expand-on-click-node={false}
          draggable={props.draggable}
          allow-drop={allowDrop}
          renderContent={renderContent}
        />
      );
    };
  },
});
