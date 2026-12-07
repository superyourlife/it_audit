<template>
  <kui-drawer
      :model-value="modelValue"
      :title="metric ? '编辑指标' : '新建指标'"
      direction="rtl"
      size="960px"
      :close-on-click-modal="!submitting"
      @update:model-value="emit('update:modelValue', $event)"
  >
    <kui-form label-position="top" class="metric-form">
      <div class="form-grid">
        <kui-form-item label="指标名称" required>
          <kui-input v-model="form.metricName" maxlength="200" placeholder="请输入指标名称" />
        </kui-form-item>
        <kui-form-item label="指标代码" required>
          <kui-input v-model="form.metricCode" maxlength="100" placeholder="请输入指标代码" />
        </kui-form-item>
        <kui-form-item label="数据类型" required>
          <kui-select
              v-model="form.dataType"
              :options="dataTypeOptions"
              value-key="value"
              label-key="label"
          />
        </kui-form-item>
        <kui-form-item label="指标类型" required>
          <div class="segmented">
            <button
                type="button"
                :class="{ active: form.sourceType === 'FIXED' }"
                @click="selectSourceType('FIXED')"
            >
              固定指标
            </button>
            <button
                type="button"
                :class="{ active: form.sourceType === 'FORMULA' }"
                @click="selectSourceType('FORMULA')"
            >
              运算指标
            </button>
          </div>
        </kui-form-item>
        <kui-form-item label="指标用途" required>
          <kui-tag>{{ metricUsageText(metricUsage) }}</kui-tag>
          <p class="field-help">指标用途由当前页签固定，编辑时不可切换。</p>
        </kui-form-item>
        <kui-form-item label="指标分类" required class="full-row">
          <kui-tree-select
              v-model="form.typeId"
              :data="typeTreeOptions"
              :multiple="false"
              check-strictly
              filterable
              :render-after-expand="false"
              placeholder="请选择指标分类"
          />
          <p class="field-help">选择框展示当前分类，展开后可按树形层级选择。</p>
        </kui-form-item>
      </div>

      <section
          v-if="form.sourceType === 'FIXED' && form.metricPurpose === 'SCORE'"
          class="config-section"
      >
        <h4>固定指标取数配置</h4>
        <kui-form-item label="处理类（Spring Bean Code）" required>
          <kui-select
              v-model="form.handlerCode"
              :options="metricHandlerOptions"
              value-key="value"
              label-key="label"
              filterable
              remote
              :remote-method="searchMetricHandlers"
              :remote-delay="300"
              :loading="metricHandlerLoading"
              @visible-change="handleMetricHandlerVisibleChange"
              placeholder="输入处理类名称或 Bean Code 筛选"
              style="width: 100%"
          />
          <p v-if="selectedMetricHandler" class="field-help">
            Bean Code：{{ selectedMetricHandler.beanName }}
          </p>
        </kui-form-item>
        <p class="field-help"> 后台按处理类批量取数，同一处理类中的指标一次加载，避免重复 IO。 </p>
      </section>

      <section
          v-else-if="form.sourceType === 'FORMULA'"
          class="config-section formula-section"
      >
        <div class="section-title-line">
          <div>
            <h4>运算公式构建器</h4>
            <p class="field-help">仅能引用同一领域内已启用的指标，表达式持久化指标 code。</p>
          </div>
        </div>

        <div class="candidate-picker">
          <strong>搜索同领域指标</strong>
          <kui-input v-model="candidateKeyword" clearable placeholder="输入指标中文名称或代码" />
          <span class="field-label">搜索结果</span>
          <div v-loading="candidateLoading" class="metric-search-results">
            <div v-for="item in candidateResults" :key="item.id" class="metric-search-item">
              <div>
                <strong>{{ item.metricName }}</strong>
                <small>{{ item.metricCode }} · {{ item.typeName || "未分类" }}</small>
              </div>
              <kui-button type="text" @click="addCandidate(item)">
                {{ candidateCodes.includes(item.metricCode) ? "已加入" : "加入候选" }}
              </kui-button>
            </div>
          </div>
          <div class="candidate-zone">
            <span>候选指标区：</span>
            <button
                v-for="code in candidateCodes"
                :key="code"
                type="button"
                class="formula-token metric-token"
                @click="insertToken(code)"
            >
              {{ metricNameByCode(code) }}<small>{{ code }}</small>
            </button>
            <span v-if="candidateCodes.length === 0" class="field-help">请先加入候选指标</span>
          </div>
        </div>

        <div class="formula-workbench">
          <div>
            <strong>运算符与函数</strong>
            <div class="operator-grid">
              <button
                  v-for="operator in commonFormulaTokens"
                  :key="operator"
                  type="button"
                  class="formula-token"
                  @click="insertToken(operator)"
              >
                {{ operator }}
              </button>
              <button
                  type="button"
                  class="formula-token other-functions"
                  @click="dslGuideVisible = true"
              >
                其他函数
              </button>
            </div>
          </div>
          <div>
            <strong>公式编辑区（持久化 code）</strong>
            <kui-input
                v-model="form.formulaContent"
                type="textarea"
                :rows="4"
                resize="none"
                placeholder="例如 IF ( NET_CAP > 10, NET_CAP * LIQ_RAT, 0 )"
            />
            <div class="formula-translation">
              <strong>公式中文翻译</strong>
              <div class="formula-translation-content">
                {{ translatedFormula || "输入公式后，这里将指标代码翻译为指标中文名称。" }}
              </div>
            </div>
          </div>
        </div>
        <div class="formula-actions">
          <kui-button type="primary" @click="validateFormula">公式校验</kui-button>
          <span class="field-help">校验括号、同领域引用、自引用和直接除零风险。</span>
        </div>
        <div class="formula-test-entry">
          <div>
            <strong>公式试算</strong>
            <p class="field-help">打开试算窗口，手工填写公式引用指标的测试值。</p>
          </div>
          <kui-button type="primary" @click="openFormulaTest">执行试算</kui-button>
        </div>
      </section>

      <section v-if="form.metricPurpose === 'STAT' && form.sourceType === 'FIXED'" class="config-section">
        <h4>统计指标取值配置</h4>
        <kui-form-item label="取值来源" required>
          <kui-radio-group v-model="form.statSourceType" :options="statSourceTypeOptions" />
        </kui-form-item>
        <kui-form-item v-if="form.statSourceType === 'STAT_HANDLER'"
                       label="统计处理类（Spring Bean Code）" required>
          <kui-select
              v-model="form.statHandlerCode"
              :options="statHandlerOptions"
              value-key="value"
              label-key="label"
              filterable
              remote
              :remote-method="searchStatHandlers"
              :remote-delay="300"
              :loading="statHandlerLoading"
              @visible-change="handleStatHandlerVisibleChange"
              placeholder="输入统计处理类名称或 Bean Code 筛选"
              style="width: 100%"
          />
          <p v-if="selectedStatHandler" class="field-help">
            Bean Code：{{ selectedStatHandler.beanName }} · 度量类型：{{ selectedStatHandler.measureType }}
          </p>
        </kui-form-item>
        <kui-form-item v-else label="引用评分指标" required>
          <kui-select v-model="form.referencedScoringMetricId"
                      :options="referencedScoringMetricOptions" value-key="value" label-key="label"
                      filterable placeholder="请选择同领域、同数据类型且已验证的固定评分指标"
                      style="width: 100%" />
          <p class="field-help">运行时自动跟随该评分指标最新的取值处理器和指标代码。</p>
        </kui-form-item>
      </section>

      <section v-if="metricUsage === 1" class="config-section detail-metadata-section">
        <h4>机构风险详情页展示</h4>
        <div class="form-grid">
          <kui-form-item label="详情页展示">
            <kui-radio-group v-model="metadata.detailVisible" :options="detailVisibleOptions" />
          </kui-form-item>
          <kui-form-item label="结果类型">
            <kui-select v-model="metadata.resultType" :options="resultTypeOptions" value-key="value"
                        label-key="label" placeholder="按数据类型推断" style="width: 100%" />
          </kui-form-item>
          <kui-form-item label="展示单位">
            <kui-input v-model="metadata.displayUnit" maxlength="32" placeholder="如 %、次、月" />
          </kui-form-item>
          <kui-form-item label="合规取值">
            <kui-input v-model="metadata.complianceValue" maxlength="200"
                       placeholder="为空时详情页显示“原表未填写”" />
          </kui-form-item>
          <kui-form-item v-if="metadata.resultType === 'ENUM'" label="枚举字典项（每行一项，按展示顺序）"
                         required class="full-row">
            <kui-input v-model="metadata.enumOptionsText" type="textarea" :rows="4"
                       placeholder="每日&#10;每周&#10;每月" />
          </kui-form-item>
          <kui-form-item label="计算方式" class="full-row">
            <kui-input v-model="metadata.calcDesc" type="textarea" :rows="2" maxlength="2000"
                       placeholder="详情页“计算方式”列展示的说明" />
          </kui-form-item>
          <kui-form-item label="合规要求" class="full-row">
            <kui-input v-model="metadata.complianceRequirement" type="textarea" :rows="2"
                       maxlength="2000" placeholder="详情页“合规要求”列展示的说明" />
          </kui-form-item>
        </div>
        <p class="field-help">只供公式引用的输入项请选“不展示”；结果类型为空时，数值按百分位 / 五数分布展示，布尔按是否占比展示。修改后需重新保存模型版本才会进入快照。</p>
      </section>

      <kui-form-item label="指标说明">
        <kui-input
            v-model="form.metricDesc"
            type="textarea"
            :rows="3"
            maxlength="1000"
            placeholder="用于模型评分的基础指标"
        />
      </kui-form-item>
    </kui-form>

    <kui-drawer
        v-model="dslGuideVisible"
        title="DSL 函数指引"
        direction="ltr"
        size="420px"
        append-to-body
    >
      <p class="field-help guide-intro">点击函数模板或示例即可插入当前公式，不会覆盖已输入内容。</p>
      <section v-for="category in formulaFunctionCategories" :key="category" class="guide-category">
        <h4>{{ category }}函数</h4>
        <article v-for="item in formulaFunctionsByCategory(category)" :key="item.name" class="function-guide-item">
          <strong>{{ item.name }}</strong>
          <p>{{ item.description }}</p>
          <button type="button" class="guide-code" @click="insertFunctionTemplate(item.template)">{{ item.template }}</button>
          <button type="button" class="guide-example" @click="insertFunctionExample(item.example)">示例：{{ item.example }}</button>
        </article>
      </section>
    </kui-drawer>

    <kui-dialog
        v-model="formulaTestVisible"
        title="公式试算"
        width="720px"
        class="formula-test-modal"
        append-to-body
        :show-ok-btn="false"
        :show-cancel-btn="false"
    >
      <div class="formula-test-content">
        <section class="formula-code-card">
          <span>试算公式</span>
          <code>{{ form.formulaContent || "暂未填写公式" }}</code>
          <small v-if="translatedFormula">{{ translatedFormula }}</small>
        </section>
        <div class="formula-test-section-title">
          <strong>指标赋值</strong>
          <span>请填写每个引用指标的模拟值</span>
        </div>
        <div v-if="testVariables.length" class="formula-test-grid">
          <label
              v-for="variable in testVariables"
              :key="variable.metricCode"
              class="formula-test-variable-card"
          >
            <span class="formula-test-variable-name">
              {{ variable.metricName }} <small>{{ variable.metricCode }}</small>
            </span>
            <kui-number
                v-if="variable.dataType === 'NUMBER'"
                v-model="variable.numberValue"
                :controls="false"
                width="100%"
                placeholder="请输入数值"
            />
            <kui-input
                v-else-if="variable.dataType === 'STRING'"
                v-model="variable.stringValue"
                width="100%"
                placeholder="请输入字符串"
            />
            <kui-select
                v-else-if="variable.dataType === 'BOOLEAN'"
                v-model="variable.booleanValue"
                :options="booleanOptions"
                value-key="value"
                label-key="label"
                style="width: 100%"
                placeholder="请选择布尔值"
            />
          </label>
        </div>
        <p v-else class="formula-test-empty">当前没有可填写的指标，请检查公式和领域指标配置。</p>
        <div v-if="unmatchedFormulaReferences.length" class="formula-test-warning">
          <strong>未匹配到领域指标</strong>
          <p>{{ unmatchedFormulaReferences.join("、") }}</p>
          <small>请确认指标代码正确，且指标属于当前领域。</small>
        </div>
        <div v-if="formulaTestResult" class="formula-test-result">
          <span>计算结果</span>
          <b class="formula-test-value">{{ formattedFormulaTestResult }}</b>
        </div>
      </div>
      <template #footer>
        <div class="formula-test-footer">
          <kui-button :disabled="formulaTesting" @click="formulaTestVisible = false">取消</kui-button>
          <kui-button
              type="primary"
              :loading="formulaTesting"
              :disabled="testVariables.length === 0 || unmatchedFormulaReferences.length > 0"
              @click="runFormulaTest"
          >
            执行计算
          </kui-button>
        </div>
      </template>
    </kui-dialog>

    <template #footer>
      <div class="drawer-footer">
        <kui-button
            v-if="metric && metric.state === '1'"
            type="danger"
            :disabled="submitting"
            class="obsolete-button"
            @click="obsoleteMetric"
        >作废指标</kui-button>
        <kui-button
            v-if="metric && metric.state === '0'"
            type="primary"
            :disabled="submitting"
            @click="restoreObsoleteMetric"
        >恢复指标</kui-button>
        <kui-button :disabled="submitting" @click="emit('update:modelValue', false)">
          取消
        </kui-button>
        <kui-button type="primary" :loading="submitting" @click="save">保存</kui-button>
      </div>
    </template>
  </kui-drawer>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

