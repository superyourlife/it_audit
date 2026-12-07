import { defineStore } from "pinia";
import { store } from "@szkingdom.koca/template/store";

export const VARS_STORE = "VARS_STORE";

export const useVarsStore = defineStore(VARS_STORE, {
  state: () => ({
    vars: {} as Record<string, any>,
    emitMap: {} as Record<string, any[]>,
  }),
  getters: {
    getAllVars: (state) => state.vars,
  },
  actions: {
    setVars(vars: Record<string, any>) {
      const { emitMap, ...rest } = vars;
      this.vars = rest;
      if (emitMap) {
        this.emitMap = emitMap;
      }
    },
    getEmitParams(nodeId) {
      return this.emitMap[nodeId] || [];
    },
  },
});

export function useVarsStoreWithOut() {
  return useVarsStore(store);
}
