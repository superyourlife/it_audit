import { computed } from "vue";
import { IComponentConfig, IComponentGroup } from "@/projects/report-dashboard/types";
import useCustomComponentsGroup from "/@/projects/report-dashboard/extend/customComponentsGroup";

const Assets = import.meta.glob("../assets/img/*.(png|svg)", {
  eager: true,
  as: "url",
});

export const AssetsMap = Object.keys(Assets).reduce((map, key) => {
  const name = key!.match(/img\/(.+)\.(png|svg)/)?.[1] || "";
  map[name] = Assets[key];
  return map;
}, {});

export const useCompConfig = (componentType?: any, settingsRef?: any, t?) => {
  const { panelGroups } = useCustomComponentsGroup(settingsRef, t);

  const allGroups = computed(() => {
    return panelGroups.value.reduce((arr: IComponentGroup[], panel) => {
      arr.push(...panel.groups);
      return arr;
    }, []);
  });

  const compConfig = computed(() => {
    if (!componentType || !componentType?.value) return null;
    return getCompConfig(componentType.value);
  });

  // 获取无法配置dataPanel的组件类型，这些组件不会在联动面板中展示
  const disableLinkType = computed(() => {
    const r = new Set();
    allGroups.value.forEach((group) => {
      group.components.forEach((item: IComponentConfig) => {
        if (item.dataPanel === false && item.value !== "BiTab") {
          r.add(item.value);
        }
      });
    });
    return r;
  });

  const getCompConfig = (type) => {
    let r: any = null;
    allGroups.value.forEach((group) => {
      const target = group.components.find((i: IComponentConfig) => i.value === type);
      if (target) {
        r = target;
      }
    });
    return r;
  };

  return {
    compConfig,
    getCompConfig,
    disableLinkType,
  };
};
