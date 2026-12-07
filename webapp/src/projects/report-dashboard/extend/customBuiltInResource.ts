import type { ComposerTranslation } from 'vue-i18n';

export default (t: ComposerTranslation) => [
  {
    label: t("reportDashboard.setters.builtinResources.borders"),
    list: [
      "static:border1.png",
      "static:border2.png",
      "static:border3.png",
      "static:border4.png",
      "static:border5.png",
      "static:border6.png",
      "static:border7.png",
      "static:border8.png",
    ],
  },
  {
    label: t("reportDashboard.setters.builtinResources.titleFrames"),
    list: [
      "static:title1.png",
      "static:title2.png",
      "static:title3.png",
      "static:title4.png",
      "static:title5.png",
      "static:title6.png",
      "static:title7.png",
    ],
  },
  {
    label: t("reportDashboard.setters.builtinResources.backgrounds"),
    list: [
      "static:bg1.png",
      "static:bg2.png",
      "static:bg3.png",
      "static:bg4.png",
      "static:bg5.png",
      "static:bg6.png",
      "static:bg7.png",
      "static:bg8.png",
    ],
  },
];
