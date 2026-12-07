import { defineComponent, ref } from "vue";
import nl2sqlTrigger from "/@/assets/images/nl2sql-logo.svg";
import * as services from "/@/projects/report-subject/service";
import { ElMessage } from "element-plus";
import { useQueryContext } from "../query-context-provider";
import { DArrowRight, Promotion } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "NL2SQL",
  emits: ["update"],
  setup(_, { emit }) {
    const { t } = useI18n();
    const { detail } = useQueryContext();
    const isEdit = ref(false);
    const isRequesting = ref(false);
    const prompt = ref("");

    const toggleEdit = () => (isEdit.value = !isEdit.value);

    const onRequest = async () => {
      if (!prompt.value) return;

      try {
        isRequesting.value = true;
        const params: Record<string, any> = {
          query: prompt.value,
        };

        if (detail?.sqlDetail?.dataSourceId) {
          params.dataSourceId = detail?.sqlDetail?.dataSourceId;
        }

        const { dataSourceId, sql } = await services.nl2sql(params);
        ElMessage.success(t("reportSubject.querySql.nl2sql.success"));

        emit("update", dataSourceId, sql);
      } catch (error) {
      } finally {
        isRequesting.value = false;
      }
    };

    return () => {
      return (
        <div class={["nl2sql-wrapper", isEdit.value && "is-edit"]}>
          <div class="prompt-input">
            {isEdit.value && (
              <kui-input
                v-model={prompt.value}
                placeholder={t("reportSubject.querySql.nl2sql.placeholder")}
                width="100%"
                clearable
                disabled={isRequesting.value}
                v-slots={{
                  append() {
                    return isRequesting.value ? (
                      <div class="search-loading">{t("reportSubject.querySql.nl2sql.thinking")}</div>
                    ) : (
                      <kui-icon size={16} onClick={onRequest}>
                        <Promotion />
                      </kui-icon>
                    );
                  },
                }}
              />
            )}
          </div>
          <div class="trigger" onClick={toggleEdit}>
            {isEdit.value ? (
              <kui-icon size={18}>
                <DArrowRight />
              </kui-icon>
            ) : (
              <img src={nl2sqlTrigger} alt="" />
            )}
          </div>
        </div>
      );
    };
  },
});