import type { TechRiskMetricType } from "../api/metric-type";
import {
  addMetric,
  deleteMetric,
  restoreMetric,
  modifyMetric,
  queryMetricHandlers,
  queryMetrics,
  queryStatHandlers,
  queryMetricPage,
  testMetricFormula,
  validateMetricFormulaByServer,
  type TechRiskMetric,
  type TechRiskMetricAdd,
  type TechRiskMetricDataType,
  type TechRiskMetricHandler,
  type TechRiskMetricFormulaTestResult,
  type TechRiskMetricMutationResult,
  type TechRiskMetricSourceType,
  type TechRiskMetricSingleUsage,
  type TechRiskStatSourceType,
} from "../api/metric";
import {
  appendFormulaToken,
  extractMetricReferences,
  FORMULA_FUNCTIONS,
  translateMetricCodes,
  type FormulaFunction,
  validateMetricFormula,
} from "../metric-formula";
import { getMetricCodeChange } from "../metric-code-change";
import { buildMetricImpactMessage } from "../metric-verification-view";
import {
  buildMetricCandidateQuery,
  isMetricRevisionConflict,
} from "../metric-management-view";
import { buildCategoryTreeOptions } from "../object-management-view";
import { metricUsageText, type TechRiskMetricPurpose } from "../metric-usage";
import {
  resultTypeOptions,
  toMetadataForm,
  toMetadataPayload,
  validateMetadataForm,
  type MetricDetailMetadataForm,
} from "../metric-detail-metadata";

