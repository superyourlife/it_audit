import { defineComponent, ref, unref } from "vue";
import { cloneDeep } from "lodash-es";
import { FieldDataType, FieldCategoryInfosMap } from "../../constants";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "EditNormal",
  emits: ["success"],
  setup(_, { emit, expose }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();

    const formRef = ref();
    const formVisible = ref(false);
    const formModel = ref<Record<string, any>>({});

    const formItems = computed(() => {
      const isDateType = formModel.value.fieldType === FieldDataType.DATE;

      return [
        {
          label: t("reportSubject.fieldsListEditNormal.metricOrDimension"),
          prop: "fieldCategory",
          required: true,
        },
        {
          label: t("reportSubject.fieldsListEditNormal.fieldName"),
          prop: "fieldName",
          required: true,
          rules: [{ valid: "length[1,32]" }],
        },
        {
          label: t("reportSubject.fieldsListEditNormal.fieldType"),
          prop: "fieldType",
          required: true,
          mold: "select",
          moldProps: {
            options: unref(subjectInstance)?.dicts["CUSTOM_PARAM_TYPE"] || [],
          },
        },
        isDateType && {
          label: t("reportSubject.fieldsListEditNormal.fieldFormat"),
          prop: "fieldFormat",
          required: true,
        },
        {
          label: t("reportSubject.fieldsListEditNormal.physicalFieldName"),
          prop: "sourceFieldName",
          disabled: true,
        },
        {
          label: t("reportSubject.fieldsListEditNormal.physicalFieldType"),
          prop: "sourceFieldType",
          required: true,
          disabled: true,
          mold: "select",
          moldProps: {
            options: unref(subjectInstance)?.dicts["FIELD_TYPE"] || [],
          },
        },
        {
          label: t("reportSubject.fieldsListEditNormal.remark"),
          prop: "remark",
          type: "textarea",
          rules: [{ valid: "length[0,128]" }],
        },
      ].filter(Boolean);
    });

    const confirmAddEdit = async () => {
      await formRef.value?.validate();
      emit("success", formModel.value);
      formVisible.value = false;
    };

    expose({
      startEdit(data) {
        formVisible.value = true;
        formModel.value = cloneDeep(data);
      },
    });

    return () => {
      return (
        <kui-dialog
          v-model={formVisible.value}
          width="660px"
          title={t("reportSubject.fieldsListEditNormal.dialogTitle")}
          ok-callback={confirmAddEdit}
          destroy-on-close
        >
          <kui-form
            ref={formRef}
            model={formModel.value}
            items={formItems.value}
            label-width="120px"
            col-num={1}
          >
            {{
              fieldCategory() {
                return (
                  <kui-radio-group v-model={formModel.value.fieldCategory}>
                    {Object.values(FieldCategoryInfosMap).map((item) => {
                      return (
                        <kui-radio-button label={item.value}>
                          {t(item.label)}
                        </kui-radio-button>
                      );
                    })}
                  </kui-radio-group>
                );
              },
            }}
          </kui-form>
        </kui-dialog>
      );
    };
  },
});
