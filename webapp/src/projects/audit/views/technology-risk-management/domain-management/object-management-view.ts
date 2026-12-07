export const OBJECT_MANAGEMENT_ACTIONS = [
  "返回领域",
  "同步对象",
  "手动创建对象",
  "对象分类",
  "场景管理",
  "新增子分类",
  "编辑分类",
  "删除分类",
  "新建场景",
  "编辑场景",
  "添加对象",
  "复制场景",
  "删除场景",
  "搜索对象",
  "筛选数据来源",
  "返回全部对象",
  "编辑对象",
  "对象详情",
] as const;

interface CategoryNode {
  id: string;
  parentId?: string;
}

interface CategoryTreeSource extends CategoryNode {
  categoryName: string;
  sortNo?: number;
}

export const ALL_CATEGORIES_TREE_ID = "__all_categories__";

export interface CategoryTreeNode {
  id: string;
  label: string;
  isRoot?: boolean;
  category?: CategoryTreeSource;
  children?: CategoryTreeNode[];
}

export interface VisibleCategoryRow extends CategoryTreeSource {
  depth: number;
  childCount: number;
}

export interface CategoryTreeOption {
  value: string;
  label: string;
  children?: CategoryTreeOption[];
}

interface ObjectListItem {
  id: string;
  categoryId: string;
  objectName: string;
  objectCode: string;
  sourceType: string;
}

export interface ObjectFilter {
  categoryIds?: string[];
  sceneObjectIds?: string[];
  keyword?: string;
  sourceType?: string;
}

export function getCategoryScopeIds(categories: CategoryNode[], categoryId: string): string[] {
  const result = [categoryId];
  let pending = [categoryId];

  while (pending.length > 0) {
    const childIds = categories
      .filter((category) => pending.includes(category.parentId || ""))
      .map((category) => category.id)
      .filter((id) => !result.includes(id));
    result.push(...childIds);
    pending = childIds;
  }

  return result;
}

export function buildCategoryTreeOptions(
  categories: CategoryTreeSource[],
  parentId = "",
  excludedIds: string[] = [],
): CategoryTreeOption[] {
  return categories
    .filter(
      (category) => (category.parentId || "") === parentId && !excludedIds.includes(category.id),
    )
    .sort((left, right) => (left.sortNo || 0) - (right.sortNo || 0))
    .map((category) => {
      const children = buildCategoryTreeOptions(categories, category.id, excludedIds);
      return {
        value: category.id,
        label: category.categoryName,
        ...(children.length > 0 ? { children } : {}),
      };
    });
}

export function buildCategoryTreeNodes(
  categories: CategoryTreeSource[],
): CategoryTreeNode[] {
  const buildChildren = (parentId = ""): CategoryTreeNode[] =>
    categories
      .filter((category) => (category.parentId || "") === parentId)
      .sort((left, right) => (left.sortNo || 0) - (right.sortNo || 0))
      .map((category) => {
        const children = buildChildren(category.id);
        return {
          id: category.id,
          label: category.categoryName,
          category,
          ...(children.length > 0 ? { children } : {}),
        };
      });

  return [
    {
      id: ALL_CATEGORIES_TREE_ID,
      label: "全部分类",
      isRoot: true,
      children: buildChildren(),
    },
  ];
}

export function buildCategoryPath(categories: CategoryTreeSource[], categoryId: string): string {
  const names: string[] = [];
  let currentId = categoryId;

  while (currentId) {
    const category = categories.find((item) => item.id === currentId);
    if (!category) break;
    names.unshift(category.categoryName);
    currentId = category.parentId || "";
  }

  return names.join(" / ");
}

export function buildVisibleCategoryRows(
  categories: CategoryTreeSource[],
  expandedIds: string[],
  parentId = "",
  depth = 0,
): VisibleCategoryRow[] {
  return categories
    .filter((category) => (category.parentId || "") === parentId)
    .sort((left, right) => (left.sortNo || 0) - (right.sortNo || 0))
    .flatMap((category) => {
      const childCount = categories.filter((item) => item.parentId === category.id).length;
      const row: VisibleCategoryRow = { ...category, depth, childCount };
      const children = expandedIds.includes(category.id)
        ? buildVisibleCategoryRows(categories, expandedIds, category.id, depth + 1)
        : [];
      return [row, ...children];
    });
}

export function filterObjects<T extends ObjectListItem>(source: T[], filter: ObjectFilter): T[] {
  const keyword = (filter.keyword || "").trim().toLowerCase();

  return source.filter((item) => {
    const categoryMatches = !filter.categoryIds || filter.categoryIds.includes(item.categoryId);
    const sceneMatches = !filter.sceneObjectIds || filter.sceneObjectIds.includes(item.id);
    const keywordMatches =
      !keyword ||
      item.objectName.toLowerCase().includes(keyword) ||
      item.objectCode.toLowerCase().includes(keyword);
    const sourceMatches = !filter.sourceType || item.sourceType === filter.sourceType;

    return categoryMatches && sceneMatches && keywordMatches && sourceMatches;
  });
}
