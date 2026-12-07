<template>
  <page-wrapper fixedHeight contentFullHeight title="切割面板">
    <div class="split-pane">
      <kui-splitpanes v-bind="settingLR">
        <kui-pane>
          <div class="dv-a">A</div>
        </kui-pane>
        <kui-pane>
          <kui-splitpanes horizontal collapsable>
            <kui-pane>
              <div class="dv-b">B</div>
            </kui-pane>
            <kui-pane>
              <div class="dv-c">C</div>
            </kui-pane>
          </kui-splitpanes>
        </kui-pane>
      </kui-splitpanes>
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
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
    width: 70vw;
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
      line-height: 250px;
    }

    .dv-b {
      color: rgba($color: #000, $alpha: 0.8);
    }

    .dv-c {
      color: rgba($color: #ce272d, $alpha: 0.8);
    }
  }
</style>
