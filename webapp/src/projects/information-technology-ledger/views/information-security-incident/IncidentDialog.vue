<template>
  <kui-dialog
    v-model="visible"
    class="incident-dialog"
    :title="dialogTitle"
    width="980px"
    height="86vh"
    top="5vh"
    :close-on-click-modal="false"
    destroy-on-close
    :loading="saving"
    :show-ok-btn="!readonly"
    :ok-callback="submit"
    :cancel-btn-props="{ text: readonly ? '关闭' : '取消' }"
    :confirm-btn-props="{ text: mode === 'create' ? '保存事件' : '保存修改' }"
  >
    <el-form ref="formRef" :model="formModel" :rules="rules" label-position="left" label-width="168px" :disabled="readonly">
      <section v-for="section in formSections" :key="section.title" class="form-section">
        <div class="section-title">{{ section.title }}</div>
        <div class="section-content">
          <el-form-item v-for="field in section.fields" :key="field.prop" :label="field.label" :prop="field.prop">
            <div class="field-layout">
              <component
                :is="field.component"
                v-model="formModel[field.prop]"
                class="field-control"
                v-bind="field.props"
              >
                <template v-if="field.component === 'el-select'">
                  <el-option v-for="item in field.options" :key="item.value" :label="item.label" :value="item.value" />
                </template>
              </component>
              <div class="field-help"><b>填报说明</b><span>{{ field.help }}</span></div>
            </div>
          </el-form-item>
        </div>
      </section>
    </el-form>
  </kui-dialog>
</template>

<script lang="ts" setup>
  import { computed, reactive, ref, watch } from "vue";
  import type { FormInstance, FormRules } from "element-plus";
  import { eventLevelFormOptions, eventTypeFormOptions, yesNoFormOptions } from "../../constants/options";

  type DialogMode = "create" | "view" | "edit";
  const props = withDefaults(defineProps<{
    modelValue: boolean;
    mode: DialogMode;
    row?: Record<string, any> | null;
    eventTypeOptions?: Array<{ label: string; value: string }>;
    eventLevelOptions?: Array<{ label: string; value: string }>;
    saving?: boolean;
  }>(), {
    row: null,
    eventTypeOptions: () => eventTypeFormOptions,
    eventLevelOptions: () => eventLevelFormOptions,
    saving: false,
  });
  const emit = defineEmits<{ (e: "update:modelValue", value: boolean): void; (e: "save", row: Record<string, any>): void }>();
  const visible = computed({ get: () => props.modelValue, set: (value) => emit("update:modelValue", value) });
  const readonly = computed(() => props.mode === "view");
  const dialogTitle = computed(() => ({ create: "新建信息安全事件", view: "查看信息安全事件", edit: "编辑信息安全事件" }[props.mode]));
  const formRef = ref<FormInstance>();
  const yesNoDialogOptions = yesNoFormOptions.map((item) => ({
    ...item,
    value: item.value === "YES" ? "Y" : item.value === "NO" ? "N" : item.value,
  }));
  const emptyModel = () => ({
    eventType: "", aiRelated: "", changeRelated: "", description: "", reason: "", disposal: "",
    eventTime: "", duration: "", reportTime: "", summaryReportTime: "", eventLevel: "",
    affectedSystem: "", complaint: "", compensation: "", publicOpinion: "", regulatoryMeasure: "",
    regulatoryTarget: "", penalty: "",
  });
  const formModel = reactive<Record<string, any>>(emptyModel());
  const input = (props: Record<string, any> = {}) => ({ component: "el-input", props: { clearable: true, maxlength: 200, ...props } });
  const textarea = (maxlength = 1000) => input({ type: "textarea", rows: 3, maxlength, showWordLimit: true, resize: "none" });
  const select = (options: any[]) => ({ component: "el-select", options, props: { clearable: true, placeholder: "请选择" } });
  const datetime = { component: "el-date-picker", props: { type: "datetime", format: "YYYY-MM-DD HH:mm", valueFormat: "YYYY-MM-DD HH:mm:ss", placeholder: "请选择", clearable: true } };
  const formSections = [
    { title: "事件基本信息", fields: [
      { prop: "eventType", label: "事件类型", ...select(props.eventTypeOptions), help: "选择信息安全事件类型。" },
      { prop: "aiRelated", label: "是否涉及人工智能大模型相关系统", ...select(yesNoDialogOptions), help: "选择事件是否影响或涉及人工智能大模型相关系统、服务、接口或数据处理流程。" },
      { prop: "changeRelated", label: "是否因变更引起", ...select(yesNoDialogOptions), help: "选择事件是否由变更引起。" },
      { prop: "description", label: "事件简要描述", ...textarea(500), help: "简要描述发生过程，包括何时、何系统、发生何种故障或异常、对业务的具体影响。" },
      { prop: "reason", label: "事件原因", ...textarea(500), help: "填写经初步分析或复盘确认的技术原因、管理原因、外部原因和根因定位。" },
      { prop: "disposal", label: "事件处置", ...textarea(500), help: "填写事件处置情况、整改措施及责任追究情况。" },
      { prop: "eventTime", label: "事件发生时间", ...datetime, help: "填写首次发生或业务影响开始时间，精确到分钟。" },
      { prop: "duration", label: "故障持续时间", ...input({ maxlength: 50, placeholder: "例如：42分钟" }), help: "填写从故障发生到系统恢复正常运行的时长。" },
      { prop: "reportTime", label: "事件报告时间", ...datetime, help: "填写首次向监管部门应急报告的时间，精确到分钟。" },
      { prop: "summaryReportTime", label: "总结报告时间", ...datetime, help: "填写正式事件总结报告时间。" },
      { prop: "eventLevel", label: "事件级别", ...select(props.eventLevelOptions), help: "选择一般、较大、重大或特别重大事件。" },
    ] },
    { title: "事件影响情况", fields: [
      { prop: "affectedSystem", label: "事件影响系统", ...input({ maxlength: 200 }), help: "填写受事件影响的信息系统名称，多个系统以顿号分隔。" },
      { prop: "complaint", label: "投诉情况", ...textarea(500), help: "填写客户投诉、分支机构反馈、热线工单或监管转办情况；无投诉填“无”。" },
      { prop: "compensation", label: "赔偿金额", ...input({ maxlength: 16, placeholder: "单位：万元" }), help: "填写直接资金赔偿总额，按人民币万元统计；若无填“0”。" },
      { prop: "publicOpinion", label: "舆情情况", ...textarea(500), help: "填写媒体报道、网络讨论等舆情情况；若无填“无舆情”。" },
    ] },
    { title: "事件问责情况", fields: [
      { prop: "regulatoryMeasure", label: "监管措施形式", ...input({ maxlength: 200 }), help: "填写监管部门对责任主体采取的具体监管措施类型。" },
      { prop: "regulatoryTarget", label: "监管措施对象", ...input({ maxlength: 200 }), help: "填写监管措施指向的机构或人员名称。" },
      { prop: "penalty", label: "具体处罚情况", ...textarea(500), help: "填写具体处罚、问责、整改或监管处置情况。" },
    ] },
  ];
  const rules: FormRules = {
    eventType: [{ required: true, message: "请选择事件类型", trigger: "change" }],
    aiRelated: [{ required: true, message: "请选择是否涉及人工智能大模型相关系统", trigger: "change" }],
    changeRelated: [{ required: true, message: "请选择是否因变更引起", trigger: "change" }],
    compensation: [{ pattern: /^\d+(\.\d{1,2})?$/, message: "请输入非负数字，最多两位小数", trigger: "blur" }],
  };

  watch(() => [props.modelValue, props.mode, props.row], () => {
    if (!props.modelValue) return;
    Object.assign(formModel, emptyModel(), props.mode === "create" ? {} : props.row || {});
    formRef.value?.clearValidate();
  }, { deep: true });
  const submit = async () => {
    await formRef.value?.validate();
    emit("save", { ...(props.row || {}), ...formModel });
  };
