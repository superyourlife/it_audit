import preview from "/@/assets/images/koca-table.png";
import { useI18n } from "@szkingdom.koca/template/hooks";

const { t } = useI18n();

export default {
  themeName: t("attr.theme.kocaTable.name"),
  preview: preview,
  block: [
    {
      label: t("attr.theme.kocaTable.default"),
      style: {
        ff: "SimHei",
        fs: 9,
        bl: 0,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.titleLarge"),
      style: {
        ff: "SimHei",
        fs: 16,
        bl: 1,
        cl: {
          rgb: "#000000",
        },
        bd: {},
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.titleSmall"),
      style: {
        ff: "SimHei",
        fs: 14.5,
        bl: 1,
        cl: {
          rgb: "#000000",
        },
        bg: {
          rgb: "#F7F9FB",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
        },
        ht: 1,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.header"),
      style: {
        ff: "SimHei",
        fs: 11,
        bl: 1,
        cl: {
          rgb: "#000000",
        },
        bg: {
          rgb: "#F7F9FB",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.body"),
      style: {
        ff: "SimHei",
        fs: 10.5,
        bl: 0,
        cl: {
          rgb: "#000000",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.highlight"),
      style: {
        ff: "SimHei",
        fs: 10,
        bl: 0,
        cl: {
          rgb: "#0066ff",
        },
        bd: {},
        ht: 3,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.kocaTable.assist"),
      style: {
        ff: "SimHei",
        fs: 10.5,
        bl: 0,
        cl: {
          rgb: "#0066ff",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#EDF0F6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
  ],
};
