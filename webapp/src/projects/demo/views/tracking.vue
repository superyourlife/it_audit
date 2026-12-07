<template>
  <page-wrapper fixedHeight contentBackground title="埋点功能使用说明">
    <div style="margin: 30px">
      <p>isTracking配置为1,则启用埋点功能,所有的埋点功能才会生效</p>
    </div>

    <div style="margin: 30px">
      当前埋点功能:
      <kui-tag :type="`${isTracking ? 'success' : 'error'}`">{{
        isTracking ? "已启用" : "禁用"
      }}</kui-tag>
    </div>
    <div v-if="isTracking">
      <div style="margin: 30px">
        <p>测试自动上报:</p>
        <kui-button> 测试1 </kui-button>
        <kui-button> 测试2</kui-button>
        <kui-button> 测试3 </kui-button>
        <kui-button> 测试4 </kui-button>
        <kui-button> 测试5 </kui-button>
        <kui-button> 新增 </kui-button>
      </div>
      <div style="margin: 30px">
        <p>通过绑定 v-track-click 指令上报:</p>
        <kui-button v-track-click="{ eventName: 'click', eventLable: '指令上报' }">
          指令上报
        </kui-button>
      </div>
      <div style="margin: 30px">
        <p>通过调用全局方法$kuiTrack(params)手动上报:</p>
        <kui-button @click="trackClick">手动上报</kui-button>
      </div>
      <div style="margin: 30px">
        <p>配置isUnify=true收集所有埋点数据,一次性统一上报,使用全局方法$kuiUnifyTrack():</p>
        <kui-button @click="submitAll">合并上报</kui-button>
      </div>
      <div style="margin: 30px">
        <p>测试--查看所有上报数据,获取上报数据会有1~2分钟延迟:</p>
        <kui-button @click="getTrackData">获取数据</kui-button>
      </div>
    </div>
  </page-wrapper>
</template>

<script lang="ts">
  import { computed, defineComponent, getCurrentInstance } from "vue";
  export default defineComponent({
    name: "Tracking",
    setup() {
      const getIsTracking = sessionStorage.getItem("app");
      const isTracking = computed(() => {
        if (getIsTracking && JSON.parse(getIsTracking)?.frontProfiles?.isTracking === "1") {
          return true;
        }
        return false;
      });
      const context = getCurrentInstance()?.appContext.config.globalProperties;
      const trackClick = () => {
        context?.$kuiTrack({ eventName: "click" });
      };
      const getTrackData = () => {
        context?.$http
          .post("admin/front/data-collect/query", {})
          .then((res) => {
            console.log(res.data);
          })
          .catch(() => {});
      };
      const submitAll = () => {
        context?.$kuiUnifyTrack();
      };

      return {
        isTracking,
        trackClick,
        getTrackData,
        submitAll,
      };
    },
  });
</script>
