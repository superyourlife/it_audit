import { defineComponent } from "vue";
import { Designer as WorkflowFormDesigner } from "/@/projects/admin-workflow-new/form-designer";
import FormDesignerConfig from "/@/projects/admin-workflow-new/config/form-designer-config/index";
import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
export default defineComponent({
  name: "FormDesigner",
  components: {
    WorkflowFormDesigner,
  },
  setup() {
    const { getApiPrefix } = useRootSetting();

    const formDesignerConfig = computed(() => {
      return {
        ...FormDesignerConfig,
        RendererPublicPath: getApiPrefix.value.RENDERER_URL_PREFIX,
      };
    });

    return () => (
      <WorkflowFormDesigner formDesignerConfig={formDesignerConfig.value} />
    );
  },
});
