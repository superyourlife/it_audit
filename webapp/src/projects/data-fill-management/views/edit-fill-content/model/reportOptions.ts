import { computed, ref } from "vue";
import type { DictByCategoryCodeRequest, ReportDataQuery } from "../services/api";
import { formContextKey, type FormContext } from "./categories";
import type { FieldAssociation, FieldDefinition } from "./fields";
import { buildDictionaryTree } from "./dictionaryTree";
import {
  fieldsFor,
  isRecord,
  normalizeDictionaries,
  responseBody,
  type FormDictionaries,
} from "./formData";

interface ReportOptionsSources {
  dictionary: (query: DictByCategoryCodeRequest) => Promise<unknown>;
  organizations: () => Promise<unknown>;
  association: (query: ReportDataQuery) => Promise<unknown>;
}

const associationLabels: Record<FieldAssociation, string> = {
  ZJF: "主机房名称",
  TCZB: "同城灾备机房名称",
  DYZB: "异地灾备机房名称",
  LEVEL3: "等保三级及以上系统名称",
  CLOUD: "云平台名称",
  CERNO: "关联的等级保护备案证书编号",
};

/** 后端字典缺失时兜底的核心数据分类。 */
const CORE_DATA_CATEGORY_FALLBACK = ["个人信息类", "业务活动类", "信息技术类", "其他类"];

function collectAssociationTypes(fields: FieldDefinition[]): FieldAssociation[] {
  const types = new Set<FieldAssociation>();
  const visit = (items: FieldDefinition[]) => {
    for (const field of items) {
      if (field.association) types.add(field.association);
      if (field.children) visit(field.children);
    }
  };
  visit(fields);
  return [...types];
}

