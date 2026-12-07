import { defineComponent, ref, watch, computed, reactive, PropType } from "vue";
import { ElTag, ElCheckboxGroup, ElCheckbox, CheckboxValueType } from "element-plus";
import styles from "./preview-pane.module.scss";
import { useComponentTreeStore } from "../../../store";
import { cloneDeep } from "lodash-es";

// 预览部分：接收转换后的json数组，渲染成表格列/表单项，点x可以删除子项
// 选择部分：包括一个多选框组，表示可以被应用的组件
export default defineComponent({
  name: "PreviewPane",
  props: {
    inputJson: {
      type: Array as PropType<Array<any> | null>,
      default: () => [],
    },
  },
  emits: ["delectItem", "applyToTable", "applyToForm"],
  setup(props, { emit }) {
    const componentTreeStore = useComponentTreeStore();

    const tagList = ref<any[] | null>(null);
    const checkAll = reactive({
      table: false,
      form: false,
    });

    const isIndeterminate = reactive({
      table: false,
      form: false,
    });

    const selectedTable = ref<any[]>([]);
    const selectedForm = ref<any[]>([]);

    // const componentTree = computed(() => componentTreeStore.getComponentTree);

    const componentTree = ref<Record<string, any>>(componentTreeStore.getComponentTree);

    watch(
      () => props.inputJson,
      (val) => {
        tagList.value = val;
        componentTree.value = initCompoentTree();
      },
    );

    const initCompoentTree = () => {
      const trees = componentTreeStore.getComponentTree;
      for (const key in trees) {
        if (trees[key] && trees[key].length) {
          trees[key] = trees[key].map((tree) => {
            return {
              ...tree,
              tagList: cloneDeep(tagList.value),
            };
          });
        }
      }
      return trees;
    };

    const handleCheckAllTable = (val: CheckboxValueType) => {
      const allTable = componentTree.value["KuiTable"].map((item) => item.id);
      selectedTable.value = val ? allTable : [];
      isIndeterminate.table = false;
      if (val) {
        emit("applyToTable", componentTree.value["KuiTable"]);
      }
    };

    const handleCheckAllForm = (val: CheckboxValueType) => {
      const allForm = componentTree.value["KuiForm"].map((item) => item.id);
      selectedForm.value = val ? allForm : [];
      isIndeterminate.form = false;
      if (val) {
        emit("applyToForm", componentTree.value["KuiForm"]);
      }
    };

    const handleSelectTable = (val: CheckboxValueType[]) => {
      const selectedL = val.length;
      checkAll.table = selectedL === componentTree.value["KuiTable"].length;
      isIndeterminate.table = selectedL > 0 && selectedL < componentTree.value["KuiTable"].length;
      const table: any[] = [];
      val.forEach((v) => {
        componentTree.value["KuiTable"].forEach((item) => {
          if (item.id === v) {
            table.push({ ...item });
          }
        });
      });
      emit("applyToTable", table);
    };

    const handleSelectForm = (val: CheckboxValueType[]) => {
      const selectedL = val.length;
      checkAll.form = selectedL === componentTree.value["KuiForm"].length;
      isIndeterminate.form = selectedL > 0 && selectedL < componentTree.value["KuiForm"].length;
      const form: any[] = [];
      val.forEach((v) => {
        componentTree.value["KuiForm"].forEach((item) => {
          if (item.id === v) {
            form.push({ ...item });
          }
        });
      });
      emit("applyToForm", form);
    };

    const closeItemTag = (index: number, item: any) => {
      if (index > -1) {
        item.tagList.splice(index, 1);
      }
    };

    return () => {
      return (
        <div class={styles.previewPane}>
          <div class={styles.previewCompoentList}>
            <h3>当前页面中可应用的组件</h3>
            {componentTree.value["KuiTable"] && componentTree.value["KuiTable"].length > 0 && (
              <div>
                <span class={styles.componentName}>KuiTable</span>
                <div class={styles.tableCheckbox}>
                  <ElCheckbox
                    v-model={checkAll.table}
                    indeterminate={isIndeterminate.table}
                    label="全选"
                    onChange={handleCheckAllTable}
                  ></ElCheckbox>
                  <ElCheckboxGroup v-model={selectedTable.value} onChange={handleSelectTable}>
                    {componentTree.value["KuiTable"].map((item) => {
                      const label = "组件id：" + item.id;
                      return (
                        <div class={styles.checkboxTagList}>
                          <ElCheckbox key={item.id} label={label} value={item.id}></ElCheckbox>
                          <div class={styles.previewTagList}>
                            {item.tagList &&
                              item.tagList.map((tag, index) => {
                                return (
                                  <ElTag
                                    key={tag.prop}
                                    closable={true}
                                    onClose={() => closeItemTag(index, item)}
                                  >
                                    {tag.label}
                                  </ElTag>
                                );
                              })}
                          </div>
                        </div>
                      );
                    })}
                  </ElCheckboxGroup>
                </div>
              </div>
            )}
            {componentTree.value["KuiForm"] && componentTree.value["KuiForm"].length > 0 && (
              <div class={styles.formCheckbox}>
                <span class={styles.componentName}>KuiForm</span>
                <ElCheckbox
                  v-model={checkAll.form}
                  indeterminate={isIndeterminate.form}
                  label="全选"
                  onChange={handleCheckAllForm}
                ></ElCheckbox>
                <ElCheckboxGroup v-model={selectedForm.value} onChange={handleSelectForm}>
                  {componentTree.value["KuiForm"].map((item) => {
                    const label = "组件id：" + item.id;
                    return (
                      <div class={styles.checkboxTagList}>
                        <ElCheckbox key={item.id} label={label} value={item.id}></ElCheckbox>
                        <div class={styles.previewTagList}>
                          {item.tagList &&
                            item.tagList.map((tag, index) => {
                              return (
                                <ElTag
                                  key={tag.prop}
                                  closable={true}
                                  onClose={() => closeItemTag(index, item)}
                                >
                                  {tag.label}
                                </ElTag>
                              );
                            })}
                        </div>
                      </div>
                    );
                  })}
                </ElCheckboxGroup>
              </div>
            )}
          </div>
        </div>
      );
    };
  },
});
