<template>
  <kui-drawer
    v-model="dialogVisible"
    :title="dialogIsAdd ? '新增代理' : '编辑代理'"
    class="proxy-form-dialog"
    :btns="drawerBtns"
  >
    <kui-form
      ref="formRef"
      :model="dialogModel"
      :items="dialogItems"
      :label-width="120"
      :inline="false"
    >
      <template #principal>
        <span>{{ dialogModel.principalName || dialogModel.principal }} </span>
      </template>
      <template #assignGroup>
        <userSelector :multiple="false" v-model="dialogModel.assignGroup" />
      </template>
      <template #processDefinitionIds>
        <kui-list
          :height="400"
          :selectable="!isInstance && dialogIsAdd"
          selectMode="3"
          :data="processList"
          size="small"
          v-model="dialogModel.processDefinitionIds"
          style="width: 100%"
        >
          <template #label="row">
            <div class="custom-transfer-row">
              <span v-tooltip="{ content: row.label }" class="name">{{ row.label }}</span>
            </div>
          </template>
          <template #label-right="row">
            <span
              v-if="!isInstance"
              v-tooltip="{ content: `版本：${row.version}` }"
              class="version"
            >
              版本：{{ row.version }}
            </span>
          </template>
        </kui-list>
      </template>
    </kui-form>
  </kui-drawer>
</template>

<script setup lang="ts">
  import { Tooltip as vTooltip } from "@szkingdom.koca/ui";
  import userSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
  import apiList from "/@/projects/admin-workflow-new/url.config";

  const dialogModel = defineModel("modelValue", { type: Object, default: () => {} });
  const dialogVisible = defineModel("dialogVisible");
  const dialogIsAdd = defineModel("dialogIsAdd");
  const formRef = ref();
  const processList = ref([]);
  const { $message, $http } = getCurrentInstance()?.proxy!;
  const emit = defineEmits(["confirm-callback"]);

  const props = defineProps({
    editItem: {
      type: Object,
      default: () => {},
    },
    // 代理实例对象
    proxyInstance: {
      type: Array,
      default: () => [],
    },
  });

  const isInstance = computed(() => {
    return props.proxyInstance && props.proxyInstance.length > 0;
  });

  const dialogItems = computed(() => {
    const baseArr = [
      {
        label: "委托人",
        prop: "principal",
        required: true,
        disabled: true,
      },
      {
        label: "代理人",
        prop: "assignGroup",
        required: true,
        // labelKey: "userName",
        // valueKey: "userId",
        // filterable: true,
        // options: userList.value,
      },
    ];
    const timeArr = [
      {
        mold: "date",
        type: "datetime",
        prop: "startTime",
        label: "开始时间",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
        defaultTime: [new Date()],
        clearable: true,
      },
      {
        mold: "date",
        type: "datetime",
        prop: "endTime",
        label: "结束时间",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
        defaultTime: [new Date()],
        clearable: true,
      },
    ];
    const proxyArr = [
      // {
      //   mold: "select",
      //   label: "代理流程范围",
      //   prop: "scope",
      //   options: [{ value: "custom", label: "自定义范围" }],
      //   required: true,
      // },
      {
        label: isInstance.value ? "代理流程实例" : "代理流程",
        prop: "processDefinitionIds",
        required: true,
      },
    ];
    if (isInstance.value) {
      return [...baseArr, ...proxyArr];
    }
    return dialogIsAdd.value ? [...baseArr, ...timeArr, ...proxyArr] : [...baseArr, ...timeArr];
  });
  // const fieldArr = computed(() => {
  //   const baseObj = {
  //     title: "基本信息",
  //     propArr: ["principal", "assignGroup", "startTime", "endTime"],
  //   };
  //   const proxyObj = {
  //     title: "代理流程范围",
  //     propArr: ["scope", "processDefinitionIds"],
  //   };
  //   return dialogIsAdd.value ? [baseObj, proxyObj] : [baseObj];
  // });

  watch(
    () => dialogVisible.value,
    async (val) => {
      if (val && formRef.value) {
        formRef.value.clearValidate();
      }
      if (isInstance.value) {
        processList.value = props.proxyInstance;
        dialogModel.value.processDefinitionIds = props.proxyInstance.map((item) => item.value);
      } else {
        if (val) {
          await getProcessList();
        }
        // if (!dialogIsAdd.value) {
        //   processList.value = processList.value.filter((item) =>
        //     dialogModel.value.processDefinitionIds.includes(item.value),
        //   );
        // }
      }
    },
    {
      immediate: true,
    },
  );

  async function okCallback() {
    const submitData = {
      ...dialogModel.value,
      assignGroup: dialogModel.value.assignGroup[0],
    };
    // if (!isInstance.value) {
    //   submitData.processDefinitionIds = dialogModel.value.processDefinitionIds?.selectedData.map(
    //     (item) => item.value,
    //   );
    // }
    // processType：1代表是流程实例,默认为0流程定义
    if (isInstance.value) {
      submitData.processType = 1;
    }
    if (dialogIsAdd.value) {
      formRef.value.valid(
        async () => {
          const res = await $http.post(apiList.validateRecordList, submitData);
          if (res.data === true) {
            $message.error(res.msg);
            return;
          }
          const res1 = await $http.post(apiList.saveRecordList, submitData);
          if (res1.code === "0") {
            $message.success("操作成功！");
            dialogVisible.value = false;
            emit("confirm-callback");
          }
        },
        () => {
          $message.error("必填项不能为空！");
        },
      );
    } else {
      const params = {
        ...props.editItem,
        ...submitData,
      };
      const res = await $http.post(apiList.saveRecord, params);
      if (res.code === "0") {
        $message.success("更新成功！");
        dialogVisible.value = false;
        emit("confirm-callback");
      }
    }
  }

  const drawerBtns = [
    {
      text: "取消",
      key: "cancel",
      type: null,
      click: () => {
        dialogVisible.value = false;
      },
    },
    {
      text: "确认",
      key: "ok",
      click: okCallback,
    },
  ];

  // 获取代理人list、可发起流程list数据
  async function getProcessList() {
    const res1 = await $http.post(apiList.processList);
    if (res1.code === "0") {
      processList.value = res1.data.map((item) => ({
        label: item.processDefinitionName,
        value: item.processDefinitionId,
        version: item.version,
      }));
    }
  }
</script>
