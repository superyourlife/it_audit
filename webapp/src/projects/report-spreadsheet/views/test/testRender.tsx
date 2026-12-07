import { defineComponent } from "vue";
import RendererWithSlot from "@/projects/report-renderer/views/renderer-with-slot";
import { transUrlParam } from "@/projects/report-renderer/utils";
import "./testRender.scss";

export default defineComponent({
  name: "TestRender",
  setup() {
    const urlParams = transUrlParam(window.location.href);

    const renderRef = ref();
    const state = reactive({
      params: {
        prop1: "",
        ...urlParams,
      },
    });

    return () => {
      return (
        <div class="test-render">
          <RendererWithSlot ref={renderRef} class="renderer-box" params={state.params}>
            <div class="form-box">
              <kui-form>
                <kui-form-item label="参数1" prop="prop1">
                  <kui-input v-model={state.params.prop1} />
                </kui-form-item>
                <kui-form-item>
                  <kui-button type="primary" onClick={() => renderRef.value?.queryReport()}>
                    查询
                  </kui-button>
                </kui-form-item>
              </kui-form>
            </div>
          </RendererWithSlot>
        </div>
      );
    };
  },
});