interface MetricForm {
  typeId: string;
  metricName: string;
  metricCode: string;
  dataType: TechRiskMetricDataType;
  sourceType: TechRiskMetricSourceType;
  metricPurpose: TechRiskMetricPurpose | "";
  handlerCode: string;
  statHandlerCode: string;
  statSourceType: TechRiskStatSourceType;
  referencedScoringMetricId: string;
  formulaContent: string;
  metricDesc: string;
}

interface FormulaTestVariable {
  metricCode: string;
  metricName: string;
  dataType: TechRiskMetricDataType;
  numberValue?: number;
  stringValue?: string;
  booleanValue?: boolean;
}

const props = defineProps<{
  modelValue: boolean;
  domainId: string;
  metricUsage: TechRiskMetricSingleUsage;
  metricTypes: TechRiskMetricType[];
  availableMetrics: TechRiskMetric[];
  typeId?: string;
  metric?: TechRiskMetric;
}>();
const emit = defineEmits<{
  (event: "update:modelValue", value: boolean): void;
  (event: "saved"): void;
  (event: "stale", metricId: string): void;
}>();

const form = reactive<MetricForm>({
  typeId: "",
  metricName: "",
  metricCode: "",
  dataType: "NUMBER",
  sourceType: "FIXED",
  metricPurpose: props.metricUsage === 1 ? "SCORE" : "STAT",
  handlerCode: "",
  statHandlerCode: "",
  statSourceType: "STAT_HANDLER",
  referencedScoringMetricId: "",
  formulaContent: "",
  metricDesc: "",
});
const metadata = reactive<MetricDetailMetadataForm>(toMetadataForm());
const detailVisibleOptions = [
  { value: "1", label: "展示" },
  { value: "0", label: "不展示（输入项）" },
];
const candidateKeyword = ref("");
const candidateMetrics = ref<TechRiskMetric[]>([]);
const candidateLoading = ref(false);
const candidateCodes = ref<string[]>([]);
const testVariables = ref<FormulaTestVariable[]>([]);
const formulaTesting = ref(false);
const formulaTestResult = ref<TechRiskMetricFormulaTestResult>();
const formulaTestVisible = ref(false);
const dslGuideVisible = ref(false);
const submitting = ref(false);
const metricHandlerLoading = ref(false);
const metricHandlers = ref<TechRiskMetricHandler[]>([]);
const statHandlerLoading = ref(false);
const statHandlers = ref<TechRiskMetricHandler[]>([]);
const scoringMetrics = ref<TechRiskMetric[]>([]);
let candidateSearchTimer: ReturnType<typeof setTimeout> | undefined;
let candidateRequestSequence = 0;
const commonFormulaTokens = [
  "+", "-", "*", "/", "(", ")", ">", ">=", "<", "<=", "=", "!=",
  "IF", "AND", "OR",
];
const formulaFunctionCategories: FormulaFunction["category"][] = ["条件", "逻辑", "空值", "字符串", "数值"];
const dataTypeOptions = [
  { value: "NUMBER", label: "数值" },
  { value: "STRING", label: "字符串" },
  { value: "BOOLEAN", label: "布尔" },
];
const booleanOptions = [
  { value: true, label: "true" },
  { value: false, label: "false" },
];
const statSourceTypeOptions = [
  { value: "STAT_HANDLER", label: "独立统计处理器" },
  { value: "SCORING_METRIC_REFERENCE", label: "引用评分指标" },
];
const formattedFormulaTestResult = computed(() => {
  const result = formulaTestResult.value;
  if (!result || result.resultType === "NULL") return "NULL";
  if (result.resultType === "NUMBER") return String(result.numberResult);
  if (result.resultType === "STRING") return result.stringResult || "";
  return String(result.booleanResult);
});
const metricHandlerOptions = computed(() =>
    metricHandlers.value.map((item) => ({ value: item.beanName, label: item.displayName })),
);
const selectedMetricHandler = computed(() =>
    metricHandlers.value.find((item) => item.beanName === form.handlerCode),
);
const statHandlerOptions = computed(() =>
    statHandlers.value.map((item) => ({ value: item.beanName, label: item.displayName })),
);
const selectedStatHandler = computed(() =>
    statHandlers.value.find((item) => item.beanName === form.statHandlerCode),
);
const referencedScoringMetricOptions = computed(() =>
    scoringMetrics.value
        .filter((item) => item.id !== props.metric?.id && item.state === "1"
            && item.verifyStatus === "NORMAL" && item.metricUsage === 1
            && item.sourceType === "FIXED" && item.dataType === form.dataType)
        .map((item) => ({ value: item.id, label: `${item.metricName}（${item.metricCode}）` })),
);
const typeTreeOptions = computed(() =>
    buildCategoryTreeOptions(
        props.metricTypes.map((item) => ({
          id: item.id,
          parentId: item.parentId,
          categoryName: item.typeName,
          sortNo: item.sortNo,
        })),
    ),
);
const usableMetrics = computed(() =>
    props.availableMetrics.filter((item) => item.state === "1" && item.id !== props.metric?.id
        && item.metricUsage === props.metricUsage),
);
const usableMetricCodes = computed(() => usableMetrics.value.map((item) => item.metricCode));
const formulaReferenceCodes = computed(() =>
    extractMetricReferences(form.formulaContent, usableMetricCodes.value),
);
const unmatchedFormulaReferences = computed(() =>
    formulaReferenceCodes.value.filter(
        (code) => !usableMetrics.value.some((metric) => metric.metricCode.toUpperCase() === code),
    ),
);
const translatedFormula = computed(() => translateMetricCodes(form.formulaContent, usableMetrics.value));
const candidateResults = computed(() =>
    candidateMetrics.value.filter((item) => item.id !== props.metric?.id),
);

