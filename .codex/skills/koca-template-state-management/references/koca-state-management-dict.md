---
name: koca-state-management-dict
description: KOCA TEMPLATE DictStore 的使用方法，包括获取字典数据、字典项翻译、组件中使用字典，以及自定义字典接口。
---

## 编写指南

DictStore 用于管理系统的字典数据，提供字典项获取和翻译功能。

### 导入和使用

```ts
import { useDictStoreWithOut } from "@szkingdom.koca/template/store";
const dictStore = useDictStoreWithOut();
```

### State 类型

```ts
export interface DictState {
  dict: Dict; // 缓存对象
  appsDict: IAppsDict; // 微前端多业务系统字典
  isMicroApp: boolean;
  loaded: boolean;
  useSysId?: boolean;
}
```

### 数据类型

```ts
export interface DictRecord {
  sysId?: string | number; // 系统 id
  orgCode: string; // 机构编号
  dictCode: string; // 字典代码: 如：1001
  dictName?: string; // 字典名称: 性别
  dictItem: string; // 字典项: 1
  dictItemName: string; // 字典项值: 男
  remark: string; // 备注
  [key: string]: any;
}

export interface Dict {
  [key: string]: DictRecord[];
}

// 微前端多业务系统，用 sysId 区分字典
export interface IAppsDict {
  [key: number]: {
    [key: string]: DictRecord[];
  };
}
```

### 获取字典数据

**获取所有字典数据：**

```ts
dictStore.dict;
```

**获取字典项列表：**

```ts
dictStore.getOpts(dictCode);

// 示例
// dictStore.getOpts("ID_TYPE")
// => [{dictCode: "ID_TYPE", dictItem: "00", dictItemName: "身份证", dictOrd: 0, orgCode: "-1", remark: ""}, ...]
```

**获取指定字典项翻译：**

```ts
dictStore.translate(dictCode, dictItem);

// 示例
// dictStore.translate("ID_TYPE", "00") => "身份证"
```

### 在组件中使用字典

**Select 组件单独使用：**

```html
<kui-select prop="idType" dict="ID_TYPE" ...></kui-select>
```

**在组合组件中使用：**

```vue
<template>
  <kui-page :form-prop="formProp" :table-prop="tableProp" ...> </kui-page>
</template>
<script>
  export default {
    data(){
      return{
        formProp:{
          items:[
            {
              mold: "select",
              prop: "idType",
              label: "213",
              dict: "ID_TYPE",
            },
          ]
        },
        tableProp:{
          items:[
            {
              mold: "select",
              prop: "dictType",
              label: "213213",
              dict: "DICT_TYPE",
              ...
            },
          ]
        }
      }
    }
  }
</script>
```

### 自定义字典接口

当项目的字典数据接口需要变更，或后端返回的字典数据不满足框架要求时，可以通过自定义字典接口实现。

**配置位置：** `${workspaceFolder}/src/config/internalConfig.ts`

**配置结构：**

```ts
export interface InternalConfig {
  dictDataHttpRequest?: (params: any, options: IKocaOptions) => Promise<DictRecord[]>;
}
```

**示例：适配不同的字典数据结构**

```ts
import { httpClient, IKocaOptions } from "@szkingdom.koca/template/utils";
import { DictRecord } from "@szkingdom.koca/template/store";

interface anotherDictShape {
  DICT_CODE: string;
  DICT_ITEM: string;
  DICT_ITEM_NAME: string;
  DICT_ORD: string;
  [k: string]: any;
}

const config: InternalConfig = {
  dictDataHttpRequest: async ({ orgCode = "-1" }): Promise<DictRecord[]> => {
    // 从另一接口获取字典数据，并转换为框架需要的结构
    const { data } = await httpClient.get("/dict-source", null, {
      isReturnNativeResponse: true,
    });
    return Object.values(data as Record<string, anotherDictShape[]>)
      .flat()
      .map((item) => ({
        ...item,
        orgCode,
        dictCode: item.DICT_CODE,
        dictItem: item.DICT_ITEM,
        dictItemName: item.DICT_ITEM_NAME,
        remark: "",
      }));
  },
};

export default config;
```

**关键点：**

- 必须返回 `DictRecord[]` 格式的数据
- 需要将后端数据转换为框架要求的格式
- `orgCode` 参数用于机构编号
