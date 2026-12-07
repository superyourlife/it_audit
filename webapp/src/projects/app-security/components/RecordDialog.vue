<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="980px"
    top="5vh"
    class="app-security-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    :show-close="!busy"
    :before-close="beforeClose"
    destroy-on-close
  >
    <el-form
      :model="form"
      label-position="top"
      :disabled="readonly || busy"
      @submit.prevent="submit"
    >
      <div class="record-form-grid">
        <el-form-item
          v-for="field in visibleFields"
          :key="field.key"
          :label="field.label"
          :required="!readonly && field.required"
          :class="{ 'full-width': field.key === 'title' || field.control === 'textarea' }"
        >
          <span v-if="readonly" class="readonly-value">{{ displayValue(form, field.key) }}</span>
          <el-select
            v-else-if="kind === 'filing' && field.key === 'platform'"
            v-model="filingPlatforms"
            multiple
            clearable
            class="field-control"
          >
            <el-option
              v-for="option in dict.platforms || []"
              :key="option"
              :label="option"
              :value="option"
            />
          </el-select>
          <el-select
            v-else-if="field.control === 'select'"
            v-model="form[field.key]"
            clearable
            class="field-control"
          >
            <el-option
              v-for="option in dict[field.options || ''] || []"
              :key="option"
              :label="option"
              :value="option"
            />
          </el-select>
          <el-date-picker
            v-else-if="field.control === 'date'"
            v-model="form[field.key]"
            class="field-control"
            type="date"
            value-format="YYYY-MM-DD"
            :format="field.key === 'detectionDate' ? 'YYYY年MM月DD日' : 'YYYY-MM-DD'"
            placeholder="请选择日期"
            :editable="false"
            clearable
          />
          <el-input
            v-else
            v-model="form[field.key]"
            :type="
              field.control === 'textarea'
                ? 'textarea'
                : field.control === 'number'
                  ? 'number'
                  : 'text'
            "
            :min="field.control === 'number' ? 0 : undefined"
            :max="field.control === 'number' ? 100 : undefined"
            :step="field.control === 'number' ? 'any' : undefined"
            :rows="3"
            :placeholder="`请输入${field.label}`"
          />
        </el-form-item>
        <template v-if="kind === 'news'">
          <el-form-item label="正文" class="full-width">
            <iframe
              v-if="readonly && form.content"
              class="news-content-preview"
              sandbox=""
              title="资讯正文"
              :srcdoc="contentDocument"
            ></iframe>
            <span v-else-if="readonly" class="readonly-value">暂无正文</span>
            <KuiRichtext
              v-else
              v-model="form.content"
              class="news-editor"
              :disabled="busy"
              script-src="/tinymce/tinymce.min.js"
            />
          </el-form-item>
          <el-form-item label="附件" class="full-width">
            <NewsAttachments
              v-model="attachments"
              :readonly="readonly"
              :disabled="saving"
              @busy-change="uploading = $event"
            />
          </el-form-item>
        </template>
      </div>
    </el-form>
    <el-alert v-if="failure" :title="failure" type="error" :closable="false" show-icon />
    <template #footer>
      <kui-button :disabled="busy" @click="visible = false">{{
        readonly ? "关闭" : "取消"
      }}</kui-button>
      <kui-button
        v-if="!readonly"
        type="primary"
        :loading="saving"
        :disabled="busy"
        @click="submit"
      >
        {{ uploading ? "附件上传中" : mode === "create" ? "保存并发布" : "保存修改" }}
      </kui-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import dayjs from "dayjs";
  import { ElMessage } from "element-plus";
  import { KuiRichtext } from "@szkingdom.koca.pro/richtext";
  import { pageConfig, displayValue, platformValues } from "../config";
  import { saveRecord } from "../services/api";
  import { errorText } from "../services/response";
  import NewsAttachments from "./NewsAttachments.vue";
  import type { AppSecurityKind, Attachment, DialogMode, SecurityRecord } from "../types";

  const props = defineProps<{
    modelValue: boolean;
    kind: AppSecurityKind;
    mode: DialogMode;
    record: SecurityRecord | null;
    dict: Record<string, string[]>;
    canWrite: boolean;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved", create: boolean): void;
  }>();
  const visible = computed({
    get: () => props.modelValue,
    set: (value) => emit("update:modelValue", value),
  });
  const form = reactive<Record<string, string>>({});
  const attachments = ref<Attachment[]>([]);
  const saving = ref(false);
  const uploading = ref(false);
  const failure = ref("");
  const busy = computed(() => saving.value || uploading.value);
  const readonly = computed(() => props.mode === "view" || !props.canWrite);
  const filingPlatforms = computed<string[]>({
    get: () => platformValues(form.platform),
    set: (values) => {
      form.platform = values.join("/");
      if (!values.includes("其它")) form.other = "";
    },
  });
  const hasOtherPlatform = computed(() =>
    props.kind === "filing" ? filingPlatforms.value.includes("其它") : form.platform === "其它",
  );
  const title = computed(
    () =>
      `${readonly.value ? "查看" : props.mode === "edit" ? "编辑" : "新增发布"}${props.kind === "news" ? "信息资讯" : props.kind === "filing" ? "备案数据" : "认证数据"}`,
  );
  const visibleFields = computed(() =>
    pageConfig[props.kind].fields.filter(
      (field) =>
        (field.key !== "other" || hasOtherPlatform.value) &&
        (props.kind !== "filing" || field.key !== "certNo" || form.certified !== "否"),
    ),
  );
  // 原文保存在后端；只在无脚本、无同源权限的 iframe 内显示，禁止父页面直接 v-html。
  const contentDocument = computed(() => {
    const content = form.content || "";
    const isHtml = /<\/?[a-z][^>]*>/i.test(content);
    // 富文本按HTML排版；历史纯文本转义显示并保留换行，不将尖括号或&解释为标签/实体。
    const body = isHtml
      ? content
      : content.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    return `<!doctype html><html><head><meta charset="utf-8"><meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; img-src data: https: http:"><style>body{font:14px/1.8 'Microsoft YaHei',sans-serif;color:#303133;margin:16px;overflow-wrap:anywhere;white-space:${isHtml ? "normal" : "pre-wrap"}}img{max-width:100%}table{max-width:100%;border-collapse:collapse}</style></head><body>${body}</body></html>`;
  });

  watch(
    () => props.modelValue,
    (open) => {
      if (!open) return;
      Object.keys(form).forEach((key) => {
        delete form[key];
      });
      const data = props.record as unknown as Record<string, unknown> | null;
      for (const field of pageConfig[props.kind].fields)
        form[field.key] = String(data?.[field.key] ?? "");
      form.id = props.record?.id || "";
      form.content = props.record?.content || "";
      if (props.mode === "create") {
        form.date = dayjs().format("YYYY-MM-DD");
        form.type = "资讯";
      }
      attachments.value = (props.record?.attachments || []).map((file) => ({ ...file }));
      failure.value = "";
    },
  );

  function beforeClose(done: () => void) {
    if (!busy.value) done();
  }
  async function submit() {
    if (readonly.value || busy.value) return;
    const missing = visibleFields.value.find((field) => field.required && !form[field.key]?.trim());
    if (missing) {
      ElMessage.warning(`请填写${missing.label}`);
      return;
    }
    if (props.kind === "filing" && form.ipv6TrafficRatio?.trim()) {
      const ratio = Number(form.ipv6TrafficRatio);
      if (!Number.isFinite(ratio) || ratio < 0 || ratio > 100) {
        ElMessage.warning("检测支持IPV6访问的应用流量占比须为0至100的数值，不带%号");
        return;
      }
    }
    saving.value = true;
    failure.value = "";
    try {
      const data: Record<string, string | Attachment[]> = { ...form };
      if (props.kind === "news") data.attachments = attachments.value;
      await saveRecord(props.kind, data, props.mode === "create");
      ElMessage.success(props.mode === "create" ? "资讯已发布" : "修改成功");
      visible.value = false;
      emit("saved", props.mode === "create");
    } catch (error) {
      failure.value = errorText(error);
    } finally {
      saving.value = false;
    }
  }
</script>
