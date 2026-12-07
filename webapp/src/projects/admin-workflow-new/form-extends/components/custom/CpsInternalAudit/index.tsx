import { defineComponent } from "vue";
import { useForm, useProcess } from "@/projects/admin-workflow-new/form-extends/utils/form";
import { ComponentHoc } from "../../../utils/component";

const CpsInternalAudit = defineComponent({
  name: "CpsInternalAudit",
  props: {
    prop: {
      type: String,
      default: "",
    },
    subFields: {
      type: Object,
      default: () => ({}),
    },
    preview: {
      type: Boolean,
      default: false,
    },
    triggerValue: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { expose }) {
    const { form, val: model } = useForm(props);
    const formRef = ref<any>();
    const { processInfo } = useProcess();

    console.log("subFields", props.subFields);

    const userList = [
      {
        label: "张三",
        value: "1",
      },
      {
        label: "李四",
        value: "2",
      },
      {
        label: "王五",
        value: "3",
      },
      {
        label: "赵六",
        value: "4",
      },
      {
        label: "王二",
        value: "5",
      },
      {
        label: "王三",
        value: "6",
      },
    ];

    const validate = async () => {
      return await formRef.value?.validate();
    };

    watch(
      () => props.triggerValue,
      (newVal) => {
        console.log("triggerValue", newVal);
        alert(JSON.stringify(newVal));
      },
    );

    expose({
      validate,
    });

    return () => (
      <div>
        {model.value && (
          <kui-form
            ref={formRef}
            model={model.value}
            item-width="98%"
            label-width="120px"
            preview={props.preview}
          >
            {props.subFields?.internalAuditForm?.display && (
              <kui-form-item
                width="100%"
                prop="internalAuditForm"
                label="内核形式"
                required={props.subFields?.internalAuditForm?.required}
              >
                <kui-select
                  v-model={model.value.internalAuditForm}
                  disabled={!props.subFields?.internalAuditForm?.editable}
                  options={[
                    { label: "书面内核", value: "1" },
                    { label: "现场会议", value: "2" },
                  ]}
                />
              </kui-form-item>
            )}
            {props.subFields?.applyDescription?.display && (
              <kui-form-item
                width="100%"
                prop="applyDescription"
                label="申请描述"
                required={model.value.internalAuditForm === "1"}
              >
                <kui-input
                  v-model={model.value.applyDescription}
                  disabled={!props.subFields?.applyDescription?.editable}
                />
              </kui-form-item>
            )}
            {props.subFields?.host?.display && (
              <kui-form-item
                width="100%"
                prop="host"
                label="内核主持人"
                required={
                  props.subFields?.host?.required || !!form.model.projectBaseInfo?.shortName
                }
              >
                <kui-input v-model={model.value.host} disabled={!props.subFields?.host?.editable} />
              </kui-form-item>
            )}
            {props.subFields?.committeeMembers?.display && (
              <kui-form-item
                width="100%"
                prop="committeeMembers"
                label="内核成员"
                required={props.subFields?.committeeMembers?.required}
              >
                <kui-select
                  v-model={model.value.committeeMembers}
                  disabled={!props.subFields?.committeeMembers?.editable}
                  multiple
                  options={userList}
                />
              </kui-form-item>
            )}
            {props.subFields?.auditDate?.display && (
              <kui-form-item
                width="100%"
                prop="auditDate"
                label="内核会议日期"
                required={props.subFields?.auditDate?.required}
              >
                <kui-date-picker
                  v-model={model.value.auditDate}
                  disabled={!props.subFields?.auditDate?.editable}
                />
              </kui-form-item>
            )}
            {props.subFields?.auditResult?.display && (
              <kui-form-item
                width="100%"
                prop="auditResult"
                label="内核会议结果"
                required={props.subFields?.auditResult?.required}
              >
                <kui-radio-group
                  v-model={model.value.auditResult}
                  disabled={!props.subFields?.auditResult?.editable}
                  options={[
                    { label: "通过", value: "1" },
                    { label: "不通过", value: "2" },
                  ]}
                />
              </kui-form-item>
            )}
          </kui-form>
        )}
      </div>
    );
  },
});

export default ComponentHoc(CpsInternalAudit);
