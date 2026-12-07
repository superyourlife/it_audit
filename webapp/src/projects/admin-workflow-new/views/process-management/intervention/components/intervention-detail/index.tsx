import { defineComponent, defineAsyncComponent, getCurrentInstance } from "vue";
import s from "./index.module.scss";
import apiList from "/@/projects/admin-workflow-new/url.config";
import wfDrawer from "@/projects/admin-workflow-new/components/wf-drawer";
import InterventionCard from "../intervention-card";
import { serializeParams } from "/@/projects/admin-workflow-new/utils/url";
export default defineComponent({
  name: "InterventionDetail",
  components: {
    InterventionCard,
    wfDrawer,
    FlowChart: defineAsyncComponent(
      () => import("/@/projects/admin-workflow-new/workflow-base/components/FlowChart"),
    ),
  },
  props: {
    /**
     * 是否是管理员，管理员包含特权人修改，非管理员不包含特权人修改
     */
    isAdmin: Boolean,
  },
  emits: ["close", "update"],
  setup(props, { emit, expose }) {
    const drawerRef = ref(null);
    const drawerVisible = ref(false);
    const interventionCardRef = ref(null);
    const process = ref(null);
    const flowChartUrl = ref("");

    const { $message } = getCurrentInstance()?.proxy!;

    /**
     * 抽屉打开方法
     * @param _process 流程实例
     */
    async function open(_process) {
      process.value = _process;
      flowChartUrl.value = getFlowChartUrl();
      drawerVisible.value = true;
      await nextTick();
      interventionCardRef.value?.init();
    }

    /**
     * 抽屉提交按钮回调
     */
    async function handleSubmit() {
      await interventionCardRef.value?.submit();
      emit("update");
      handleClose();
      $message.success("操作成功");
    }

    /**
     * 关闭抽屉
     */
    function handleClose() {
      interventionCardRef.value?.reset();
      drawerVisible.value = false;
      emit("close");
    }

    /**
     * 流程图组件url
     * @returns
     */
    function getFlowChartUrl() {
      const url = apiList.getTaskGraphData;
      const params = {
        processInstanceId: process.value?.processInstanceId,
      };
      return `${url}?${serializeParams(params)}`;
    }

    expose({
      open,
    });

    return () => (
      <wf-drawer
        ref={drawerRef}
        v-model={drawerVisible.value}
        title={"特殊干预"}
        class={s["intervention-detail"]}
        onClose={handleClose}
        onCancel={handleClose}
        onSubmit={handleSubmit}
      >
        <kui-splitpanes>
          <kui-pane min-size={30} max-size={40} size={35}>
            <InterventionCard
              ref={interventionCardRef}
              process={process.value}
              is-admin={props.isAdmin}
            />
          </kui-pane>
          <kui-pane>
            <div class={s.right}>
              {flowChartUrl.value && drawerVisible.value ? (
                <flow-chart show-legend url={flowChartUrl.value}></flow-chart>
              ) : null}
            </div>
          </kui-pane>
        </kui-splitpanes>
      </wf-drawer>
    );
  },
});
