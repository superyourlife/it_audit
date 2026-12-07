/*
 * @Author: luoguo
 * @Date: 2025-06-16 16:50:58
 * @LastEditTime: 2025-06-30 13:30:23
 * @LastEditors: luoguo
 * @Description:
 */
import { computed } from "vue";
import { useSelect } from "@szkingdom.koca/ui/es/components/select/src/useSelect";
import { isFunction, filter, indexOf } from "lodash-es";

export const useDict = (instance, props) => {
  const { getDictOptions } = useSelect(instance);

  const computedLabelKey = computed(() => {
    if (props.labelKey === "label" && props.dict) {
      return "dictItemName";
    } else {
      return props.labelKey || "label";
    }
  });

  const computedValueKey = computed(() => {
    if (props.valueKey === "value" && props.dict) {
      return "dictItem";
    } else {
      return props.valueKey || "value";
    }
  });

  const defaultOptions = computed(() => {
    return (optsFormat.value || []).length == 0 ? props.options : optsFormat.value;
  });

  const optsFormat = computed(() => {
    const $dict = instance?.appContext.config.globalProperties?.$dict;
    let options: Record<string, any>[] = [];
    if (props.dict && $dict) {
      options = getDictOptions(props.dict);
    } else if (Array.isArray(props.options)) {
      options = props.options;
    }
    if (props.useVirtual) {
      options = options.map((item) => {
        return {
          ...item,
          label: getLabel(item),
          value: item[computedValueKey.value],
        };
      });
    }
    return filterOptions(options);
  });

  // 过滤选项
  const filterOptions = (options: Record<string, any>[]) => {
    if (typeof props.loadFilter === "string") {
      const inverse = props.loadFilter.charAt(0) === "!";
      const filterArr = props.loadFilter.replace("!", "").split(/[,\\|]/);
      options = filter(options, (opt) => {
        return inverse
          ? indexOf(filterArr, opt[computedValueKey.value]) === -1
          : indexOf(filterArr, opt[computedValueKey.value]) !== -1;
      });
    } else if (typeof props.loadFilter === "function") {
      options = props.loadFilter(options);
    } else if (Array.isArray(props.loadFilter)) {
      options = filter(options, (opt) => {
        return indexOf(props.loadFilter as unknown[], opt[computedValueKey.value]) !== -1;
      });
    }
    return options;
  };

  const getLabel = (opt: Record<string, any>) => {
    if (!opt) return "";
    if (isFunction(props.formatSelectOptionLabel)) return props.formatSelectOptionLabel(opt);
    return blankSeparatorLabel(opt).join(props.labelSeparator);
  };

  // 用空格分割时, option的label显示
  const blankSeparatorLabel = (opt: Record<string, any>) => {
    const unrefedLabelKey = unref(computedLabelKey);
    const textField = Array.isArray(unrefedLabelKey) ? unrefedLabelKey : unrefedLabelKey.split(",");
    return textField.map((key) => {
      return opt[key];
    });
  };

  return {
    computedLabelKey,
    computedValueKey,
    defaultOptions,
  };
};
