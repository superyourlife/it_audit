import { inject, watch, reactive, getCurrentInstance } from "vue";
import { cloneDeep } from "lodash-es";
import { findNodeByKey, getValueByPath, setValueByPath } from "./utils";

export const useLinkage = (props) => {
  const { $http } = getCurrentInstance()?.proxy;

  const linkageRules = Array.isArray(props.linkageRules) ? props.linkageRules : [];

  const formState = reactive({
    visible: {},
    required: {},
    disabled: {},
  });

  const ctx = inject("$LC_CTX_KEY$");

  // 使用缓存来存储中间结果，避免重复计算
  const criteriaCache = new Map();
  const fetchCache = new Map();
  const changeCache = new Map();
  const changedFields = new Set();
  let lastModel = cloneDeep(props.model);

  // 分类联动规则
  const fieldToRulesMap = new Map();
  linkageRules.forEach((rule) => {
    const { criteria } = rule;
    const fields = extractFieldsFromCriteria(criteria);
    fields.forEach((field) => {
      if (!fieldToRulesMap.has(field)) {
        fieldToRulesMap.set(field, []);
      }
      fieldToRulesMap.get(field).push(rule);
    });
  });

  function extractFieldsFromCriteria(criteria) {
    const fields = new Set();
    if (criteria.logic) {
      criteria.conditions.forEach((subCondition) => {
        extractFieldsFromCriteria(subCondition).forEach((field) => fields.add(field));
      });
    } else {
      fields.add(criteria.field);
    }
    return fields;
  }

  // 监听表单数据的变化，并应用联动规则
  watch(
    () => props?.model,
    (newVal) => {
      fieldToRulesMap.keys().forEach((key) => {
        const newValue = getValueByPath(newVal, key);
        const oldValue = getValueByPath(lastModel, key);
        if (newValue !== oldValue) {
          handleFieldChange(key);
        }
      });
      lastModel = cloneDeep(newVal);
      processChangedFields();
    },
    { deep: true },
  );

  // 初始化时手动调用一次 applyLinkageRules
  applyLinkageRules(new Set(Object.keys(props.model)));

  function handleFieldChange(field) {
    changedFields.add(field);
    // 清除缓存以确保变化被处理
    criteriaCache.clear();
    fetchCache.clear();
    changeCache.set(field, true);
  }

  function processChangedFields() {
    if (changedFields.size > 0) {
      applyLinkageRules(changedFields);
      changedFields.clear();
    }
  }

  function applyLinkageRules(fields) {
    const rulesToApply = new Set();
    fields.forEach((field) => {
      if (fieldToRulesMap.has(field)) {
        fieldToRulesMap.get(field).forEach((rule) => rulesToApply.add(rule));
      }
    });

    rulesToApply.forEach((rule) => {
      const { criteria, actions } = rule;
      const criteriaResult = evaluateCriteria(criteria, props.model, criteriaCache);
      actions.forEach((action) => {
        applyAction(action, props.model, formState, criteriaResult);
      });
    });
  }

  async function applyAction(action, formData, formState, criteriaResult) {
    const { field, actionType, value, options, apiInfo, sourceType, component, prop } = action;

    switch (actionType) {
      case "set":
        if (criteriaResult) {
          // 支持模板字符串，将 value 中的 ${field} 替换为 formData 中的对应值
          const resolvedValue = value.replace(/\${([\w.]+)}/g, (match, p1) => getValueByPath(formData, p1));
          setValueByPath(formData, field, resolvedValue);
        }
        break;
      case "show":
        formState.visible[field] = criteriaResult;
        break;
      case "hide":
        formState.visible[field] = !criteriaResult;
        break;
      case "enable":
        formState.disabled[field] = !criteriaResult;
        break;
      case "disable":
        formState.disabled[field] = criteriaResult;
        break;
      case "updateOptions":
        if (criteriaResult) {
          setValueByPath(formState, `${field}.options`, options);
        }
        break;
      case "required":
        console.log("required", criteriaResult, field);
        formState.required[field] = criteriaResult;
        break;
      case "notRequired":
        formState.required[field] = !criteriaResult;
      case "fetch":
        if (criteriaResult && apiInfo) {
          const { url, method, params, mapping, transform } = apiInfo;
          const cacheKey = JSON.stringify({ url, method, params });

          // 检查是否已经执行过相同的 fetch 操作
          if (!fetchCache.has(cacheKey)) {
            fetchAndTransformData(url, method, params, formData, mapping, transform)
              .then(() => {
                fetchCache.set(cacheKey, true);
              })
              .catch(() => {
                fetchCache.delete(cacheKey);
              });
          }
        }
        break;
      case "updateState":
        if (criteriaResult) {
          if (sourceType === "api" && apiInfo) {
            const { url, method, params } = apiInfo;
            const resolvedParams = resolveParams(params, formData);
            const cacheKey = JSON.stringify({ url, method, params: resolvedParams });

            // 检查是否已经执行过相同的 fetch 操作
            if (!fetchCache.has(cacheKey)) {
              const { data } = await $http.post(url, resolvedParams);
              setValueByPath(ctx.state, field, data);
              fetchCache.set(cacheKey, true);
            }
          } else {
            setValueByPath(ctx.state, field, value);
          }
        }
        break;
      case "setComponentProps":
        if (criteriaResult) {
          const node = findNodeByKey(ctx.__schema.children, component);
          if (node) {
            const data = value.map(item => {
              return getValueByPath(formData, item);
            })
            setValueByPath(node.props, prop, data);
          }
        }
        break;
      default:
        break;
    }
  }

  async function fetchAndTransformData(url, method, params, formData, mapping, globalTransform) {
    try {
      const resolvedParams = resolveParams(params, formData);
      let { data } = await $http.post(url, resolvedParams);

      // 应用全局转换函数
      if (globalTransform) {
        data = globalTransform(data);
      }
      console.log(mapping);
      mapping.forEach(({ formField, apiField, transform }) => {
        const value = getValueByPath(data, apiField);
        setValueByPath(formData, formField, transform ? transform(data) : value)
      });
    } catch (error) {
      console.error("Failed to fetch data:", error);
    }
  }

  function resolveParams(params, formData) {
    const resolvedParams = {};
    for (const key in params) {
      if (params[key].startsWith("{") && params[key].endsWith("}")) {
        const field = params[key].slice(1, -1);
        resolvedParams[key] = getValueByPath(formData, field);
      } else {
        resolvedParams[key] = params[key];
      }
    }
    return resolvedParams;
  }

  function evaluateCriteria(criteria, formData, cache) {
    if (cache.has(criteria)) {
      return cache.get(criteria);
    }

    let result;
    if (criteria.logic) {
      const logic = criteria.logic;
      const subConditions = criteria.conditions;
      if (logic === "and" || logic === "&&") {
        result = subConditions.every((subCondition) =>
          evaluateCriteria(subCondition, formData, cache),
        );
      } else if (logic === "or" || logic === "||") {
        result = subConditions.some((subCondition) =>
          evaluateCriteria(subCondition, formData, cache),
        );
      }
    } else {
      result = evaluateCondition(criteria, formData);
    }

    cache.set(criteria, result);
    return result;
  }

  function evaluateCondition(condition, formData) {
    const { field, operator, value } = condition;
    const fieldValue = getValueByPath(formData, field);
    switch (operator) {
      case "===":
        return fieldValue === value;
      case "!==":
        return fieldValue !== value;
      case "==":
        return fieldValue == value;
      case "!=":
        return fieldValue != value;
      case ">":
        return fieldValue > value;
      case "<":
        return fieldValue < value;
      case ">=":
        return fieldValue >= value;
      case "<=":
        return fieldValue <= value;
      case "isEmpty":
        return !fieldValue;
      case "isNotEmpty":
        return !!fieldValue;
      case "includes":
        return Array.isArray(fieldValue) && fieldValue.includes(value);
      case "excludes":
        return Array.isArray(fieldValue) && !fieldValue.includes(value);
      case "changed":
        return changeCache.has(field);
      default:
        return false;
    }
  }

  return {
    formState,
  };
};

export const useFormItemState = (props) => {
  const formState = inject("FORM_STATE");

  const isDisabled = computed(() => {
    if (!formState || !formState.disabled?.hasOwnProperty(props.prop)) return props.disabled;
    return formState.disabled[props.prop];
  });

  const isVisible = computed(() => {
    if (!formState || !formState.visible?.hasOwnProperty(props.prop)) return props.disabled;
    return formState.visible[props.prop];
  });

  const isRequired = computed(() => {
    if (!formState || !formState.required?.hasOwnProperty(props.prop)) return props.required;
    return formState.required[props.prop];
  });

  return {
    isDisabled,
    isVisible,
    isRequired,
  };
};


export const useFormState = () => {
  const formState = inject("FORM_STATE");
  return {
    formState,
  }
}
