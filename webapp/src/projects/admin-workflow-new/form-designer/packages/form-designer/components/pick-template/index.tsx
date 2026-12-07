import { Editor, getEditor } from "@szkingdom.koca/lowcode-engine";
import { ElMessage } from "element-plus";
import TemplateList from "../template-list";
import { defineComponent, reactive } from "vue";

export default defineComponent({
  setup() {
    const editor: Editor = getEditor();

    const state = reactive({
      visible: false,
      template: null,
    });

    const toggle = () => {
      state.visible = !state.visible;
    };

    const handleSubmit = async () => {
      if (!state.template) {
        return;
      }
      try {
        const schema = JSON.parse((state.template as any).workflowPageMeta);
        editor.get("designer").project?.setSchema(schema);
        ElMessage.success(`已应用模版： ${(state.template as any).tmplName}`);
        toggle();
      } catch (e) {
        ElMessage.warning(`schema格式错误： ${e}`);
      }
    };

    return () => {
      return (
        <div key="data-schema" class="ltfr-code-item">
          <div onClick={toggle}>
            <lc-icon name="lc-icon-code-editor" font-size="16px" />
            导入模版
          </div>
          <kui-dialog
            v-model={state.visible}
            title="导入模版"
            width="60%"
            append-to-body
            ok-callback={handleSubmit}
          >
            <TemplateList v-model={state.template} />
          </kui-dialog>
        </div>
      );
    };
  },
});
