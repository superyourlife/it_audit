import { getCurrentInstance } from "vue";
import { ValidStatusType } from "../constants/index";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { useHandleDesign } from "./useHandleDesign";
import { useProcessConfigApis } from "/@/projects/admin-workflow-new/apis/processConfig";

export const useProcessVersion = ({ queryProcessProject }) => {
  const { $http, $confirm, $message } = getCurrentInstance()?.proxy!;

  useProcessConfigApis();

  const { handleDesign } = useHandleDesign();

  // const validStatus:ValidStatusType

  const processInsMap = new Map();

  const tableLoadingMap = ref(new Map());

  const tableItems = [
    {
      prop: "version",
      label: "版本号",
    },
    {
      prop: "createTime",
      label: "发布时间",
    },
    {
      type: "button",
      width: "230px",
      btns: [
        {
          text: "重设计",
          click: (row) => handleDesign(row),
        },
        {
          text: "查看",
          click: (row) => handleDesign(row, true),
        },
        {
          text: "设为主版本",
          click: handleSetMainVersion,
        },
        {
          text: "导出为bpmn",
          click: (row) => handleExport(row, "bpmn", row.processDefinitionId),
        },
        {
          text: "导出为json",
          click: (row) => handleExport(row, "json", row.processDefinitionId),
        },
        {
          text: "删除",
          click: handleDelete,
        },
      ],
    },
  ];

  async function handleExpand(process, expanded) {
    if (!expanded || processInsMap.has(process.solutionKey)) return;
    tableLoadingMap.value.set(process.solutionKey, true);
    const data = await queryProcessIns(process);
    processInsMap.set(
      process.solutionKey,
      data.map((item) => ({
        ...item,
        status: process.status,
        draftCreateTime: process.createTime,
      })),
    );
    tableLoadingMap.value.set(process.solutionKey, false);
  }

  async function refreshProcessIns(process) {
    tableLoadingMap.value.set(process.solutionKey, true);
    const data = await queryProcessIns(process);
    processInsMap.set(
      process.solutionKey,
      data.map((item) => ({ ...item, draftCreateTime: process.createTime })),
    );
    tableLoadingMap.value.set(process.solutionKey, false);
  }

  async function queryProcessIns(process) {
    const { data } = await $http.post(apiList.getProcessIns, {
      solutionKey: process.solutionKey,
      pageNum: 1,
      pageSize: 0,
    });
    const _data = data.map((item) => ({ ...item, solutionId: process.solutionId }));
    return _data;
  }


  function handleSetMainVersion(row) {
    $confirm(`确定将此版本【${row.version}】设为主版本吗？`, "提示", {
      type: "warning",
    })
      .then(async (_) => {
        await $http.post(apiList.setValidStatus, {
          processDefinitionId: row.processDefinitionId,
          validStatus: ValidStatusType.valid,
        });
        $message.success("设置成功");
        queryProcessProject();
      })
      .catch(() => {});
  }

  // 导出
  async function handleExport(row, exportFileType = "bpmn", processDefinitionId = null) {
    if (!row.solutionId && !processDefinitionId) {
      $message.warning("流程未设计完成");
      return;
    }
    let url = apiList.exportSolution;
    const params = {
      solutionId: row.solutionId,
      solutionName: row.solutionName,
      exportFileType,
    };
    if (processDefinitionId) {
      params.processDefinitionId = processDefinitionId;
      delete params.solutionId;
    }
    const { data } = await $http.get(url, params, {
      downloadFile: true,
    });
    const msg = data.size === 0 ? "流程图没有数据！" : "导出成功";
    const type = data.size === 0 ? "warning" : "success";
    $message[type](msg);
  }

  function handleDelete(row) {
    $confirm("确定删除此版本吗？", "提示", {
      type: "warning",
    })
      .then(async (_) => {
        await $http.post(apiList.deleteSolutionInst, {
          processDefinitionId: row.processDefinitionId,
        });
        await refreshProcessIns(row);
        $message.success("删除成功");
      })
      .catch(() => {});
  }

  return {
    tableItems,
    processInsMap,
    handleExpand,
    handleExport,
    tableLoadingMap,
    refreshProcessIns,
  };
};
