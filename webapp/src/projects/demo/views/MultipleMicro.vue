<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <h2 class="p-20px">展示多个子应用</h2>
    <div class="split-pane">
      <splitpane :splitSet="settingLR">
        <template #paneL>
          <SubAppPlaceholder url="/admin-basic/views/user/UserInfoManager" />
        </template>
        <template #paneR>
          <div class="dv-b">
            <SubAppPlaceholder url="/gateway/views/manage/KongConnections" />
          </div>
        </template>
      </splitpane>
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
  import splitpane, { ContextProps } from "@szkingdom.koca/template/components/SplitPane";
  import SubAppPlaceholder from "@szkingdom.koca/template/micro/WujieSubAppPlaceholder.vue";
  import { reactive } from "vue";

  const settingLR: ContextProps = reactive({
    minPercent: 20,
    defaultPercent: 40,
    split: "vertical",
  });

</script>

<style lang="scss" scoped>
  $W: 100%;
  $H: 70vh;

  .split-pane {
    width: 100%;
    height: $H;
    text-align: center;
    font-size: 50px;
    color: #fff;
    border: 1px solid #e5e6eb;

    .dv-a,
    .dv-b,
    .dv-c {
      width: $W;
      height: $W;
      color: rgba($color: dodgerblue, $alpha: 0.8);
      line-height: $H;
    }

    .dv-b,
    .dv-c {
    }

    .dv-b {
      font-size: 14px;
      color: rgba($color: #000, $alpha: 0.8);
      line-height: 14px;
    }

    .dv-c {
      color: rgba($color: #ce272d, $alpha: 0.8);
    }
  }
</style>
