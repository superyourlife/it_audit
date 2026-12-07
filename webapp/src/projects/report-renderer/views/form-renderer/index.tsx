import { defineComponent } from "vue";
import { Renderer } from "@szkingdom.koca/lowcode-engine";
import { useAppStoreWithOut } from "../../store";
import { useGlobalContent } from "/@/projects/report-base/form-designer/global-local";
import { formInstance } from "/@/projects/report-base/form-designer/extend/index.ts";

export default defineComponent({
  name: "FormRenderer",
  setup() {
    const components = formInstance.getComponents();
    const appStore = useAppStoreWithOut();
    const globalContent = useGlobalContent();
    const handleSubmit = (form) => {
      appStore.updateFormState(form);
      appStore.queryReport(form);
    };
    const handleReset = (form) => {
      appStore.setPageNum(1);
    };
    return () => {
      return (
        appStore.showForm &&
        appStore.formSchema && (
          <Renderer
            schema={appStore.formSchema}
            state={{ form_init: appStore.formState }}
            onSubmit={handleSubmit}
            onReset={handleReset}
            globalContent={globalContent}
            components={components}
          />
        )
      );
    };
  },
});
