import { getCurrentInstance, ref } from "vue";
export const useApi = () => {
  const { $http } = getCurrentInstance()!.proxy!;
  const editor = ref(null);

  async function getSystemList() {
    const { data } = await $http!.post("attrs.systemList", { status: "ENABLE" });
    return data;
  }

  async function getServiceList(systemCode) {
    const { data } = await $http!.post("attrs.serviceList", { systemCode, status: "ENABLE" });
    return data;
  }
  
  async function getApiList(node) {
    const { data } = await $http!.post("attrs.apiList", {
      systemCode: node.systemCode,
      serviceId: node.id,
      status: "ENABLE",
    });
    return data;
  }

  async function queryApiDetail(codePath) {
    const { data } = await $http!.post("attrs.apiDetail", { codePath });
    return data;
  }

  async function lazyLoad(node, resolve) {
    const { level, data } = node;
    let res: any = null;
    let out: any = null;
    switch (level) {
      case 0:
        res = await getSystemList();
        out = res.map((item) => {
          return {
            ...item,
            label: item.systemName,
            value: item.systemCode,
          };
        });
        break;
      case 1:
        res = await getServiceList(data.systemCode);
        out = res.map((item) => {
          return {
            ...item,
            label: item.serviceName,
            value: item.serviceCode,
          };
        });
        break;
      case 2:
        res = await getApiList(data);
        out = res.map((item) => {
          return {
            ...item,
            label: item.apiName,
            value: item.apiCode,
            leaf: true,
          };
        });
        apiCache = out;
        break;
    }
    resolve(out);
  }

  const apiChange = async (val) => {
    const data = await queryApiDetail(`/-1/${val.join("/")}`);
    let paramTree: any = [];
    if (data.apiType == "JDBC") {
      paramTree = paramTree2JSON(data.apiJdbc.reqList);
    } else if (data.apiType == "REST") {
      paramTree = paramTree2JSON(data.apiRest.reqBodyParamList, data.apiRest.apiReqRootType);
    }
    return {
      paramTree,
      apiType: data.apiType,
    };
  };

  const paramTree2JSON = (paramTree, dataType = "OBJECT") => {
    if (dataType === "OBJECT") {
      return paramTree.reduce((acc, cur) => {
        acc[cur.paramCode] = getDefaultValue(cur);
        return acc;
      }, {});
    } else if (dataType === "ARRAY") {
      return paramTree.map((item) => {
        return getDefaultValue(item);
      });
    }
  };

  const getDefaultValue = (param) => {
    switch (param.dataType) {
      case "BOOLEAN":
        return false;
      case "OBJECT":
      case "ARRAY":
        return paramTree2JSON(param.children, param.dataType);
      default:
        return "";
    }
  };

  return {
    lazyLoad,
    apiChange,
    editor,
  };
};
