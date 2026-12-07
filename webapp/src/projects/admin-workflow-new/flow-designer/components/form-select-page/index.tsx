/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-28 10:05:46
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-25 14:47:20
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/flow-designer/components/form-select-page/index.tsx
 */
import "./index.scss";
import { defineComponent, onMounted, getCurrentInstance } from "vue";
import formSelectTree from "./formSelectTree";
import ApiList from "../../../url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";

const FORM_TYPE = {
  FROM: "低码表单",
  // "FORM": "FROM",
  URL: "URL表单",
};

export default defineComponent({
  name: "FormSelectPage",
  components: { formSelectTree },
  props: {
    modelValue: {
      type: [Number, String],
    },
  },
  setup(props, { emit }) {
    const { $http } = getCurrentInstance()?.proxy!;
    const formPageList = ref([]);
    const currentPage = ref(1);
    const totalNum = ref(0);
    const formSelectTreeRef = ref(null);
    const state = reactive({
      treeData: [],
      groupId: "",
    });

    const activeFormPageId = computed({
      get() {
        return props.modelValue;
      },
      set(sign) {
        emit("update:modelValue", sign);
        const [code] = sign?.split(":");
        const formName = formPageList.value?.find(
          (page) => page.workflowPageCode === code,
        )?.workflowPageName;
        emit("update:formName", formName);
      },
    });

    // 1. 获取当前分组下的表单列表
    // 2. 按照表单列表顺序发送请求，获取表单的元数据
    // 3. 将表单的元数据跟新到表单列表中，通过低码组件渲染

    async function getFormPageList() {
      const { data, total } = await $http.post(ApiList.pageList, {
        pageNum: currentPage.value,
        pageSize: 10,
        workflowPageName: "",
        workflowPageCode: "",
        groupId: state.groupId,
        deployStatus: "DEPLOYED",
      });
      formPageList.value = data.filter((item) => !!item.deployInfo?.length);
      totalNum.value = total;
    }

    async function getTreeData() {
      const { data } = await $http.get(ApiList.groupTree, {});
      state.treeData = data[0]?.children;
      // state.treeData = data;
    }

    function updateGroupId(id) {
      state.groupId = id;
      getFormPageList();
    }

    onMounted(async () => {
      // 获取表单分组树
      await getTreeData();
      // 选择第一个分组，查询分组下表单
      state.groupId = state.treeData[0]?.value || "";
      formSelectTreeRef.value?.tree.setCurrentKey(state.groupId);
      await getFormPageList();
    });

    const items = [
      {
        type: "expand",
        width: "80px",
      },
      {
        label: "表单名称",
        prop: "workflowPageName",
      },
      {
        label: "表单标识",
        prop: "workflowPageCode",
      },
      {
        label: "创建时间",
        prop: "createdAt",
        width: "180px",
      },
      {
        label: "表单类别",
        prop: "workflowPageType",
      },
    ];

    function goDetail(formId) {
      const { origin, pathname } = location;
      const PATH = "card.html";
      window.open(
        origin +
          pathname +
          PATH +
          "?page=" +
          PROCESS_CARD_LIST.FLOW_FORM +
          "&" +
          `formId=${formId}`,
        "_blank",
        "",
      );
    }

    const renderFormSelectList = () => (
      <div class="form-select-list">
        <kui-table items={items} data={formPageList.value}>
          {{
            workflowPageType: ({ row }) => <span>{FORM_TYPE[row.workflowPageType]}</span>,
            expand: ({ row }) => (
              <kui-table data={row.deployInfo} size="small" width="400px">
                <kui-table-column width="80px">
                  {{
                    default: (rowInner) => (
                      <kui-radio
                        show-label={false}
                        label={row.workflowPageCode + ":" + rowInner.row.deployVersion}
                        v-model={activeFormPageId.value}
                      ></kui-radio>
                    ),
                  }}
                </kui-table-column>
                <kui-table-column label="版本号" prop="deployVersion"></kui-table-column>
                <kui-table-column label="发布时间" prop="deployAt"></kui-table-column>
                <kui-table-column label="操作" width="80px">
                  {{
                    default: (rowInner) => (
                      <kui-link
                        type="primary"
                        onClick={() =>
                          goDetail(row.workflowPageCode + ":" + rowInner.row.deployVersion)
                        }
                      >
                        查看
                      </kui-link>
                    ),
                  }}
                </kui-table-column>
              </kui-table>
            ),
          }}
        </kui-table>
        <kui-pagination
          v-model:currentPage={currentPage.value}
          total={totalNum.value}
          small={true}
          layout="prev, pager, next, total"
          onCurrentChange={getFormPageList}
        ></kui-pagination>
      </div>
    );

    return () => (
      <div class={"form-select-page"}>
        <form-select-tree
          ref={formSelectTreeRef}
          data={state.treeData}
          onUpdate:groupId={updateGroupId}
        ></form-select-tree>
        {renderFormSelectList()}
      </div>
    );
  },
});
