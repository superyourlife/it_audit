import { IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export function useReportParam(univer) {
  const reportParamList = ref([]);

  const updateReportParamList = () => {
    const injector = univer.value.__getInjector();
    const univerInstanceService = injector.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return;
    const custom = target.workbook.getCustomMetadata();
    reportParamList.value = (custom?.params || []).map((item) => {
      return {
        ...item,
        code: `\$${item.code}`,
        leaf: true,
      };
    });
  };

  watch(
    () => univer.value,
    (val) => {
      if (val) {
        updateReportParamList();
      }
    },
  );

  onMounted(async () => {
    if (univer.value) {
      updateReportParamList();
    }
  });

  return {
    reportParamList,
    updateReportParamList,
  };
}
