import { useChange } from "@/projects/report-spreadsheet/hooks/useChange";
import { saveReportMeta } from "../../apis";
const { REPORT_AUTO_SAVE } = (window as any).__PRODUCTION__KOCA__CONF__ ?? {};

export async function setAutoSave(workbook, reportId) {
  const AUTOSAVE = localStorage.getItem("AUTOSAVE") || REPORT_AUTO_SAVE;
  if (AUTOSAVE) {
    const { hasChanged, setChange } = useChange();
    const meta = workbook.getSnapshot();
    if (hasChanged(meta)) {
      const data = {
        id: reportId,
        meta,
      };
      await saveReportMeta(data);
      setChange(meta);
    }
    setTimeout(() => {
      setAutoSave(workbook, reportId);
    }, 60 * 1000);
  }
}
