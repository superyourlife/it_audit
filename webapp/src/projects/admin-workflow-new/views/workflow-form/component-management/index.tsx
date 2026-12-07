import AsideTree from "/@/projects/admin-workflow-new/components/aside-tree/index";
import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
import { debounce } from "lodash-es";
import s from "./index.module.scss";
import { useComponentGroup } from "./hooks/useComponentGroup";
import { useSection } from "./hooks/useSection";
import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
const statusMap = {
  0: {
    text: "禁用",
    type: "warning",
  },

  1: {
    text: "启用",
    type: "success",
  },
};
export default defineComponent({
  name: "ComponentManagement",
  components: {
    AsideTree,
    ListPage,
  },
  setup() {
    const { renderIdTag } = useDynamicComponents();
    const { createDefaultSectionCode } = useSection();
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const {
      groupList,
      groupDialogPageRef,
      groupDialogPageProps,
      handleQueryGroup,
      handleCreateGroup,
      handleDeleteGroup,
      handleUpdateGroup,
    } = useComponentGroup();
    const listPageRef = ref(null);
    const dialogPageRef = ref(null);

    const dialogFormProps = reactive({
      items: [
        {
          prop: "sectionName",
          label: "名称",
          required: true,
          itemWidth: "100%",
          colspan: 1,
        },
        {
          prop: "sectionCode",
          label: "代码",
          required: true,
          itemWidth: "100%",
          colspan: 1,
        },
        {
          mold: "kui-select",
          prop: "groupId",
          label: "分组",
          visible: false,
          moldProps: {
            options: [],
            fitInputWidth: true,
            showOptioTooltip: true,
          },
          itemWidth: "100%",
          colspan: 1,
        },
        {
          mold: "kui-switch",
          prop: "activeStatus",
          label: "启用状态",
          moldProps: {
            activeValue: 1,
            inactiveValue: 0,
          },
        },
        {
          mold: "textarea",
          prop: "description",
          label: "描述",
          itemWidth: "100%",
          colspan: 1,
        },
      ],
      model: {
        sectionName: "",
        sectionCode: "",
        description: "",
      },
    });

    const listQueryParams = ref({
      sectionName: "",
      groupId: -1,
    });

    const listBtns = [
      {
        text: "新增区块",
        icon: "kui-icon-plus",
        click: handleCreate,
      },
    ];

    const items = [
      {
        type: "title",
        prop: "sectionName",
        label: "名称",
      },
      {
        prop: "sectionCode",
      },
      {
        prop: "description",
        label: "描述",
      },
      {
        type: "button",
        btns: [
          {
            text: "编辑",
            click: handleUpdate,
          },
          {
            text: "删除",
            click: handleDelete,
          },
          {
            text: "设计",
            click: handleDesign,
          },
        ],
      },
    ];

    const addDefault = computed(() => ({
      groupId: listQueryParams.value.groupId,
    }));

    watch(
      () => groupList.value,
      (val) => {
        dialogFormProps.items[2].moldProps.options = val;
      },
    );


    function handleCreate() {
      dialogPageRef.value?.showAddDialog(
        async (data) => {
          const params = {
            ...data,
            sectionMeta: JSON.stringify(createDefaultSectionCode()),
          };
          await $http.post(apiList.createSection, params);
          $message.success("创建成功");
          queryPage();
          dialogPageRef.value?.hideDialog();
        },
        () => {
          dialogPageRef.value?.hideDialog();
        },
      );
      nextTick(() => {
        dialogPageRef.value?.form.hideFields(["activeStatus"]);
      });
    }

    function handleDelete(row) {
      $confirm(`确认删除【${row.sectionName}】吗？`, "提示", {
        type: "warning",
      }).then(async (_) => {
        await $http.post(apiList.deleteSection, { id: row.id });
        $message.success("删除成功");
        queryPage();
      });
    }

    function handleUpdate(row) {
      dialogPageRef.value?.showUpdateDialog(row, async (data) => {
        const params = {
          ...row,
          ...data,
        };
        await $http.post(apiList.updateSection, params);
        $message.success("编辑成功");
        dialogPageRef.value?.hideDialog();
        queryPage();
      });
      nextTick(() => {
        dialogPageRef.value?.form.showFields(["activeStatus"]);
      });
    }

    function handleDesign(rowData) {
      const query = [
        "from=component",
        "componentId=" + rowData.id,
        "componentName=" + encodeURIComponent(rowData.sectionName),
      ];
      const { origin, pathname } = location;
      window.open(
        origin +
          pathname +
          "#/admin-workflow-new/views/workflow-form/designer/index?" +
          query.join("&"),
        "_blank",
        "",
      );
    }

    function queryPage() {
      listPageRef.value?.queryPage();
    }

    const queryPageWithDebounce = debounce(queryPage, 1000);

    const currentGroupId = ref(-1);
    function handleClickGroup(group) {
      currentGroupId.value = group.value;
      listQueryParams.value.groupId = group.value;
      queryPage();
    }

    onMounted(async () => {
      await handleQueryGroup();
      queryPage();
    });

    return () => (
      <>
        <page-wrapper fixed-height content-full-height class={s["component-management"]}>
          <kui-layout is-block aside-width="240">
            {{
              aside: () => (
                <kui-field class={s["group-list"]}>
                  {{
                    title: () => (
                      <div class={s["group-title"]}>
                        <span>区块分组</span>
                      </div>
                    ),
                    "title-right": () => (
                      <kui-button
                        size="small"
                        icon="kui-icon-plus"
                        type="outline"
                        onClick={handleCreateGroup}
                        use-wave={false}
                      >
                        新增
                      </kui-button>
                    ),
                    default: () => (
                      <kui-scrollbar>
                        {groupList.value.map((group) => (
                          <div
                            class={[
                              s["group-item"],
                              currentGroupId.value === group.value ? s["active"] : "",
                            ]}
                            onClick={() => handleClickGroup(group)}
                          >
                            <div style={{ flex: 1, overflow: "hidden" }}>
                              <kui-ellipsis content={group.label}></kui-ellipsis>
                            </div>
                            {group.value !== -1 ? (
                              <>
                                <kui-button
                                  icon="kui-icon-edit"
                                  type="text"
                                  onClick={() => handleUpdateGroup(group)}
                                ></kui-button>
                                <kui-button
                                  icon="kui-icon-delete"
                                  type="text"
                                  onClick={() => handleDeleteGroup(group)}
                                ></kui-button>
                              </>
                            ) : null}
                          </div>
                        ))}
                      </kui-scrollbar>
                    ),
                  }}
                </kui-field>
              ),
              default: () => (
                <list-page
                  ref={listPageRef}
                  query-url={apiList.pageSectionList}
                  query-params={listQueryParams.value}
                  items={items}
                  header-title="区块"
                  btns={listBtns}
                >
                  {{
                    toolbarRight: () => (
                      <>
                        <kui-input
                          placeholder="请输入组件名称"
                          v-model={listQueryParams.value.sectionName}
                          clearable
                          onInput={queryPageWithDebounce}
                        ></kui-input>
                        <kui-button
                          icon="kui-icon-refresh"
                          class="ml-8px w-32px"
                          type=""
                          onClick={queryPage}
                        ></kui-button>
                      </>
                    ),
                    sectionCode: ({ value }) => renderIdTag(value),
                    sectionName: ({ data }) => (
                      <div class="custom-title">
                        <span class="title-content">{data.sectionName}</span>
                        <ProcessStatusTag status={data.activeStatus} enumObj={statusMap} />
                      </div>
                    ),
                  }}
                </list-page>
              ),
            }}
          </kui-layout>
        </page-wrapper>
        <kui-dialog-page
          ref={dialogPageRef}
          title="区块"
          model={dialogFormProps.model}
          items={dialogFormProps.items}
          add-default={addDefault.value}
        ></kui-dialog-page>
        <kui-dialog-page
          ref={groupDialogPageRef}
          title="分组"
          model={groupDialogPageProps.model}
          items={groupDialogPageProps.items}
        ></kui-dialog-page>
      </>
    );
  },
});
