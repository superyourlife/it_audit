export const presetPageSize = [
  {
    label: "menu.auto",
    value: "CONTAIN",
  },
  {
    label: "A0 [841x1189 mm]",
    value: "A0",
    width: 841,
    height: 1189,
  },
  {
    label: "A1 [594x841 mm]",
    value: "A1",
    width: 594,
    height: 841,
  },
  {
    label: "A2 [420x594 mm]",
    value: "A2",
    width: 420,
    height: 594,
  },
  {
    label: "A3 [297x420 mm]",
    value: "A3",
    width: 297,
    height: 420,
  },
  {
    label: "A4 [210x297 mm]",
    value: "A4",
    width: 210,
    height: 297,
  },
  {
    label: "A5 [148x210 mm]",
    value: "A5",
    width: 148,
    height: 210,
  },
  {
    label: "A6 [105x148 mm]",
    value: "A6",
    width: 105,
    height: 148,
  },
  {
    label: "B0 [1000x1414 mm]",
    value: "B0",
    width: 1000,
    height: 1414,
  },
  {
    label: "B1 [707x1000 mm]",
    value: "B1",
    width: 707,
    height: 1000,
  },
  {
    label: "B2 [500x707 mm]",
    value: "B2",
    width: 500,
    height: 707,
  },
  {
    label: "B3 [353x500 mm]",
    value: "B3",
    width: 353,
    height: 500,
  },
  {
    label: "B4 [250x353 mm]",
    value: "B4",
    width: 250,
    height: 353,
  },
  {
    label: "B5 [176x250 mm]",
    value: "B5",
    width: 176,
    height: 250,
  },
  {
    label: "B6 [125x176 mm]",
    value: "B6",
    width: 125,
    height: 176,
  },
];

export function getPresetPage(presetName) {
  return presetPageSize.find((page) => page.value == presetName);
}

export const presetPagePadding = [
  {
    label: "page.padding.normal",
    value: "normal",
    icon: "PaddingIcon",
    top: 19.1,
    bottom: 19.1,
    left: 17.8,
    right: 17.8,
    header: 7.6,
    footer: 7.6,
  },
  {
    label: "page.padding.wide",
    value: "wide",
    icon: "PaddingWide",
    top: 25.4,
    bottom: 25.4,
    left: 25.4,
    right: 25.4,
    header: 12.7,
    footer: 12.7,
  },
  {
    label: "page.padding.narrow",
    value: "narrow",
    icon: "PaddingNarrow",
    top: 19.1,
    bottom: 19.1,
    left: 6.4,
    right: 6.4,
    header: 7.6,
    footer: 7.6,
  },
];

export function getPresetPadding(presetName) {
  return presetPagePadding.find((padding) => padding.value == presetName);
}

export const presetPageOrientation = [
  { label: "page.orientation.horizontal", value: "h", icon: "PageH" },
  { label: "page.orientation.vertical", value: "v", icon: "PageV" },
];

export const presetPageOrder = [
  {
    label: "page.order.rowFirst",
    value: "rowFirst",
    icon: "RowFirst",
  },
  {
    label: "page.order.colFirst",
    value: "colFirst",
    icon: "ColFirst",
  },
];

export const presetStripe = [
  {
    label: "stripe.none",
    value: "none",
  },
  {
    label: "stripe.iceBlue",
    value: "koca-ice-blue",
  },
  {
    label: "stripe.lightGrey",
    value: "koca-light-grey",
  },
  {
    label: "stripe.lightYellow",
    value: "koca-light-yellow",
  },
  {
    label: "stripe.lightGreen",
    value: "koca-light-green",
  },
  {
    label: "stripe.lightMagenta",
    value: "koca-light-magenta",
  },
  {
    label: "stripe.greyBlue",
    value: "koca-grey-blue",
  },
  {
    label: "stripe.greyPurple",
    value: "koca-grey-purple",
  },
];
