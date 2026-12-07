import preview from "/@/assets/images/refreshingTech.png";
import { useI18n } from "@szkingdom.koca/template/hooks";

const { t } = useI18n();

export default {
  themeName: t("attr.theme.refreshingTech.name"),
  preview: preview,
  block: [
    {
      label: t("attr.theme.refreshingTech.default"),
      style: {
        ff: "SimHei",
        fs: 9,
        bl: 0,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.titleLarge"),
      style: {
        ff: "SimHei",
        fs: 16,
        bl: 1,
        cl: {
          rgb: "#2b3542",
        },
        bd: {},
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.titleSmall"),
      style: {
        ff: "SimHei",
        fs: 14.5,
        bl: 1,
        cl: {
          rgb: "#39a5f6",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.header"),
      style: {
        ff: "SimHei",
        fs: 11,
        bl: 1,
        cl: {
          rgb: "#39a5f6",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.body"),
      style: {
        ff: "SimHei",
        fs: 10.5,
        bl: 0,
        cl: {
          rgb: "#595959",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.highlight"),
      style: {
        ff: "SimHei",
        fs: 10,
        bl: 0,
        cl: {
          rgb: "#39a5f6",
        },
        bd: {},
        ht: 3,
        vt: 2,
      },
    },
    {
      label: t("attr.theme.refreshingTech.assist"),
      style: {
        ff: "SimHei",
        fs: 10.5,
        bl: 0,
        cl: {
          rgb: "#5ba7cd",
        },
        bd: {
          b: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          t: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          l: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
          r: {
            s: 1,
            cl: {
              rgb: "#39a5f6",
            },
          },
        },
        ht: 2,
        vt: 2,
      },
    },
  ],
};
