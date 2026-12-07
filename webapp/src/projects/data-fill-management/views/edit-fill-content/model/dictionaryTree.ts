import {
  selectedValues,
  textValue,
  type DictionaryItem,
  type FormRecord,
  type FormValue,
} from "./formData";

export type DictionaryTreeMode = "children" | "leaves" | "room-levels";

export interface DictionaryTreeOption {
  value: string;
  label: string;
  disabled: boolean;
  children?: DictionaryTreeOption[];
}

interface DictionaryChoice {
  value: string;
  itemName: string;
  parentItemName: string;
  text: string;
  storedValue: string | FormRecord;
}

export interface DictionaryTree {
  options: DictionaryTreeOption[];
  choices: Map<string, DictionaryChoice>;
}

export interface DictionarySelection extends DictionaryTree {
  values: string[];
  text: string;
}

interface TreeNode {
  value: string;
  item: DictionaryItem;
  parent?: TreeNode;
  children: TreeNode[];
}

/** 编码是节点身份；无编码的旧字典使用父子名称组合，避免合并不同父项的同名子项。 */
export function buildDictionaryTree(
  items: DictionaryItem[],
  mode: DictionaryTreeMode,
): DictionaryTree {
  const nodes = new Map<string, TreeNode>();
  const byCode = new Map<string, TreeNode>();
  for (const item of items) {
    const value = item.itemCode
      ? `code:${item.itemCode}`
      : `name:${JSON.stringify([item.parentItemCode || item.parentItemName || "", item.itemName])}`;
    if (!item.itemName || nodes.has(value)) continue;
    const node: TreeNode = { value, item, children: [] };
    nodes.set(value, node);
    if (item.itemCode) byCode.set(item.itemCode, node);
  }
  // 子项可能早于父项返回，因此先收集全部节点再建立关系。
  const supplied = [...nodes.values()];
  for (const node of supplied) {
    const { parentItemCode, parentItemName } = node.item;
    if (!parentItemCode && !parentItemName) continue;
    let parent = parentItemCode ? byCode.get(parentItemCode) : undefined;
    if (!parent && parentItemName) {
      const matches = supplied.filter((candidate) => candidate.item.itemName === parentItemName);
      if (matches.length === 1) parent = matches[0];
    }
    if (!parent) {
      const key = `parent:${parentItemCode || parentItemName}`;
      parent = nodes.get(key);
      if (!parent) {
        parent = {
          value: key,
          item: { itemName: parentItemName || parentItemCode || "" },
          children: [],
        };
        nodes.set(key, parent);
      }
    }
    // 畸形字典的循环关系不能进入递归渲染。
    let ancestor: TreeNode | undefined = parent;
    while (ancestor && ancestor !== node) ancestor = ancestor.parent;
    if (ancestor) continue;
    node.parent = parent;
    parent.children.push(node);
  }

  const choices = new Map<string, DictionaryChoice>();
  const toOption = (node: TreeNode, path: string[]): DictionaryTreeOption | undefined => {
    const labels = [...path, node.item.itemName];
    const children = node.children
      .map((child) => toOption(child, labels))
      .filter((child): child is DictionaryTreeOption => Boolean(child));
    if (!children.length && !node.parent && mode !== "leaves") return undefined;
    const parentItemName = node.parent?.item.itemName || node.item.parentItemName || "";
    if (!children.length) {
      choices.set(node.value, {
        value: node.value,
        itemName: node.item.itemName,
        parentItemName,
        text: labels.join(" / "),
        storedValue:
          mode === "room-levels"
            ? { itemName: node.item.itemName, parentItemName }
            : node.item.itemName,
      });
    }
    return {
      value: node.value,
      label: node.item.itemName,
      disabled: children.length > 0,
      ...(children.length ? { children } : {}),
    };
  };
  const options = [...nodes.values()]
    .filter((node) => !node.parent)
    .map((node) => toOption(node, []))
    .filter((node): node is DictionaryTreeOption => Boolean(node));
  return { options, choices };
}

/** 历史值无法唯一定位时作为原文选项保留；只在用户明确选择后记住同名子项的父级。 */
export function resolveDictionarySelection(
  tree: DictionaryTree,
  value: FormValue,
  mode: DictionaryTreeMode,
  preferredValues: string[] = [],
): DictionarySelection {
  const options = [...tree.options];
  const choices = new Map(tree.choices);
  const storedValues: (string | FormRecord)[] =
    mode === "room-levels"
      ? Array.isArray(value)
        ? (value as FormRecord[])
        : []
      : mode === "children"
        ? textValue(value)
          ? [textValue(value)]
          : []
        : selectedValues(value);
  const used = new Set<string>();
  const values = storedValues.map((storedValue, index) => {
    const itemName =
      typeof storedValue === "string" ? storedValue : textValue(storedValue.itemName);
    const parentItemName =
      typeof storedValue === "string" ? "" : textValue(storedValue.parentItemName);
    const matches = [...tree.choices.values()].filter(
      (choice) =>
        choice.itemName === itemName &&
        (mode !== "room-levels" || choice.parentItemName === parentItemName),
    );
    const preferred = matches.find(
      (choice) => preferredValues.includes(choice.value) && !used.has(choice.value),
    );
    const match = preferred ?? (matches.length === 1 ? matches[0] : undefined);
    if (match && !used.has(match.value)) {
      used.add(match.value);
      return match.value;
    }
    const legacyValue = `legacy:${index}:${JSON.stringify(storedValue)}`;
    const text = [parentItemName, itemName].filter(Boolean).join(" / ");
    choices.set(legacyValue, {
      value: legacyValue,
      itemName,
      parentItemName,
      text,
      storedValue,
    });
    options.push({ value: legacyValue, label: text, disabled: false });
    return legacyValue;
  });
  return {
    options,
    choices,
    values,
    text: values.map((key) => choices.get(key)?.text).join("、") || "—",
  };
}

/** 只把叶子节点转换回原 DTO；新增机房等级按所属标准替换，加载时不整理历史冲突。 */
export function updateDictionarySelection(
  selection: DictionarySelection,
  input: unknown,
  mode: DictionaryTreeMode,
): { values: string[]; value: FormValue } {
  const keys = Array.isArray(input)
    ? input.map(String)
    : typeof input === "string" && input
      ? [input]
      : [];
  let values = keys.filter((key) => selection.choices.has(key));
  if (mode === "room-levels") {
    const added = values.filter((key) => !selection.values.includes(key));
    for (const key of added) {
      const standard = selection.choices.get(key)?.parentItemName.trim();
      if (standard) {
        values = values.filter(
          (other) =>
            other === key || selection.choices.get(other)?.parentItemName.trim() !== standard,
        );
      }
    }
    return {
      values,
      value: values.map((key) => selection.choices.get(key)?.storedValue as FormRecord),
    };
  }
  const names = values.map((key) => selection.choices.get(key)?.itemName ?? "");
  return { values, value: mode === "children" ? (names[0] ?? "") : names.join(",") };
}
