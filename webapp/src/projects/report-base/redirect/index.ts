export interface IRedirectOptions {
  // 参数配置
  params?: {
    name: string;
    val: string;
    type: "value" | "ref";
  }[];
  // 参数取值对象
  target?: Record<string, any>;
  // 自定义后续过程
  custom?: boolean;
}

export type IRedirectUrlFn = (id: string, type: string, options: IRedirectOptions) => string;
export type IRedirectStrategy = Record<string, IRedirectUrlFn>;

// 运行时获取跳转逻辑
export function useRedirect() {
  // 运行态从固定文件中收集不同类型的跳转规则
  const redirectStrategy: IRedirectStrategy = Object.values(
    import.meta.glob("/src/projects/*/report-extend.(tsx|ts)", { eager: true }),
  ).reduce((m: any, module: any) => {
    Object.assign(m, module.redirectStrategy || {});
    return m;
  }, {}) as any;

  const processParams = (
    baseUrl: string,
    params: IRedirectOptions["params"],
    target: Record<string, any>,
  ) => {
    const queryParams = new URLSearchParams();

    if (params && params.length > 0) {
      params.forEach((param) => {
        if (param.type === "value") {
          queryParams.append(param.name, param.val);
        } else if (param.type === "ref" && target && target[param.val] !== undefined) {
          queryParams.append(param.name, String(target[param.val]));
        }
      });
    }

    const queryString = queryParams.toString();
    if (queryString) {
      if (baseUrl.includes("?")) {
        baseUrl += `&${queryString}`;
      } else {
        baseUrl += `?${queryString}`;
      }
    }

    return baseUrl;
  };

  const createRedirectUrl = (id, type, options: IRedirectOptions = {}) => {
    if (!(type in redirectStrategy)) {
      console.error(`未注册类型为 ${type} 的重定向函数`);
      return;
    }
    // 完全自定义跳转
    if (options.custom) {
      return redirectStrategy[type](id, type, options);
    }
    // 处理变量，拼接url
    const url = redirectStrategy[type](id, type, options);
    const { params = [], target = {} } = options;

    const finalUrl = processParams(url, params, target);
    // 运行时在iframe中，渲染态打开新tab，避免对当前设计状态有影响
    if (window.parent !== window) {
      window.parent.postMessage({
        type: "redirect-url",
        data: finalUrl,
      });
    } else {
      window.open(`/#${finalUrl}`, "_blank");
    }
    return "";
  };

  return {
    processParams,
    createRedirectUrl,
  };
}

export interface IRedirectData {
  label: string;
  value: string;
  children?: IRedirectData[];
  isLeaf?: boolean;
}

// 设计态获取跳转可选数据
export function useRedirectConfig(http, t, rootFilter) {
  const redirectTreeDataPromise = Object.values(
    import.meta.glob("/src/projects/*/report-extend.(tsx|ts)", { eager: true }),
  ).reduce((m: any, module: any) => {
    if (typeof module.redirectData === "function") {
      m.push(module.redirectData(http, t));
    }
    return m;
  }, []) as any;

  const redirectParamsObj = Object.values(
    import.meta.glob("/src/projects/*/report-extend.(tsx|ts)", { eager: true }),
  ).reduce((m: any, module: any) => {
    Object.assign(m, module.redirectParams || {});
    return m;
  }, {}) as any;

  const loadData = async () => {
    // 等待所有promise完成
    const redirectTreeData = await Promise.all(redirectTreeDataPromise);
    return rootFilter(redirectTreeData.flat());
  };

  async function load(node, resolve) {
    // 根节点
    if (node.level === 0) {
      // 不延时无法展示下拉选项
      await new Promise((r) => setTimeout(r, 400));
      resolve(await loadData());
    } else {
      const loadFn = node.data.load;
      if (!loadFn) {
        resolve(node.data.children || []);
        return;
      }
      const data = await loadFn(node.data);
      resolve(data);
    }
  }

  async function getRedirectParams(value) {
    if (!value) return [];
    const [type, id] = value.split("_");
    const fn = redirectParamsObj[type];
    if (!fn) {
      return [];
    }
    return fn(id, type, http);
  }

  return {
    load,
    loadData,
    getRedirectParams,
  };
}
