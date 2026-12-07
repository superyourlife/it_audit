import { useI18n } from "@szkingdom.koca/template/hooks";
import { ref } from "vue";
export function useTreeCheck(treeRef) {
  const selectAll = ref(false);
  const nodeCheckToggle = (check = true) => {
    const ref = treeRef.value;
    if (ref) {
      const nodes = check ? Object.keys(ref.store.nodesMap) : [];
      treeRef.value.setCheckedKeys(nodes);
      selectAll.value = check;
    }
  };
  const { t } = useI18n();

  const renderCheckBtns = () => {
    return (
      <div style="margin: 0 0 10px 0;">
        <kui-button size="small" onClick={() => nodeCheckToggle(true)}>
          {t("reportDashboard.manager.selectAll")}
        </kui-button>
        <kui-button size="small" type="null" onClick={() => nodeCheckToggle(false)}>
          {t("reportDashboard.manager.cancelSelect")}
        </kui-button>
      </div>
    );
  };

  return {
    selectAll,
    nodeCheckToggle,
    renderCheckBtns,
  };
}
