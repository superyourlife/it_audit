<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    修改颜色<el-color-picker v-model="color1" @change="changeColor" />

    <div class="main-wrapper">
      <div class="main-color">
        <div class="main-color-item color-primary-9" title="click to copy color">
          <div class="main-color-item-value text-#fff">品牌色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-primary-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-primary L" + item }}</div>
        </div>
      </div>
      <div class="main-color">
        <div class="main-color-item" title="click to copy color">
          <div class="main-color-item-value">中性色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-gray-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-gray L" + item }}</div>
        </div>
      </div>
      <div class="main-color">
        <div class="main-color-item" title="click to copy color">
          <div class="main-color-item-value">环境色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-secondary-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-secondary L" + item }}</div>
        </div>
      </div>
      <div class="main-color">
        <div class="main-color-item color-error-9" title="click to copy color">
          <div class="main-color-item-value text-#fff">错误色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-error-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-error L" + item }}</div>
        </div>
      </div>
      <div class="main-color">
        <div class="main-color-item color-warning-9" title="click to copy color">
          <div class="main-color-item-value text-#fff">警告色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-warning-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-warning L" + item }}</div>
        </div>
      </div>
      <div class="main-color">
        <div class="main-color-item color-success-9" title="click to copy color">
          <div class="main-color-item-value text-#fff">成功色</div>
        </div>
        <div
          v-for="(item, index) in 14"
          :key="index + '-brand-color'"
          :class="[`main-color-item color-success-${item}`]"
          title="click to copy color"
        >
          <div :class="[`main-color-item-value`]">{{ "color-success L" + item }}</div>
        </div>
      </div>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { ref } from "vue";
  import { changeTheme } from "@szkingdom.koca/template/logics/theme";
  const color1 = ref("");
  function changeColor(value) {
    changeTheme(value);
  }
</script>

