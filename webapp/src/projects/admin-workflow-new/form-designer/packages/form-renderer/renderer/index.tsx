import {
  Assets,
  editor,
  Renderer,
  transGlobal,
  MobileH5Renderer,
} from "@szkingdom.koca/lowcode-engine";
import { merge } from "lodash-es";
import { computed, defineComponent, ref } from "vue";

import {
  adjustSchema,
  setState,
  flatFormData,
  rebuildForm,
} from "../../form-designer/extend";
import components from "../../form-lib/components";
import {
  extendComponentsMap,
  extendMobileComponentsMap,
} from "@/projects/admin-workflow-new/form-extends";
import { IWorkflowNodeSetting } from "../../form-lib/types";
import { useGlobalContent } from "../../form-lib/global-contents";
import { useAPI } from "../../form-lib/api";
import { transSchemaToMobileH5 } from "../../form-designer/extend/transfer";
const combineComponents = { ...extendMobileComponentsMap, ...extendComponentsMap, ...components };
export default defineComponent({
  name: "Renderer",
  components: {
    MobileH5Renderer,
  },
  props: {
    schema: {
      type: Object,
      default: null,
    },
    extraGlobalContent: {
      type: Object,
      default: () => ({}),
    },
    extraState: {
      type: Object,
      default: () => ({}),
    },
    isMobile: {
      type: Boolean,
      default: false,
    },
    headerVisible: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { expose }) {
    const { $http, $message } = getCurrentInstance()?.proxy!;
    const api = useAPI();
    const globalContent = useGlobalContent();
    const global = ref<any>(null);
    const schema = ref<any>(null);
    let ctx: any = null;

    editor.set("assets", Assets);
    editor.set("business", {
      ...(editor.get("business") || {}),
      api,
    });

    const renderSchema = computed(() => {
      return schema.value || props.schema || null;
    });

    const getValidFormRefs = () => {
      // 收集所有可以校验的表单进行校验
      const refList: any[] = [];
      const dfs = (node: any) => {
        if (ctx.$Refs?.[node.ref]?.validate || ctx.$Refs?.[node.id]?.validate) {
          refList.push(ctx.$Refs[node.ref] || ctx.$Refs[node.id]);
        }
        if (Array.isArray(node.children)) {
          node.children.forEach((subNode) => dfs(subNode));
        }
      };
      dfs(ctx.__schema);
      return refList;
    };

    const getCtx = (context) => {
      ctx = context;
    };

    const resetFields = async () => {
      const refList = getValidFormRefs();
      await Promise.allSettled(refList.map((ref) => ref.resetFields()));
    };

    const getData = async (needValidate = true, flat = false): Promise<Record<string, any>> => {
      const formData = JSON.parse(JSON.stringify(ctx.state.form));
      if (needValidate) {
        const refList = getValidFormRefs();
        try {
          await Promise.all(refList.map((ref) => ref.validate()));
        } catch (error) {
          $message.warning("校验失败");
          throw error;
        }
      }
      if (flat) {
        return flatFormData(formData);
      }
      return formData;
    };

    const requestSchema = async (
      pageCode: string,
      version: string,
      permissionList: IWorkflowNodeSetting[] = [],
    ) => {
      const { data } = await api.queryPageInstanceMeta(pageCode, version);
      const { pageMeta = {}, globalVarList = [] } = (data || {}) as any;
      global.value = transGlobal(globalVarList);
      schema.value = adjustSchema(pageMeta, permissionList);
    };

    function updateFormData(state: Record<string, any> = {}, flat = false) {
      const _schema = schema.value || props.schema;
      let _state = state;
      if (flat) {
        _state = rebuildForm(state, _schema);
      }
      if (state) {
        _schema.state = merge(_schema.state, setState({ form: _state }));
      }
      schema.value = JSON.parse(JSON.stringify(_schema));
    }

    async function beforeSubmit(context: Record<string, any>) {
      return await ctx.$Refs.formWrapperRef.beforeSubmit?.(context);
    }

    async function afterSubmit(context: Record<string, any>) {
      return await ctx.$Refs.formWrapperRef.afterSubmit?.(context);
    }

    expose({
      getData,
      updateFormData,
      requestSchema,
      resetFields,
      beforeSubmit,
      afterSubmit,
    });

    return () => {
      const renderPCPage = () => (
        <Renderer
          schema={renderSchema.value}
          components={combineComponents}
          global-content={{
            ...globalContent,
            ...(props.extraGlobalContent || {}),
            httpClient: $http,
          }}
          global={global.value}
          registerRef={getCtx}
          state={props.extraState}
        />
      );
      const renderMobilePage = () => (
        <MobileH5Renderer
          schema={transSchemaToMobileH5(renderSchema.value, props.headerVisible)}
          components={combineComponents}
          global-content={{
            ...globalContent,
            ...(props.extraGlobalContent || {}),
            httpClient: $http,
          }}
          global={global.value}
          registerRef={getCtx}
          state={props.extraState}
        />
      );
      return renderSchema.value ? (props.isMobile ? renderMobilePage() : renderPCPage()) : null;
    };
  },
});
