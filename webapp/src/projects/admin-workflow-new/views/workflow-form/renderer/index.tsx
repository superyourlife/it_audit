import { defineComponent } from "vue";
import { useRoute } from "vue-router";
import {
  RenderLowcodeForm,
  RenderURLForm,
} from "/@/projects/admin-workflow-new/form-designer";
export default defineComponent({
  components: {
    RenderLowcodeForm,
    RenderURLForm,
  },
  setup() {
    const { query } = useRoute();

    return () =>
      query.formType === "URL" ? (
        <RenderURLForm url={query.formURL} />
      ) : (
        <renderLowcodeForm />
      );
  },
});
