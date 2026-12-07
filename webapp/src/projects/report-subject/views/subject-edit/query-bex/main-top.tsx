import { defineComponent, ref } from "vue";
import { ParamList } from "/@/projects/report-subject/components";
import { urlWithNoEscape } from "/@/projects/report-subject/utils";
import { useQueryContext } from "../query-context-provider";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainTop",
  setup(_, { expose }) {
    const { t } = useI18n();
    const { bexDetail } = useQueryContext();
    const editorRef = ref();
    const formRef = ref();

    const formItems = computed(() => {
      return [
        {
          label: "API",
          prop: "api",
          required: true,
          rules: [
            { valid: "length[1,128]" },
            { validator: urlWithNoEscape(), trigger: "blur" },
          ],
        },
        {
          label: t("reportSubject.queryBex.form.params"),
          prop: "params",
          rules: [{ valid: "length[0,2048]", trigger: "change" }],
        },
        {
          label: t("reportSubject.queryBex.form.result"),
          prop: "resultPath",
          rules: [{ valid: "length[0,128]" }],
        },
        {
          label: t("reportSubject.queryBex.form.total"),
          prop: "totalPath",
          rules: [{ valid: "length[0,128]" }],
        },
      ];
    });

    const addTextToEditor = (text) => {
      // reference: https://blog.csdn.net/m0_61998604/article/details/141955781
      const aceEditorRef = editorRef.value?.editor?.aceEditor;

      if (aceEditorRef) {
        const cursor = aceEditorRef.getCursorPosition();
        aceEditorRef.session.insert(cursor, text);
      }
    };

    expose({
      valid() {
        return formRef.value?.validate();
      },
    });

    return () => {
      return (
        <div class="top">
          <div class="left">
            <kui-form
              ref={formRef}
              model={bexDetail}
              items={formItems.value}
              width="100%"
              col-num={1}
            >
              {{
                params() {
                  return (
                    <kui-json-editor
                      ref={editorRef}
                      v-model={bexDetail.params}
                      type="json"
                      height="240px"
                    />
                  );
                },
              }}
            </kui-form>
          </div>

          <div class="right">
            <ParamList onDbclick={(text) => addTextToEditor(`\${${text}}`)} />
          </div>
        </div>
      );
    };
  },
});
