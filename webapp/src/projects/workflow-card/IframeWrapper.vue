<template>
  <iframe
    ref="iframeRef"
    src="http://localhost:3100/card.html?page=PROCESS_START&processDefinitionId=bp_Nzu82_:2:7acf1d82-5eb5-11ef-b685-02426b5f6332&title=suuuu-%E6%B5%8B%E8%AF%95%E5%8F%91%E8%B5%B7%E8%8A%82%E7%82%B9%E7%9A%84%E9%80%89%E6%8B%A9%E8%8A%82%E7%82%B9%E5%92%8C%E9%80%89%E6%8B%A9%E6%89%A7%E8%A1%8C%E4%BA%BA&solutionKey=bp_Nzu82_&loginType=message"
    frameborder="0"
    width="800"
    height="600"
    @load="handleIframeLoad"
  ></iframe>
</template>
<script lang="ts" setup name="UserInfoManager">
  import { ref, watch } from "vue";
  import { getJWT } from "@szkingdom.koca/template/utils";
  const iframeRef = ref(null);
  const loadStatus = ref(0);
  watch(loadStatus, (newVal) => {
    if (newVal === 2) {
      iframeRef.value?.contentWindow.postMessage(
        {
          topic: "INIT_INFO",
          body: {
            token: getJWT(),
          },
        },
        "*",
      );
      iframeRef.value?.contentWindow.postMessage(
        {
          topic: "FORM_DATA",
          body: {
            formData: {
              name: "张三",
              org: "部门1",
            },
          },
        },
        "*",
      );
      loadStatus.value = 0;
    }
  });

  function handleIframeLoad() {
    loadStatus.value++;
  }

  window.addEventListener("message", (event: MessageEvent) => {
    const { topic, body } = event.data;
    if (topic === "READY") {
      loadStatus.value++;
    }
    if (topic === "EXPIRATION") {
      const { token } = body;
      if (token === getJWT()) {
        // token 过期
        // 重新登录
      } else {
        // token 未过期
        // 刷新 token
        refresh();
      }
    }
  });

  function refresh() {
    iframeRef.value?.contentWindow.postMessage(
      {
        topic: "REFRESH",
        body: {
          token: getJWT(),
        },
      },
      "*",
    );
  }
</script>
<style lang="scss"></style>
