<!--
 * @Descripttion:
 * @Author: sueRimn
 * @Date: 2021-03-24 10:45:06
 * @LastEditors: Please set LastEditors
 * @LastEditTime: 2021-03-30 13:08:48
-->
<template>
  <div class="number-wrap">
    <div v-if="leftText" class="number-left">{{ leftText }}</div>
    <kui-number
      :model-value="currentValue"
      :width="width"
      :min="Number(min)"
      :max="Number(max)"
      :step-strictly="true"
      controls-position="right"
      @change="handleChange"
    />
    <div class="number-right">{{ rightText }}</div>
  </div>
</template>
<script lang="ts" setup>
  import { toRef } from "vue";
  const props = defineProps({
    leftText: {
      type: String, // 父组件传递给子组件的数据类型
      required: false, // 是否必填
      default: "",
    },
    rightText: {
      type: String, // 父组件传递给子组件的数据类型
      required: false, // 是否必填
      default: "", // 默认值， 如果传入的是 Object，则要 default: ()=>({}) 参数为函数
    },
    width: {
      type: String,
      default: "",
    },
    min: {
      type: Number,
    },
    max: {
      type: Number,
    },
    modelValue: {
      type: Number,
    },
  });
  const emit = defineEmits(["update:modelValue"]);
  const currentValue = toRef(props, "modelValue");
  function handleChange(val) {
    emit("update:modelValue", val);
  }
</script>
<style lang="scss" scoped>
  .number-wrap {
    display: flex;
    position: relative;
    color: #333;
    .number-left {
      width: max-content;
      height: 24px;
      padding: 0px 6px;
      border: 1px solid #dcdfe6;
      border-right: 0;
      background-color: #f5f7fa;
      border-radius: 4px 0 0 4px;
    }
    .number-right {
      position: absolute;
      right: 42px;
      z-index: 10;
      max-width: 32px;
      overflow: hidden;
    }
    :deep(.number-left + .el-input-number .el-input__wrapper) {
      border-radius: 0 4px 4px 0;
    }
  }
  .el-form--default {
    .number-wrap {
      .number-left {
        height: 32px;
      }
    }
  }
</style>
