import { defineComponent, inject } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Files } from "@element-plus/icons-vue";

export default defineComponent({
  name: "Center",
  setup() {
    const { t } = useI18n();
    const graph = inject("GRAPH");
    const center = () => {
      // @ts-ignore
      graph.value.transform.centerContent();
    };

    return () => {
      return (
        <kui-tooltip effect="dark" content={t("reportSubject.subjectGraph.tools.centerContent")} placement="top-start">
          <div class="graph-tools-center graph-tools-tool" onClick={center}>
            <kui-icon class="icon">
              <Files />
            </kui-icon>
          </div>
        </kui-tooltip>
      );
    };
  },
});
