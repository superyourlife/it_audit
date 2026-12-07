import { defineComponent, reactive, ref, onMounted } from "vue";
import { ComponentItem } from "./component-item";
import { ComponentGroupItemMetadata } from "@jzlc/types";
import { ComponentMetadata } from "@jzlc/types";
import { Search } from "@element-plus/icons-vue";
import { querySectionGroupTree } from "./api";
import { Tooltip } from "@szkingdom.koca/ui";
import "./SectionComponents.scss";
export const SectionComponents = defineComponent({
  name: "SectionComponents",
  props: ["components"],
  directives: {
    Tooltip,
  },
  setup(props) {
    const state = reactive({
      activeNames: [
        "basic",
        "quick",
        "gr-biz",
        "gr-basic",
        "selected",
        "comm-layout",
        "Prometheus",
        "comm-amo",
      ],
      sectionComGroups: [] as ComponentGroupItemMetadata[],
      sectionComponents: [] as ComponentMetadata[],
    });

    const addToComMaps = (secList, group, comMaps) => {
      const { groupName = "默认" } = group;
      const processInWeb = (item) => {
        comMaps[item.sectionName] = {
          label: item.sectionName,
          groupName: groupName,
          groupCode: item.groupId,
          componentName: item.sectionCode,
          ...item,
        };
      };

      secList.forEach(processInWeb);
    };

    const fetchSectionGroups = async () => {
      const data = await querySectionGroupTree();
      const groupList = data?.groupList || [];
      const comMaps = {} as Record<string, any>;

      if (Array.isArray(groupList) && groupList.length > 0) {
        state.sectionComGroups = groupList.map((item) => {
          const group = {
            ...item,
            groupName: item.groupName || "默认",
            groupIcon: "lc-icon-account-number",
            groupDescribe: item.groupName,
            groupList: item.sections || [], // 组件暂不支持二级分组
            groupCode: item.id,
          };
          addToComMaps(item.sections || [], group, comMaps);

          return group;
        });
      }
      state.sectionComponents = { ...comMaps } as any;
    };

    onMounted(async () => {
      fetchSectionGroups();
    });

    const renderGroups = () => {
      return (
        <div class="lc-components-main">
          <lc-collapse v-model={state.activeNames}>
            {(state.sectionComGroups || []).map((group: ComponentGroupItemMetadata) => {
              const groupList = Object.keys(state.sectionComponents).filter((it) => {
                return (
                  (state.sectionComponents[it].groupCode === group.groupCode ||
                    group?.componentList?.includes(it)) &&
                  handleComponentOnSearch(state.sectionComponents[it])
                );
              });
              const groupDom =
                groupList.length > 0
                  ? [
                      <lc-collapse-item title={group.groupName} name={group.groupCode}>
                        {{
                          title: () => {
                            return (
                              <span class="header-title" v-tooltip={{ content: group.groupName }}>
                                {group.groupName}
                              </span>
                            );
                          },
                          default: () => {
                            const defaultRender = () =>
                              renderComponentItem({
                                ...group,
                                groupList,
                              });
                            return defaultRender();
                          },
                        }}
                      </lc-collapse-item>,
                    ]
                  : null;
              return groupDom;
            })}
          </lc-collapse>
        </div>
      );
    };

    // 组件列表
    const renderComponentItem = (group: ComponentGroupItemMetadata) => {
      return (
        <div class="lc-component-list-collapse-contain">
          {(group?.groupList || [])
            .sort((name1, name2) => {
              const item1 = (state.sectionComponents as any)[name1];
              const item2 = (state.sectionComponents as any)[name2];
              return item1.priority - item2.priority;
            })
            .map((componentName: string) => {
              const component = (state.sectionComponents as any)[componentName];
              const componentItemDom = [
                <ComponentItem key={componentName} component={component}></ComponentItem>,
              ];
              return componentItemDom;
            })}
        </div>
      );
    };

    // 搜索输入框
    const searchKey = ref("");
    const searchInputFocus = ref(false);
    const handleChangeSearchInputFocus = () => {
      searchInputFocus.value = !searchInputFocus.value;
    };
    const handleChangeSearchInputInput = (value: string) => {
      if (value) {
        state.activeNames = (state.sectionComGroups || []).map(
          (g: ComponentGroupItemMetadata) => g.groupCode,
        );
      } else {
        state.activeNames = ["account"];
      }
    };
    const handleComponentOnSearch = (component: ComponentMetadata) => {
      if (searchKey.value && component) {
        const componentName = component.componentName;
        const componentLabel = component.label;
        if (
          componentName.toLowerCase().indexOf(searchKey.value.toLowerCase()) !== -1 ||
          componentLabel.indexOf(searchKey.value) !== -1
        ) {
          return true;
        } else {
          return false;
        }
      }
      return true;
    };
    const renderComponentSearch = () => {
      return (
        <el-input
          v-model={searchKey.value}
          class={["search-input", searchInputFocus.value && "search-input-active"]}
          placeholder="请输入搜索内容"
          autocomplete="on"
          prefix-icon={Search}
          clearable={true}
          onFocus={handleChangeSearchInputFocus}
          onBlur={handleChangeSearchInputFocus}
          onInput={handleChangeSearchInputInput}
        />
      );
    };
    return () => {
      return <div class="lc-components-list">{[renderComponentSearch(), renderGroups()]}</div>;
    };
  },
});
