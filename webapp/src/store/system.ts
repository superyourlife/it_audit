import { defineStore } from "pinia";
import { ref } from "vue";
import { store } from "@szkingdom.koca/template/store";

export const useSystemStore = defineStore(
  "System",
  () => {
    // 是否显示文件信息面板
    const showFileInfo = ref(false);

    // 数据展示形式 列表/图标
    const showData = ref("list");

    // 当前空间所处空间
    const currentSpace = ref({});
    // 文件夹数据列表
    const taskList = ref([]);
    // 文件数据
    const selectionList = ref([]);
    // 点击更多信息
    const clickRowContent = ref({})
    // 当前空间树节点点击下所有的数据
    const currentSpaceShowList = ref({});
    // 当前空间项目预览
    const currentSpacePreList = ref([]);
    // 当前组件
    const currentComponent = ref("recent");
    return { showFileInfo, showData, currentSpace ,currentSpacePreList,taskList,selectionList,clickRowContent,currentSpaceShowList,currentComponent};
  },
  {
    persist: true,
  },
);

export function useSystemStoreWithOut() {
  return useSystemStore(store);
}
