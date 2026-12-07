<template>
  <el-dialog
    v-model="visible"
    title="批量导入"
    width="600px"
    class="app-security-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    :show-close="!busy"
    :before-close="beforeClose"
    destroy-on-close
    @closed="resetFile"
  >
    <el-alert
      :title="
        kind === 'news'
          ? '增量导入：追加资讯，不覆盖现有记录'
          : '全量覆盖：导入成功后将替换现有名单（含人工修改的数据）'
      "
      :type="kind === 'news' ? 'info' : 'warning'"
      :closable="false"
      show-icon
    />
    <p class="import-description">
      请先下载模板，按模板填写后上传 Excel 文件（.xlsx / .xls）。
      <template v-if="kind === 'news'">附件请在资讯编辑页面单独上传。</template>
      <template v-else-if="kind === 'filing'">
        同名 App 按平台分行填写，其余业务字段须一致；系统校验后合并平台，成功条数为合并后的数量。
      </template>
    </p>
    <el-upload
      :key="uploadKey"
      :auto-upload="false"
      :limit="1"
      :disabled="busy || !canWrite"
      drag
      accept=".xlsx,.xls"
      :on-change="selectFile"
      :on-remove="resetFile"
      :on-exceed="() => ElMessage.warning('请先移除已选文件，再选择新文件')"
    >
      <div class="import-upload-label">点击选择或拖拽 Excel 文件到此处</div>
    </el-upload>
    <el-button link type="primary" :loading="downloading" @click="getTemplate"
      >下载导入模板</el-button
    >
    <el-alert v-if="failure" class="import-error" :title="failure" type="error" :closable="false" />
    <template #footer>
      <kui-button :disabled="busy" @click="visible = false">取消</kui-button>
      <kui-button
        v-if="canWrite"
        type="primary"
        :loading="busy"
        :disabled="!file || busy"
        @click="startImport"
        >开始导入</kui-button
      >
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
  import { computed, ref } from "vue";
  import { ElMessage, ElMessageBox, type UploadFile } from "element-plus";
  import { downloadTemplate, importRecords } from "../services/api";
  import { errorText } from "../services/response";
  import type { AppSecurityKind, ImportResult } from "../types";

  const props = defineProps<{ modelValue: boolean; kind: AppSecurityKind; canWrite: boolean }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "imported", value: ImportResult): void;
  }>();
  const visible = computed({
    get: () => props.modelValue,
    set: (value) => emit("update:modelValue", value),
  });
  const file = ref<File>();
  const uploadKey = ref(0);
  const busy = ref(false);
  const downloading = ref(false);
  const failure = ref("");
  function selectFile(value: UploadFile) {
    file.value = value.raw;
    failure.value = "";
  }
  function resetFile() {
    file.value = undefined;
    failure.value = "";
    uploadKey.value++;
  }
  function beforeClose(done: () => void) {
    if (!busy.value) done();
  }

  async function getTemplate() {
    if (downloading.value) return;
    downloading.value = true;
    try {
      await downloadTemplate(props.kind);
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      downloading.value = false;
    }
  }

  async function startImport() {
    if (!props.canWrite || !file.value || busy.value) return;
    busy.value = true;
    failure.value = "";
    try {
      if (props.kind !== "news") {
        try {
          await ElMessageBox.confirm("本次导入将覆盖全部现有名单，是否继续？", "确认全量覆盖", {
            type: "warning",
            confirmButtonText: "确认覆盖",
            cancelButtonText: "取消",
          });
        } catch {
          return;
        }
      }
      const result = await importRecords(props.kind, file.value);
      ElMessage.success(`导入成功，共 ${result.importedCount} 条`);
      visible.value = false;
      emit("imported", result);
    } catch (error) {
      failure.value = errorText(error);
    } finally {
      busy.value = false;
    }
  }
</script>