/** 字典与关联候选独立加载；仅切换上下文或卸载时使在途结果失效。 */
export function createReportOptions(sources: ReportOptionsSources, currentKey: () => string) {
  const baseDictionaries = ref<FormDictionaries>({});
  const associationDictionaries = ref<FormDictionaries>({});
  const dictionaryLoading = ref(false);
  const associationLoading = ref(false);
  const optionsError = ref("");
  const failedTypes = ref<FieldAssociation[]>([]);
  const dictionaries = computed(() => ({
    ...baseDictionaries.value,
    ...associationDictionaries.value,
  }));
  const optionsLoading = computed(() => dictionaryLoading.value || associationLoading.value);
  const associationWarning = computed(() => {
    const manualTypes = failedTypes.value.filter((type) => type !== "CLOUD" && type !== "CERNO");
    return [
      manualTypes.length
        ? `${manualTypes.map((type) => associationLabels[type]).join("、")}选项暂不可用，可手工填写名称。`
        : "",
      failedTypes.value.includes("CLOUD")
        ? "云平台名称选项暂不可用，请重试后选择；已填值会保留。"
        : "",
      failedTypes.value.includes("CERNO")
        ? "备案证书编号选项加载失败，请重新加载后选择。"
        : "",
    ]
      .filter(Boolean)
      .join(" ");
  });
  let context: FormContext | null = null;
  let key = "";
  let generation = 0;
  let enabled = false;
  let disposed = false;
  let dictionaryAttempted = false;
  let associationAttempted = false;
  let associationTypes: FieldAssociation[] = [];
  const isCurrent = (request: number, requestKey: string) =>
    !disposed && request === generation && requestKey === key && requestKey === currentKey();

  const loadDictionary = async () => {
    if (!enabled || !context || dictionaryLoading.value) return;
    const query = { ...context };
    const request = generation;
    const requestKey = key;
    dictionaryAttempted = true;
    dictionaryLoading.value = true;
    optionsError.value = "";
    try {
      const [response, organizationResponse] = await Promise.all([
        sources.dictionary({
          categoryCode: query.categoryCode,
          orgCode: query.orgCode,
        }),
        query.categoryCode === "1010000" ? sources.organizations() : undefined,
      ]);
      const next = normalizeDictionaries(responseBody(response));
      for (const field of fieldsFor(query.categoryCode)) {
        if (
          field.dictionaryTree &&
          !buildDictionaryTree(next[field.dictionaryCode ?? ""] ?? [], field.dictionaryTree)
            .choices.size
        )
          throw new Error(`${field.label}字典暂无可用选项，请重试`);
      }
      if (query.categoryCode === "1010000") {
        const organizations = responseBody(organizationResponse);
        if (!Array.isArray(organizations)) throw new Error("机构列表返回的数据结构不正确");
        const names = organizations
          .filter(isRecord)
          .map((org) => (typeof org.orgFullName === "string" ? org.orgFullName.trim() : ""))
          .filter(Boolean);
        next["1010109"] = [...new Set(names)].map((itemName) => ({ itemName }));
      }
      if (query.categoryCode === "1100000") {
        const names = [
          ...(next.CORE_DATA_CATEGORY ?? []).map((item) => item.itemName),
          ...(next.DATA_NAME_TYPE ?? []).map((item) => item.parentItemName ?? ""),
          ...CORE_DATA_CATEGORY_FALLBACK,
        ].filter(Boolean);
        next.CORE_DATA_CATEGORY = [...new Set(names)].map((itemName) => ({ itemName }));
      }
      if (query.categoryCode === "2010500") {
        const suppliedTypes = next.IT_AUDIT_TYPE ?? next["2010501"] ?? [];
        const types = suppliedTypes.length
          ? suppliedTypes
          : [{ itemName: "内部审计" }, { itemName: "外部审计" }];
        next.IT_AUDIT_TYPE = types.some((item) => item.itemName === "未开展")
          ? types
          : [...types, { itemName: "未开展" }];
      }
      if (isCurrent(request, requestKey)) baseDictionaries.value = next;
    } catch (error) {
      if (isCurrent(request, requestKey))
        optionsError.value = `选项加载失败：${error instanceof Error ? error.message : "请重试"}`;
    } finally {
      if (isCurrent(request, requestKey)) dictionaryLoading.value = false;
    }
  };

  const loadAssociations = async (types: FieldAssociation[]) => {
    if (!enabled || !context || associationLoading.value) return;
    associationAttempted = true;
    if (!types.length) return;
    const query = { ...context };
    const request = generation;
    const requestKey = key;
    associationLoading.value = true;
    const results = await Promise.allSettled(
      types.map(async (queryType) => {
        const response = await sources.association({
          queryType,
          categoryCode: query.categoryCode,
          noticeId: query.noticeId,
          orgCode: query.orgCode,
        });
        const body = responseBody(response);
        if (!Array.isArray(body) || body.some((item) => typeof item !== "string"))
          throw new Error("关联记录返回的数据结构不正确");
        return [...new Set<string>(body.filter((name: string) => name.trim()))].map((itemName) => ({
          itemName,
        }));
      }),
    );
    if (!isCurrent(request, requestKey)) return;
    const next = { ...associationDictionaries.value };
    const failures = new Set(failedTypes.value);
    results.forEach((result, index) => {
      const queryType = types[index];
      if (result.status === "fulfilled") {
        next[`association:${queryType}`] = result.value;
        failures.delete(queryType);
      } else {
        failures.add(queryType);
      }
    });
    associationDictionaries.value = next;
    failedTypes.value = associationTypes.filter((type) => failures.has(type));
    associationLoading.value = false;
  };

  const update = async (
    nextContext: FormContext,
    shouldLoad: boolean,
    includeAssociations = true,
  ) => {
    if (disposed) return;
    const nextKey = formContextKey(nextContext);
    if (nextKey !== key) {
      ++generation;
      context = { ...nextContext };
      key = nextKey;
      associationTypes = collectAssociationTypes(fieldsFor(nextContext.categoryCode));
      baseDictionaries.value = {};
      associationDictionaries.value = {};
      failedTypes.value = [];
      optionsError.value = "";
      dictionaryLoading.value = false;
      associationLoading.value = false;
      dictionaryAttempted = false;
      associationAttempted = false;
    }
    enabled = shouldLoad;
    if (!enabled) return;
    await Promise.all([
      dictionaryAttempted ? undefined : loadDictionary(),
      !includeAssociations || associationAttempted ? undefined : loadAssociations(associationTypes),
    ]);
  };

  return {
    dictionaries,
    optionsLoading,
    optionsError,
    dictionaryLoading,
    associationLoading,
    associationWarning,
    update,
    retryDictionary: loadDictionary,
    retryAssociations: () => loadAssociations([...failedTypes.value]),
    dispose() {
      ++generation;
      disposed = true;
      enabled = false;
      dictionaryLoading.value = false;
      associationLoading.value = false;
    },
  };
}
