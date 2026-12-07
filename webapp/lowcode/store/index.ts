import { defineStore } from "pinia";

export const useComponentTreeStore = defineStore("componentTree", {
  state: () => ({
    componenTree: null,
    mappingVisible: false,
  }),
  actions: {
    setComponentTree(tree: Record<string, Array<any>>) {
      this.componenTree = tree;
    },

    setMappingVisible(val) {
      this.mappingVisible = val;
    },
  },
  getters: {
    getComponentTree() {
      return this.componenTree;
    },
    isMappingVisible() {
      return this.mappingVisible;
    },
  },
});
