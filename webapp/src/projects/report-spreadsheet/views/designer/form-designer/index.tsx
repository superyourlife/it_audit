import { defineComponent } from "vue";
import { ElMessage } from "element-plus";
import Workbench from "/@/projects/report-base/form-designer/index";
import { defaultPageMeta } from "/@/projects/report-base/form-designer/extend";
import { BooleanNumber, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import "./index.scss";
import { saveReportMeta } from "../apis";
import { QueryFormMutation } from "../sheet/plugins/toolsReLayout/commands/queryForm";

export default defineComponent({
  name: "FormDesigner",
  props: ["accessor"],
  setup(props, { emit }) {
    const save = async (workbook) => {
      const data = {
        id: workbook.getUnitId(),
        meta: workbook.getSnapshot(),
      };
      await saveReportMeta(data);
    };
    const extendApi = (_emit) => {
      return {
        queryPageMeta() {
          return new Promise((resolve) => {
            const { accessor } = props;
            const univerInstanceService = accessor.get(IUniverInstanceService);
            const target = getSheetCommandTarget(univerInstanceService);
            if (!target) return;
            const custom = target.workbook.getCustomMetadata();
            if (custom?.formSchema) {
              const meta = JSON.parse(custom.formSchema);
              if (meta?.children?.[0]?.componentName !== "KuiWfFormWrapper") {
                ElMessage.warning("检测到旧版表单数据，为确保正常使用，请重新设计表单。");
              }
              resolve({ data: { pageMeta: meta } });
            } else {
              resolve({ data: { pageMeta: defaultPageMeta } });
            }
          });
        },
        savePageMeta(id, meta) {
          return new Promise((resolve) => {
            const { accessor } = props;
            const univerInstanceService = accessor.get(IUniverInstanceService);
            const target = getSheetCommandTarget(univerInstanceService);
            if (!target) return;
            const commandService = accessor.get(ICommandService);
            const custom = target.workbook.getCustomMetadata();
            // 设置在表单内的参数
            const nodeList = meta.children[0].children;
            const params = custom?.params || [];
            params.forEach((param) => {
              const node = nodeList.find((n) => n.props.prop == param.code);
              if (node) {
                param.showInForm = BooleanNumber.TRUE;
                param.name = node.props.label;
              } else {
                param.showInForm = BooleanNumber.FALSE;
              }
            });
            target.workbook.setCustomMetadata({
              ...custom,
              params,
              formSchema: JSON.stringify(meta),
            });
            commandService.executeCommand(QueryFormMutation.id);
            save(target.workbook);
            resolve({});
          });
        },
      };
    };

    const fieldOptionsList = ref([]);

    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      fieldOptionsList.value = (custom?.params || []).map((param) => {
        return {
          label: param.name,
          value: param.code,
        };
      });
    });

    provide("fieldOptionsList", fieldOptionsList);

    return () => {
      return <Workbench extendApi={extendApi} />;
    };
  },
});
