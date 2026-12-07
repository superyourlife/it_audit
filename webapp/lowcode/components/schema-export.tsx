import { defineComponent, ref } from "vue";
import { getEditor, Editor } from "@szkingdom.koca/lowcode-engine";
import { useVsCode } from "@szkingdom.koca/eco-client-sdk";

export default defineComponent({
  name: "SchemaExport",
  setup(props) {
    const { sendToVsCode } = useVsCode();

    const getSchemaPath = () => {
      const urlParams = new URLSearchParams(window.location.search);
      return urlParams.get("schemaPath");
    };

    const handleExport = async () => {
      const editor: Editor = getEditor();
      const { project } = editor.get("designer");
      const schema = project.currentDocument.schema;
      const formattedSchema = JSON.stringify(
        {
          ...schema,
        },
        null,
        "\t",
      );

      const schemaPath = getSchemaPath();

      const res = await sendToVsCode({
        type: "VSSchemaReWrite",
        data: { schema: formattedSchema, schemaPath },
      });
    };

    return () => {
      return (
        <div key="data-schema" class="ltfr-code-item" onClick={handleExport}>
          <i name="lc-icon-model" fontsize="16px" class="iconfont el-icon lc-icon-model"></i>
          导出元数据
        </div>
      );
    };
  },
});
