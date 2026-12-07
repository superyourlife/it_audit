import { ProjectConfig } from "@szkingdom.koca/template/types/config";
import { AxiosClass } from "@szkingdom.koca/template/utils/http/request";
import type {
  ComponentRenderProxy,
  VNode,
  VNodeChild,
  ComponentPublicInstance,
  FunctionalComponent,
  PropType as VuePropType,
} from "vue";

declare global {
  const __APP_INFO__: {
    pkg: {
      name: string;
      version: string;
      dependencies: Recordable<string>;
      devDependencies: Recordable<string>;
    };
    lastBuildTime: string;
    deployVersion: string;
  };
  const __DISABLE_STATIC_IMPORT__: "true" | "false";
  // business wechat
  const WwLogin: any;

  // vue
  declare type PropType<T> = VuePropType<T>;
  declare type VueNode = VNodeChild | JSX.Element;

  export type Writable<T> = {
    -readonly [P in keyof T]: T[P];
  };

  declare type Nullable<T> = T | null;
  declare type NonNullable<T> = T extends null | undefined ? never : T;
  declare type Recordable<T = any> = Record<string, T>;
  declare interface ReadonlyRecordable<T = any> {
    readonly [key: string]: T;
  }
  declare interface Indexable<T = any> {
    [key: string]: T;
  }
  declare type DeepPartial<T> = {
    [P in keyof T]?: DeepPartial<T[P]>;
  };
  declare type TimeoutHandle = ReturnType<typeof setTimeout>;
  declare type IntervalHandle = ReturnType<typeof setInterval>;

  declare interface ChangeEvent extends Event {
    target: HTMLInputElement;
  }

  declare interface WheelEvent {
    path?: EventTarget[];
  }
  interface ImportMetaEnv extends ViteEnv {
    __: unknown;
  }

  declare interface ViteEnv {
    VITE_PORT: number;
    VITE_USE_MOCK: boolean;
    VITE_USE_PXTOREM?: boolean;
    VITE_PUBLIC_PATH: string;
    VITE_GLOB_APP_TITLE: string;
    VITE_GLOB_APP_SHORT_NAME: string;
    VITE_USE_CDN: boolean;
    VITE_DROP_CONSOLE: boolean;
    VITE_BUILD_COMPRESS: "gzip" | "brotli" | "none";
    VITE_BUILD_COMPRESS_DELETE_ORIGIN_FILE: boolean;
    VITE_LEGACY: boolean;
    VITE_USE_IMAGEMIN: boolean;
    VITE_GENERATE_UI: string;
    VITE_GLOB_APP_CONFIG: Recordable;
  }

  declare function parseInt(s: string | number, radix?: number): number;

  declare function parseFloat(string: string | number): number;

  namespace JSX {
    // tslint:disable no-empty-interface
    type Element = VNode;
    // tslint:disable no-empty-interface
    type ElementClass = ComponentRenderProxy;
    interface ElementAttributesProperty {
      $props: any;
    }
    interface IntrinsicElements {
      [elem: string]: any;
    }
    interface IntrinsicAttributes {
      [elem: string]: any;
    }
  }

  interface ResponsiveStorage {
    layout: {
      layout?: string;
      fullContent?: boolean;
    };
    screen: {
      contentHeight?: number;
    };
  }

  declare interface GlobalPropertiesApi {
    $http: AxiosClass;
    $message: (typeof import("element-plus"))["ElMessage"];
    $notify: (typeof import("element-plus"))["ElNotification"];
    $msgbox: (typeof import("element-plus"))["ElMessageBox"];
    $messageBox: (typeof import("element-plus"))["ElMessageBox"];
    $alert: (typeof import("element-plus"))["ElMessageBox"]["alert"];
    $confirm: (typeof import("element-plus"))["ElMessageBox"]["confirm"];
    $prompt: (typeof import("element-plus"))["ElMessageBox"]["prompt"];
    $loading: (typeof import("element-plus"))["ElLoadingService"];
    $t: (key: string) => string;
    $dict: import("@szkingdom.koca/template/store/modules/dict").DictStoreType;
    $app: import("@szkingdom.koca/template/store/modules/app").AppStoreType;
    $user: import("@szkingdom.koca/template/store/modules/user").UserStoreType;
    $permission: import("@szkingdom.koca/template/store/modules/permission").PermissionStoreType;
    $storage: ResponsiveStorage;
    $config: ProjectConfig;
    __POWERED_BY_QIANKUN__: boolean;
  }

  // 继承 ComponentInternalInstance 接口
  declare interface ICurrentInstance extends ComponentInternalInstance {
    appContext: {
      config: { globalProperties: GlobalPropertiesApi };
    };
  }
}

declare module "vue" {
  export type JSXComponent<Props = any> =
    | { new (): ComponentPublicInstance<Props> }
    | FunctionalComponent<Props>;

  // Read more: https://github.com/vuejs/core/issues/5336
  // 全局属性拓展
  export interface ComponentCustomProperties extends GlobalPropertiesApi {
    [key: string]: any;
  }
}
