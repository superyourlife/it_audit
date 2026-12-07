import { defineComponent, inject, ref } from "vue";
import { getEditor, Editor } from "@szkingdom.koca/lowcode-engine";
import { ElDrawer, ElMessage, ElMessageBox } from "element-plus";
import { EcoTemplateMarket } from "@szkingdom.koca/eco-client-sdk";
import { $hooks } from "../utils";
import { useComponentTreeStore } from "../store";
export default defineComponent({
  name: "TemplateImport",
  setup() {
    const visible = ref(false);
    const editor: Editor = getEditor();
    const componentTreeStore = useComponentTreeStore();

    const handlePick = (template) => {
      try {
        const schema = JSON.parse(template.schema);
        const componenTree = $hooks.findAllMatchingComponents(schema);

        const { project } = editor.get("designer");
        project?.load(schema);
        if (componenTree) {
          // ElMessage.warning(
          //   `检测到您选择的模板中包含${componenTree.KuiForm.length}个表单；${componenTree.KuiTable.length}个表格组件，已为您加载默认数据，如需对应业务元数据，请前往【数据映射】`,
          // );
          componentTreeStore.setComponentTree(componenTree);
          ElMessageBox.confirm(
            `检测到您选择的模板中包含${componenTree.KuiForm.length}个表单；${componenTree.KuiTable.length}个表格组件，如需快速填充业务元数据，请前往【数据映射】`,
            "",
            {
              confirmButtonText: "立刻前往",
              cancelButtonText: "稍后再说",
              type: "info",
            },
          ).then(() => {
            componentTreeStore.setMappingVisible(true);
          });
        }
        toggleVisible();
      } catch (e) {
        console.log("ERROR", e);
      }
    };

    const toggleVisible = () => {
      visible.value = !visible.value;
    };

    return () => {
      return (
        <div key="component-manager" class="ltfr-code-item">
          <div onClick={toggleVisible}>
            <i name="lc-icon-preview" fontsize="16px" class="iconfont el-icon lc-icon-preview"></i>
            导入模版
          </div>
          <ElDrawer
            v-model={visible.value}
            size="100%"
            custom-class="components-manager-modal"
            direction="ltr"
            append-to-body
            v-slots={{
              header: () => <h3>模版市场</h3>,
              default: () => (
                <EcoTemplateMarket
                  platform="web"
                  ecoHost={"//10.202.63.18:8888"}
                  onPick={handlePick}
                ></EcoTemplateMarket>
              ),
            }}
          ></ElDrawer>
        </div>
      );
    };
  },
});