function selectSourceType(sourceType: TechRiskMetricSourceType): void {
  form.sourceType = sourceType;
  if (sourceType === "FORMULA") scheduleCandidateSearch(true);
}

async function searchCandidateMetrics(): Promise<void> {
  const requestSequence = ++candidateRequestSequence;
  candidateLoading.value = true;
  try {
    const response = await queryMetricPage(
        buildMetricCandidateQuery(props.domainId, candidateKeyword.value, props.metricUsage),
    );
    if (requestSequence !== candidateRequestSequence) return;
    candidateMetrics.value = response.data || [];
  } finally {
    if (requestSequence === candidateRequestSequence) candidateLoading.value = false;
  }
}

function scheduleCandidateSearch(immediate = false): void {
  if (candidateSearchTimer) clearTimeout(candidateSearchTimer);
  if (immediate) {
    void searchCandidateMetrics();
    return;
  }
  candidateSearchTimer = setTimeout(() => {
    candidateSearchTimer = undefined;
    void searchCandidateMetrics();
  }, 300);
}

function addCandidate(metric: TechRiskMetric): void {
  if (!candidateCodes.value.includes(metric.metricCode)) {
    candidateCodes.value = [...candidateCodes.value, metric.metricCode];
  }
}

function metricNameByCode(code: string): string {
  return usableMetrics.value.find((item) => item.metricCode === code)?.metricName || code;
}

