<template>
  <div class="process-designer-footer">
    <div class="process-designer-right">

    </div>
  </div>
</template>

<style lang="scss" scoped>
.process-designer-footer{
    position: absolute;
    z-index: 3;
    bottom: 0;
    left: 0;
    right: 0;
    height: 24px;
  .process-designer-right {
    position: absolute;
    right: 8px;
    top: 0;
    display: flex;
    align-items: center;
    height: 24px;
    border-radius: 4px 0 0 0;
    transition: right .3s ease-out;
  }
}
</style>