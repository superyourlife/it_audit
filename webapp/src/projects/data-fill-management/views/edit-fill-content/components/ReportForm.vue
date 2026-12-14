<template>
  <div ref="formElement" class="report-form" :class="{ 'report-form--edit': viewMode === 'edit' }">
    <header v-if="viewMode === 'detail' || category.dataKind === 'object'" class="form-heading">
      <div>
        <h2>{{ category.label }}</h2>
      </div>
      <kui-button
        v-if="showRecordActions"
        type="primary"
        plain
        :disabled="!canManageRecords || optionsLoading || Boolean(optionsError)"
        @click="addRecord"
        >新增记录</kui-button
      >
    </header>
    <div v-if="!applicable" class="form-tip">当前机构不适用此表单。</div>
    <div v-if="optionsError && (viewMode === 'edit' || !readonly)" class="form-error" role="alert">
      <span>{{ optionsError }}</span
      ><kui-button size="small" :loading="dictionaryLoading" @click="retryDictionary"
        >重新加载选项</kui-button
      >
    </div>
    <div
      v-if="associationWarning && (viewMode === 'edit' || !readonly)"
      class="form-tip"
      role="alert"
    >
      <span>{{ associationWarning }}</span>
      <kui-button size="small" :loading="associationLoading" @click="retryAssociations"
        >重新加载关联选项</kui-button
      >
    </div>
    <div v-if="regionWarning" class="form-error" role="alert">
      <span>{{ regionWarning }}</span>
      <kui-button size="small" :loading="regionLoading" @click="loadRegions"
        >重新加载省市选项</kui-button
      >
    </div>
    <p v-if="errors.data" class="form-error" role="alert">{{ errors.data }}</p>
    <section v-for="(record, index) in records" :key="index" class="form-card">
      <div v-if="category.dataKind === 'list'" class="record-heading">
        <h3>{{ category.label }} {{ index + 1 }}</h3>
        <kui-button
          v-if="showRecordActions"
          type="text"
          class="remove-record"
          :disabled="!canManageRecords || optionsLoading || Boolean(optionsError)"
          @click="removeRecord(index)"
          >删除记录</kui-button
        >
      </div>
      <section v-for="section in sections" :key="section.key" class="form-section">
        <h4 v-if="section.title && !hasOwnSectionTitle(section)" class="form-section-title">{{
          section.title
        }}</h4>
        <ReportFields
          :fields="section.fields"
          :record="record"
          :category-code="category.categoryCode"
          :organization="organization"
          :dictionaries="dictionaries"
          :locked-fields="lockedFields(record)"
          :readonly="readonly || !applicable || optionsLoading || Boolean(optionsError)"
          :path="category.dataKind === 'list' ? 'data[' + index + ']' : 'data'"
          :errors="errors"
          :view-mode="viewMode"
          :room-address="isRoomAddressForm ? roomAddressValue(record) : undefined"
          :regions="regions"
          :region-loading="regionLoading"
          :region-error="regionError"
          @change="handleFormChange"
          @field-change="handleFieldChange"
          @room-address-change="(value) => handleRoomAddressChange(record, value)"
        />
      </section>
    </section>
    <div v-if="!records.length" class="empty-state">
      <template v-if="category.categoryCode === '2010200'">暂无等保三级及以上系统。</template>
      <template v-else>
        暂无填报记录<span v-if="showRecordActions">，点击“新增记录”开始填写</span>。
      </template>
    </div>
    <div v-if="viewMode === 'edit' && showRecordActions" class="form-footer">
      <kui-button
        class="add-record"
        plain
        size="small"
        :disabled="!canManageRecords || optionsLoading || Boolean(optionsError)"
        @click="addRecord"
        ><img :src="addIcon" alt="" />新增{{ category.label }}</kui-button
      >
    </div>
  </div>
</template>

