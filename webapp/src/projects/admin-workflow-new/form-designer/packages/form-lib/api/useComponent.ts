import { getCurrentInstance } from "vue";
import apiList from "../../../url.config";
export const useComponentApi = () => {
  const { $http, $message } = getCurrentInstance()?.proxy!;
  /**
   * 查询页面元数据
   * @param id 页面id
   * @returns
   */
  async function queryPageMeta(id: number): Promise<{ data: any }> {
    try {
      const { data } = await $http.get(apiList.sectionMeta, { id });
      const sectionMeta = JSON.parse(data.sectionMeta);
      const rootState = collectFormCompProp(sectionMeta);
      const pageMeta = {
        componentName: "kui-b-page",
        id: "-1",
        label: "页面",
        state: {
          form: {
            id: "-2",
            value: rootState,
            type: "object",
            defaultValue: {},
          },
        },
        env: "vue3",
        children: [
          {
            componentName: "KuiWfFormWrapper",
            id: "-3",
            label: "自定义表单",

            props: {
              headerVisible: "true",
              labelWidth: 120,
              padding: "24 40 24 40",
              model: {
                type: "jsExpression",
                value: "$page.state.form",
                $isBind$: true,
                mock: "",
              },
            },
            children: [JSON.parse(data.sectionMeta)],
          },
        ],
      };
      return {
        data: {
          pageMeta,
        },
      };
    } catch (e) {
      return {
        data: {
          pageMeta: "",
        },
      };
    }
  }

  /**
   * 保存页面元数据
   */
  async function savePageMeta(id: number, meta: any) {
    const sectionMeta = getSectionMeta(meta);
    if (!sectionMeta) {
      $message.error("请添加区块组件");
      return;
    }
    const params = {
      id: Number(id),
      sectionMeta: JSON.stringify(sectionMeta),
    };
    await $http.post(apiList.updateSection, params);
    $message.success("保存成功");
  }

  function getSectionMeta(meta) {
    while (meta && meta.componentName !== "KuiWfSectionContainer") {
      meta = meta.children?.[0];
    }
    return meta;
  }

  function collectFormCompProp(meta, form = {}) {
    meta.children.forEach((child) => {
      if (child.props.prop) {
        form[child.props.prop] = {
          id: generateId(),
          type: "string",
          value: "",
        };
      }
      if (child.children) {
        collectFormCompProp(child, form);
      }
    });
    return form;
  }

  function generateId() {
    return Math.random().toString().slice(2);
  }

  return {
    queryPageMeta,
    savePageMeta,
  };
};
