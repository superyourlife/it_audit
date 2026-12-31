<template>
  <div class="feedback-form">
    <div class="fields">
      <label v-if="conclusions.length"
        ><span><b>*</b>反馈结论</span>
        <el-select v-model="model.disposeConclusion" placeholder="请选择反馈结论">
          <el-option v-for="item in conclusions" :key="item.value" v-bind="item" />
        </el-select>
      </label>
      <label
        ><span>完成时间</span><el-input model-value="" placeholder="提交时自动生成" disabled
      /></label>
      <label
        ><span>联系人</span
        ><el-input :model-value="profile.contactName" placeholder="账号没有维护姓名" disabled
      /></label>
      <label
        ><span>联系电话</span
        ><el-input :model-value="profile.contactPhone" placeholder="账号没有维护手机号" disabled
      /></label>
    </div>
    <p class="wn-hint">完成时间取实际提交时间，联系人和联系电话取自当前账号。</p>

    <template v-if="model.disposeConclusion === 'ABNORMAL'">
      <label
        ><span><b>*</b>当事机构、应急联系人及联系方式</span>
        <el-input v-model="model.incidentContact" maxlength="500" />
      </label>
      <label
        ><span><b>*</b>事件发生时间、地点</span>
        <el-input v-model="model.incidentTimePlace" maxlength="500" />
      </label>
      <label
        ><span><b>*</b>事件简要经过</span>
        <el-input
          v-model="model.incidentSummary"
          type="textarea"
          :rows="4"
          maxlength="2000"
          show-word-limit
        />
      </label>
    </template>

    <template v-if="form">
      <h4>在线填报表单</h4>
      <answer-rows v-model="model.rows" :form="form" />
    </template>

    <template v-if="conclusions.length">
      <label
        ><span>处置情况</span>
        <el-input
          v-model="model.feedbackContent"
          type="textarea"
          :rows="5"
          maxlength="10000"
          show-word-limit
          placeholder="选填"
        />
      </label>
      <div class="upload"><span>处置附件</span><attachment-list v-model="model.attachments" /></div>
    </template>
  </div>
</template>

<script lang="ts" setup>
  import { computed, reactive, watch } from "vue";
  import AttachmentList from "../components/AttachmentList.vue";
  import { conclusionOptions } from "../constants/options";
  import AnswerRows from "../custom-form/AnswerRows.vue";
  import { rowProblem, type FormRow, type NoticeForm } from "../custom-form/types";
  import type { Attachment, FeedbackPayload, Profile } from "../types";

  const props = defineProps<{
    receipt: Record<string, any>;
    noticeType: string;
    form?: NoticeForm;
    attachments: Attachment[];
    profile: Profile;
  }>();

  const conclusions = computed(() => conclusionOptions(props.noticeType));
  const model = reactive({
    disposeConclusion: "",
    feedbackContent: "",
    incidentContact: "",
    incidentTimePlace: "",
    incidentSummary: "",
    rows: [] as FormRow[],
    attachments: [] as Attachment[],
  });

  /** 有草稿用草稿，被驳回的用上次提交的内容；首次填写时反馈结论不设默认值。 */
  function fill() {
    const { receipt, attachments } = props;
    const source: Record<string, any> = receipt.draftJson
      ? JSON.parse(receipt.draftJson)
      : {
          ...receipt,
          rows: receipt.customRowsJson ? JSON.parse(receipt.customRowsJson) : undefined,
          attachments,
        };
    Object.assign(model, {
      disposeConclusion: source.disposeConclusion || "",
      feedbackContent: source.feedbackContent || "",
      incidentContact: source.incidentContact || "",
      incidentTimePlace: source.incidentTimePlace || "",
      incidentSummary: source.incidentSummary || "",
      rows: source.rows?.length ? source.rows : [{}],
      attachments: source.attachments || [],
    });
  }
  // 只在换了通报时重填，保存草稿后不动正在输入的内容
  watch(() => props.receipt.receiptId, fill, { immediate: true });

  function problem(): string {
    if (conclusions.value.length && !model.disposeConclusion) return "请选择反馈结论";
    if (model.disposeConclusion === "ABNORMAL") {
      if (!model.incidentContact.trim()) return "请填写当事机构、应急联系人及联系方式";
      if (!model.incidentTimePlace.trim()) return "请填写事件发生时间、地点";
      if (!model.incidentSummary.trim()) return "请填写事件简要经过";
    }
    return props.form ? rowProblem(props.form, model.rows) : "";
  }

  const payload = (revision: number): FeedbackPayload => ({
    ...model,
    receiptId: props.receipt.receiptId,
    revision,
    rows: props.form ? model.rows : undefined,
  });

  defineExpose({ problem, payload, model });
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .fields {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px 20px;
  }

  label,
  .upload {
    display: block;
    min-width: 0;

    > span {
      display: block;
      margin-bottom: 6px;
      color: #303133;
    }

    b {
      margin-right: 3px;
      color: #e5484d;
    }

    :deep(.el-select) {
      width: 100%;
    }
  }

  .wn-hint {
    margin-bottom: 14px;
  }

  .feedback-form > label,
  .upload {
    margin-bottom: 14px;
  }

  h4 {
    margin: 4px 0 10px;
    color: #303133;
    font-weight: 700;
  }

  @media (max-width: 760px) {
    .fields {
      grid-template-columns: minmax(0, 1fr);
    }
  }
</style>
