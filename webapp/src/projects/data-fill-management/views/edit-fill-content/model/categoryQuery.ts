import { formContextKey, type FormContext } from "./categories";
import { normalizeCategoryData, responseBody } from "./formData";
import type { CategoryData } from "./types";

type QueryResult = { current: false } | { current: true; data: CategoryData };

/** 每个页面一个实例。切换机构/版本或离开页面后，旧请求的成功与失败均不再生效。 */
export function createCategoryQuery() {
  let generation = 0;
  return {
    invalidate() {
      ++generation;
    },
    async load(
      context: FormContext,
      fetch: (query: FormContext) => Promise<unknown>,
      currentKey: () => string,
    ): Promise<QueryResult> {
      const request = ++generation;
      const key = formContextKey(context);
      const current = () => request === generation && key === currentKey();
      try {
        const response = await fetch({ ...context });
        if (!current()) return { current: false };
        return {
          current: true,
          data: normalizeCategoryData(context.categoryCode, responseBody(response)),
        };
      } catch (error) {
        if (!current()) return { current: false };
        throw error;
      }
    },
  };
}
