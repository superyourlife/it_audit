<template>
 <div v-loading="busy" class="designer">
    <div class="tools">
      <el-button @click="downloadFormTemplate">下载默认模板</el-button>
      <el-button @click="input?.click()">上传 Excel 模板</el-button>
      <input ref="input" type="file" accept=".xlsx" hidden @change="upload" />
      <span>{{ modelValue?.filename }}</span>
      <el-checkbox
        v-if="modelValue"
        :model-value="modelValue.multiple"
        @update:model-value="setMultiple(Boolean($event))"
        >允许多条明细</el-checkbox
      >
      <el-button v-if="modelValue" @click="preview = !preview">{{
        preview ? "返回配置" : "机构端预览"
      }}</el-button>
    </div>
    <el-button v-if="!modelValue && !busy" @click="init">加载默认模板</el-button>
    <template v-if="modelValue">
      <answer-rows v-if="preview" v-model="examples" :form="modelValue" />
      <template v-else>
        <div class="scroll"
          ><table
            ><thead
              ><tr
                ><th>填报项名称</th><th>填报说明</th><th>字段类型</th><th>是否必填</th
                ><th>字典 / 校验规则</th><th aria-label="操作"></th></tr
            ></thead>
            <tbody
              ><tr v-for="f in modelValue.fields" :key="f.id">
                <td
                  ><el-input
                    :model-value="f.label"
                    maxlength="100"
                    @update:model-value="edit(f, { label: $event })"
                /></td>
                <td
                  ><el-input
                    type="textarea"
                    :model-value="f.instruction"
                    maxlength="2000"
                    @update:model-value="edit(f, { instruction: $event })"
                /></td>
                <td
                  ><el-select
                    :model-value="f.type"
                    @change="edit(f, { type: $event, min: undefined, max: undefined, dict: [] })"
                    ><el-option
                      v-for="(label, k) in fieldTypes"
                      :key="k"
                      :label="label"
                      :value="k" /></el-select
                ></td>
                <td
                  ><el-checkbox
                    :model-value="f.required"
                    @change="edit(f, { required: Boolean($event) })"
                /></td>
                <td v-if="['single', 'multi'].includes(f.type)"
                  ><el-input
                    :model-value="f.dict.join('，')"
                    placeholder="选项用逗号分隔"
                    @update:model-value="
                      edit(f, { dict: $event.split(/[,，]/).map((x: string) => x.trim()) })
                    "
                /></td>
                <td v-else
                  ><div class="bounds"
                    ><input
                      v-for="key in bounds"
                      :key="key"
                      :aria-label="key === 'min' ? '最小值' : '最大值'"
                      :placeholder="key === 'min' ? '最小值 / 长度' : '最大值 / 长度'"
                      :type="['date', 'month'].includes(f.type) ? f.type : 'number'"
                      :value="f[key]"
                      @input="edit(f, { [key]: ($event.target as HTMLInputElement).value })" /></div
                ></td>
                <td
                  ><el-button
                    link
                    type="danger"
                    @click="setFields(modelValue.fields.filter((x) => x.id !== f.id))"
                    >删除</el-button
                  ></td
                >
              </tr></tbody
            ></table
          ></div
        >
        <el-button
          :disabled="modelValue.fields.length >= 200"
          @click="setFields([...modelValue.fields, newField()])"
          >新增字段</el-button
        >
      </template>
    </template>
  </div>
</template>
<script setup lang="ts">
  import { onMounted, ref } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { loadDefaultForm, downloadFormTemplate, parseFormTemplate } from "../services/api";
  import { newField, fieldTypes, type FormField, type NoticeForm, type FormRow } from "./types";
  import AnswerRows from "./AnswerRows.vue";
  const props = defineProps<{ modelValue: NoticeForm | null }>();
  const emit = defineEmits<{
    (e: "update:modelValue", v: NoticeForm): void;
    (e: "loading", v: boolean): void;
  }>();
  const input = ref<HTMLInputElement>(),
    busy = ref(false),
    preview = ref(false),
    examples = ref<FormRow[]>([{}]);
  const bounds = ["min", "max"] as const;
  const setFields = (fields: FormField[]) => {
    if (props.modelValue) emit("update:modelValue", { ...props.modelValue, fields });
    examples.value = [{}];
  };
  const edit = (f: FormField, patch: Partial<FormField>) =>
    setFields(props.modelValue!.fields.map((x) => (x.id === f.id ? { ...f, ...patch } : x)));
  const setMultiple = (multiple: boolean) => {
    emit("update:modelValue", { ...props.modelValue!, multiple });
    examples.value = [{}];
  };
  async function load(fn: () => Promise<NoticeForm>, onlyEmpty = false) {
    busy.value = true;
    emit("loading", true);
    try {
      const data = await fn();
      if (!onlyEmpty || !props.modelValue) emit("update:modelValue", data);
      examples.value = [{}];
      preview.value = false;
    } finally {
      busy.value = false;
      emit("loading", false);
    }
  }
  const init = () => load(loadDefaultForm, true);
  onMounted(() => {
    if (!props.modelValue) init();
  });
  async function upload(e: Event) {
    const el = e.target as HTMLInputElement,
      file = el.files?.[0];
    el.value = "";
    if (!file) return;
    if (
      props.modelValue &&
      !(await ElMessageBox.confirm("将用文件第一行的字段替换当前配置，空列会跳过。是否继续？", "更换模板").then(
        () => true,
        () => false,
      ))
    )
      return;
    await load(() => parseFormTemplate(file));
    ElMessage.success("字段已导入，请核对字段类型和校验规则。不支持的 Excel 规则不会导入。");
  }
</script>
<style scoped>
  .designer {
    min-width: 0;
  }
  .tools,
  .bounds {
    display: flex;
    gap: 8px;
    align-items: center;
  }
  .tools {
    flex-wrap: wrap;
    margin-bottom: 14px;
  }
  .scroll {
    overflow-x: auto;
    max-width: 100%;
    margin-bottom: 10px;
  }
  table {
    border-collapse: collapse;
    width: 100%;
    min-width: 780px;
  }
  td,
  th {
    padding: 6px;
    text-align: left;
    border-bottom: 1px solid #e1e4e8;
  }
  th {
    white-space: nowrap;
  }
  td:nth-child(3) {
    min-width: 105px;
  }
  .bounds input {
    width: 94px;
    min-width: 0;
    padding: 6px;
    border: 1px solid #ccd3da;
    border-radius: 4px;
  }
</style>
