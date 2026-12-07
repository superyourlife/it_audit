<template>
  <div class="_condition_jump_wrapper_">
    <kui-tooltip content="点击查看跳转条件设置" placement="top">
      <kui-button :icon="Operation" type="default" class="jump-btn" @click="openDialog" />
    </kui-tooltip>
    <kui-dialog
      v-model="dialogVisible"
      destroy-on-close
      class="_condition_dialog_wrapper_"
      title="跳转条件设置"
      :width="978"
      :ok-callback="okCallback"
      @open="getFormData"
    >
      <group-single
        :formItemsList="formItemsList"
        :data="handleData"
        isFirst
        isLastItem
        @delete-item="deleteItem"
        @update-item="updateItem"
        @add-item="addItem"
        @add-group="addGroup"
      />
    </kui-dialog>
  </div>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref, watch } from "vue";
  import { ElMessage } from "element-plus";
  import { Operation } from "@szkingdom.koca/icons-vue";
  import GroupSingle from "./GroupSingle.vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";

  const emit = defineEmits(["set-condition"]);
  const props = defineProps({
    globalFormId: {
      type: String,
      default: "",
    },
    conditionSettings: {
      type: Object,
      default: () => null,
    },
  });
  const { proxy } = getCurrentInstance()!;
  const dialogVisible = ref(false);
  const formItemsList = ref<any>([]);
  // 暂存处理数据
  const handleData = ref();

  // update数据
  function updateData(data, id, newItem) {
    if (!data) return;
    data.forEach((item, index) => {
      if (item.id === id) {
        data.splice(index, 1, newItem);
        return;
      } else {
        if (Array.isArray(item.subConditions) && item.subConditions.length) {
          updateData(item.subConditions, id, newItem);
        }
      }
    });
  }
  const updateItem = (id, newItem) => {
    // let data = { ...props.conditionSettings };
    let data = { ...handleData.value };
    if (data.id === id) {
      data = newItem;
    } else {
      updateData(data.subConditions, id, newItem);
    }
    handleData.value = data;
  };

  // 删除数据
  function deleteDataById(data, id) {
    if (!data) return;
    data.forEach((item, index) => {
      if (item.id === id) {
        data.splice(index, 1);
        return;
      } else {
        if (Array.isArray(item.subConditions) && item.subConditions.length) {
          deleteDataById(item.subConditions, id);
        }
      }
    });
  }
  const deleteItem = (id) => {
    // let data = { ...props.conditionSettings };
    let data = { ...handleData.value };
    deleteDataById(data.subConditions, id);
    handleData.value = data;
  };

  // 新增数据
  function appendDataById(data, id, newItem) {
    if (!data) return;
    data.forEach((item) => {
      if (item.id === id) {
        item.subConditions ? item.subConditions.push(newItem) : (item["subConditions"] = [newItem]);
      } else {
        if (Array.isArray(item.subConditions) && item.subConditions.length) {
          appendDataById(item.subConditions, id, newItem);
        }
      }
    });
  }

  // 添加规则
  const addItem = (id) => {
    // let data = { ...props.conditionSettings };
    let data = { ...handleData.value };
    const newItem: any = {
      id: `ITEM-${new Date().getTime().toString()}`,
      type: "ITEM",
      operator: null,
      data: { key: "", dataType: "", operator: "", value: "" },
      subConditions: null,
    };
    if (data.id === id) {
      data.subConditions ? data.subConditions.push(newItem) : (data["subConditions"] = [newItem]);
    } else {
      appendDataById(data.subConditions, id, newItem);
    }
    handleData.value = data;
  };
  // 添加组
  const addGroup = (id) => {
    // let data = { ...props.conditionSettings };
    let data = { ...handleData.value };
    const newItem: any = {
      id: `GROUP-${new Date().getTime().toString()}`,
      type: "GROUP",
      operator: "AND",
      data: null,
      subConditions: [
        {
          id: `ITEM-${new Date().getTime().toString()}`,
          type: "ITEM",
          operator: null,
          data: { key: "", dataType: "", operator: "", value: "" },
          subConditions: null,
        },
      ],
    };
    if (data.id === id) {
      data.subConditions ? data.subConditions.push(newItem) : (data["subConditions"] = [newItem]);
    } else {
      appendDataById(data.subConditions, id, newItem);
    }
    handleData.value = data;
  };

  // 获取form表单list
  const getFormItemsList = async () => {
    const res: any = await (proxy as any)?.$http.get(ApiList.getFormItems, {
      formId: props.globalFormId,
    });
    formItemsList.value = res.data;
  };

  // 获取key的select 下拉list
  function getFormData() {
    getFormItemsList();
  }

  watch(
    [() => props.conditionSettings, dialogVisible],
    (newValue: any) => {
      // 每次打开弹窗时候都要重置一下数据
      if (!newValue[1]) return;
      if (!newValue[0]) {
        // 没数据的时候初始化一条
        const initData: any = {
          id: `GROUP-${new Date().getTime().toString()}`,
          type: "GROUP",
          operator: "AND",
          data: null,
          subConditions: [
            {
              id: `ITEM-${new Date().getTime().toString()}`,
              type: "ITEM",
              operator: null,
              data: { key: "", dataType: "", operator: "", value: "" },
              subConditions: null,
            },
          ],
        };

        handleData.value = initData;
      } else {
        handleData.value = newValue[0];
      }
    },
    { immediate: true, deep: true },
  );
  // 判断设置的格式满不满足条件（每项的key 和 operator比不能为空）
  function getIsEmpty(obj) {
    let isEmpty = true;
    if (obj && obj.type) {
      if (obj.type === "ITEM") {
        // 判断 key 和 operator 是否存在
        if (obj.data.key && obj.data.operator) {
          isEmpty = false;
        }
        if (isEmpty) return isEmpty;
      }
      if (obj.type === "GROUP") {
        obj.subConditions.forEach((item) => {
          isEmpty = getIsEmpty(item);
          // 存在一个true即调出循环
          if (isEmpty) return;
        });
      }
    }
    return isEmpty;
  }

  const okCallback = () => {
    const isEmpty = getIsEmpty(handleData.value);
    if (isEmpty) {
      ElMessage({ message: "存在空类型或空关系符！", type: "error" });
      return;
    }
    emit("set-condition", handleData.value);
    closeDialog();
  };

  const closeDialog = () => {
    dialogVisible.value = false;
    handleData.value = {};
  };
  const openDialog = () => {
    dialogVisible.value = true;
  };
</script>

<style lang="scss">
  ._condition_jump_wrapper_ {
    .jump-btn {
      width: 100%;
    }
  }
  ._condition_dialog_wrapper_ {
    .el-dialog__body {
      padding: 12px 0;
    }
  }
</style>
