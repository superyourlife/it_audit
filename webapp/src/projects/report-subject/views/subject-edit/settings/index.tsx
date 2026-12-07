import { defineComponent, ref, watch } from "vue";
import { useSubjectContext } from "../subject-context-provider";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "Settings",
  setup(_, { expose }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const model = ref<any>({});

    watch(
      () => subjectInstance?.value,
      () => {
        if (!subjectInstance?.value) return;
        model.value = {
          enableRuntimePage: !!+subjectInstance.value.enableRuntimePage,
          enableNodePage: !!+subjectInstance.value.enableNodePage,
        };
      },
      { immediate: true }
    );

    const processData = (form) => {
      return {
        ...form,
        enableRuntimePage: model.value.enableRuntimePage ? 1 : 0,
        enableNodePage: model.value.enableNodePage ? 1 : 0,
      };
    };

    const enableRuntimePageChange = (v) => {
      if (v) {
        model.value.enableNodePage = !v;
      }
    };

    const enableNodePageChange = (v) => {
      if (v) {
        model.value.enableRuntimePage = !v;
      }
    };

    expose({
      processData,
    });

    return () => {
      return (
        <div>
          <el-divider>{t("reportSubject.settings.paginationTitle")}</el-divider>
          <kui-form inline={false} label-width={160}>
            <kui-form-item label={t("reportSubject.settings.autoPaging")}>
              <kui-switch
                v-model={model.value.enableRuntimePage}
                onChange={enableRuntimePageChange}
              />
            </kui-form-item>
            <kui-form-item label={t("reportSubject.settings.customPaging")}>
              <kui-switch
                v-model={model.value.enableNodePage}
                onChange={enableNodePageChange}
              />
            </kui-form-item>
          </kui-form>
        </div>
      );
    };
  },
});
