<!--
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-19 18:39:39
 * @LastEditors: 苏相相 suxiangxiang@szkingdom.com
 * @LastEditTime: 2024-12-10 15:47:15
 * @Description: 
 * @FilePath: /web/src/projects/workflow-card/App.vue
-->
<template>
  <component :is="page" v-bind="params" />
</template>

<script lang="ts">
  import { onBeforeMount, defineComponent, ref } from "vue";
  import { omit } from "lodash-es";
  import { PROCESS_CARD_LIST } from "../admin-workflow-new/views/run-management/const";
  import { cardComponents } from "./componentsMap";

  export default defineComponent({
    name: "App",
    components: cardComponents,
    setup() {
      const page = ref(PROCESS_CARD_LIST.PROCESS_START);
      const params = ref({});
      const tenantId = ref("");

      onBeforeMount(() => {
        const search = new URLSearchParams(window.location.search);
        const token = search.get("token");
        if (token) {
          sessionStorage.setItem("token", token);
        }
        page.value = search.get("page");
        // iframe 嵌入时初始化tenantId
        tenantId.value = search.get("tenantId");
        tenantId.value && localStorage.setItem("tenantId", tenantId.value);
        const _params = Object.fromEntries(search.entries());
        params.value = omit(_params, ["page", "tenantId", "token"]);
      });
      return {
        page,
        params,
      };
    },
  });
</script>

<style lang="scss">
  #app {
    font-family: Avenir, Helvetica, Arial, sans-serif;
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;
    /* text-align: center; */
    background-color: #edf0f6;
    color: #2c3e50;
    > div[page="FLOW_CHART"] {
      height: 100%;
    }
    .form-detail {
      width: 100%;
      height: 100%;
      display: block;
    }
  }
</style>