function insertToken(token: string): void {
  form.formulaContent = appendFormulaToken(form.formulaContent, token);
}

function formulaFunctionsByCategory(category: FormulaFunction["category"]): FormulaFunction[] {
  return FORMULA_FUNCTIONS.filter((item) => item.category === category);
}

function insertFunctionTemplate(template: string): void {
  insertToken(template);
}

function insertFunctionExample(example: string): void {
  insertToken(example);
}

function syncFormulaTestVariables(): void {
  const previousValues = new Map(testVariables.value.map((item) => [item.metricCode, item]));
  testVariables.value = extractMetricReferences(form.formulaContent, usableMetricCodes.value)
      .map((code) => usableMetrics.value.find((item) => item.metricCode.toUpperCase() === code))
      .filter((item): item is TechRiskMetric => Boolean(item))
      .map((metric) => ({
        ...previousValues.get(metric.metricCode),
        metricCode: metric.metricCode,
        metricName: metric.metricName,
        dataType: metric.dataType,
      }));
  formulaTestResult.value = undefined;
}

function openFormulaTest(): void {
  syncFormulaTestVariables();
  formulaTestVisible.value = true;
}

async function runFormulaTest(): Promise<void> {
  if (!validateFormulaLocally()) return;
  const missing = testVariables.value.find((variable) =>
      variable.dataType === "NUMBER" ? variable.numberValue === undefined
          : variable.dataType === "STRING" ? variable.stringValue === undefined
              : variable.booleanValue === undefined,
  );
  if (missing) {
    ElMessage.warning(`请填写指标 ${missing.metricCode} 的试算值`);
    return;
  }
  formulaTesting.value = true;
  try {
    const response = await testMetricFormula({
      domainId: props.domainId,
      metricCode: form.metricCode,
      metricUsage: props.metricUsage,
      formulaContent: form.formulaContent,
      variables: testVariables.value.map((variable) => ({
        metricCode: variable.metricCode,
        dataType: variable.dataType,
        numberValue: variable.dataType === "NUMBER" ? variable.numberValue : undefined,
        stringValue: variable.dataType === "STRING" ? variable.stringValue : undefined,
        booleanValue: variable.dataType === "BOOLEAN" ? variable.booleanValue : undefined,
      })),
    });
    formulaTestResult.value = response.data;
    ElMessage.success("公式试算完成");
  } finally {
    formulaTesting.value = false;
  }
}

function validateFormulaLocally(): boolean {
  const result = validateMetricFormula(
      form.formulaContent,
      usableMetrics.value.map((item) => item.metricCode),
      form.metricCode,
  );
  if (!result.valid) ElMessage.warning(result.message);
  return result.valid;
}

async function validateFormula(): Promise<void> {
  if (!validateFormulaLocally()) return;
  await validateMetricFormulaByServer({
    domainId: props.domainId,
    metricCode: form.metricCode,
    metricUsage: props.metricUsage,
    formulaContent: form.formulaContent,
  });
  ElMessage.success("公式校验通过");
}

async function searchMetricHandlers(keyword = ""): Promise<void> {
  metricHandlerLoading.value = true;
  try {
    metricHandlers.value = (await queryMetricHandlers({
      domainId: props.domainId,
      keyword,
      limit: 10,
    })).data || [];
  } finally {
    metricHandlerLoading.value = false;
  }
}

async function handleMetricHandlerVisibleChange(visible: boolean): Promise<void> {
  if (visible) await searchMetricHandlers();
}

async function searchStatHandlers(keyword = ""): Promise<void> {
  statHandlerLoading.value = true;
  try {
    statHandlers.value = (await queryStatHandlers({
      domainId: props.domainId,
      keyword,
      limit: 10,
    })).data || [];
  } finally {
    statHandlerLoading.value = false;
  }
}

async function handleStatHandlerVisibleChange(visible: boolean): Promise<void> {
  if (visible) await searchStatHandlers();
}

