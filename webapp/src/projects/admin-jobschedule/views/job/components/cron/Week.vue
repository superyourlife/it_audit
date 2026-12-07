<template>
  <div :val="value_">
    <div class="select-mode select-week">
      <kui-radio v-model="type" :value="TypeEnum.every" >
        每周
      </kui-radio>
    </div>
    <div class="select-mode select-week">
      <kui-radio v-model="type" :value="TypeEnum.noset" >
        不指定
      </kui-radio>
    </div>
    <div class="select-mode select-week">
      <kui-radio v-model="type" :value="TypeEnum.cycle" >
        周期从
      </kui-radio>
      <kui-select style="width: 100px" v-model="cycle.start" :options="opts" @select-change="type = TypeEnum.cycle"></kui-select>
      <!-- <kui-number
        v-model="cycle.start"
        :min="1"
        :max="7"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number> -->
      <span style="margin-left: 5px; margin-right: 5px">至</span>
      <kui-select style="width: 100px" v-model="cycle.end" :options="opts" @select-change="type = TypeEnum.cycle"></kui-select>
      <!-- <kui-number
        v-model="cycle.end"
        :min="2"
        :max="7"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number> -->
    </div>
    <div class="select-mode select-week">
      <kui-radio v-model="type" :value="TypeEnum.appointWeek">
        第
      </kui-radio>
      <kui-number
        v-model="week.start"
        :min="1"
        :max="4"
        style="width: 100px"
        @change="type = TypeEnum.appointWeek"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">周的</span>
      <kui-select style="width: 100px" v-model="week.end" :options="opts" @select-change="type = TypeEnum.appointWeek"></kui-select>
      <!-- <kui-number
        v-model="week.end"
        :min="1"
        :max="7"
        size="default"
        style="width: 100px"
        @change="type = TypeEnum.appointWeek"
      ></kui-number> -->
    </div>
    <div class="select-mode select-week">
      <kui-radio width="100px" v-model="type"  :value="TypeEnum.last">
        本月最后一个
      </kui-radio>
      <kui-select v-model="last" :options="opts" @select-change="type = TypeEnum.last"></kui-select>
      <!-- <kui-number
        v-model="last"
        :min="1"
        :max="7"
        style="width: 100px"
        @change="type = TypeEnum.last"
      ></kui-number> -->
    </div>
    <div class="select-mode select-week">
      <kui-radio v-model="type" :value="TypeEnum.appoint">
        指定
      </kui-radio>
      <kui-checkbox-group
        v-model="appoint"
        :options="opts"
        @change="() => { type = TypeEnum.appoint }"
      ></kui-checkbox-group>
    </div>
  </div>
</template>

<script setup lang="ts" name="Week">
  import {ref} from 'vue'
  import { useModeModel, TypeEnum } from './useModeModel'
  import {weekOpts} from './config'
  const props = defineProps({
    weekType: {
      type: String as PropType<'zeroBase' | 'oneBase'>,
      default: 'oneBase',
    },
  })

  const opts = computed(() => weekOpts[props.weekType])

  const model = defineModel()

  const type = ref(TypeEnum.every)

  const appoint = ref<string[]>([]);

  const appointOptions = ref<any>([]);

  const cycle = ref<any>({
    // 周期
    start: '1',
    end: '2',
  });

  const week = ref<any>({
    // 指定周
    start: 1,
    end: 1,
  });

  const last = ref<any>(1);


  useModeModel('week', model, { type, appointOptions, appoint,
    cycle, week,last
   });
</script>

<style lang="scss" scoped>
  .select-mode {
    padding: 5px 0;
  }
  .check-box-line {
    margin: 10px 0 10px 30px;
  }
  .el-checkbox + .el-checkbox {
    margin-left: 10px;
  }
</style>
