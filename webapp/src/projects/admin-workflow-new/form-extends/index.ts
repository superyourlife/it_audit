import componentsMap from "./components";
import materialMap from "./material";

import mobileComponentsMap from "./mobile/components";
import mobileFileProvidersMap from "./mobile/file-providers";

export const extendComponentsMap = componentsMap;

export const extendMaterialMap: any = materialMap;

// 输入组件，用于在流程设计的中可作为数据项的组件
export const dataEntryCompSet = new Set([]);

// pc端对应的移动端组件：直接在./mobile/components/custom文件夹下添加pc端同名组件即可
export const extendMobileComponentsMap = mobileComponentsMap;

export const extendMobileFileProvidersMap = mobileFileProvidersMap;
