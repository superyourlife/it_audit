<template>
  <div class="answer-rows">
    <fieldset v-for="(row, index) in modelValue" :key="index">
      <legend>{{ form.multiple ? "明细 " + (index + 1) : "填报内容" }}</legend>
      <label v-for="f in form.fields" :key="f.id">
        <span><b v-if="f.required">*</b>{{ f.label }}</span>
        <small v-if="f.instruction">{{ f.instruction }}</small>
        <span v-if="readonly" class="answer">{{ valueText(row[f.id]) || "-" }}</span>
        <el-select
          v-else-if="f.type === 'single' || f.type === 'multi'"
          :model-value="row[f.id] ?? (f.type === 'multi' ? [] : '')"
          :multiple="f.type === 'multi'"
          clearable
          @update:model-value="setValue(index, f.id, $event)"
        >
          <el-option v-for="opt in f.dict" :key="opt" :label="opt" :value="opt" />
        </el-select>
        <textarea
          v-else-if="f.type === 'textarea'"
          :value="row[f.id]"
          rows="3"
          :maxlength="Number(f.max) || 32000"
          @input="setValue(index, f.id, inputValue($event))"
        ></textarea>
        <input
          v-else
          :type="inputType(f.type)"
          :value="row[f.id]"
          :min="f.min"
          :max="f.max"
          :step="f.type === 'integer' ? '1' : 'any'"
          @input="setValue(index, f.id, inputValue($event))"
        />
      </label>
      <el-button
        v-if="!readonly && form.multiple && modelValue.length > 1"
        link
        type="danger"
        @click="remove(index)"
        >删除此条</el-button
      >
    </fieldset>
    <el-button
      v-if="form.multiple && !readonly"
      :disabled="modelValue.length >= 1000"
      @click="emit('update:modelValue', [...modelValue, {}])"
      >新增明细</el-button
    >
  </div>
</template>
<script setup lang="ts">
  import { valueText, type FormRow, type NoticeForm } from "./types";
  const props = defineProps<{ form: NoticeForm; modelValue: FormRow[]; readonly?: boolean }>();
  const emit = defineEmits<{ (event: "update:modelValue", value: FormRow[]): void }>();
  const inputValue = (e: Event) => (e.target as HTMLInputElement).value;
  const inputType = (type: string) =>
    ["integer", "decimal", "percent"].includes(type)
      ? "number"
      : ["date", "month", "email"].includes(type)
        ? type
        : "text";
  const remove = (i: number) =>
    emit(
      "update:modelValue",
      props.modelValue.filter((_, n) => n !== i),
    );
  const setValue = (i: number, id: string, v: string | string[]) =>
    emit(
      "update:modelValue",
      props.modelValue.map((r, n) => (n === i ? { ...r, [id]: v } : r)),
    );
</script>
<style scoped>
  fieldset {
    min-width: 0;
    margin: 0 0 12px;
    padding: 12px;
    border: 1px solid #dde2e8;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(min(220px, 100%), 1fr));
    gap: 12px;
  }
  label {
    display: flex;
    flex-direction: column;
    gap: 5px;
    min-width: 0;
    overflow-wrap: anywhere;
  }
  small {
    color: #626d7a;
  }
  b {
    color: #c94242;
  }
  input,
  textarea {
    padding: 6px 9px;
    border: 1px solid #ccd3da;
    border-radius: 4px;
    min-width: 0;
    color: inherit;
    font: inherit;
  }
  .answer {
    white-space: pre-wrap;
  }
</style>
