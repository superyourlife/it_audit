<template>
  <div class="feedback-view">
    <info-grid :items="items" />
    <template v-if="form && rows.length">
      <h4>在线填报表单</h4>
      <answer-rows :form="form" :model-value="rows" readonly />
    </template>
    <template v-if="attachments.length">
      <h4>处置附件</h4>
      <attachment-list :model-value="attachments" readonly />
    </template>
  </div>
</template>

<script lang="ts" setup>
  import { computed } from "vue";
  import AttachmentList from "./AttachmentList.vue";
  import InfoGrid, { type InfoItem } from "./InfoGrid.vue";
  import AnswerRows from "../custom-form/AnswerRows.vue";
  import type { FormRow, NoticeForm } from "../custom-form/types";
  import { conclusionOptions, optionLabel } from "../constants/options";
  import { formatMinute } from "../services/api";
  import type { Attachment } from "../types";

  const props = withDefaults(
    defineProps<{
      /** 反馈内容：回执或流水里某一次提交的内容。 */
      feedback: Record<string, any>;
      noticeType?: string;
      form?: NoticeForm;
      attachments?: Attachment[];
    }>(),
    { noticeType: "", form: undefined, attachments: () => [] },
  );

  const rows = computed<FormRow[]>(() =>
    props.feedback.customRowsJson ? JSON.parse(props.feedback.customRowsJson) : [],
  );
  const items = computed<InfoItem[]>(() => {
    const f = props.feedback;
    const list: InfoItem[] = [
      { label: "完成时间", value: formatMinute(f.finishTime || f.submitTime) },
      { label: "联系人", value: f.contactName },
      { label: "联系电话", value: f.contactPhone },
    ];
    const conclusions = conclusionOptions(props.noticeType);
    if (!conclusions.length) return list;
    list.unshift({ label: "反馈结论", value: optionLabel(conclusions, f.disposeConclusion) });
    if (f.disposeConclusion === "ABNORMAL") {
      list.push(
        {
          label: "当事机构、应急联系人及联系方式",
          value: f.incidentContact,
          wide: true,
        },
        { label: "事件发生时间、地点", value: f.incidentTimePlace, wide: true },
        { label: "事件简要经过", value: f.incidentSummary, wide: true },
      );
    }
    list.push({ label: "处置情况", value: f.feedbackContent, wide: true });
    return list;
  });
</script>

<style lang="scss" scoped>
  h4 {
    margin: 16px 0 10px;
    color: #303133;
    font-weight: 700;
  }
</style>