<script setup lang="ts">
  import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";
  import ReportFields from "./ReportFields.vue";
  import addIcon from "../../../images/addCon.svg";
  import { getFormSections, type FormSection, type FormViewMode } from "../model/formPresentation";
  import type { FormContext, ReportCategory } from "../model/categories";
  import { formContextKey } from "../model/categories";
  import { createReportOptions } from "../model/reportOptions";
  import {
    joinRoomAddress,
    normalizeRegionTree,
    splitRoomAddress,
    validateRoomAddress,
    type RoomAddressParts,
  } from "../model/roomAddress";
  import {
    categoryApplicable,
    changeField,
    emptyRecord,
    fieldsFor,
    importantSystemCertificateReadOnly,
    isCiOrganization,
    normalizeCategoryData,
    prepareCategorySaveData,
    responseBody,
    textValue,
    validateCategory,
    type FieldChangePayload,
    type FormRecord,
    type OrganizationContext,
  } from "../model/formData";
  import {
    getAllOrg,
    getDataTypeByName,
    getDictByCategoryCode,
    getReportData,
    getRegionTree,
    type RegionTreeVo,
  } from "../services/api";

  interface CategorySyncTask {
    timer: number;
    payload: FieldChangePayload;
  }

  const props = withDefaults(
    defineProps<{
      category: ReportCategory;
      readonly?: boolean;
      orgCode?: string;
      noticeId?: string | null;
      version?: string;
      reportYear?: string;
      organization?: OrganizationContext;
      ownerInfo?: Record<string, unknown>;
      viewMode?: FormViewMode;
    }>(),
    {
      readonly: false,
      orgCode: "",
      noticeId: null,
      version: "",
      reportYear: "",
      organization: () => ({}),
      ownerInfo: () => ({}),
      viewMode: "edit",
    },
  );
  const fields = computed(() => fieldsFor(props.category.categoryCode));
  const sections = computed<FormSection[]>(() =>
    props.viewMode === "edit"
      ? getFormSections(props.category.categoryCode, fields.value)
      : [{ key: "default", title: "", fields: fields.value }],
  );
  const hasOwnSectionTitle = (section: FormSection) =>
    section.fields.length === 1 &&
    section.fields[0].valueType === "records" &&
    section.fields[0].label === section.title;
  const applicable = computed(() =>
    categoryApplicable(props.category.categoryCode, props.organization),
  );
  const showRecordActions = computed(
    () =>
      props.category.dataKind === "list" &&
      props.category.categoryCode !== "2010200" &&
      (props.viewMode === "edit" || !props.readonly) &&
      applicable.value,
  );
  const canManageRecords = computed(() => showRecordActions.value && !props.readonly);
  const records = ref<FormRecord[]>([]);
  const formElement = ref<HTMLElement | null>(null);
  const errors = ref<Record<string, string>>({});
  const validationAttempted = ref(false);
  const isRoomAddressForm = computed(
    () => props.category.categoryCode === "1120100" && props.viewMode === "edit",
  );
  const regions = ref<RegionTreeVo[]>([]);
  const regionLoading = ref(false);
  const regionError = ref("");
  // 按原记录对象保存拆分状态；删除前面的记录不会把另一行的省市串过来。
  const roomAddresses = reactive(new WeakMap<FormRecord, RoomAddressParts>());
  let regionRequest = 0;
  const roomAddressValue = (record: FormRecord): RoomAddressParts =>
    roomAddresses.get(record) ?? splitRoomAddress(textValue(record.address), regions.value);
  const initializeRoomAddresses = () => {
    if (!isRoomAddressForm.value) return;
    for (const record of records.value)
      roomAddresses.set(record, splitRoomAddress(textValue(record.address), regions.value));
  };
  const regionWarning = computed(() => {
    if (!isRoomAddressForm.value) return "";
    if (regionError.value) return regionError.value;
    const missingCities = records.value.some((record) => {
      const province = roomAddressValue(record).province;
      return regions.value.some(
        (region) => region.regionName === province && !region.children.length,
      );
    });
    return missingCities ? "所选省份暂无城市选项，请重新加载省市选项或选择其他省份" : "";
  });
  const loadRegions = async () => {
    if (!isRoomAddressForm.value || regionLoading.value) return;
    const request = ++regionRequest;
    const hadRegions = regions.value.length > 0;
    regionLoading.value = true;
    regionError.value = "";
    try {
      const tree = normalizeRegionTree(responseBody(await getRegionTree()));
      if (request !== regionRequest) return;
      regions.value = tree;
      // 首次成功时拆分原文；重试时保留用户已经做出的选择和详细地址。
      if (!hadRegions) initializeRoomAddresses();
      if (validationAttempted.value) updateValidation();
    } catch (error) {
      if (request === regionRequest)
        regionError.value = `省市选项加载失败：${error instanceof Error ? error.message : "请重试"}`;
    } finally {
      if (request === regionRequest) regionLoading.value = false;
    }
  };
  const reportOptions = createReportOptions(
    {
      dictionary: getDictByCategoryCode,
      organizations: getAllOrg,
      association: getReportData,
    },
    () => contextKey(),
  );
  const {
    dictionaries,
    optionsLoading,
    optionsError,
    dictionaryLoading,
    associationLoading,
    associationWarning,
    retryDictionary,
    retryAssociations,
  } = reportOptions;
  /** 数据分类由数据名称决定，按行记录请求序号避免乱序回填。 */
  const categorySyncSequence = new WeakMap<FormRecord, number>();
  const pendingCategorySync = new Set<Promise<void>>();
  const categorySyncTimers = new Map<FormRecord, CategorySyncTask>();
  const LOCKED_CATEGORY_FIELDS: string[] = ["category"];
  const NO_LOCKED_FIELDS: string[] = [];
  let syncEpoch = 0;
  const clearCategoryTimers = () => {
    for (const item of categorySyncTimers.values()) window.clearTimeout(item.timer);
    categorySyncTimers.clear();
  };
  const formContext = (): FormContext => ({
    orgCode: props.orgCode,
    noticeId: props.noticeId,
    version: props.version,
    reportYear: props.reportYear,
    categoryCode: props.category.categoryCode,
    queryType: "save",
  });
  const contextKey = () => formContextKey(formContext());
  const clearValidate = () => {
    errors.value = {};
    validationAttempted.value = false;
  };
  const syncMeetingCount = (record: FormRecord) => {
    if (props.viewMode === "edit" && props.category.categoryCode === "1020200") {
      record.committeeMeetingCount = String((record.committeeMeetings as FormRecord[]).length);
    }
  };
  const newRecord = () => {
    const record = emptyRecord(fields.value);
    syncMeetingCount(record);
    if (props.category.categoryCode === "1060000" && isCiOrganization(props.organization) === false)
      record.critical = "否";
    if (props.category.categoryCode === "1010000") {
      for (const field of fields.value.filter((field) => field.readonly))
        record[field.name] = textValue(props.ownerInfo[field.name]);
    }
    return record;
  };
  const addRecord = () => {
    if (!canManageRecords.value) return;
    records.value.push(newRecord());
    handleFormChange();
  };
  const removeRecord = (index: number) => {
    if (!canManageRecords.value) return;
    records.value.splice(index, 1);
    handleFormChange();
  };
  const setFormData = (data: unknown) => {
    clearCategoryTimers();
    const normalized = normalizeCategoryData(props.category.categoryCode, data);
    records.value = (Array.isArray(normalized)
      ? normalized
      : [normalized]) as unknown as FormRecord[];
    if (props.category.categoryCode === "1060000" && props.viewMode === "edit") {
      for (const record of records.value) {
        if (importantSystemCertificateReadOnly(record.protectionLevel)) record.certificateNo = "无";
      }
    }
    records.value.forEach(syncMeetingCount);
    initializeRoomAddresses();
    if (props.category.categoryCode === "1010000") {
      for (const field of fields.value.filter((field) => field.readonly)) {
        if (!records.value[0][field.name])
          records.value[0][field.name] = textValue(props.ownerInfo[field.name]);
      }
    }
    clearValidate();
  };
  const getSaveData = () => {
    records.value.forEach(syncMeetingCount);
    return prepareCategorySaveData(
      props.category.categoryCode,
      props.category.dataKind === "object" ? (records.value[0] ?? newRecord()) : records.value,
    );
  };
  const updateValidation = () => {
    const nextErrors = Object.fromEntries(
      validateCategory(
        props.category.categoryCode,
        getSaveData(),
        props.organization,
        "submit",
      ).map((issue) => [issue.path, issue.message]),
    );
    if (isRoomAddressForm.value) {
      records.value.forEach((record, index) => {
        const message = validateRoomAddress(roomAddressValue(record), regions.value);
        if (message) nextErrors[`data[${index}].address`] = message;
      });
    }
    if (props.category.categoryCode === "1060000") {
      const certificates = dictionaries.value["association:CERNO"];
      records.value.forEach((record, index) => {
        if (
          !textValue(record.protectionLevel).trim() ||
          importantSystemCertificateReadOnly(record.protectionLevel)
        )
          return;
        const path = `data[${index}].certificateNo`;
        const number = textValue(record.certificateNo).trim();
        if (
          certificates &&
          number &&
          !nextErrors[path] &&
          !certificates.some((certificate) => certificate.itemName === number)
        ) {
          nextErrors[path] = "请选择网络安全等级保护表单中已有的备案证书编号";
        }
      });
    }
    errors.value = nextErrors;
    return !Object.keys(errors.value).length;
  };
  const handleFormChange = () => {
    records.value.forEach(syncMeetingCount);
    if (validationAttempted.value) updateValidation();
  };
  const handleRoomAddressChange = (record: FormRecord, value: RoomAddressParts) => {
    if (
      props.readonly ||
      !isRoomAddressForm.value ||
      optionsLoading.value ||
      optionsError.value ||
      regionLoading.value ||
      regionError.value ||
      !records.value.includes(record)
    )
      return;
    roomAddresses.set(record, value);
    changeField(props.category.categoryCode, record, "address", joinRoomAddress(value));
    handleFormChange();
  };
  /** 已有分类的行锁定下拉，空值行保留手工选择，避免接口查不到时无法保存。 */
  const lockedFields = (record: FormRecord): string[] =>
    props.category.categoryCode === "1100000" && textValue(record.category).trim()
      ? LOCKED_CATEGORY_FIELDS
      : NO_LOCKED_FIELDS;
  const syncCategory = async (payload: FieldChangePayload): Promise<void> => {
    if (props.readonly || props.viewMode === "detail") return;
    if (props.category.categoryCode !== "1100000") return;
    if (payload.field.name !== "name") return;
    const record = payload.record;
    if (!records.value.includes(record)) return;
    const dataName = textValue(payload.value).trim();
    const sequence = (categorySyncSequence.get(record) ?? 0) + 1;
    categorySyncSequence.set(record, sequence);
    const epoch = syncEpoch;
    // 数据名称已变，旧分类不再可信；先清空，接口查到后再回填。
    if (textValue(record.category).trim()) {
      changeField("1100000", record, "category", "");
      handleFormChange();
    }
    if (!dataName) return;
    try {
      const category = textValue(responseBody(await getDataTypeByName(dataName))).trim();
      if (epoch !== syncEpoch || sequence !== categorySyncSequence.get(record)) return;
      if (props.readonly || !records.value.includes(record)) return;
      if (category) {
        changeField("1100000", record, "category", category);
        handleFormChange();
        return;
      }
      ElMessage.warning(`未匹配到“${dataName}”对应的数据分类，请手工选择`);
    } catch {
      // 请求失败已由全局响应拦截器提示，分类保持为空，避免保存与名称不一致的值。
    }
  };
  const runCategorySync = (payload: FieldChangePayload): Promise<void> => {
    const task = syncCategory(payload);
    pendingCategorySync.add(task);
    void task.finally(() => pendingCategorySync.delete(task));
    return task;
  };
  /** 保存前立即执行尚未触发的防抖查询，避免分类还没回填就校验。 */
  const flushCategorySync = (): Promise<void>[] => {
    const tasks = [...categorySyncTimers.values()].map((item) => {
      window.clearTimeout(item.timer);
      return item.payload;
    });
    categorySyncTimers.clear();
    return tasks.map(runCategorySync);
  };
  const handleFieldChange = (payload: FieldChangePayload) => {
    if (props.category.categoryCode !== "1100000" || payload.field.name !== "name") return;
    const record = payload.record;
    const previous = categorySyncTimers.get(record);
    if (previous) window.clearTimeout(previous.timer);
    // 下拉选择会一次触发，纯文本输入（字典为空时）按输入节奏触发，防抖后只查最后一次。
    const timer = window.setTimeout(() => {
      const current = categorySyncTimers.get(record);
      categorySyncTimers.delete(record);
      if (current) runCategorySync(current.payload);
    }, 250);
    categorySyncTimers.set(record, { timer, payload });
  };
  const validateForSave = async () => {
    // 选完数据名称立刻保存时，先等在途的分类查询回填完毕再校验。
    const flushing = flushCategorySync();
    if (flushing.length) await Promise.allSettled(flushing);
    if (pendingCategorySync.size) await Promise.allSettled([...pendingCategorySync]);
    if (props.readonly || !applicable.value || optionsLoading.value || optionsError.value)
      return false;
    if (
      isRoomAddressForm.value &&
      (regionLoading.value || regionError.value || !regions.value.length)
    )
      return false;
    validationAttempted.value = true;
    const valid = updateValidation();
    if (!valid) {
      await nextTick();
      const firstError = formElement.value?.querySelector<HTMLElement>(".field-error, .form-error");
      (firstError?.closest<HTMLElement>("[data-field-path]") ?? firstError)?.scrollIntoView({
        behavior: "smooth",
        block: "center",
      });
    }
    return valid;
  };
  watch(
    isRoomAddressForm,
    (enabled) => {
      regionRequest += 1;
      regions.value = [];
      regionError.value = "";
      regionLoading.value = false;
      if (enabled) void loadRegions();
    },
    { immediate: true },
  );
  watch(
    () => [
      props.category.categoryCode,
      props.orgCode,
      props.noticeId,
      props.version,
      props.reportYear,
      props.readonly,
      applicable.value,
      props.viewMode,
    ],
    () => {
      syncEpoch += 1;
      clearCategoryTimers();
      const editing = props.viewMode === "edit";
      void reportOptions.update(
        formContext(),
        applicable.value && (editing || fields.value.some((field) => field.dictionaryTree)),
        editing,
      );
    },
    { immediate: true },
  );
  onBeforeUnmount(() => {
    regionRequest += 1;
    reportOptions.dispose();
    syncEpoch += 1;
    clearCategoryTimers();
  });
  defineExpose({
    getSaveData,
    setFormData,
    clearValidate,
    validateForSave,
  });
