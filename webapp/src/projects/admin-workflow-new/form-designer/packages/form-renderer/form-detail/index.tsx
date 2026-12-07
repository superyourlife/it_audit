import { defineComponent, ref, watch, getCurrentInstance, computed } from "vue";
import Renderer from "../renderer";
import "./index.scss";
import ApiList from "../../../url.config";
import { adjustSchema, setState, processNTree } from "../../form-designer/extend";
import RenderURL from "../../renderer/render-url/index";
import { merge } from "lodash-es";
export default defineComponent({
  name: "FormDetail",
  component: { Renderer },
  emits: ["update-process-btns", "form-mounted"],
  props: {
    formId: String,
    formDatas: null,
    globalContent: {
      type: Object,
      default: () => {},
    },
    formReadOnly: {
      type: Boolean,
      default: true,
    },
    height: {
      type: String,
      default: "100%",
    },
    formInfo: {
      type: Object,
      default: () => {},
    },
    processInfo: {
      type: Object,
      default: null,
    },
    isMobile: {
      type: Boolean,
      default: false,
    },
    headerVisible: {
      type: Boolean,
      default: true,
    },
    ignoreFormPermissions: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { emit, expose }) {
    const { $http } = getCurrentInstance()?.proxy!;
    const schema = ref(null);
    const rendererRef = ref(null);
    const loading = ref(true);
    const hasForm = ref(true);

    const isIframe = ref(false);
    const iframeUrl = ref("");

    const shouldHideProcessBtns = computed(() => {
      return !String(iframeUrl.value || "").includes("/warning-notice/workflow/form");
    });

    const extraState = computed(() => {
      return {
        __PROCESS_INFO__: props.processInfo,
      };
    });

    const formPermissions = computed(() => {
      if (props.ignoreFormPermissions) return [];
      let res: any[] = [];
      try {
        res = JSON.parse(props.formInfo?.activityConfig?.formPermissions);
      } catch (error) {}
      return res;
    });

    watch(
      () => props.formId,
      async () => {
        await queryPageMetaData();
        emit("form-mounted");
      },
      {
        immediate: true,
      },
    );

    watch(isIframe, (val) => {
      if (val && shouldHideProcessBtns.value) {
        emit("update-process-btns");
      }
    });

    async function queryPageMetaData() {
      loading.value = true;
      hasForm.value = true;
      const [code, version] =
        ((props.formId || props.formInfo?.formId)?.split(":") as string[]) ?? [];
      if (!code || !version) {
        hasForm.value = false;
        return;
      }
      const { data } = await $http.get(ApiList.pageMetaData, { code, version });
      const { workflowPageType, workflowPageMeta } = data ?? {};
      if (workflowPageType === "URL") {
        iframeUrl.value = workflowPageMeta;
        isIframe.value = true;
      } else if (workflowPageType === "FROM") {
        try {
          let pageMetaData = adjustSchema(JSON.parse(data.workflowPageMeta), formPermissions.value);
          if (props.formReadOnly) {
            pageMetaData = processNTree(pageMetaData, (node) => {
              node.props.preview = true;
              // node.props.disabled = true;
              return node;
            });
          }
          if (props.formDatas) {
            pageMetaData.state = merge(pageMetaData.state, setState({ form: props.formDatas }));
          }
          schema.value = pageMetaData;
        } catch (error) {
          console.log(error);
        }
      }
      loading.value = false;
    }

    async function getData(needValidate = true, flat = false) {
      if (isIframe.value) {
        return props.formDatas ?? {};
      }
      const formData = await rendererRef.value?.getData(needValidate, flat);
      return formData ?? {};
    }

    function updateFormData(data) {
      rendererRef.value?.updateFormData(data);
    }

    async function beforeSubmit(context) {
      return await rendererRef.value?.beforeSubmit(context);
    }

    async function afterSubmit(context) {
      return await rendererRef.value?.afterSubmit(context);
    }

    expose({
      getData,
      updateFormData,
      beforeSubmit,
      afterSubmit,
    });

    return () => (
      <div
        v-show={hasForm.value}
        class={"form-detail"}
        v-loading={loading.value}
        style={{ height: props.height }}
      >
        {isIframe.value ? (
          <RenderURL
            url={iframeUrl.value}
            activityId={props.formInfo?.activityId}
            formInfo={props.formInfo}
            formDatas={props.formDatas}
            processInfo={props.processInfo}
          />
        ) : schema.value ? (
          <Renderer
            ref={rendererRef}
            schema={schema.value}
            extraGlobalContent={props.globalContent}
            extraState={extraState.value}
            isMobile={props.isMobile}
            headerVisible={props.headerVisible}
          />
        ) : loading.value ? (
          <div v-loading={true}></div>
        ) : (
          <span>未配置表单</span>
        )}
      </div>
    );
  },
});
