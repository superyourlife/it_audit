### 带icon的输入框

可以通过 `prefix-icon` 和 `suffix-icon` 属性在 input 组件首部和尾部增加显示图标

```vue
<template>
  <div class="demo-input-suffix">
    <kui-row :gutter="20">
      <span class="ml-3 w-35 text-gray-600 inline-flex items-center"
        >Using attributes</span
      >
      <kui-input
        v-model="input1"
        class="w-50 m-2"
        placeholder="Pick a date"
        :suffix-icon="Date"
      />
      <kui-input
        v-model="input2"
        class="w-50 m-2"
        placeholder="Type something"
        :prefix-icon="Search"
      />
    </kui-row>
  </div>
  <br />
  <div class="demo-input-suffix">
    <kui-row :gutter="20">
      <span class="ml-3 w-35 text-gray-600 inline-flex items-center"
        >Using slots</span
      >
      <kui-input v-model="input3" class="w-50 m-2" placeholder="Pick a date">
        <template #suffix>
          <el-icon class="el-input__icon"><calendar /></el-icon>
        </template>
      </kui-input>
      <kui-input v-model="input4" class="w-50 m-2" placeholder="Type something">
        <template #prefix>
          <el-icon class="el-input__icon"><search /></el-icon>
        </template>
      </kui-input>
    </kui-row>
  </div>
  <br />
  <div class="demo-input-suffix">
    <kui-row :gutter="20">
      <span class="ml-3 w-35 text-gray-600 inline-flex items-center"
        >icon 类名写法</span
      >
      <kui-input v-model="input3" class="w-50 m-2" placeholder="Pick a date">
        <template #suffix>
          <i class="kui-icon-date"></i>
        </template>
      </kui-input>
      <kui-input v-model="input4" class="w-50 m-2" placeholder="Type something">
        <template #prefix>
          <i class="kui-icon-search"></i>
        </template>
      </kui-input>
    </kui-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Date, Search, Calendar } from '@szkingdom.koca/icons-vue'
const input1 = ref('')
const input2 = ref('')
const input3 = ref('')
const input4 = ref('')
</script>

```
