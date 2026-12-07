<template>
  <kui-dialog
    :model-value="modelValue"
    :title="standard ? '编辑评级标准' : '新建评级标准'"
    width="920px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="rating-form">
      <label class="form-field">
        <span class="field-label required">标准名称</span>
        <kui-input v-model="form.standardName" width="100%" placeholder="如：主体信用评级（AAA 体系）" />
      </label>
      <label class="form-field">
        <span class="field-label">复制自已有标准（可选，可跨领域）</span>
        <kui-select
          v-model="copySourceId"
          :options="copyOptions"
          value-key="value"
          label-key="label"
          width="100%"
          clearable
          placeholder="不复制，手动配置"
          @change="copyFromStandard"
        />
      </label>
      <label class="form-field full">
        <span class="field-label">标准说明</span>
        <kui-input v-model="form.standardDesc" width="100%" placeholder="可选" />
      </label>
    </div>

    <section class="segment-editor">
      <div class="segment-head">
        <span>等级名称</span><span>下限</span><span>得分下限</span><span>得分上限</span
        ><span>上限</span><span>颜色</span><span>操作</span>
      </div>
      <div v-for="(segment, index) in form.segments" :key="index" class="segment-row">
        <kui-input v-model="segment.gradeName" width="100%" placeholder="如 AAA" />
        <kui-select
          v-model="segment.lowerInclusive"
          :options="boundaryOptions"
          value-key="value"
          label-key="label"
          width="100%"
        />
        <kui-input
          :model-value="segment.lowerScore"
          type="number"
          width="100%"
          placeholder="留空为 -∞"
          @update:model-value="setScore(segment, 'lowerScore', $event)"
        />
        <kui-input
          :model-value="segment.upperScore"
          type="number"
          width="100%"
          placeholder="留空为 +∞"
          @update:model-value="setScore(segment, 'upperScore', $event)"
        />
        <kui-select
          v-model="segment.upperInclusive"
          :options="boundaryOptions"
          value-key="value"
          label-key="label"
          width="100%"
        />
        <ScoreColorPicker
          v-model="segment.colorValue"
          :label="`选择${segment.gradeName || '当前等级'}的颜色`"
        />
        <kui-button type="text" class="danger-action" @click="removeSegment(index)">
          删除
        </kui-button>
      </div>
      <div class="segment-actions">
        <kui-button @click="addSegment">＋ 添加分段</kui-button>
        <span>得分下限留空表示负无穷（-∞），得分上限留空表示正无穷（+∞）；无穷边界必须选择“不包含”。[ ] 表示包含边界，( ) 表示不包含。</span>
      </div>
    </section>

    <template #footer>
      <kui-button @click="emit('update:modelValue', false)">取消</kui-button>
      <kui-button type="primary" :loading="saving" @click="save">确认</kui-button>
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import {
    addRatingStandard,
    modifyRatingStandard,
    queryRatingStandardById,
    type TechRiskRatingSegment,
    type TechRiskRatingStandard,
    type TechRiskRatingStandardAdd,
  } from "../api/rating-standard";
  import { validateRatingSegments } from "../rating-range";
  import { DEFAULT_SCORE_COLORS, normalizeScoreColor } from "../../score-color";
  import ScoreColorPicker from "../../components/ScoreColorPicker.vue";
  import { buildRatingStandardSubmitBody } from "../rating-standard-submit";

  interface RatingForm {
    id?: string;
    standardName: string;
    standardDesc: string;
    segments: TechRiskRatingSegment[];
    revision?: number;
  }

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    standards: TechRiskRatingStandard[];
    standard?: TechRiskRatingStandard;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const form = reactive<RatingForm>({ standardName: "", standardDesc: "", segments: [] });
  const saving = ref(false);
  const copySourceId = ref("");
  const boundaryOptions = [
    { value: true, label: "包含" },
    { value: false, label: "不包含" },
  ];
  const copyOptions = computed(() => [
    { value: "", label: "不复制，手动配置" },
    ...props.standards
      .filter((item) => item.id !== props.standard?.id)
      .map((item) => ({
        value: item.id,
        label: `${item.standardName}（${item.domainName || item.domainId}）`,
      })),
  ]);

  function cloneSegments(segments: TechRiskRatingSegment[]): TechRiskRatingSegment[] {
    return segments.map((segment, index) => ({
      id: segment.id,
      standardId: segment.standardId,
      gradeName: segment.gradeName,
      lowerScore: segment.lowerScore,
      lowerInclusive: segment.lowerInclusive,
      upperScore: segment.upperScore,
      upperInclusive: segment.upperInclusive,
      sortNo: index + 1,
      colorValue:
        normalizeScoreColor(segment.colorValue) ||
        DEFAULT_SCORE_COLORS[index % DEFAULT_SCORE_COLORS.length],
    }));
  }

  function addSegment(): void {
    form.segments.push({
      gradeName: "",
      lowerInclusive: true,
      upperInclusive: false,
      colorValue: DEFAULT_SCORE_COLORS[form.segments.length % DEFAULT_SCORE_COLORS.length],
      sortNo: form.segments.length + 1,
    });
  }

  function setScore(
    segment: TechRiskRatingSegment,
    field: "lowerScore" | "upperScore",
    value: string | number | undefined,
  ): void {
    segment[field] = value === "" || value === undefined ? undefined : Number(value);
    // 输入框清空时即明确切换为无穷边界，并自动采用唯一合法的“不包含”。
    if (segment[field] === undefined) {
      if (field === "lowerScore") segment.lowerInclusive = false;
      else segment.upperInclusive = false;
    }
  }

  function removeSegment(index: number): void {
    if (form.segments.length === 1) {
      ElMessage.warning("至少保留一个评级分段");
      return;
    }
    form.segments.splice(index, 1);
  }

  async function copyFromStandard(): Promise<void> {
    if (!copySourceId.value) return;
    const detail = (await queryRatingStandardById(copySourceId.value)).data;
    if (!detail) return;
    form.standardName = detail.standardName;
    form.standardDesc = detail.standardDesc || "";
    form.segments = cloneSegments(detail.segments || []);
    ElMessage.success(`已带入标准“${detail.standardName}”的配置，保存时将创建为新标准`);
    form.id = undefined;
    form.revision = undefined;
  }

  async function reset(): Promise<void> {
    copySourceId.value = "";
    let detail = props.standard;
    if (props.standard?.id)
      detail = (await queryRatingStandardById(props.standard.id)).data || props.standard;
    form.id = detail?.id;
    form.standardName = detail?.standardName || "";
    form.standardDesc = detail?.standardDesc || "";
    form.segments = cloneSegments(
      detail?.segments?.length
        ? detail.segments
        : [{ gradeName: "", lowerInclusive: true, upperInclusive: false, colorValue: DEFAULT_SCORE_COLORS[0] }],
    );
    form.revision = detail?.revision;
  }

  async function save(): Promise<void> {
    if (!form.standardName.trim()) {
      ElMessage.warning("请填写标准名称");
      return;
    }
    if (form.segments.some((item) => !item.gradeName.trim())) {
      ElMessage.warning("请完整填写每个分段的等级名称");
      return;
    }
    const duplicateName = props.standards.some(
      (item) =>
        item.domainId === props.domainId &&
        item.standardName === form.standardName.trim() &&
        item.id !== form.id,
    );
    if (duplicateName) {
      ElMessage.warning("评级标准名称已存在");
      return;
    }
    const segmentError = validateRatingSegments(form.segments);
    if (segmentError) {
      ElMessage.warning(segmentError);
      return;
    }
    const body: TechRiskRatingStandardAdd = buildRatingStandardSubmitBody({
      domainId: props.domainId,
      standardName: form.standardName.trim(),
      standardDesc: form.standardDesc.trim() || undefined,
      segments: form.segments,
      state: props.standard?.state || "1",
    });
    saving.value = true;
    try {
      if (form.id && form.revision !== undefined) {
        await modifyRatingStandard({ ...body, id: form.id, revision: form.revision });
      } else {
        await addRatingStandard(body);
      }
      ElMessage.success("评级标准已保存");
      emit("update:modelValue", false);
      emit("saved");
    } finally {
      saving.value = false;
    }
  }

  watch(
    () => props.modelValue,
    (visible) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .rating-form {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }
  .form-field {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .full {
    grid-column: 1 / -1;
  }
  .field-label {
    color: #344054;
  }
  .field-label.required::after {
    content: " *";
    color: #e34d59;
  }
  .segment-editor {
    margin-top: 20px;
    overflow: hidden;
    border: 1px solid #d7dee8;
    border-radius: 4px;
  }
  .segment-head,
  .segment-row {
    display: grid;
    grid-template-columns: minmax(180px, 1fr) 88px 105px 105px 88px 64px 72px;
    align-items: center;
    min-width: 760px;
  }
  .segment-head {
    min-height: 42px;
    background: #f3f6f9;
    color: #53677d;
  }
  .segment-head > span { padding: 0 12px; }
  .segment-row > * { margin: 0; }
  .segment-row > :last-child { justify-self: center; }
  .segment-row :deep(.score-color-trigger) { justify-self: center; }
  /* 控件边框作为表格内线：去除圆角使分隔线连续 */
  .segment-row :deep(.el-input__wrapper),
  .segment-row :deep(.el-select__wrapper) {
    border-radius: 0;
  }
  .segment-actions {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    color: #7b8794;
    border-top: 1px solid #e5e9ef;
  }
  .danger-action {
    color: #e34d59;
  }
</style>
