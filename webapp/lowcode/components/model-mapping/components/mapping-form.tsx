import { defineComponent, ref, onMounted } from "vue";
import MappingReadonlyForm from "./mapping-readonly-form";
import MappingEditableForm from "./mapping-editable-form";
import { ElMessage, ElTabPane, ElTabs, TabPaneName } from "element-plus";
import { Burger, MilkTea } from "@element-plus/icons-vue";
import styles from "./mapping-form.module.scss";

export default defineComponent({
  name: "MappingForm",

  emits: ["provideMap"],
  setup(props, { emit }) {
    interface MapType {
      label: string;
      name: string;
      content: Record<string, any>;
    }

    const activeTab = ref("common");
    const standardList = ["common", "a8", "fs1", "fs2"];

    const mapTabList = ref<MapType[]>([
      {
        label: "通用规范",
        name: "common",
        content: {
          modelMap: {
            prop: "prop",
            label: "label",
            mold: "mold",
            size: "size",
            required: "required",
            disabled: "disabled",
            width: "width",
            sortable: "sortable",
            minWidth: "minWidth",
            itemVisible: "itemVisible",
            dict: "dict",
            align: "align",
            rules: "rules",
            moldProps: "moldProps",
          },
        },
      },
      {
        label: "a8规范",
        name: "a8",
        content: {
          modelMap: {
            prop: "prop",
            label: "label",
            mold: "type",
            size: "size",
            required: "required",
            disabled: "disabled",
            width: "width",
            sortable: "sortable",
            minWidth: "minWidth",
            itemVisible: "itemVisible",
            align: "align",
            format: "format",
            rules: "rules",
            moldProps: "props",
          },
          extraModelItems: [
            {
              prop: "format",
              label: "格式化",
              tips: "单元格格式化，支持日期，数字",
              icon: MilkTea,
            },
          ],
        },
      },
      {
        label: "FS规范-1",
        name: "fs1",
        content: {
          modelMap: {
            prop: "paramName",
            label: "controlCaption",
            mold: "paramType",
            required: "paramNull",
            disabled: "disabled",
            itemVisible: "sysVisable",
            options: "paramItems",
          },
          extraModelItems: [
            {
              prop: "options",
              label: "select选项",
              icon: Burger,
            },
          ],
        },
      },
      {
        label: "FS规范-2",
        name: "fs2",
        content: {
          modelMap: {
            prop: "fieldName",
            label: "fieldCaption",
            dict: "fieldDict",
            sortable: "sortable",
            align: "columnAlign",
          },
          extraModelItems: [],
        },
      },
    ]);

    const extraTabIndex = ref(mapTabList.value.length);

    const handleTabEdit = (targetName: TabPaneName | undefined, action: "remove" | "add") => {
      if (action === "remove") {
        if (targetName && typeof targetName === "string" && standardList.includes(targetName)) {
          ElMessage.warning("示例标准模板禁止删除");
          return;
        }
        const tabs = [...mapTabList.value];
        let activeName = activeTab.value;
        if (activeName === targetName) {
          tabs.forEach((tab, index) => {
            if (tab.name === targetName) {
              const nextTab = tabs[index + 1] || tabs[index - 1];
              if (nextTab) {
                activeName = nextTab.name;
              }
            }
          });
        }
        activeTab.value = activeName;
        mapTabList.value = tabs.filter((tab) => tab.name !== targetName);
      } else {
        const newTabName = extraTabIndex.value - standardList.length;
        let newTabLabel = "自定义";
        if (newTabName) {
          newTabLabel += `${newTabName}`;
        }
        mapTabList.value.push({
          label: newTabLabel,
          name: `${newTabName}`,
          content: {
            modelMap: {},
            extraModelItems: [],
          },
        });
        extraTabIndex.value++;
        activeTab.value = `${newTabName}`;
      }
    };

    const handleTabChange = (tabName: TabPaneName) => {
      const activeItem = mapTabList.value.find((item) => item.name === tabName);
      if (activeItem) {
        emit("provideMap", activeItem.content.modelMap);
      }
    };

    const handleEditSubmit = (map, inx: number) => {
      mapTabList.value[inx].content.modelMap = map;
      emit("provideMap", map);
    };

    onMounted(() => {
      emit("provideMap", mapTabList.value[0].content.modelMap);
    });

    return () => {
      return (
        <div class={styles.mappingForm}>
          <ElTabs
            v-model={activeTab.value}
            addable={true}
            onEdit={handleTabEdit}
            onTabChange={handleTabChange}
          >
            {{
              default: () => {
                return mapTabList.value.map((item, index) => {
                  return (
                    <ElTabPane
                      name={item.name}
                      label={item.label}
                      key={item.name}
                      closable={!standardList.includes(item.name)}
                    >
                      {{
                        default: () => {
                          return standardList.includes(item.name) ? (
                            <MappingReadonlyForm {...item.content}></MappingReadonlyForm>
                          ) : (
                            <MappingEditableForm
                              index={index}
                              onEditSubmit={handleEditSubmit}
                            ></MappingEditableForm>
                          );
                        },
                      }}
                    </ElTabPane>
                  );
                });
              },
            }}
          </ElTabs>
        </div>
      );
    };
  },
});
