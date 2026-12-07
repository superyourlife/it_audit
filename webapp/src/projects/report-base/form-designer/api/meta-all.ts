export default {
  code: "0",
  msg: "请求处理成功",
  detail: "",
  head: {},
  data: {
    id: 1,
    appId: 1,
    frontType: "WEB",
    configMeta: {
      setterConfig: { contractRoute: { prefix: "/pages", suffix: "/index" } },
      templateSettings: {},
      frameSettings: {},
      lifeCycles: {
        onCreated: {
          runtime: "function",
          npm: { package: "vue", destructuring: true, exportName: "onCreated" },
          label: "创建完成",
        },
        onMounted: {
          runtime: "function",
          npm: { package: "vue", destructuring: true, exportName: "onMounted" },
          label: "页面加载完成",
        },
        onUpdated: {
          runtime: "function",
          npm: { package: "vue", destructuring: true, exportName: "onUpdated" },
          label: "更新后",
        },
      },
    },
    configValue: {},
    funcVarMeta: {},
    createdBy: "admin",
    updatedBy: "admin",
    createdAt: "2022-10-21 14:27:48",
    updatedAt: "2022-10-21 14:27:48",
  },
};
