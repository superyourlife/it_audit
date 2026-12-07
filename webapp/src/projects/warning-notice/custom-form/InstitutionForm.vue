<template>
  <section>
    <h3>在线填报</h3>
    <answer-rows v-if="rows.length" v-model="rows" :form="form" :readonly="!editable" />
    <p v-else>尚未提交填报内容</p>
    <div v-if="editable" class="actions"
      ><el-button :disabled="busy" @click="save(false)">保存草稿</el-button>
      <el-button type="primary" :loading="busy" @click="save(true)">{{
        receipt.submitTime ? "重新提交审核" : "提交审核"
      }}</el-button></div
    >
    <template v-if="events?.length">
      <h3>审核流水</h3>
      <ol
        ><li v-for="(event, i) in events" :key="i"
          ><strong>{{ nodes[event.node] || event.node }}</strong> {{ event.actor }} ·
          {{ formatDateTimeText(event.eventTime) }}
          <span v-if="event.opinion"> · {{ event.opinion }}</span></li
        ></ol
      >
    </template>
  </section>
</template>
<script setup lang="ts">
  import { computed, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { saveFormRows, formatDateTimeText } from "../services/api";
  import AnswerRows from "./AnswerRows.vue";
  import { rowProblem, type FormRow, type NoticeForm } from "./types";
  const props = defineProps<{
    form: NoticeForm;
    receipt: Record<string, any>;
    draft?: string;
    events?: Record<string, string>[];
    readonly: boolean;
  }>();
  const emit = defineEmits<{ (e: "refresh"): void }>();
  const nodes: Record<string, string> = {
    SUBMIT: "机构提交审核",
    FORM_PASS: "监管审核通过",
    FORM_RETURN: "监管驳回",
    FORM_LATE: "监管驳回",
  };
  const editable = computed(
    () =>
      !props.readonly &&
      ["PENDING", "OVERDUE", "FORM_RETURN", "FORM_LATE"].includes(props.receipt.feedbackStatus),
  );
  const rows = ref<FormRow[]>([]),
    busy = ref(false);
  watch(
    () => [props.receipt, props.draft, editable.value],
    () => {
      const json = (editable.value && props.draft) || props.receipt.customRowsJson;
      rows.value = json ? JSON.parse(json) : editable.value ? [{}] : [];
    },
    { immediate: true },
  );
  async function save(submit: boolean) {
    if (busy.value) return;
    const problem = submit ? rowProblem(props.form, rows.value) : "";
    if (problem) {
      ElMessage.warning(problem);
      return;
    }
    busy.value = true;
    try {
      if (
        submit &&
        !(await ElMessageBox.confirm("提交后由监管端审核，确认提交当前填报内容？", "提交审核").then(
          () => true,
          () => false,
        ))
      )
        return;
      await saveFormRows(props.receipt.receiptId, props.receipt.customRevision, rows.value, submit);
      ElMessage.success(submit ? "已提交审核" : "草稿已保存");
      emit("refresh");
    } finally {
      busy.value = false;
    }
  }
</script>
<style scoped>
  .actions {
    display: flex;
    gap: 8px;
    margin-top: 12px;
  }
  h3 {
    font-size: 16px;
    margin: 0 0 12px;
  }
  .actions + h3,
  ol {
    margin-top: 16px;
  }
  li {
    overflow-wrap: anywhere;
    padding: 4px 0;
    white-space: pre-wrap;
  }
</style>
