import { ref } from "vue";
import { useI18n } from '@szkingdom.koca/template/hooks';

export function useTreeCheck(treeRef) {
  const { t } = useI18n();
  const selectAll = ref(false);
  const nodeCheckToggle = (check = true) => {
    const ref = treeRef.value;
    if (ref) {
      const nodes = check ? Object.keys(ref.store.nodesMap) : [];
      treeRef.value.setCheckedKeys(nodes);
      selectAll.value = check;
    }
  };

  const renderCheckBtns = () => {
    return (
      <div style="margin: 0 0 10px 0;">
        <kui-button size="small" onClick={() => nodeCheckToggle(true)}>
            {t('datasource.dataMigration.selectAll')}
          </kui-button>
          <kui-button size="small" type="null" onClick={() => nodeCheckToggle(false)}>
            {t('datasource.dataMigration.cancelSelect')}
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
