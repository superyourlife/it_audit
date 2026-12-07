function translateCondition(condition) {
  const { field, operator, value } = condition;
  switch (operator) {
    case "===":
      return `${field} === ${value}`;
    case "!==":
      return `${field} !== ${value}`;
    case "==":
      return `${field} == ${value}`;
    case "!=":
      return `${field} != ${value}`;
    case ">":
      return `${field} > ${value}`;
    case "<":
      return `${field} < ${value}`;
    case ">=":
      return `${field} >= ${value}`;
    case "<=":
      return `${field} <= ${value}`;
    case "contains":
      return `${field} 包含 ${value}`;
    case "notContains":
      return `${field} 不包含 ${value}`;
    case "isEmpty":
      return `${field} 为空`;
    case "isNotEmpty":
      return `${field} 不为空`;
    default:
      return `${field} ${operator} ${value}`;
  }
}

function translateCriteria(criteria) {
  if (criteria.logic) {
    const logic = criteria.logic === "&&" ? "并且" : "或者";
    const conditions = criteria.conditions.map(translateCriteria).join(` ${logic} `);
    return `(${conditions ?? ""})`;
  } else {
    return translateCondition(criteria);
  }
}

function translateAction(action) {
  const { field, actionType, value, options, component, prop } = action;
  switch (actionType) {
    case "set":
      return `设置 ${field} 为 ${value}`;
    case "show":
      return `显示 ${field}`;
    case "hide":
      return `隐藏 ${field}`;
    case "enable":
      return `启用 ${field}`;
    case "disable":
      return `禁用 ${field}`;
    case "updateOptions":
      return `更新 ${field} 的选项为 ${JSON.stringify(options)}`;
    case "required":
      return `设置 ${field} 为必填`;
    case "notRequired":
      return `设置 ${field} 为非必填`;
    case "setComponentProps":
      return `设置 ${component} 的 ${prop} 为 ${JSON.stringify(value)}`;
    default:
      return `${actionType} ${field}`;
  }
}

export function translateLinkageRules(rule) {
  const criteria = translateCriteria(rule.criteria);
  const actions = rule.actions.map(translateAction).join("\n    ");
  return `如果\n    ${criteria}\n那么\n    ${actions}`;
}
