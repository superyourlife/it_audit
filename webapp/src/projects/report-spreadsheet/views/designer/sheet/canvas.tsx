import { onMounted, ref, inject } from "vue";
import { REGISTER_UNIVER_SYMBOL } from "/@/projects/report-spreadsheet/hooks/use-univer";
import { initSheet } from "./init";
import "./styles/override.scss";
import { queryReportMeta } from "../apis";
import { useExpression, Expression } from "../components/expression/expression";

export default defineComponent({
  name: "SheetCanvas",
  setup() {
    const registerUniver = inject(REGISTER_UNIVER_SYMBOL) as Function;
    const container = ref(null);
    const expression = useExpression();

    onMounted(async () => {
      const reportId = inject("reportId");
      const { data } = await queryReportMeta(reportId);
      if (data) {
        data!.id = reportId;
      }
      const { univerAPI, univer } = await initSheet({
        containerRef: container,
        sheetMetadata: data,
        reportId,
      });
      univer.__getInjector().add([Expression, expression]); //依赖注入,表达式
      registerUniver({ univerAPI, univer });
    });

    const handleTouch = (e) => {
      e.stopPropagation();
      e.stopImmediatePropagation();
      e.preventDefault();
    };

    return () => <div ref={container} class="sheet-container" onWheel={handleTouch} />;
  },
});
