import { defineComponent, onMounted, ref, computed } from "vue";
import { Search } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";
import { httpClient } from "@szkingdom.koca/template/utils";
import apiList from "/@/projects/report-bi/api";

const dfsProcess = (node) => {
  const newNode: any = {
    id: node.id,
    type: "group",
    name: node.groupName,
  };
  if (Array.isArray(node.groupList)) {
    newNode.children = node.groupList.map((child) => dfsProcess(child));
  }
  newNode.children.push(
    ...node.subjectList.map((i) => ({
      id: i.id,
      type: "dataset",
      name: i.subjectName,
    })),
  );
  return newNode;
};

export default defineComponent({
  name: "dataset-picker",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue", "confirm"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const filterInput = ref("");
    const dataList = ref<any[]>([]);
    const pickDataset = ref<any>({});

    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const renderList = computed(() => {
      if (!filterInput.value) {
        return dataList.value;
      }
      const result: any[] = [];
      const dfs = (arr) => {
        for (const item of arr) {
          if (Array.isArray(item.children)) {
            dfs(item.children);
          }
          if (item.type === "dataset" && item.name.indexOf(filterInput.value) > -1) {
            result.push({ ...item });
          }
        }
      };
      dfs(dataList.value);
      return result;
    });

    const queryList = async () => {
      const { data } = await httpClient!.get(apiList.getBiTree, {});
      dataList.value = [
        ...(data?.[0]?.groupList || []).map((i) => dfsProcess(i)),
        ...(data?.[0]?.subjectList || []).map((i) => ({
          id: i.id,
          type: "dataset",
          name: i.subjectName,
        })),
      ];
    };

    const onPickDataset = (row) => {
      if (row.type === "group") return;
      pickDataset.value = row;
    };

    const handleConfirm = async () => {
      if (!pickDataset.value.id) {
        return ElMessage.error(t("reportBi.datasetPicker.selectDatasetError"));
      }
      emit("confirm", pickDataset.value);
      visible.value = false;
    };

    onMounted(() => {
      queryList();
    });

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("reportBi.datasetPicker.dialogTitle")}
          ok-callback={handleConfirm}
        >
          <div style="text-align: left">
            <kui-input
              v-model={filterInput.value}
              prefix-icon={Search}
              style="margin-bottom: 10px"
              placeholder={t("reportBi.datasetPicker.searchDataset")}
            />
          </div>
          <kui-table
            data={renderList.value}
            row-key="id"
            border
            default-expand-all
            onRowClick={onPickDataset}
          >
            <kui-table-column prop="name" label={t("reportBi.datasetPicker.name")} />
            <kui-table-column prop="type" label={t("reportBi.datasetPicker.type")} width="180">
              {{
                default: ({ row }) => {
                  if (row.type === "dataset") {
                    return <kui-tag type="success">{t("reportBi.datasetPicker.dataset")}</kui-tag>;
                  } else {
                    return <kui-tag type="default">{t("reportBi.datasetPicker.group")}</kui-tag>;
                  }
                },
              }}
            </kui-table-column>
          </kui-table>
        </kui-dialog>
      );
    };
  },
});
