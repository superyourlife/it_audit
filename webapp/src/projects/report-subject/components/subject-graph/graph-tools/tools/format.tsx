import { defineComponent, inject } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { relayout } from "../../utils";
import { SvgIcon } from "../../../";

export default defineComponent({
  name: "Format",
  emits: ["update-scale"],
  setup() {
    const { t } = useI18n();
    const graph = inject("GRAPH");
    const format = () => {
      // @ts-expect-error
      relayout(graph.value);
    };

    return () => {
      return (
        <kui-tooltip effect="dark" content={t("reportSubject.subjectGraph.tools.autoLayout")} placement="top-start">
          <div class="graph-tools-fit-screen graph-tools-tool" onClick={format}>
            <kui-icon class="icon">
              <SvgIcon name="eliminate" />
            </kui-icon>
          </div>
        </kui-tooltip>
      );
    };
  },
});
