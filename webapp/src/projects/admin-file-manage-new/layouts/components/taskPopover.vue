<!-- 右下角任务面板 -->
<template>
  <div class="task-trigger cursor-pointer">
    <div class="task-panel" v-if="showPanel">
      <div class="panel-header">
        <kui-tabs @tab-change="handleClick" v-model="tabName">
          <kui-tab-pane v-for="(item, index) in ['上传', '下载']" :key="index" :label="item" />
        </kui-tabs>
        <div class="operate-icon">
          <kui-icon @click="showPanel = false"><Minus /></kui-icon>
          <kui-icon @click="closePanel"><Close /></kui-icon>
        </div>
      </div>
      <div class="panel-content">
        <kui-scrollbar>
          <div class="task-list-item" v-for="task in taskList" :key="task.fileName">
            <img
              :src="getImageUrl(task.fileType)"
              width="20"
              height="22"
              class="mr-14px"
            />
            <div class="task-list-item_info">
              <div class="line-height-14px">{{ task.fileName }}</div>
              <div class="text-12px line-height-12px mt-8px">
                <span class="color-#00000099"> {{ task.fileSizeShow }}</span>
                <span class="ml-16px mr-4px text-16px color-#c6c9cf">•</span>
                <!-- <span class="color-#00000066">{{ task.space }}</span> -->
              </div>
            </div>
            <kui-icon v-if="task.status == 'fail'">
              <RefreshRight @click="refresh(task)"/>
            </kui-icon>
            <div class="flex items-center mr-5px" v-else-if="task.progressValue<100">
              <span class="color-#00000052 text-12px mr-6px">
                {{ task.progressValue }}
              </span>
              <kui-progress
                type="circle"
                :percentage="task.progressValue"
                width="16"
                stroke-width="2"
                :show-text="false"
              />
            </div>
            <div class="flex items-center mr-5px" v-else>
              <kui-icon color="#50BC19"><SuccessFilled/></kui-icon>
            </div>
          </div>
        </kui-scrollbar>
      </div>
    </div>
    <div class="trigger-icon" v-else @click="showPanel = true">
      <img src="/@/assets/images/task.svg" />
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { RefreshRight, Minus,Close,SuccessFilled } from "@szkingdom.koca/icons-vue";
  import { useSystemStore } from "/@/store/system";
  import { ref,computed,onMounted,watch } from "vue";
  import {getImageUrl} from "/@/projects/admin-file-manage-new/utils";
  const systemStore = useSystemStore(); 
  defineProps({
    tasks: {
      type: String,
      default: "",
    },
  });
  const emit = defineEmits([ "closePanel","refresh"]);
  const taskList = ref([]);
  const showPanel = ref(false);
  const tabName = ref("0");
  const allTaskList = computed(() => {
    return systemStore.taskList;
  });
  watch(
      () => allTaskList,
      () => {
        handleClick(tabName.value)
      },
      {deep:true}
    );
  const handleClick = (name) => {
    if(name == 0){
      taskList.value = allTaskList.value.filter(item=>item.taskType == "upload") 
    }
    else {
      taskList.value = allTaskList.value.filter(item=>item.taskType =="download") 
    }
  };
  const refresh = (task) =>{
    emit("refresh",task,tabName.value)
  }
  onMounted(()=>{
    handleClick(0)
  })
  const closePanel = () =>{
    emit("closePanel");
  }
</script>
<style lang="scss" setup>
  .task-trigger {
    position: absolute;
    right: 18px;
    bottom: 18px;
    .trigger-icon {
      width: 50px;
      height: 50px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(180deg, #edeef4, #ffffff);
      border: 1.5px solid #ffffff;
      border-radius: 50%;
      box-shadow: 0px 0px 10px 0px rgba(213, 218, 226, 0.5);
    }
    .task-panel {
      width: 410px;
      height: 337px;
      padding: 16px 0 16px 30px;
      background: #ffffff;
      border-radius: 10px;
      box-shadow: 0px 1px 8px 0px rgba(0, 0, 0, 0.1);
      .el-tabs__item {
        font-weight: 500;
        font-size: 16px;
        padding: 10px 16px;
        line-height: 16px;
        color: rgba(0, 0, 0, 0.4);
        &.is-active {
          color: rgba(0, 0, 0, 0.8);
        }
      }
    }
    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-right: 22px;
      .operate-icon {
        color: var(--kui-color-secondary);
        i {
          cursor: pointer;
        }
        i + i {
          margin-left: 10px;
        }
      }
    }
    .panel-content {
      height: calc(100% - 36px - 9px);
      margin: 9px 0 0 0;
      .el-scrollbar__view {
        margin-right: 22px;
      }
      .task-list-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        &_info {
          flex-grow: 1;
        }
      }
    }
    .el-icon {
      width: 26px;
      height: 26px;
      border-radius: 3px;
      &:hover {
        background: var(--kui-color-secondary-l2);
      }
      &:focus-visible {
        background: var(--kui-color-secondary-l3);
      }
    }
  }
</style>
