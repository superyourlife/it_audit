<!-- 
  旧流程图兼容组件
 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-card class="box-card" :header="query.metatitle">
      <kui-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <kui-tab-pane label="流程表单" name="form">
          <iframe
            v-if="processFormData.formType === 1"
            id="process_compa_old"
            title="process_compa_old"
            :style="{ border: 'none' }"
            sandbox="allow-forms allow-same-origin allow-scripts allow-top-navigation allow-downloads"
            :height="contentHeight - 111"
            width="100%"
            scrolling="no"
            :src="processFormData.formMetaInfo"
          ></iframe>
          <kui-alert
            v-else
            title="暂不支持非URL类型的表单!"
            type="info"
            effect="dark"
            :closable="false"
          />
        </kui-tab-pane>
        <kui-tab-pane label="流程图" name="process">
          <div id="imageParent" :style="{ height: contentHeight - 111 }"></div
        ></kui-tab-pane>
      </kui-tabs>
    </kui-card>
  </page-wrapper>
</template>

<script lang="ts" setup name="ProcessCompaOld">
  import { getCurrentInstance, onMounted, ref } from "vue";
  import { useRouter } from "vue-router";
  import { usePageContext } from "@szkingdom.koca/template/hooks";
  import ProcessImage from "../../../../../public/wfapp/ProcessImage";
  import ApiList from "/@/projects/admin-workflow-new/url.config";

  const { proxy } = getCurrentInstance()!;
  const { contentHeight } = usePageContext();
  const { currentRoute } = useRouter();
  const { query } = currentRoute.value;

  const activeName = ref("form");
  const processFormData = ref({});
  const processImgData = ref([]);

  // 表单 目前只处理url表单
  const getFormDetail = async () => {
    let res = {};
    // 发起流程 草稿箱
    if (query.type === "Launch" || query.type === "Draft") {
      res = await (proxy as any)?.$http.get(ApiList.processFormDetail, {
        processDefinitionId: query.processDefinitionId,
      });
    }
    // 我的待办
    if (query.type === "Backlog") {
      res = await (proxy as any)?.$http.get(ApiList.taskFormDetail, {
        taskId: query.id,
      });
    }
    // 我的已办 我的发起 抄送
    if (
      query.type === "HaveDone" ||
      query.type === "MyApplyList" ||
      query.type === "MyDuplicate" ||
      query.type === "Monitoring"
    ) {
      res = await (proxy as any)?.$http.get(ApiList.processInstanceDetail, {
        processInstanceId: query.processInstanceId,
      });
    }
    if (res.code === "0") {
      processFormData.value = res.data ? res.data : {};
    }
  };

  // 流程图数据
  const getProcessImgData = async () => {
    let res = {};
    // 发起流程 草稿箱
    if (query.type === "Launch" || query.type === "Draft") {
      res = await (proxy as any)?.$http.get(ApiList.processDefinition, {
        processDefinitionId: query.processDefinitionId,
      });
    }
    // 我的待办 我的已办 我的发起 抄送
    if (
      query.type === "Backlog" ||
      query.type === "HaveDone" ||
      query.type === "MyApplyList" ||
      query.type === "MyDuplicate" ||
      query.type === "Monitoring"
    ) {
      res = await (proxy as any)?.$http.get(ApiList.getTaskGraphData, {
        processInstanceId: query.processInstanceId,
      });
    }

    if (res.code === "0") {
      processImgData.value = res.data ? res.data : {};
      new ProcessImage("imageParent", "processImage", res.data).generateImage();
    }
  };

  onMounted(() => {
    getFormDetail();
    getProcessImgData();

    // emitter.on("workflow:update-backlog", queryPage);
    // 挂载刷新方法到window，用于提供子窗口保存数据是刷新父窗口list数据
    // window["__refreshPageList_backlog"] = () => {
    //   queryPage();
    // };
  });

  // onBeforeUnmount(() => {
  //   emitter.off("workflow:update-backlog", queryPage);
  // });
</script>
<style lang="scss" scoped></style>
