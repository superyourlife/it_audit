import { computed, inject } from "vue";
import { IComponentGroup } from "@/projects/report-dashboard/types";

export default function (settingsRef?: any, t?: any) {
  const settings = inject("settings", settingsRef) as any;
  t = inject("t") || t;

  const basicGroups = computed<IComponentGroup[]>(() => {
    const isFixed = !!settings.value?.isFixed;
    return [
      {
        groupName: t("reportDashboard.componentsList.groups.controls"),
        components: [
          !isFixed && {
            label: t("reportDashboard.componentsList.labels.queryControl"),
            value: "BiForm",
            rect: { w: 12, h: 3 },
            icon: "bi-form",
            dataPanel: false,
          },
          !isFixed && {
            label: t("reportDashboard.componentsList.labels.frame"),
            value: "BiFrame",
            rect: {
              w: 12,
              h: 6,
            },
            icon: "iframe",
            dataPanel: false,
          },
          !isFixed && {
            label: t("reportDashboard.biTabView.tabNamePrefix"),
            value: "BiTab",
            rect: {
              w: 12,
              h: 6,
            },
            icon: "bi-tab",
            dataPanel: false,
          },
          !isFixed && {
            label: t("reportDashboard.biCombineView.combineNamePrefix"),
            value: "BiCombine",
            rect: {
              w: 12,
              h: 6,
            },
            icon: "bi-combine-view",
            dataPanel: false,
          },
          {
            label: t("reportDashboard.componentsList.labels.text"),
            value: "BiText",
            icon: "bi-text",
            dataPanel: false,
            defaultConfig: {
              text: t("reportDashboard.componentsList.labels.textContent"),
              textStyle: {
                textAlign: "center",
              },
            },
            fixedRect: {
              w: 200,
              h: 40,
            },
          },
          isFixed && {
            label: t("reportDashboard.componentsList.labels.image"),
            value: "BiImage",
            icon: "bi-image",
            dataPanel: false,
          },
          isFixed && {
            label: t("reportDashboard.componentsList.labels.currentTime"),
            value: "BiCurrentTime",
            icon: "bi-current-time",
            dataPanel: false,
            defaultConfig: {
              textStyle: {
                textAlign: "center",
              },
            },
            fixedRect: {
              w: 200,
              h: 40,
            },
          },
          isFixed && {
            label: t("reportDashboard.componentsList.labels.flipNumber"),
            value: "BiFlipNumber",
            icon: "bi-flip-number",
            hideEmpty: true,
            fixedRect: {
              w: 600,
              h: 200,
            },
          },
        ].filter(Boolean),
      },
      {
        groupName: t("reportDashboard.componentsList.groups.metrics"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.statsBoard"),
            value: "BiStats",
            position: "-188px -1676px",
          },
          {
            label: t("reportDashboard.componentsList.labels.statsTrend"),
            value: "BiStatsTrend",
            position: "-188px -1800px",
          },
          {
            label: t("reportDashboard.componentsList.labels.progress"),
            value: "BiProgress",
            icon: "bi-progress",
            fixedRect: {
              w: 200,
              h: 200,
            },
          },
        ],
      },
      {
        groupName: t("reportDashboard.componentsList.groups.lineArea"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.lineChart"),
            value: "KuiVeLine",
            icon: "kui-ve-line",
          },
          {
            label: t("reportDashboard.componentsList.labels.areaChart"),
            value: "KuiVeLine|area",
            icon: "kui-ve-line-area",
          },
          {
            label: t("reportDashboard.componentsList.labels.stackAreaChart"),
            value: "KuiVeLine|stackArea",
            icon: "kui-ve-line-stack",
          },
          {
            label: t("reportDashboard.componentsList.labels.percentStackArea"),
            value: "KuiVeLine|percentStackArea",
            icon: "kui-ve-line-percentstackarea",
          },
          {
            label: t("reportDashboard.componentsList.labels.mixedChart"),
            value: "KuiVeHistogram|combine",
            icon: "kui-ve-histogram-combine",
          },
        ],
      },
      {
        groupName: t("reportDashboard.componentsList.groups.barColumn"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.histogram"),
            value: "KuiVeHistogram",
            icon: "kui-ve-histogram",
          },
          {
            label: t("reportDashboard.componentsList.labels.stackHistogram"),
            value: "KuiVeHistogram|stack",
            icon: "kui-ve-histogram-stack",
          },
          {
            label: t("reportDashboard.componentsList.labels.percentStackHistogram"),
            value: "KuiVeHistogram|percentStack",
            icon: "kui-ve-histogram-percentstack",
          },
          // {
          //   label: "排行榜",
          //   value: "Rank",
          //   position: "-436px -2172px",
          // },
          {
            label: t("reportDashboard.componentsList.labels.barChart"),
            value: "KuiVeBar",
            icon: "kui-ve-bar",
          },
          {
            label: t("reportDashboard.componentsList.labels.stackBarChart"),
            value: "KuiVeBar|stack",
            icon: "kui-ve-bar-stack",
          },
          {
            label: t("reportDashboard.componentsList.labels.percentStackBarChart"),
            value: "KuiVeBar|percentStack",
            icon: "kui-ve-bar-percentstack",
          },
        ],
      },
      {
        groupName: t("reportDashboard.componentsList.groups.pieRing"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.pieChart"),
            value: "KuiVePie",
            icon: "kui-ve-pie",
          },
          {
            label: t("reportDashboard.componentsList.labels.roseChart"),
            value: "KuiVePie|rose",
            icon: "kui-ve-ring-rose",
          },
          {
            label: t("reportDashboard.componentsList.labels.ringChart"),
            value: "KuiVeRing",
            icon: "kui-ve-ring",
          },
          {
            label: t("reportDashboard.componentsList.labels.radarChart"),
            value: "KuiVeRadar",
            position: "-560px -1924px",
          },
        ],
      },
      {
        groupName: t("reportDashboard.componentsList.groups.others"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.table"),
            value: "BiTable",
            rect: { w: 12, h: 6 },
            position: "-64px -1800px",
          },
          {
            label: t("reportDashboard.componentsList.labels.map"),
            value: "KuiVeMap",
            icon: "kui-ve-map",
          },
          {
            label: t("reportDashboard.componentsList.labels.scatter"),
            value: "KuiVeScatter",
            position: "-684px -1800px",
          },
          {
            label: t("reportDashboard.componentsList.labels.wordcloud"),
            value: "KuiVeWordcloud",
            position: "-1056px -1676px",
          },
          {
            label: t("reportDashboard.componentsList.labels.heatmap"),
            value: "KuiVeHeatmap",
            icon: "kui-ve-heatmap",
          },
          {
            label: t("reportDashboard.componentsList.labels.sankey"),
            value: "KuiVeSankey",
            icon: "kui-ve-sankey",
          },
          // {
          //   label: "漏斗图",
          //   value: "KuiVeFunnel",
          //   position: "-808px -1676px",
          // },
          // {
          //   label: "K线图",
          //   value: "KuiVeCandle",
          //   position: "-436px -2792px",
          // },
        ],
      },
    ];
  });

  const advancedGroups = computed<IComponentGroup[]>(() => {
    return [
      {
        groupName: t("reportDashboard.componentsList.groups.reportModule"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.pivot"),
            value: "Pivot",
            position: "-64px -1676px",
            rect: { w: 12, h: 6 },
            dataPanel: false,
          },
          {
            label: t("reportDashboard.componentsList.labels.adhoc"),
            value: "Adhoc",
            position: "-64px -1800px",
            dataPanel: false,
          },
          {
            label: t("reportDashboard.componentsList.labels.dashboard"),
            value: "Dashboard",
            icon: "dashboard",
            dataPanel: false,
          },
          {
            label: t("reportDashboard.componentsList.labels.spreadsheet"),
            value: "Spreadsheet",
            icon: "excel",
            dataPanel: false,
          },
        ],
      },
    ];
  });

  const extendGroups = computed<IComponentGroup[]>(() => {
    return [
      {
        groupName: t("reportDashboard.componentsList.groups.extendGroup"),
        components: [
          {
            label: t("reportDashboard.componentsList.labels.exampleComponent"),
            value: "BiExample",
            icon: "dashboard",
            hideEmpty: true,
            defaultConfig: {
              // 拖入时的默认配置
              exampleText: "默认文本",
            },
          },
        ],
      },
    ];
  });

  const panelGroups = computed(() => {
    return [
      {
        tabName: t("reportDashboard.componentsList.tabs.basic"),
        tabCode: "basic",
        groups: basicGroups.value,
      },
      {
        tabName: t("reportDashboard.componentsList.tabs.extend"),
        tabCode: "extend",
        groups: extendGroups.value,
      },
      {
        tabName: t("reportDashboard.componentsList.tabs.advanced"),
        tabCode: "advanced",
        groups: advancedGroups.value,
      },
    ];
  });

  return {
    basicGroups,
    panelGroups,
  };
}
