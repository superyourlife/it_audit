import { IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
export function useDataSubject(univer, expression) {
  const dataSubject = ref([]);

  const init = () => {
    const injector = univer.__getInjector();
    const univerInstanceService = injector.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return;
    const custom = target.workbook.getCustomMetadata();
    dataSubject.value = (custom?.dataSubject || []).map((item) => {
      return {
        code: item.id,
        name: item.subjectName,
        disabled: true,
      };
    });
  };

  watch(
    () => expression.visible,
    (vis) => {
      if (vis) {
        init();
      }
    },
    {
      immediate: true,
    },
  );

  return {
    dataSubject,
  };
}