async function reset(): Promise<void> {
  if (props.metric && props.metric.metricUsage !== props.metricUsage) {
    ElMessage.error("指标用途与当前页签不一致，请返回对应页签编辑");
    emit("update:modelValue", false);
    return;
  }
  form.typeId = props.metric?.typeId || props.typeId || "";
  form.metricName = props.metric?.metricName || "";
  form.metricCode = props.metric?.metricCode || "";
  form.dataType = props.metric?.dataType || "NUMBER";
  form.sourceType = props.metric?.sourceType || "FIXED";
  form.metricPurpose = props.metricUsage === 1 ? "SCORE" : "STAT";
  form.handlerCode = props.metric?.handlerCode || "";
  form.statHandlerCode = props.metric?.statHandlerCode || "";
  form.statSourceType = props.metric?.statSourceType || "STAT_HANDLER";
  form.referencedScoringMetricId = props.metric?.referencedScoringMetricId || "";
  form.formulaContent = props.metric?.formulaContent || "";
  form.metricDesc = props.metric?.metricDesc || "";
  Object.assign(metadata, toMetadataForm(props.metric));
  candidateKeyword.value = "";
  candidateCodes.value = usableMetrics.value
      .filter((item) => form.formulaContent.includes(item.metricCode))
      .map((item) => item.metricCode);
  formulaTestResult.value = undefined;
  syncFormulaTestVariables();
  candidateMetrics.value = [];
  scoringMetrics.value = props.metricUsage === 2
      ? (await queryMetrics({ domainId: props.domainId, usageMask: 1 })).data || []
      : props.availableMetrics.filter((item) => item.metricUsage === 1);
  if (form.sourceType === "FORMULA") scheduleCandidateSearch(true);
  await searchMetricHandlers(form.handlerCode);
  await searchStatHandlers(form.statHandlerCode);
}

async function save(): Promise<void> {
  if (props.metric && props.metric.metricUsage !== props.metricUsage) {
    ElMessage.warning("指标用途与当前页签不一致，禁止修改用途");
    return;
  }
  if (!form.metricName.trim() || !form.metricCode.trim() || !form.typeId) {
    ElMessage.warning("请填写指标名称、代码并选择分类");
    return;
  }
  const metricUsage = props.metricUsage;
  const isScorePurpose = metricUsage === 1;
  const isStatPurpose = metricUsage === 2;
  if (isScorePurpose
      && form.sourceType === "FIXED" && !form.handlerCode.trim()) {
    ElMessage.warning("请选择处理类（Spring Bean Code）");
    return;
  }
  if (form.sourceType === "FORMULA" && !validateFormulaLocally()) return;
  if (isStatPurpose && form.sourceType === "FIXED" && form.statSourceType === "STAT_HANDLER"
      && !form.statHandlerCode.trim()) {
    ElMessage.warning("请选择统计处理类（Spring Bean Code）");
    return;
  }
  if (isStatPurpose && form.sourceType === "FIXED" && form.statSourceType === "SCORING_METRIC_REFERENCE"
      && !form.referencedScoringMetricId) {
    ElMessage.warning("请选择引用的评分指标");
    return;
  }
  const metadataError = isScorePurpose ? validateMetadataForm(metadata) : undefined;
  if (metadataError) {
    ElMessage.warning(metadataError);
    return;
  }

  if (props.metric) {
    const codeChange = getMetricCodeChange(props.metric.metricCode, form.metricCode);
    if (codeChange) {
      try {
        await ElMessageBox.confirm(
            `原指标代码：${codeChange.previousCode}；新指标代码：${codeChange.nextCode}。` +
            "修改后，按旧代码取数及引用旧代码的运算公式可能失效；" +
            "已发布模型和历史运行记录仍保留原代码，不会随之修改。是否确认修改？",
            "确认修改指标代码",
            {
              type: "warning",
              confirmButtonText: "确认修改",
              cancelButtonText: "取消",
            },
        );
      } catch {
        return;
      }
    }
  }

  const body: TechRiskMetricAdd = {
    domainId: props.domainId,
    typeId: form.typeId,
    metricName: form.metricName.trim(),
    metricCode: form.metricCode.trim(),
    dataType: form.dataType,
    sourceType: form.sourceType,
    metricUsage: props.metricUsage,
    handlerCode: isScorePurpose && form.sourceType === "FIXED"
        ? form.handlerCode.trim() : undefined,
    statSourceType: isStatPurpose && form.sourceType === "FIXED" ? form.statSourceType : undefined,
    statHandlerCode: isStatPurpose && form.sourceType === "FIXED" && form.statSourceType === "STAT_HANDLER"
        ? form.statHandlerCode.trim() : undefined,
    referencedScoringMetricId: isStatPurpose && form.sourceType === "FIXED"
    && form.statSourceType === "SCORING_METRIC_REFERENCE"
        ? form.referencedScoringMetricId : undefined,
    formulaContent: form.sourceType === "FORMULA"
        ? form.formulaContent.trim() : undefined,
    metricDesc: form.metricDesc.trim() || undefined,
    state: props.metric?.state || "1",
    // 详情页元数据只属于评分页签；统计页签不传，后端保持原值。
    ...(isScorePurpose ? toMetadataPayload(metadata) : {}),
  };
  submitting.value = true;
  try {
    if (props.metric) {
      const request = { ...body, id: props.metric.id, revision: props.metric.revision };
      let result = (await modifyMetric(request)).data;
      if (result?.confirmationRequired && await confirmMetricImpacts(result, "修改")) {
        result = (await modifyMetric({ ...request, force: true })).data;
      }
      if (result?.confirmationRequired || !result?.changed) return;
    } else {
      await addMetric(body);
    }
    ElMessage.success("指标已保存");
    emit("update:modelValue", false);
    emit("saved");
  } catch (error) {
    if (props.metric && isMetricRevisionConflict(error)) emit("stale", props.metric.id);
    throw error;
  } finally {
    submitting.value = false;
  }
}

