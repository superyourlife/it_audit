import { RangeThemeStyle } from "@univerjs/sheets";

export const themeList = [
  {
    name: "koca-ice-blue",
    firstRowColor: "rgb(220,240,255)",
    secondRowColor: "",
  },
  {
    name: "koca-light-grey",
    firstRowColor: "rgb(237,237,237)",
    secondRowColor: "",
  },
  {
    name: "koca-light-yellow",
    firstRowColor: "rgb(255,249,196)",
    secondRowColor: "",
  },
  {
    name: "koca-light-green",
    firstRowColor: "rgb(198,239,206)",
    secondRowColor: "",
  },
  {
    name: "koca-light-magenta",
    firstRowColor: "rgb(255,228,225)",
    secondRowColor: "",
  },
  {
    name: "koca-grey-blue",
    firstRowColor: "RGB(189,215,238)",
    secondRowColor: "RGB(237,237,237)",
  },
  {
    name: "koca-grey-purple",
    firstRowColor: "RGB(230,230,250)",
    secondRowColor: "RGB(217,217,217)",
  },
];

export function registerTheme(univerAPI) {
  const workbook = univerAPI.getActiveWorkbook();
  themeList.forEach((theme) => {
    const obj: any = {};
    if (theme.secondRowColor) {
      obj.firstRowStyle = {
        bg: {
          rgb: theme.secondRowColor,
        },
      };
    }
    if (theme.firstRowColor) {
      obj.secondRowStyle = {
        bg: {
          rgb: theme.firstRowColor,
        },
      };
    }
    workbook.registerRangeTheme(new RangeThemeStyle(theme.name, obj));
  });
}

const themes = import.meta.glob("./*.ts", { eager: true });
export const presetThemes = Object.entries(themes).map(([key, value]) => {
  return value.default;
});
