/**
 * @ Author: Jing Xu
 * @ Create Time: 2022-11-01 14:21:10
 * @ Description:
 */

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
      methods: {
        api: {
          name: "api",
          runtime: "$LC_CTX.methods",
          npm: { package: "@/utils/api", destructuring: false, exportName: "Api" },
          label: "全局api对象",
          value: "",
          props: [{ paramType: "string", paramName: "value", paramValue: "" }],
        },
      },
      frameSettings: {},
      state: {
        userInfo: {
          runtime: "$LC_CTX.state",
          npm: { package: "@/store/user", destructuring: false, exportName: "userInfo" },
          label: "用户信息",
          type: "Object",
          value: { name: { label: "姓名", type: "string", value: "张三" } },
        },
      },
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