async function confirmMetricImpacts(
    result: TechRiskMetricMutationResult,
    action: string,
): Promise<boolean> {
  try {
    await ElMessageBox.confirm(
        `以下正在运行的模型激活版本使用了本指标或受影响的运算指标：\n\n` +
        `${buildMetricImpactMessage(result.impacts)}\n\n确认继续${action}吗？`,
        `确认${action}指标`,
        { type: "warning", confirmButtonText: `强制${action}`, cancelButtonText: "取消" },
    );
    return true;
  } catch {
    return false;
  }
}

async function obsoleteMetric(): Promise<void> {
  if (!props.metric) return;
  try {
    await ElMessageBox.confirm(
        `确认作废指标“${props.metric.metricName}”吗？作废后将不能用于新的模型配置。`,
        "作废指标",
        { type: "warning", confirmButtonText: "继续", cancelButtonText: "取消" },
    );
  } catch {
    return;
  }
  submitting.value = true;
  try {
    const request = { id: props.metric.id, revision: props.metric.revision };
    let result = (await deleteMetric(request)).data;
    if (result?.confirmationRequired && await confirmMetricImpacts(result, "作废")) {
      result = (await deleteMetric({ ...request, force: true })).data;
    }
    if (result?.confirmationRequired || !result?.changed) return;
    ElMessage.success("指标已作废");
    emit("update:modelValue", false);
    emit("saved");
  } catch (error) {
    if (isMetricRevisionConflict(error)) emit("stale", props.metric.id);
    throw error;
  } finally {
    submitting.value = false;
  }
}

async function restoreObsoleteMetric(): Promise<void> {
  if (!props.metric) return;
  try {
    await ElMessageBox.confirm(
        `确认恢复指标“${props.metric.metricName}”吗？恢复后将标记为待验证，验证通过后才能用于模型。`,
        "恢复指标",
        { type: "warning", confirmButtonText: "恢复", cancelButtonText: "取消" },
    );
  } catch {
    return;
  }
  submitting.value = true;
  try {
    const result = (await restoreMetric({ id: props.metric.id, revision: props.metric.revision })).data;
    if (!result?.changed) return;
    ElMessage.success("指标已恢复，当前为待验证状态");
    emit("update:modelValue", false);
    emit("saved");
  } catch (error) {
    if (isMetricRevisionConflict(error)) emit("stale", props.metric.id);
    throw error;
  } finally {
    submitting.value = false;
  }
}

watch(
    () => [
      props.modelValue,
      props.metric?.id,
      props.metric?.revision,
      props.typeId,
      props.metricUsage,
    ] as const,
    ([visible]) => visible && reset(),
    { immediate: true },
);
watch(
    [() => form.formulaContent, () => props.availableMetrics],
    syncFormulaTestVariables,
    { deep: true },
);
watch(() => form.metricPurpose, (purpose) => {
  if (purpose !== "STAT") {
    form.statHandlerCode = "";
    form.referencedScoringMetricId = "";
  }
  if (purpose !== "SCORE") {
    form.handlerCode = "";
    form.formulaContent = "";
  }
});
watch(candidateKeyword, () => {
  if (props.modelValue && form.sourceType === "FORMULA") scheduleCandidateSearch();
}, { flush: "sync" });
onBeforeUnmount(() => {
  if (candidateSearchTimer) clearTimeout(candidateSearchTimer);
  candidateRequestSequence += 1;
});
</script>

<style scoped>
.metric-form {
  display: block;
  width: 100%;
  --kui-input-default-width: 100%;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 22px;
}

.full-row {
  grid-column: 1 / -1;
}

.segmented {
  display: inline-flex;
  overflow: hidden;
  border: 1px solid #cbd2da;
  border-radius: 4px;
}

.segmented button {
  height: 32px;
  padding: 0 18px;
  border: 0;
  border-right: 1px solid #cbd2da;
  background: #fff;
  cursor: pointer;
}

.segmented button:last-child {
  border-right: 0;
}

.segmented button.active {
  background: #2a60a2;
  color: #fff;
}

.config-section {
  margin: 4px 0 18px;
  padding: 14px;
  border: 1px solid #dce3eb;
  border-radius: 4px;
  background: #fbfcfd;
}

.config-section h4 {
  margin: 0 0 12px;
  color: #303844;
}

.field-help,
.field-label,
.metric-search-item small,
.candidate-zone > span,
.formula-actions span {
  color: #7b8794;
  font-size: 12px;
}

.field-help {
  margin: 7px 0 0;
  line-height: 1.7;
}

.section-title-line,
.metric-search-item,
.candidate-zone,
.formula-actions,
.drawer-footer {
  display: flex;
  align-items: center;
}

.obsolete-button { margin-right: auto; }

.section-title-line,
.metric-search-item {
  justify-content: space-between;
}

.candidate-picker {
  display: grid;
  gap: 8px;
}

.metric-search-results {
  max-height: 176px;
  overflow: auto;
  border: 1px solid #dce3eb;
  border-radius: 4px;
  background: #fff;
}

.metric-search-item {
  min-height: 44px;
  padding: 6px 10px;
  border-bottom: 1px dashed #e1e5e9;
}

