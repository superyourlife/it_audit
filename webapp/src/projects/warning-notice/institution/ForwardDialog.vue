<template>
  <el-dialog
    :model-value="modelValue"
    title="转发给本辖区机构"
    width="min(620px, 94vw)"
    append-to-body
    @update:model-value="emit('update:modelValue', $event)"
    @open="open"
  >
    <p class="wn-hint scope"
      >转发会生成一条新通报，标题、正文、附件和反馈要求与原通报相同，由本单位查看反馈和审核。已经收到过的机构不能重复选择。</p
    >
    <org-picker
      v-model="orgs"
      v-model:unmatched="unmatched"
      v-loading="loading"
      :groups="groups"
      :exclude="sent"
    />
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :disabled="!orgs.length" :loading="busy" @click="submit"
        >转发给 {{ orgs.length }} 家机构</el-button
      >
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { ref } from "vue";
  import { ElMessage } from "element-plus";
  import OrgPicker from "../components/OrgPicker.vue";
  import { useOrgGroups } from "../hooks/useOrgGroups";
  import { forwardNotice, querySentOrgCodes } from "../services/api";
  import type { Org } from "../types";

  const props = defineProps<{
    modelValue: boolean;
    noticeId: string;
    /** 本单位之前转发出去的通报。 */
    forwards: { noticeId: string }[];
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "done"): void;
  }>();

  const groups = useOrgGroups();
  const orgs = ref<Org[]>([]);
  const unmatched = ref<string[]>([]);
  const sent = ref<string[]>([]);
  const loading = ref(false);
  const busy = ref(false);

  async function open() {
    orgs.value = [];
    unmatched.value = [];
    loading.value = true;
    try {
      sent.value = await querySentOrgCodes(props.forwards.map((item) => item.noticeId));
    } finally {
      loading.value = false;
    }
  }

  async function submit() {
    busy.value = true;
    try {
      await forwardNotice(props.noticeId, orgs.value);
      ElMessage.success(`已转发给 ${orgs.value.length} 家机构`);
      emit("update:modelValue", false);
      emit("done");
    } finally {
      busy.value = false;
    }
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .scope {
    margin: 0 0 12px;
  }
</style>
