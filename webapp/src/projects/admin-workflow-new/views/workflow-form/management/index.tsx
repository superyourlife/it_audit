import { defineComponent, ref } from "vue";
import CommonCategoryPanel from "@/projects/admin-workflow-new/components/common-category-panel/CommonCategoryPanel";
import FormTemplate from "./components/form-template/FormTemplate";
import FormList from "./components/form-list/FormList";
import "./index.scss";
enum Pane {
  FORM = "FORM",
  TEMPLATE = "TEMPLATE",
}
export default defineComponent({
  name: "FormManager",
  components: {
    CommonCategoryPanel,
    FormTemplate,
    FormList,
  },
  setup() {
    const formListRef = ref(null);
    const formTemplateRef = ref(null);
    const activePane = ref(Pane.FORM);
    const panes = [
      {
        name: Pane.FORM,
        label: "工作流表单",
      },
      {
        name: Pane.TEMPLATE,
        label: "表单模板",
      },
    ];
    const category = ref([]);

    async function handleUpdateCategory(data) {
      category.value = data;
    }

    function handleUpdateGroupId(value: string) {
      if (activePane.value === Pane.FORM) {
        formListRef.value?.handleUpdateGroupId(value);
      }
    }

    return () => {
      return (
        <page-wrapper fixed-height content-full-height contentBackground class="form-manager">
          <kui-tabs v-model={activePane.value} panes={panes}>
            {{
              [Pane.FORM]: () => (
                <kui-layout is-block aside-width="240" class="workflow-form-manager">
                  {{
                    aside: () => (
                      <common-category-panel
                        onUpdate:category={handleUpdateCategory}
                        onUpdate:modelValue={handleUpdateGroupId}
                      ></common-category-panel>
                    ),
                    default: () => <FormList ref={formListRef} category={category.value} />,
                  }}
                </kui-layout>
              ),
              [Pane.TEMPLATE]: () => <FormTemplate ref={formTemplateRef} />,
            }}
          </kui-tabs>
        </page-wrapper>
      );
    };
  },
});