</script>

<style scoped lang="scss">
  .report-form {
    padding: 20px 24px 36px;
    min-height: 100%;
    background: #f5f7fa;
  }
  .form-heading,
  .record-heading {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
  }
  h2 {
    margin: 0;
    color: #102033;
    font-size: 16px;
    font-weight: 600;
    line-height: 26px;
  }
  h3 {
    margin: 0;
    font-size: 15px;
  }
  .form-heading p {
    font-size: 12px;
    color: #8492a6;
    margin: 6px 0 0;
  }
  .form-card {
    padding: 20px 24px;
    margin-top: 16px;
    border: 1px solid #e6ebf2;
    background: #fff;
    border-radius: 4px;
  }
  .record-heading {
    align-items: center;
    padding-bottom: 12px;
    border-bottom: 1px solid #edf1f7;
  }
  .empty-state {
    padding: 48px 20px;
    text-align: center;
    color: #8492a6;
  }
  .form-error,
  .form-tip {
    margin-top: 16px;
    padding: 12px 16px;
    display: flex;
    align-items: center;
    gap: 12px;
    background: #fff5f5;
    color: #d03050;
    font-size: 13px;
  }
  .form-tip {
    background: #edf5ff;
    color: #40566f;
  }

  .report-form--edit {
    box-sizing: border-box;
    padding: 16px 20px 24px;
    background: #fff;

    .form-heading {
      padding-bottom: 14px;
    }

    .form-heading h2 {
      font-size: 14px;
    }

    .form-card {
      container: report-form / inline-size;
      margin: 0 0 16px;
      padding: 16px 20px;
      border: 0;
      background: #f7f7f7;
      border-radius: 4px;
    }

    .record-heading {
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid #e4e7ed;
    }

    .record-heading h3 {
      font-family: "PingFang SC", sans-serif;
      font-style: normal;
      font-weight: 600;
      font-size: 14px;
      line-height: 21px;
      color: #36373a;
    }

    .remove-record:not(.is-disabled) {
      color: #e34d59;
    }

    .form-section + .form-section {
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px dotted #dcdfe6;
    }

    .form-section-title {
      margin: 0 0 14px;
      padding-left: 8px;
      border-left: 3px solid #3573f3;
      color: #606266;
      font-size: 13px;
      font-weight: 600;
      line-height: 20px;
    }

    .form-footer {
      padding-top: 4px;
    }

    .add-record {
      height: 30px;
      font-size: 12px;
    }

    .add-record:not(.is-disabled) {
      border-color: #3573f3;
      background: #fff;
      color: #3573f3;
    }

    .add-record img {
      width: 12px;
      height: 12px;
      margin-right: 6px;
    }
  }
</style>
