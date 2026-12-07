import { defineComponent, ref } from "vue";
import InterventionDetail from "../components/intervention-detail";
import s from "./index.module.scss";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { useProcessDetail } from "/@/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail";
import { useSearchForm } from "/@/projects/admin-workflow-new/views/run-management/hooks/useSearchForm";
import { useUserStore } from "@szkingdom.koca/template/store/modules/user";
import ProcessProxyForm from "/@/projects/admin-workflow-new/views/process-management/process-proxy/ProcessProxyForm.vue";
export default defineComponent({
  name: "InterventionBase",
  components: {
    InterventionDetail,
  },
  props: {
    /**
     * 是否是管理员，管理员包含特权人修改，非管理员不包含特权人修改
     */
    isAdmin: Boolean,
  },
  setup(props) {
    const { $http, $confirm } = getCurrentInstance()?.proxy!;
    const userStore = useUserStore();
    const { gotoProcessDetail } = useProcessDetail();

    const pageRef = ref(null);
    const interventionDetailRef = ref(null);
    const drawerVisible = ref(false);

    const dialogVisible = ref(false);
    const dialogIsAdd = ref(true);
    const dialogModel = reactive({
      principal: userStore.getUserInfo.userName,
      scope: "custom",
    });

    const selectInstance = ref([]);

    const { formProp } = useSearchForm([
      "searchKey",
      "startUser",
      "todoTaskAssignee",
      "todoTaskName",
      "createTime",
      "containFutureAssignee",
    ]);

    const statusMap = {
      running: {
        text: "运行中",
        type: "primary",
      },
      pending: {
        text: "挂起",
        type: "warning",
      },
      completed: {
        text: "已完成",
        type: "success",
      },
      end: {
        text: "已终止",
        type: "info",
      },
    };

    const tableProp = reactive({
      btns: [
        {
          text: "删除",
          icon: "kui-icon-delete",
          disabled: true,
          click: () => handleDeleteProcess(),
        },
        {
          text: "新增代理",
          icon: "kui-icon-plus",
          disabled: true,
          click: handleAdd,
        },
      ],
      items: [
        {
          type: "select",
          fixed: "left",
        },
        {
          fixed: "left",
          prop: "processInstanceName",
          label: "流程实例名称",
          minWidth: 450,
        },
        {
          prop: "status",
          label: "流程状态",
          width: 100,
          renderCell: (row) => {
            const { status } = row;
            return (
              <kui-tag text={statusMap[status]?.text} type={statusMap[status]?.type}></kui-tag>
            );
          },
        },
        {
          prop: "activityName",
          label: "当前节点",
          width: 200,
        },
        {
          prop: "startUser",
          label: "申请人",
          width: 100,
        },
        {
          prop: "createTime",
          label: "申请时间",
          width: 200,
        },
        {
          fixed: "right",
          type: "button",
          width: 200,
          btnFilter: (row, btn) => {
            return !["completed", "end"].includes(row.status);
          },
          btns: [
            {
              text: "特殊干预",
              click: handleIntervene,
            },
            {
              text: "更改流程数据",
              click: handleUpdatePrcessData,
            },
          ],
        },
      ],
    });

    // 打开新增弹窗
    function handleAdd() {
      dialogVisible.value = true;
      dialogIsAdd.value = true;
      dialogModel.principal = userStore.getUserInfo.userName;
      dialogModel.assignGroup = "";
      dialogModel.startTime = null;
      dialogModel.endTime = "";
    }

    const queryUrl = computed(() =>
      props.isAdmin ? apiList.processPage : apiList.processPagePrivilege,
    );

    /**
     * 跳转到更改流程数据页面
     */
    function handleUpdatePrcessData(row) {
      const { processInstanceName, processInstanceId } = row;
      gotoProcessDetail(
        {
          title: processInstanceName,
          processInstanceId,
        },
        "UPDATE_PROCESS_DATA",
      );
    }

    /**
     * 打开流程干预抽屉
     * @param row 流程实例
     */
    function handleIntervene(row) {
      interventionDetailRef.value?.open(row);
      drawerVisible.value = true;
    }

    /**
     * 关闭流程干预抽屉
     */
    function handleClose() {
      drawerVisible.value = false;
    }

    /**
     * 查询流程实例列表
     */
    function handleQueryData() {
      pageRef.value?.queryPage();
    }

    /**
     * 流程实例列表选项改变事件
     * @param selections 表格当前已选中的行
     */
    function handleSelectionChange(selections) {
      selectInstance.value = selections.map((item) => ({
        label: item.processInstanceName,
        value: item.processInstanceId,
      }));
      tableProp.btns[0].disabled = selections.length === 0;
      tableProp.btns[1].disabled = selections.length === 0;
    }

    /**
     * 批量删除流程实例
     */
    function handleDeleteProcess() {
      $confirm("确定删除选中的流程吗？", "提示", {
        type: "warning",
      })
        .then(async (_) => {
          const params = pageRef.value?.getSelection().map((item) => item.processInstanceId);
          await $http.post(apiList.deleteProcess, params);
          handleQueryData();
        })
        .catch((_) => {});
    }

    return () => (
      <page-wrapper class={s["intervention-base"]} fixedHeight contentFullHeight>
        <kui-page
          v-show={!drawerVisible.value}
          ref={pageRef}
          query-url={queryUrl.value}
          form-prop={formProp}
          table-prop={tableProp}
          remote-pagi
          onSelectionChange={handleSelectionChange}
        ></kui-page>
        <ProcessProxyForm
          v-model={dialogModel}
          v-model:dialogIsAdd={dialogIsAdd.value}
          v-model:dialogVisible={dialogVisible.value}
          proxyInstance={selectInstance.value}
          onConfirmCallback={handleQueryData}
        />
        {/* 特殊干预抽屉页面 */}
        <InterventionDetail
          ref={interventionDetailRef}
          is-admin={props.isAdmin}
          onClose={handleClose}
          onUpdate={handleQueryData}
        />
      </page-wrapper>
    );
  },
});
