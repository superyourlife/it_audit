import { Editor, getEditor, Utils } from "@szkingdom.koca/lowcode-engine";
import { defineComponent, reactive } from "vue";

export default defineComponent({
  setup() {
    const editor: Editor = getEditor();
    const { project } = editor.get("designer");
    const formRef = ref();

    const state = reactive({
      visible: false,
      model: {
        name: "",
      },
    });

    const toggle = () => {
      state.visible = !state.visible;
    };

    const handleSubmit = async () => {
      const api = project.designer.editor.get("business").api;
      await formRef.value.validate();
      const meta = Utils.transPageMeta(project.currentDocument.schema);
      const globalVarList: string[] = [];
      [...JSON.stringify(meta).matchAll(/\$global\.([\w\$]*)?/g)].forEach((item) => {
        const [, name] = item;
        globalVarList.push(name);
      });
      await api.savePageTemplate(state.model.name, meta, globalVarList);
      toggle();
    };

    return () => {
      return (
        <div key="data-schema" class="ltfr-code-item">
          <div onClick={toggle}>
            <lc-icon name="lc-icon-output-code" font-size="16px" />
            存为模版
          </div>
          <kui-dialog
            v-model={state.visible}
            title="存为模版"
            height="280px"
            append-to-body
            ok-callback={handleSubmit}
          >
            <div>
              <kui-form ref={formRef} model={state.model}>
                <kui-form-item label="模版名称" prop="name" required>
                  <kui-input v-model={state.model.name} placeholder="请输入模版名称" />
                </kui-form-item>
              </kui-form>
            </div>
          </kui-dialog>
        </div>
      );
    };
  },
});
