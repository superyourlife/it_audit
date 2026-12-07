<template>
  <div class="process-node-detail">
    <div class="panel-title"
      >{{ nodeTitle }}
      <kui-tag v-if="statusObj" :type="statusObj?.type">{{ statusObj?.text }}</kui-tag>
    </div>
    <div class="panel-body">
      <NodeList />
    </div>
  </div>
</template>
<script lang="tsx" setup>
  import { useRenderNodeTask } from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/process-log/node-task-log.tsx";
  import { taskStatusMap } from "/@/projects/admin-workflow-new/components/process-status-tag/enum";

  const props = defineProps({
    nodeTitle: {
      type: String,
      default: "",
    },
    logs: {
      type: {},
      default: () => [],
    },
    status: {
      type: String,
      default: "",
    },
  });

  const NodeList = defineComponent({
    setup() {
      return () => props.logs.map((log) => useRenderNodeTask(log, 4));
    },
  });

  const statusObj = computed(() => {
    // 发起时没有日志
    if (!props.logs.length) {
      return null;
    }
    if (props.logs.every((log) => log.status === "completed")) {
      return taskStatusMap.completed;
    } else if (props.logs.some((log) => log.status === "completed")) {
      return taskStatusMap.notCompleted;
    } else {
      return taskStatusMap[props.logs[0].status];
    }
  });
</script>
<style lang="scss">
  .node-detail-popper.el-popper {
    border: 0.5px solid #e6e6e6;
    box-shadow: 0px 2px 6px 0px rgba(0, 0, 0, 0.08);
  }
</style>
<style lang="scss" scoped>
  .process-node-detail {
    width: 400px;
    font-size: 14px;
    .panel-title {
      border-bottom: 1px solid #e6e6e6;
      line-height: 35px;
      color: #333;
    }
    .panel-body {
      padding-bottom: 20px;
      :deep(.time-node) {
        font-size: 14px;
      }
    }
  }
</style>
<style lang="scss">
  .panel-body {
    .time-node {
      margin: 12px;
    }
    .complete-time {
      font-size: 14px;
    }
  }
</style>
