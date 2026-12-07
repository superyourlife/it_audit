<template>
  <Renderer />
</template>

<script lang="ts">
  import Renderer from "./views/renderer";
  export default {
    name: "App",
    components: {
      Renderer,
    },
  };
</script>
<style>
  html,
  #app {
    height: 100%;
    font-size: 14px;
  }
  body {
    height: calc(100% - 20px);
    /* height: 100%; */
  }
</style>
