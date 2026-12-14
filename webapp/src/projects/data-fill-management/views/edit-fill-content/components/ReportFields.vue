<template>
  <div class="report-fields" :class="{ 'report-fields--edit': viewMode === 'edit' }">
    <template v-for="field in visibleFields" :key="field.name">
      <section
        v-if="field.valueType === 'records'"
        class="detail-section"
        :class="{ 'level-picker-section': isLevelPicker(field) }"
        :data-field-path="fieldPath(field)"
      >
        <div class="section-title">
          <h3>
            <span v-if="showRequiredMark(field)" class="required-mark" aria-hidden="true">*</span
            >{{ field.label }}
          </h3>
          <kui-button
            v-if="(viewMode === 'edit' || !readonly) && !isLevelPicker(field)"
            size="small"
            :disabled="readonly"
            @click="addDetail(field)"
            >{{ field.addDetailLabel ?? "新增明细" }}</kui-button
          >
        </div>
        <FillInstruction
          v-if="viewMode === 'edit' && !isLevelPicker(field) && fieldInstruction(field)"
          :id="helpId(field)"
          :text="fieldInstruction(field)"
        />
        <template v-if="isLevelPicker(field)">
          <DictionaryCascader
            :id="fieldPath(field)"
            :model-value="record[field.name]"
            :items="dictionary(field)"
            mode="room-levels"
            :disabled="readonly || isLocked(field)"
            :readonly="viewMode === 'detail' && readonly"
            :required="showRequired(field)"
            :invalid="Boolean(errors[fieldPath(field)])"
            :describedby="viewMode === 'edit' ? helpId(field) : undefined"
            @update:model-value="(value) => update(field, value)"
          />
          <FillInstruction
            v-if="viewMode === 'edit' && fieldInstruction(field)"
            :id="helpId(field)"
            :text="fieldInstruction(field)"
          />
        </template>
        <template v-else>
          <div
            v-for="(item, index) in detailRows(field)"
            :key="
              ['drillDetails', 'interactionDetails'].includes(field.name) ? detailKey(item) : index
            "
            class="detail-record"
          >
            <div class="record-title">
              <span>{{ field.label }} {{ index + 1 }}</span>
              <kui-button
                v-if="viewMode === 'edit' || !readonly"
                type="text"
                :disabled="readonly"
                @click="removeDetail(field, index)"
                >删除</kui-button
              >
            </div>
            <ReportFields
              :fields="field.children || []"
              :record="item"
              :interaction-details="
                field.name === 'interactionDetails' ? detailRows(field) : undefined
              "
              :category-code="categoryCode"
              :organization="organization"
              :dictionaries="dictionaries"
              :locked-fields="lockedFields"
              :readonly="readonly"
              :path="fieldPath(field) + '[' + index + ']'"
              :help-path="instructionPath(helpPath, field.name)"
              :view-mode="viewMode"
              :errors="errors"
              @change="emit('change')"
              @field-change="forwardFieldChange"
            />
          </div>
          <p v-if="!detailRows(field).length" class="empty-text">暂无记录</p>
        </template>
        <p v-if="errors[fieldPath(field)]" class="field-error" role="alert">{{
          errors[fieldPath(field)]
        }}</p>
      </section>
      <div v-else class="field-row" :data-field-path="fieldPath(field)">
        <label :for="fieldPath(field)" class="field-label">
          <span v-if="showRequiredMark(field)" class="required-mark" aria-hidden="true">*</span
          >{{ field.label }}
        </label>
        <div class="field-content">
          <div v-if="field.control === 'rectification'" class="rectification-control">
            <kui-radio-group
              v-if="!readonly"
              :model-value="rectificationMode"
              :options="rectificationOptions"
              :is-button="false"
              :border="false"
              aria-label="整改情况填写方式"
              @update:model-value="setRectificationMode"
            />
            <AttachmentList
              v-if="rectificationMode === 'file'"
              :id="fieldPath(field)"
              :model-value="rectificationAttachments"
              :readonly="readonly"
              :show-preview="false"
              single-file
              layout="list"
              source="DATA_REPORT"
              @update:model-value="setRectificationAttachment"
            />
            <div v-else-if="readonly" class="readonly-text">{{ displayValue(field) }}</div>
            <kui-input
              v-else
              :id="fieldPath(field)"
              :aria-describedby="viewMode === 'edit' ? helpId(field) : undefined"
              :aria-required="showRequired(field)"
              :aria-invalid="Boolean(errors[fieldPath(field)])"
              :model-value="textValue(record[field.name])"
              type="textarea"
              :rows="3"
              :maxlength="field.maxLength"
              show-word-limit
              placeholder="请输入"
              @update:model-value="(value) => setInput(field, value)"
            />
          </div>
          <DictionaryCascader
            v-else-if="field.dictionaryTree"
            :id="fieldPath(field)"
            :model-value="record[field.name]"
            :items="dictionary(field)"
            :mode="field.dictionaryTree"
            :disabled="readonly || Boolean(field.readonly) || isLocked(field)"
            :readonly="viewMode === 'detail' && readonly"
            :required="showRequired(field)"
            :invalid="Boolean(errors[fieldPath(field)])"
            :describedby="viewMode === 'edit' ? helpId(field) : undefined"
            @update:model-value="(value) => update(field, value)"
          />
          <div
            v-else-if="
              (viewMode === 'detail' && readonly) ||
              (field.readonly && (viewMode !== 'edit' || !field.control))
            "
            class="readonly-text"
            >{{ displayValue(field) }}</div
          >
          <template v-else>
            <RoomAddressInput
              v-if="
                viewMode === 'edit' &&
                categoryCode === '1120100' &&
                field.name === 'address' &&
                roomAddress
              "
              :id="fieldPath(field)"
              :model-value="roomAddress"
              :regions="regions"
              :loading="regionLoading"
              :disabled="
                readonly ||
                Boolean(field.readonly) ||
                regionLoading ||
                Boolean(regionError) ||
                !regions.length
              "
              :required="showRequired(field)"
              :invalid="Boolean(errors[fieldPath(field)])"
              :describedby="helpId(field)"
              :max-length="field.maxLength ?? 500"
              @update:model-value="(value) => emit('room-address-change', value)"
            />
            <div v-else-if="field.format?.startsWith('DATE_')" class="date-control">
              <kui-date
                :id="fieldPath(field)"
                :model-value="dateValue(field)"
                :type="dateType(field)"
                :format="dateFormat(field)"
                :value-format="dateFormat(field)"
                :editable="viewMode !== 'edit' || categoryCode !== '1020200'"
                :disabled="readonly || record[field.name] === '无'"
                :aria-required="showRequired(field)"
                :aria-invalid="Boolean(errors[fieldPath(field)])"
                :placeholder="dateFormat(field)"
                :aria-describedby="viewMode === 'edit' ? helpId(field) : undefined"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                clearable
                @update:model-value="(value) => setDate(field, value)"
              />
              <kui-checkbox
                v-if="field.allowNone"
                :model-value="record[field.name] === '无'"
                :disabled="readonly"
                @update:model-value="(value) => update(field, value ? '无' : '')"
                >无</kui-checkbox
              >
            </div>
            <kui-select
              v-else-if="isSelect(field)"
              :id="fieldPath(field)"
              :aria-describedby="viewMode === 'edit' ? helpId(field) : undefined"
              :model-value="selectValue(field)"
              :aria-required="showRequired(field)"
              :aria-invalid="Boolean(errors[fieldPath(field)])"
              :options="options(field)"
              :multiple="field.valueType === 'strings' || field.multipleString"
              :disabled="readonly || isLocked(field)"
              :allow-create="isCreatable(field)"
              :default-first-option="isCreatable(field)"
              filterable
              clearable
              :placeholder="
                isSubsidiaryCompany(field)
                  ? '请选择科技子公司，可多选'
                  : isCreatable(field)
                    ? '输入后按回车添加，可多项'
                    : '请选择'
              "
              @update:model-value="(value) => setSelect(field, value)"
            />
            <kui-input
              v-else
              :id="fieldPath(field)"
              :aria-describedby="viewMode === 'edit' ? helpId(field) : undefined"
              :model-value="inputValue(field)"
              :disabled="readonly || field.readonly || isLocked(field)"
              :aria-required="showRequired(field)"
              :aria-invalid="Boolean(errors[fieldPath(field)]) || durationPreview(field) === ''"
              :type="field.control === 'textarea' ? 'textarea' : 'text'"
              :inputmode="isDurationField(field) ? 'decimal' : undefined"
              :rows="3"
              :maxlength="field.maxLength"
              :show-word-limit="field.control === 'textarea'"
              :placeholder="formatHelp(field) || '请输入'"
              clearable
              @update:model-value="(value) => setInput(field, value)"
              @blur="handleInputBlur(field)"
              @mouseleave="updateDurationPreview(field)"
            />
            <p v-if="durationPreview(field)" class="field-help duration-preview" role="status">
              {{ durationPreview(field) }}
            </p>
            <p
              v-else-if="durationPreview(field) === '' && !errors[fieldPath(field)]"
              class="field-error"
              role="alert"
            >请输入大于 0 的秒数</p>
            <p v-if="viewMode === 'detail' && formatHelp(field)" class="field-help">{{
              formatHelp(field)
            }}</p>
            <p
              v-if="
                field.association === 'CERNO' &&
                !readonly &&
                !isLocked(field) &&
                showRequired(field) &&
                !options(field).length
              "
              class="field-help"
            >暂无可选的备案证书编号，请先完善「网络安全等级保护」表单。</p>
          </template>
          <FillInstruction
            v-if="viewMode === 'edit' && fieldInstruction(field)"
            :id="helpId(field)"
            :text="fieldInstruction(field)"
            :multiline="field.multilineInstruction"
          />
          <p v-if="errors[fieldPath(field)]" class="field-error" role="alert">{{
            errors[fieldPath(field)]
          }}</p>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
  import { computed, defineAsyncComponent, reactive, watch } from "vue";
  import type { CategoryCode } from "../model/types";
  import type { FieldDefinition } from "../model/fields";
  import { formatDisplayText } from "../model/displayFormat";
  import FillInstruction from "./FillInstruction.vue";
  import DictionaryCascader from "./DictionaryCascader.vue";
  import RoomAddressInput from "./RoomAddressInput.vue";
  import type { RegionTreeVo } from "../services/api";
  import type { RoomAddressParts } from "../model/roomAddress";
  import {
    getFillInstruction,
    instructionPath,
    type FormViewMode,
  } from "../model/formPresentation";
  import {
    changeField,
    dataInteractionError,
    durationSecondsText,
    emptyRecord,
    fieldRequired,
    fieldVisible,
    formatDurationPreview,
    formatHelp,
    formatMoney,
    importantSystemCertificateReadOnly,
    normalizeRectificationAttachment,
    selectedValues,
    textValue,
    vendorFieldReadOnly,
    type FieldChangePayload,
    type FormDictionaries,
    type FormRecord,
    type FormValue,
    type OrganizationContext,
  } from "../model/formData";

  defineOptions({ name: "ReportFields" });
  const AttachmentList = defineAsyncComponent(
    () => import("/@/projects/warning-notice/components/AttachmentList.vue"),
  );
  const props = withDefaults(
    defineProps<{
      fields: FieldDefinition[];
      record: FormRecord;
      interactionDetails?: FormRecord[];
      categoryCode: CategoryCode;
      organization: OrganizationContext;
      dictionaries: FormDictionaries;
      lockedFields?: string[];
      readonly: boolean;
      path: string;
      errors: Record<string, string>;
      helpPath?: string;
      viewMode?: FormViewMode;
      roomAddress?: RoomAddressParts;
      regions?: RegionTreeVo[];
      regionLoading?: boolean;
      regionError?: string;
    }>(),
    {
      lockedFields: () => [],
      interactionDetails: undefined,
      helpPath: "",
      viewMode: "detail",
      roomAddress: undefined,
      regions: () => [],
      regionLoading: false,
      regionError: "",
    },
  );
  const emit = defineEmits<{
    (event: "change"): void;
    (event: "field-change", payload: FieldChangePayload): void;
    (event: "room-address-change", value: RoomAddressParts): void;
  }>();
  interface FieldOption {
    label: string;
    value: string;
    disabled?: boolean;
  }
  /** 一个字段在当前记录下的派生展示数据，只在依赖变化时重算一次。 */
  interface FieldView {
    path: string;
    required: boolean;
    instruction: string;
    options: FieldOption[];
    select: boolean;
    creatable: boolean;
    locked: boolean;
    display: string;
    levelPicker: boolean;
    dateType: string;
    dateFormat: string;
    dateValue: string | string[];
    selectValue: unknown;
  }

  const EMPTY_OPTIONS: FieldOption[] = [];

  const dictionary = (field: FieldDefinition) =>
    props.dictionaries[
      field.association
        ? `association:${field.association}`
        : (field.dictionaryCode ?? field.indicatorCode ?? "")
    ] ?? [];
  const fieldOptions = (field: FieldDefinition): FieldOption[] => {
    if (
      field.association === "CERNO" &&
      importantSystemCertificateReadOnly(props.record.protectionLevel)
    ) {
      return [{ label: "无", value: "无" }];
    }
    // 显式配置的固定选项优先于字典。
    const values = field.choices ?? dictionary(field).map((item) => item.itemName);
    if (field.name === "interaction" && props.interactionDetails) {
      const otherInteractions = props.interactionDetails
        .filter((item) => item !== props.record)
        .map((item) => textValue(item.interaction).trim());
      return [...new Set(values)].map((value) => ({
        label: value,
        value,
        disabled:
          value !== props.record.interaction &&
          Boolean(dataInteractionError(value, otherInteractions)),
      }));
    }
    return [...new Set(values)].map((value) => ({ label: value, value }));
  };
  const isCapitalAmount = (field: FieldDefinition) =>
    props.viewMode === "edit" &&
    props.categoryCode === "1030000" &&
    Boolean(field.format?.endsWith("TWO_DECIMAL_PLACES"));
  const isDurationField = (field: FieldDefinition) =>
    props.categoryCode === "1060000" && field.format === "DURATION";
  const durationPreviews = reactive(new Map<string, string>());
  const durationPreview = (field: FieldDefinition) =>
    props.viewMode === "edit" && !props.readonly ? durationPreviews.get(field.name) : undefined;
  watch(
    () => props.record,
    () => durationPreviews.clear(),
  );
  const isSubsidiaryCompany = (field: FieldDefinition) =>
    props.categoryCode === "1010000" && field.name === "companyName";
  const isAutomaticVendorField = (field: FieldDefinition) =>
    props.viewMode === "edit" &&
    !props.readonly &&
    vendorFieldReadOnly(props.categoryCode, field.name, props.record);
  const lockedField = (field: FieldDefinition) =>
    props.lockedFields.includes(field.name) ||
    isAutomaticVendorField(field) ||
    (field.association === "CERNO" &&
      (importantSystemCertificateReadOnly(props.record.protectionLevel) ||
        !props.dictionaries["association:CERNO"])) ||
    (field.association === "CLOUD" && !props.dictionaries["association:CLOUD"]);
  const dateTypeOf = (field: FieldDefinition) =>
    field.format?.includes("RANGE")
      ? field.format.endsWith("MM_DD")
        ? "daterange"
        : "monthrange"
      : field.format?.endsWith("MM_DD")
        ? "date"
        : "month";
  const dateFormatOf = (field: FieldDefinition) =>
    field.format?.endsWith("MM_DD") ? "YYYY-MM-DD" : "YYYY-MM";
  const dateValueOf = (field: FieldDefinition) => {
    const value = textValue(props.record[field.name]);
    if (!value || value === "无") return "";
    return field.format === "DATE_RANGE_YYYY_MM"
      ? value.split("—")
      : field.format === "DATE_RANGE_YYYY_MM_DD"
        ? [value.slice(0, 10), value.slice(11)]
        : value;
  };
  const buildView = (field: FieldDefinition): FieldView => {
    const path = `${props.path}.${field.name}`;
    const fieldOptionList = fieldOptions(field);
    const value = props.record[field.name];
    const levelPicker = field.dictionaryTree === "room-levels";
    return {
      path,
      required:
        props.viewMode === "edit" &&
        !field.readonly &&
        fieldRequired(props.categoryCode, field, props.record, props.organization),
      instruction: getFillInstruction(
        props.categoryCode,
        instructionPath(props.helpPath, field.name),
        field,
      ),
      options: fieldOptionList,
      select:
        (props.viewMode !== "edit" || props.categoryCode !== "1020200") &&
        !isCapitalAmount(field) &&
        !isDurationField(field) &&
        field.control !== "input" &&
        (field.control === "select" ||
          field.association === "CLOUD" ||
          field.valueType === "strings" ||
          field.multipleString ||
          fieldOptionList.length > 0),
      creatable:
        !isSubsidiaryCompany(field) &&
        field.control !== "select" &&
        (field.valueType === "strings" || Boolean(field.multipleString)) &&
        !fieldOptionList.length,
      locked: lockedField(field),
      display: Array.isArray(value)
        ? value.join("、") || "—"
        : textValue(value)
          ? formatDisplayText(field.displayFormat, textValue(value))
          : "—",
      levelPicker,
      dateType: dateTypeOf(field),
      dateFormat: dateFormatOf(field),
      dateValue: dateValueOf(field),
      selectValue: field.multipleString ? selectedValues(value) : value,
    };
  };
  /** 记录内容、字典或只读态变化时重算一次；模板只做查表，不再逐次调用判定函数。 */
  const views = computed(() => {
    const map = new Map<string, FieldView>();
    const list: FieldDefinition[] = [];
    for (const field of props.fields) {
      if (!fieldVisible(props.categoryCode, field, props.record, props.organization)) continue;
      map.set(field.name, buildView(field));
      list.push(field);
    }
    return { list, map };
  });
  const visibleFields = computed(() => views.value.list);
  const viewOf = (field: FieldDefinition) => views.value.map.get(field.name);

  const fieldPath = (field: FieldDefinition) =>
    viewOf(field)?.path ?? `${props.path}.${field.name}`;
  const showRequired = (field: FieldDefinition) => viewOf(field)?.required ?? false;
  const showRequiredMark = (field: FieldDefinition) =>
    showRequired(field) || (props.viewMode === "edit" && field.requiredMark);
  const helpId = (field: FieldDefinition) => `${fieldPath(field)}-instruction`;
  const fieldInstruction = (field: FieldDefinition) => viewOf(field)?.instruction ?? "";
  const options = (field: FieldDefinition) => viewOf(field)?.options ?? EMPTY_OPTIONS;
  const isSelect = (field: FieldDefinition) => viewOf(field)?.select ?? false;
  const isCreatable = (field: FieldDefinition) => viewOf(field)?.creatable ?? false;
  const isLocked = (field: FieldDefinition) => viewOf(field)?.locked ?? false;
  const displayValue = (field: FieldDefinition) => viewOf(field)?.display ?? "—";
  const rectificationOptions = [
    { label: "文本填写", value: "txt" },
    { label: "上传附件", value: "file" },
  ];
  const rectificationMode = computed(() =>
    props.record.rectificationType === "file" ? "file" : "txt",
  );
  const rectificationAttachments = computed(() => {
    const attachment = normalizeRectificationAttachment(props.record.rectificationAttachment);
    return attachment ? [attachment] : [];
  });
  const setRectificationMode = (mode: unknown) => {
    if (props.readonly || (mode !== "txt" && mode !== "file") || mode === rectificationMode.value)
      return;
    changeField(props.categoryCode, props.record, "rectificationType", mode);
    emit("change");
  };
  const setRectificationAttachment = (items: unknown[]) => {
    if (props.readonly || rectificationMode.value !== "file") return;
    const attachment = normalizeRectificationAttachment(items[0]);
    changeField(props.categoryCode, props.record, "rectificationAttachment", attachment);
    emit("change");
  };
  const forwardFieldChange = (payload: FieldChangePayload) => emit("field-change", payload);
  const update = (field: FieldDefinition, value: FormValue) => {
    if (props.readonly || field.readonly || isLocked(field)) return;
    changeField(props.categoryCode, props.record, field.name, value);
    emit("change");
    emit("field-change", { field, record: props.record, value });
  };
  const inputValue = (field: FieldDefinition) => {
    if (isAutomaticVendorField(field)) return "无";
    const value = textValue(props.record[field.name]);
    return isDurationField(field) ? durationSecondsText(value) : value;
  };
  const setInput = (field: FieldDefinition, value: unknown) => {
    let text = textValue(value);
    if (isDurationField(field)) {
      if (!/^\d*(?:\.\d*)?$/.test(text)) return;
      durationPreviews.delete(field.name);
      update(field, text.replace(/^\./, "0.").replace(/^0+(?=\d)/, ""));
      return;
    }
    if (isCapitalAmount(field)) {
      const sign =
        field.format === "NUMBER_EXACT_TWO_DECIMAL_PLACES" && text.startsWith("-") ? "-" : "";
      const [whole, ...decimals] = text.replace(/[^\d.]/g, "").split(".");
      const integer = whole.replace(/^0+(?=\d)/, "") || (decimals.length ? "0" : "");
      text = `${sign}${integer}${decimals.length ? `.${decimals.join("").slice(0, 2)}` : ""}`;
      if (field.maxLength) text = text.slice(0, field.maxLength);
    }
    if (props.viewMode === "edit" && ["1020100", "1020200"].includes(props.categoryCode)) {
      if (field.format === "POSITIVE_INTEGER") {
        text = text.replace(/\D/g, "").replace(/^0+/, "");
      } else if (field.format === "NON_NEGATIVE_INTEGER") {
        text = text.replace(/\D/g, "").replace(/^0+(?=\d)/, "");
      }
    }
    if (props.viewMode === "edit" && props.categoryCode === "1020200" && field.maxLength) {
      text = text.slice(0, field.maxLength);
    }
    if (props.viewMode === "edit" && props.categoryCode === "1060000") {
      if (field.indicatorCode === "1060110") {
        text = text
          .toUpperCase()
          .replace(/[^0-9A-HJ-NPQRTUWXY]/g, "")
          .slice(0, 18);
      } else if (["1060201", "1060202", "1060203", "1060204"].includes(field.indicatorCode ?? "")) {
        text = text.replace(/\D/g, "").replace(/^0+(?=\d)/, "");
      }
    }
    update(field, text);
  };
  const selectValue = (field: FieldDefinition) => viewOf(field)?.selectValue;
  const setSelect = (field: FieldDefinition, value: unknown) =>
    update(
      field,
      field.multipleString
        ? selectedValues(value).join(",")
        : field.valueType === "strings"
          ? selectedValues(value)
          : textValue(value),
    );
  const dateFormat = (field: FieldDefinition) => viewOf(field)?.dateFormat ?? "YYYY-MM";
  const dateType = (field: FieldDefinition) => viewOf(field)?.dateType ?? "month";
  const dateValue = (field: FieldDefinition): string | string[] => viewOf(field)?.dateValue ?? "";
  const setDate = (field: FieldDefinition, value: unknown) =>
    update(
      field,
      Array.isArray(value)
        ? value.map(String).join(field.format === "DATE_RANGE_YYYY_MM" ? "—" : "-")
        : textValue(value),
    );
  const updateDurationPreview = (field: FieldDefinition) => {
    if (props.viewMode !== "edit" || props.readonly || !isDurationField(field)) return;
    const value = inputValue(field);
    if (value) durationPreviews.set(field.name, formatDurationPreview(value));
  };
  const handleInputBlur = (field: FieldDefinition) => {
    updateDurationPreview(field);
    if (props.categoryCode === "1030000" && field.format?.endsWith("TWO_DECIMAL_PLACES")) {
      const value = textValue(props.record[field.name]);
      update(field, formatMoney(isCapitalAmount(field) && value === "-" ? "" : value));
    }
  };
  const detailRows = (field: FieldDefinition): FormRecord[] =>
    props.record[field.name] as FormRecord[];
  const detailKeys = new WeakMap<FormRecord, number>();
  let nextDetailKey = 0;
  const detailKey = (item: FormRecord) => {
    const key = detailKeys.get(item) ?? ++nextDetailKey;
    detailKeys.set(item, key);
    return key;
  };
  const addDetail = (field: FieldDefinition) => {
    if (props.readonly || field.readonly) return;
    detailRows(field).push(emptyRecord(field.children ?? []));
    emit("change");
  };
  const removeDetail = (field: FieldDefinition, index: number) => {
    if (props.readonly || field.readonly) return;
    detailRows(field).splice(index, 1);
    emit("change");
  };
  const isLevelPicker = (field: FieldDefinition) => viewOf(field)?.levelPicker ?? false;