<style lang="scss" scoped>
  .main-wrapper {
    display: flex;
    justify-content: space-evenly;
    height: 100%;
    overflow-y: scroll;
    padding: 20px 0;
  }
  .main-color {
    font-size: 14px;
    font-family: Consolas, sans-serif;
    // overflow: hidden;
    display: flex;
    flex-direction: column;
    padding: 20px;
    border-radius: 4px;
    flex: 1;
    .init {
      display: inline-block;
      width: 128px;
    }
    .main-color-item {
      &:first-child {
        border-radius: 4px 4px 0 0;
        height: 70px;
      }
      &:last-child {
        border-radius: 0 0 4px 4px;
      }
      &:nth-child(n + 10) {
        .main-color-item-value {
          color: #fff;
        }
      }
      // flex: 1;
      padding: 0 12px;
      line-height: 28px;
      height: 50px;
      cursor: pointer;
      text-align: center;
      transition: all 0.5s;
      &:hover {
        margin-top: 0;
        transition: all 0.5s;
        transform: scale(1.1);

        .main-color-item-value {
          font-size: 16px;
        }
      }
      .main-color-item-value {
        transition: all 0.5s;
      }
    }
    // 直接引用palette.scss色板生成的颜色，主题色同理
    .color-primary-1 {
      background: var(--kui-color-primary-l1);
    }
    .color-primary-2 {
      background: var(--kui-color-primary-l2);
    }
    .color-primary-3 {
      background: var(--kui-color-primary-l3);
    }
    .color-primary-4 {
      background: var(--kui-color-primary-l4);
    }
    .color-primary-5 {
      background: var(--kui-color-primary-l5);
    }
    .color-primary-6 {
      background: var(--kui-color-primary-l6);
    }
    .color-primary-7 {
      background: var(--kui-color-primary-l7);
    }
    .color-primary-8 {
      background: var(--kui-color-primary-l8);
    }
    .color-primary-9 {
      background: var(--kui-color-primary);
    }
    .color-primary-10 {
      background: var(--kui-color-primary-l10);
    }
    .color-primary-11 {
      background: var(--kui-color-primary-l11);
    }
    .color-primary-12 {
      background: var(--kui-color-primary-l12);
    }
    .color-primary-13 {
      background: var(--kui-color-primary-l13);
    }
    .color-primary-14 {
      background: var(--kui-color-primary-l14);
    }
    .color-error-1 {
      background: var(--kui-color-error-l1);
    }
    .color-error-2 {
      background: var(--kui-color-error-l2);
    }
    .color-error-3 {
      background: var(--kui-color-error-l3);
    }
    .color-error-4 {
      background: var(--kui-color-error-l4);
    }
    .color-error-5 {
      background: var(--kui-color-error-l5);
    }
    .color-error-6 {
      background: var(--kui-color-error-l6);
    }
    .color-error-7 {
      background: var(--kui-color-error-l7);
    }
    .color-error-8 {
      background: var(--kui-color-error-l8);
    }
    .color-error-9 {
      background: var(--kui-color-error-l9);
    }
    .color-error-10 {
      background: var(--kui-color-error-l10);
    }
    .color-error-11 {
      background: var(--kui-color-error-l11);
    }
    .color-error-12 {
      background: var(--kui-color-error-l12);
    }
    .color-error-13 {
      background: var(--kui-color-error-l13);
    }
    .color-error-14 {
      background: var(--kui-color-error-l14);
    }
    .color-warning-1 {
      background: var(--kui-color-warning-l1);
    }
    .color-warning-2 {
      background: var(--kui-color-warning-l2);
    }
    .color-warning-3 {
      background: var(--kui-color-warning-l3);
    }
    .color-warning-4 {
      background: var(--kui-color-warning-l4);
    }
    .color-warning-5 {
      background: var(--kui-color-warning-l5);
    }
    .color-warning-6 {
      background: var(--kui-color-warning-l6);
    }
    .color-warning-7 {
      background: var(--kui-color-warning-l7);
    }
    .color-warning-8 {
      background: var(--kui-color-warning-l8);
    }
    .color-warning-9 {
      background: var(--kui-color-warning-l9);
    }
    .color-warning-10 {
      background: var(--kui-color-warning-l10);
    }
    .color-warning-11 {
      background: var(--kui-color-warning-l11);
    }
    .color-warning-12 {
      background: var(--kui-color-warning-l12);
    }
    .color-warning-13 {
      background: var(--kui-color-warning-l13);
    }
    .color-warning-14 {
      background: var(--kui-color-warning-l14);
    }
    .color-success-1 {
      background: var(--kui-color-success-l1);
    }
    .color-success-2 {
      background: var(--kui-color-success-l2);
    }
    .color-success-3 {
      background: var(--kui-color-success-l3);
    }
    .color-success-4 {
      background: var(--kui-color-success-l4);
    }
    .color-success-5 {
      background: var(--kui-color-success-l5);
    }
    .color-success-6 {
      background: var(--kui-color-success-l6);
    }
    .color-success-7 {
      background: var(--kui-color-success-l7);
    }
    .color-success-8 {
      background: var(--kui-color-success-l8);
    }
    .color-success-9 {
      background: var(--kui-color-success-l9);
    }
    .color-success-10 {
      background: var(--kui-color-success-l10);
    }
    .color-success-11 {
      background: var(--kui-color-success-l11);
    }
    .color-success-12 {
      background: var(--kui-color-success-l12);
    }
    .color-success-13 {
      background: var(--kui-color-success-l13);
    }
    .color-success-14 {
      background: var(--kui-color-success-l14);
    }
    .color-gray-1 {
      background: var(--kui-color-gray-l1);
    }
    .color-gray-2 {
      background: var(--kui-color-gray-l2);
    }
    .color-gray-3 {
      background: var(--kui-color-gray-l3);
    }
    .color-gray-4 {
      background: var(--kui-color-gray-l4);
    }
    .color-gray-5 {
      background: var(--kui-color-gray-l5);
    }
    .color-gray-6 {
      background: var(--kui-color-gray-l6);
    }
    .color-gray-7 {
      background: var(--kui-color-gray-l7);
    }
    .color-gray-8 {
      background: var(--kui-color-gray-l8);
    }
    .color-gray-9 {
      background: var(--kui-color-gray-l9);
    }
    .color-gray-10 {
      background: var(--kui-color-gray-l10);
    }
    .color-gray-11 {
      background: var(--kui-color-gray-l11);
    }
    .color-gray-12 {
      background: var(--kui-color-gray-l12);
    }
    .color-gray-13 {
      background: var(--kui-color-gray-l13);
    }
    .color-gray-14 {
      background: var(--kui-color-gray-l14);
    }
    .color-secondary-1 {
      background: var(--kui-color-secondary-l1);
    }
    .color-secondary-2 {
      background: var(--kui-color-secondary-l2);
    }
    .color-secondary-3 {
      background: var(--kui-color-secondary-l3);
    }
    .color-secondary-4 {
      background: var(--kui-color-secondary-l4);
    }
    .color-secondary-5 {
      background: var(--kui-color-secondary-l5);
    }
    .color-secondary-6 {
      background: var(--kui-color-secondary-l6);
    }
    .color-secondary-7 {
      background: var(--kui-color-secondary-l7);
    }
    .color-secondary-8 {
      background: var(--kui-color-secondary-l8);
    }
    .color-secondary-9 {
      background: var(--kui-color-secondary-l9);
    }
    .color-secondary-10 {
      background: var(--kui-color-secondary-l10);
    }
    .color-secondary-11 {
      background: var(--kui-color-secondary-l11);
    }
    .color-secondary-12 {
      background: var(--kui-color-secondary-l12);
    }
    .color-secondary-13 {
      background: var(--kui-color-secondary-l13);
    }
    .color-secondary-14 {
      background: var(--kui-color-secondary-l14);
    }
  }
  .color-platte {
    font-size: 14px;
    font-family: Consolas, sans-serif;
    .color-platte-picker {
      box-shadow: rgb(0 0 0 / 10%) 0px 0px 0px 1px;
      width: 128px;
      border-radius: 4px;
      .color-platte-picker-handle {
        border-radius: 4px;
        width: 120px;
        line-height: 24px;
        cursor: pointer;
      }
    }
    .color-platte-value {
      text-align: center;
      height: 24px;
      line-height: 24px;
    }
  }
</style>
