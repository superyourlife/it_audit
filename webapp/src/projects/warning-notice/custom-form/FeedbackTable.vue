<template>
  <div class="feedback-table">
    <el-table :data="lines" border max-height="540" style="width: 100%">
      <el-table-column fixed prop="orgName" label="机构名称" width="160" show-overflow-tooltip />
      <el-table-column label="机构类型" width="130"
        ><template #default="{ row }">{{ orgLabel(row.orgType) }}</template></el-table-column
      >
      <el-table-column label="阅读状态" width="92"
        ><template #default="{ row }">{{
          row.readTime ? "已读" : "未读"
        }}</template></el-table-column
      >
      <el-table-column label="反馈状态" width="140"
        ><template #default="{ row }">{{
          optionLabel(feedbackStatusOptions, row.feedbackStatus)
        }}</template></el-table-column
      >
      <el-table-column label="反馈时间" width="162"
        ><template #default="{ row }">{{
          formatDateTimeText(row.submitTime)
        }}</template></el-table-column
      >
      <el-table-column
        v-for="f in form.fields"
        :key="f.id"
        :label="f.label"
        min-width="150"
        show-overflow-tooltip
      >
        <template #default="{ row }">{{ valueText(row.answers[f.id]) || "-" }}</template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="76"
        ><template #default="{ row }">
          <el-button v-if="row.submitTime" link type="primary" @click="open(row)">{{
            canReview && row.feedbackStatus === "FORM_REVIEW" ? "审核" : "查看"
          }}</el-button>
          <span v-else>-</span>
        </template></el-table-column
      >
    </el-table>
    <el-dialog
      v-model="visible"
      :title="selected?.orgName + (form.multiple && canReview && selected?.feedbackStatus === 'FORM_REVIEW'
        ? ' · 整份审核（共 ' + answers.length + ' 条明细）' : ' · 填报详情')"
      width="min(820px, 94vw)"
      append-to-body
    >
      <answer-rows :form="form" :model-value="answers" readonly />
      <template v-if="canReview && selected?.feedbackStatus === 'FORM_REVIEW'">
        <el-input
          v-model="opinion"
          type="textarea"
          maxlength="1000"
          placeholder="审核意见（驳回时必填）"
        />
        <div class="actions"
          ><el-button :disabled="busy" @click="review('REJECT')">驳回补正</el-button
          ><el-button type="primary" :loading="busy" @click="review('PASS')"
            >审核通过</el-button
          ></div
        >
      </template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
  import { computed, ref } from "vue";
  import { ElMessage } from "element-plus";
  import { formatDateTimeText, reviewForm } from "../services/api";
  import { feedbackStatusOptions, optionLabel } from "../constants/options";
  import { valueText, type NoticeForm, type FormRow } from "./types";
  import AnswerRows from "./AnswerRows.vue";
  const props = defineProps<{
    form: NoticeForm;
    receipts: Record<string, any>[];
    canReview: boolean;
    orgLabel: (type: string) => string;
  }>();
  const emit = defineEmits<{ (e: "refresh"): void }>();
  const parse = (s: string | undefined): FormRow[] => (s ? JSON.parse(s) : []);
  const lines = computed(() =>
    props.receipts.flatMap((r) => {
      const values = parse(r.customRowsJson);
      return (values.length ? values : [{}]).map((answers) => ({ ...r, answers }));
    }),
  );
  const selected = ref<Record<string, any>>(),
    visible = ref(false),
    opinion = ref(""),
    busy = ref(false);
  const answers = computed(() => parse(selected.value?.customRowsJson));
  function open(row: Record<string, any>) {
    selected.value = row;
    opinion.value = "";
    visible.value = true;
  }
  async function review(decision: string) {
    if (!selected.value || busy.value) return;
    if (decision === "REJECT" && !opinion.value.trim()) {
      ElMessage.warning("请填写驳回意见");
      return;
    }
    busy.value = true;
    try {
      await reviewForm(
        selected.value.receiptId,
        selected.value.customRevision,
        decision,
        opinion.value.trim(),
      );
      visible.value = false;
      ElMessage.success(decision === "PASS" ? "审核通过" : "已退回机构补正");
      emit("refresh");
    } finally {
      busy.value = false;
    }
  }
</script>
<style scoped>
  .feedback-table {
    width: 100%;
    max-width: 100%;
    min-width: 0;
    overflow: hidden;
  }
  .actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 12px;
  }
</style>