</script>

<style scoped lang="scss">
  .rectification-control {
    display: grid;
    gap: 8px;
  }

  .required-mark {
    margin-right: 4px;
    color: #e34d59;
  }
  .field-row {
    display: flex;
    gap: 20px;
    padding: 14px 0;
    border-bottom: 1px solid #f0f2f5;
  }
  .field-label {
    width: 245px;
    flex: none;
    padding-top: 7px;
    color: #40566f;
    line-height: 22px;
    overflow-wrap: anywhere;
  }
  .field-content {
    flex: 1;
    min-width: 0;
    max-width: 700px;
  }
  .field-content :deep(.kui-input),
  .field-content :deep(.el-input),
  .field-content :deep(.el-textarea),
  .field-content :deep(.el-select),
  .field-content :deep(.el-date-editor) {
    width: 100%;
  }
  .readonly-text {
    padding: 7px 0;
    min-height: 22px;
    line-height: 22px;
    color: #102033;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
  }
  .field-help,
  .empty-text {
    color: #8492a6;
    font-size: 12px;
    line-height: 20px;
    margin: 6px 0 0;
  }
  .duration-preview {
    color: #606266;
    overflow-wrap: anywhere;
  }
  .field-error {
    color: #e34d59;
    font-size: 12px;
    margin: 6px 0 0;
  }
  .detail-section {
    margin: 20px 0;
    padding: 16px;
    background: #fafbfc;
    border: 1px solid #e6ebf2;
    border-radius: 4px;
  }
  .section-title,
  .record-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }
  .section-title h3 {
    font-size: 14px;
    font-weight: 600;
    margin: 0 0 8px;
  }
  .detail-record {
    padding: 12px 16px;
    margin-top: 12px;
    background: #fff;
    border: 1px solid #edf1f7;
  }
  .record-title {
    font-size: 13px;
    color: #40566f;
  }
  .date-control {
    display: flex;
    align-items: center;
    gap: 12px;
  }
  .date-control :deep(.el-date-editor) {
    flex: 1;
    width: 0;
  }

  .report-fields--edit {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px 24px;
    align-items: start;

    .field-row {
      display: block;
      min-width: 0;
      padding: 0;
      border: 0;
    }

    .field-label {
      display: block;
      width: auto;
      min-height: 20px;
      margin-bottom: 6px;
      padding: 0;
      color: #606266;
      font-size: 12px;
      line-height: 20px;
    }

    .field-content {
      width: 100%;
      max-width: none;
    }

    .field-content :deep(.el-input__wrapper),
    :deep(.el-select__wrapper) {
      min-height: 32px;
      font-size: 12px;
    }

    .field-content :deep(.el-input__inner) {
      height: 30px;
      font-size: 12px;
      line-height: 30px;
    }

    .field-content :deep(.el-textarea__inner) {
      font-size: 12px;
    }

    .readonly-text {
      min-height: 32px;
      padding: 5px 12px;
      border: 1px solid #e4e7ed;
      border-radius: 3px;
      background: #fff;
      color: #606266;
      font-size: 12px;
      line-height: 20px;
    }

    .detail-section {
      grid-column: 1 / -1;
      min-width: 0;
      margin: 0;
      padding: 0;
      border: 0;
      background: transparent;
    }

    .section-title h3 {
      margin: 0;
      padding-left: 8px;
      border-left: 3px solid #3573f3;
      color: #606266;
      font-size: 13px;
      line-height: 20px;
    }

    .detail-record {
      margin-top: 12px;
      padding: 0 0 12px;
      border: 0;
      border-bottom: 1px dotted #dcdfe6;
      background: transparent;
    }

    .detail-record:last-of-type {
      border-bottom: 0;
      padding-bottom: 0;
    }

    .record-title {
      min-height: 28px;
      margin-bottom: 6px;
      font-size: 12px;
    }

    .level-picker-section {
      grid-column: auto;

      // 覆盖 koca 主题 .kui-input-default-class 的 230px 默认宽度，与同列输入框等宽
      :deep(.kui-select),
      :deep(.el-select) {
        width: 100%;
      }
    }

    .level-picker-section .section-title {
      margin-bottom: 6px;
    }

    .level-picker-section .section-title h3 {
      padding: 0;
      border: 0;
      font-size: 12px;
      font-weight: 400;
    }
  }

  @container report-form (width < 760px) {
    .report-fields--edit {
      grid-template-columns: minmax(0, 1fr);
    }
  }
  @media (max-width: 1000px) {
    .field-row {
      flex-direction: column;
      gap: 6px;
    }
    .field-label {
      width: auto;
    }
  }
</style>