</script>

<style lang="scss" scoped>
  :deep(.incident-dialog .el-dialog__body) { padding: 14px 20px; background: #f6f8fc; }
  .dialog-subtitle { margin: -8px 0 14px; color: #6b7f99; font-size: 13px; }
  .form-section { margin-bottom: 14px; overflow: hidden; border: 1px solid #dbe5f1; border-radius: 7px; background: #fff; }
  .section-title { padding: 12px 18px; border-bottom: 1px solid #dbe5f1; background: #f5f8fc; color: #17304f; font-weight: 700; }
  .section-title::before { display: inline-block; width: 3px; height: 16px; margin-right: 9px; border-radius: 2px; background: #1664ff; content: ""; vertical-align: -3px; }
  .section-content { padding: 4px 16px; }
  :deep(.el-form-item) { margin: 0; padding: 10px 0; border-bottom: 1px solid #edf1f7; }
  :deep(.el-form-item:last-child) { border-bottom: 0; }
  :deep(.el-form-item__label) { align-items: center; color: #263c57; font-weight: 600; line-height: 20px; }
  .field-layout { display: grid; grid-template-columns: minmax(280px, 42%) minmax(0, 1fr); gap: 14px; width: 100%; }
  .field-control { width: 100% !important; box-sizing: border-box; }
  :deep(.field-control.el-select),
  :deep(.field-control.el-date-editor),
  :deep(.field-control.el-input),
  :deep(.field-control.el-textarea) { width: 100% !important; }
  :deep(.field-control .el-input__wrapper),
  :deep(.field-control .el-textarea__inner) { width: 100%; box-sizing: border-box; }
  .field-help { color: #60758e; font-size: 12px; line-height: 20px; }
  .field-help b, .field-help span { display: block; }
  .field-help b { color: #263c57; }
</style>
