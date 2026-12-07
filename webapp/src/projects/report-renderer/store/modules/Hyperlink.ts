import { defineStore } from "pinia";
import { store } from "..";
import { openMenu, openUrl, runCode } from "../../utils/hyperlink";

interface hyperlinkState {
  canvas: {
    top: number;
    left: number;
  };
  position: {
    x: string;
    y: string;
  };
  visible: boolean;
  hyperlinks: [];
}

const hyperlinkStoreId = `REPORT-SPREADSHEET-HYPERLINK`;

export const useHyperlinkStore = defineStore({
  id: hyperlinkStoreId,
  state: (): hyperlinkState => ({
    canvas: {
      top: 0,
      left: 0,
    },
    position: {
      x: "0",
      y: "0",
    },
    visible: false,
    hyperlinks: [],
  }),
  getters: {},
  actions: {
    setCanvas(box) {
      this.canvas = box;
    },
    setPosition(offsetX, offsetY) {
      this.position = {
        x: this.canvas.left + offsetX + "px",
        y: this.canvas.top + offsetY + "px",
      };
    },
    setHyperlink(hyperlinks) {
      this.hyperlinks = hyperlinks;
    },
    setVisible(v) {
      this.visible = v;
    },
    openLink(hyperlink) {
      const { type } = hyperlink;
      switch (type) {
        case "url":
          openUrl(hyperlink);
          break;
        case "router":
          openMenu(hyperlink);
          break;
        case "function":
          runCode(hyperlink);
          break;
      }
      this.setVisible(false);
    },
  },
});

export function useHyperlinkStoreWithOut() {
  return useHyperlinkStore(store);
}
