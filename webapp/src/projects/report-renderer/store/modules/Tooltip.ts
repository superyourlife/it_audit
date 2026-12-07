import { defineStore } from "pinia";
import { store } from "..";
import { useHyperlinkStoreWithOut } from "./Hyperlink";

interface tooltipState {
  position: {
    x: string;
    y: string;
  };
  visible: boolean;
  tipContent: string;
}

const tooltipStoreId = `REPORT-SPREADSHEET-TOOLTIP`;

export const useTooltipStore = defineStore({
  id: tooltipStoreId,
  state: (): tooltipState => ({
    position: {
      x: "0",
      y: "0",
    },
    visible: false,
    tipContent: "",
  }),
  getters: {},
  actions: {
    setPosition(offsetX, offsetY) {
      const hyperlinkStore = useHyperlinkStoreWithOut();
      this.position = {
        x: hyperlinkStore.canvas.left + offsetX + "px",
        y: hyperlinkStore.canvas.top + offsetY + "px",
      };
    },
    setTooltip(tip) {
      this.tipContent = tip;
    },
    setVisible(v) {
      this.visible = v;
    },
  },
});

export function useTooltipStoreWithOut() {
  return useTooltipStore(store);
}
