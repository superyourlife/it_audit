<template>
  <div class="param-table">
    <kui-table :data="tableData" :border="true" @cell-click="cellClick">
      <kui-table-column label="Key">
        <template #default="scope">
          <kui-input
            v-if="scope.scope.row.input"
            v-model="keyInput"
            type="text"
            width="200"
            clearable
          ></kui-input>
          <kui-input
            v-else
            v-model="scope.scope.row.key"
            type="text"
            width="200"
            clearable
            @focus="() => cacheParamKey(scope)"
            @change="checkParamKey"
          ></kui-input>
        </template>
      </kui-table-column>
      <kui-table-column label="Value">
        <template #default="scope">
          <kui-input
            v-if="scope.scope.row.input"
            v-model="valInput"
            type="text"
            width="200"
            clearable
          ></kui-input>
          <kui-input
            v-else
            v-model="scope.scope.row.value"
            type="text"
            width="200"
            clearable
          ></kui-input>
        </template>
      </kui-table-column>
      <kui-table-column label="操作" column-key="operate" width="105" align="center">
        <template #default="scope">
          <div v-if="scope.scope.row.input" class="operate-icon">
            <Plus style="width: 1em; height: 1em; margin-right: 8px" />
          </div>
          <div v-else class="operate-icon">
            <Close style="width: 1em; height: 1em; margin-right: 8px" />
          </div>
        </template>
      </kui-table-column>
    </kui-table>
  </div>
</template>
<script setup lang="ts">
  import { ref, computed } from "vue";
  import { KuiMessage } from "@szkingdom.koca/ui";
  import { Plus, Close } from "@szkingdom.koca/icons-vue";
  const props = defineProps({
    data: {
      type: Array,
      default: () => [],
    },
  });
  interface tableDataType {
    input: boolean;
    index: number;
    key: string;
    value: string;
  }
  const keyInput = ref("");
  const valInput = ref("");
  const editKeyInput = ref(""); // 当前编辑参数的初始值
  const editKeyIndex = ref(0); // 当前编辑参数的位置
  const emit = defineEmits(["addParam", "removeParam", "recoverParamKey"]);
  const defaultData = ref<Partial<tableDataType>[]>([
    {
      input: true,
      index: 0,
    },
  ]);
  const tableData = computed<Partial<tableDataType>[]>(() => {
    const data = (props.data as Array<any>).map((item, ind) => {
      return Object.assign(item, { index: ind + 1 });
    });
    return defaultData.value.concat(data);
  });
  function cacheParamKey(scope: any) {
    editKeyInput.value = scope.row.key;
    editKeyIndex.value = scope.row.index;
  }
  function checkParamKey(val: string) {
    function isValueAppearingTwice(arr: Array<any>, targetVal: string) {
      return arr.filter((item) => item === targetVal).length > 1;
    }
    const keyArr = tableData.value.map((item) => item.key);
    if (isValueAppearingTwice(keyArr, val)) {
      emit("recoverParamKey", editKeyInput.value, editKeyIndex.value);
      KuiMessage({
        type: "warning",
        message: "参数已存在",
      });
    }
    if (keyArr.includes("")) {
      emit("recoverParamKey", editKeyInput.value, editKeyIndex.value);
      KuiMessage({
        type: "warning",
        message: "参数不可为空",
      });
    }
  }
  function cellClick(row, col, cell, e) {
    if (col.columnKey === "operate") {
      if (row.input) {
        // 不允许添加相同的参数
        const exist = tableData.value.find((item) => {
          return item.key === keyInput.value.trim();
        });
        if (exist) {
          KuiMessage({
            type: "warning",
            message: "参数已存在",
          });
          return;
        }
        if (keyInput.value.trim() === "") {
          KuiMessage({
            type: "warning",
            message: "请输入参数",
          });
          // this.$message.warning(this._locale("$t[jobTips.executeData]"));
          return;
        }
        let obj = {
          key: keyInput.value.trim(),
          value: valInput.value || "",
          index: tableData.value[tableData.value.length - 1].index + 1,
        };
        keyInput.value = "";
        valInput.value = "";
        emit("addParam", obj);
      } else {
        let ind = props.data.findIndex((item) => {
          return item.key === row.key;
        });
        emit("removeParam", ind);
      }
    }
  }
  function clearKeyInput() {
    keyInput.value = "";
    valInput.value = "";
  }

  defineExpose({
    clearKeyInput,
  });
</script>
<style lang="scss" scoped>
  .param-table {
    .operate-icon {
      font-size: 16px;
      line-height: 25px;
      font-weight: bold;
    }
  }
</style>