.metric-search-item:last-child {
  border-bottom: 0;
}

.metric-search-item strong,
.metric-search-item small {
  display: block;
}

.candidate-zone {
  flex-wrap: wrap;
  gap: 7px;
  min-height: 42px;
  padding: 8px;
  border: 1px dashed #cbd8e6;
  border-radius: 4px;
  background: #fff;
}

.formula-token {
  min-height: 30px;
  padding: 4px 10px;
  border: 1px solid #c8d6e5;
  border-radius: 3px;
  background: #eef4fb;
  color: #2a60a2;
  cursor: pointer;
}

.metric-token small {
  display: block;
  font-size: 10px;
}

.formula-workbench {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 14px;
  margin-top: 12px;
}

.operator-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 6px;
  margin-top: 8px;
}

.other-functions {
  grid-column: span 2;
  border-color: #2a60a2;
  background: #fff;
}

.formula-translation {
  margin-top: 8px;
}

.formula-translation > strong {
  display: block;
  margin-bottom: 6px;
  color: #303844;
  font-size: 13px;
}

.formula-translation-content {
  box-sizing: border-box;
  min-height: 96px;
  padding: 10px 12px;
  overflow: auto;
  border: 1px solid #d8e0e9;
  border-radius: 3px;
  background: #f7f9fc;
  color: #334963;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.formula-actions {
  gap: 10px;
  margin-top: 12px;
}

.formula-test-entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding: 12px;
  border: 1px solid #cbd8e6;
  border-radius: 4px;
  background: #fff;
}

.formula-test-entry .field-help {
  margin-top: 3px;
}

.formula-test-content {
  padding: 4px 8px 8px;
}

.formula-code-card {
  display: grid;
  gap: 7px;
  margin: 0;
  padding: 16px 18px;
  border: 1px solid #dbe7f4;
  border-left: 4px solid #2a60a2;
  border-radius: 6px;
  background: #f3f7fc;
}

.formula-code-card > span,
.formula-test-section-title > strong {
  color: #303844;
  font-size: 14px;
}

.formula-code-card code {
  color: #174f8f;
  font-size: 14px;
  font-weight: 600;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.formula-code-card small {
  color: #718096;
  line-height: 1.6;
}

.formula-test-section-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-top: 20px;
  padding: 0 2px;
}

.formula-test-section-title > span {
  color: #8793a1;
  font-size: 12px;
}

.formula-test-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-top: 12px;
}

.formula-test-variable-card {
  display: block;
  min-width: 0;
  padding: 14px;
  border: 1px solid #e0e6ed;
  border-radius: 6px;
  background: #fafbfd;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.formula-test-variable-card:focus-within {
  border-color: #79a7da;
  box-shadow: 0 0 0 2px rgb(42 96 162 / 8%);
  background: #fff;
}

.formula-test-empty,
.formula-test-warning {
  margin: 12px 0 0;
  padding: 10px 12px;
  border-radius: 4px;
}

.formula-test-empty {
  background: #f5f7fa;
  color: #7b8794;
}

.formula-test-warning {
  border: 1px solid #f0c36d;
  background: #fff8e8;
  color: #8a5b00;
}

.formula-test-warning p,
.formula-test-warning small {
  display: block;
  margin: 5px 0 0;
}

.formula-test-variable-name,
.formula-test-variable-name small {
  display: block;
}

.formula-test-variable-name {
  margin-bottom: 10px;
  color: #354052;
  font-size: 13px;
  font-weight: 600;
}

.formula-test-variable-name small {
  margin-top: 4px;
  color: #7b8794;
  font-size: 11px;
  font-weight: 400;
}

.formula-test-result {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  padding: 15px 18px;
  border: 1px solid #b8d6f5;
  border-radius: 4px;
  background: #eef6ff;
}

.formula-test-value {
  color: #2a60a2;
  font-size: 24px;
}

.drawer-footer {
  justify-content: flex-end;
  gap: 8px;
}

.formula-test-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

:global(.formula-test-modal .el-dialog__body) {
  padding: 20px 24px 18px;
}

:global(.formula-test-modal .el-dialog__footer) {
  padding: 14px 24px 16px;
  border-top: 1px solid #edf0f3;
}

.guide-intro {
  margin-bottom: 18px;
}

.guide-category {
  margin-bottom: 20px;
}

.guide-category h4 {
  margin: 0 0 8px;
  color: #303844;
}

.function-guide-item {
  margin-bottom: 10px;
  padding: 10px;
  border: 1px solid #dce3eb;
  border-radius: 4px;
  background: #fbfcfd;
}

.function-guide-item p {
  margin: 5px 0 8px;
  color: #7b8794;
  font-size: 12px;
  line-height: 1.6;
}

.guide-code,
.guide-example {
  display: block;
  width: 100%;
  margin-top: 6px;
  padding: 6px 8px;
  border: 1px solid #c8d6e5;
  border-radius: 3px;
  background: #eef4fb;
  color: #2a60a2;
  text-align: left;
  cursor: pointer;
  font-family: inherit;
  font-size: 12px;
}

.guide-example {
  background: #fff;
}

:deep(.metric-form .el-form-item__content) {
  display: block;
  width: 100%;
}

@media (max-width: 760px) {
  .form-grid,
  .formula-workbench,
  .formula-test-grid {
    grid-template-columns: 1fr;
  }
}
</style>
