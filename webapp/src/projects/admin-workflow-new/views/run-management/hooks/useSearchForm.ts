import { getCurrentInstance } from "vue";
import { pick } from "lodash-es";
import apiList from "/@/projects/admin-workflow-new/url.config";

const ProcessStatusOptions = [
  {
    label: "完成",
    value: "completed",
  },
  {
    label: "运行中",
    value: "running",
  },
  {
    label: "终止",
    value: "end",
  },
];

export const useSearchForm = (propList: string[]) => {
  const { $http } = getCurrentInstance()?.proxy!;

  const formProp = reactive({
    resetNum: 1,
    model: {},
    defaultSearch: "searchKey",
    items: [],
    btns: [
      {
        key: "reset",
        type: "default",
        text: "重置",
        icon: null,
      },
      {
        key: "collapsed",
        type: "default",
        text: "更多搜索",
      },
    ],
  });

  const model = {
    searchKey: "",
    startUser: "",
    todoTaskAssignee: "",
    todoTaskName: "",
    createTime: [],
    name: "",
    startTime: [],
    endTime: [],
    containFutureAssignee: false,
  };

  const items = [
    {
      prop: "searchKey",
      label: "关键字",
      moldProps: {
        clearable: true,
        placeholder: "请输入流程编号、流程名称",
      },
    },
    {
      mold: "select",
      prop: "startUser",
      label: "申请人",
      moldProps: {
        options: [],
        filterable: true,
        remote: true,
        labelKey: "userName",
        valueKey: "userId",
        remoteMethod: (val) => handleQueryUser(val, "startUser"),
      },
      clearable: true,
    },
    {
      mold: "select",
      label: "流程状态",
      prop: "runStatus",
      clearable: true,
      moldProps: {
        options: ProcessStatusOptions,
      },
    },
    {
      prop: "todoTaskAssignee",
      label: "处理人",
      mold: "select",
      moldProps: {
        options: [],
        filterable: true,
        remote: true,
        labelKey: "userName",
        valueKey: "userId",
        remoteMethod: (val) => handleQueryUser(val, "todoTaskAssignee"),
      },
      clearable: true,
    },
    {
      prop: "containFutureAssignee",
      label: "是否包含后续节点的处理人是该用户的实例",
      labelWidth: 300,
      mold: "checkbox",
      tips: "仅当流程设计中完成人为指定人员且流程走向确定时，未来节点完成人查询才准确",
    },
    {
      prop: "todoTaskName",
      label: "当前节点",
    },
    {
      prop: "name",
      label: "节点名称",
      moldProps: {
        clearable: true,
      },
    },
    {
      mold: "date",
      prop: "createTime",
      label: "创建时间",
      width: 480,
      moldProps: {
        valueFormat: "YYYY-MM-DD HH:mm:ss",
        type: "datetimerange",
        clearable: true,
      },
    },
    {
      mold: "date",
      label: "接收时间",
      prop: "startTime",
      width: 480,
      moldProps: {
        clearable: true,
        type: "datetimerange",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
      },
    },
    {
      mold: "date",
      label: "结束时间",
      prop: "endTime",
      width: 480,
      moldProps: {
        clearable: true,
        type: "datetimerange",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
      },
    },
  ];

  formProp.model = pick(model, propList);
  formProp.items = items.filter((item) => propList.includes(item.prop));

  async function handleQueryUser(val, prop) {
    const params = { pageNum: 1, pageSize: 0, groupType: "u", name: val };
    const { data } = await $http.post(apiList.groupsPage, params);
    const index = formProp.items.findIndex((item) => item.prop === prop);
    if (index !== -1) {
      formProp.items[index].moldProps.options = data;
    }
  }

  return {
    formProp,
  };
};
