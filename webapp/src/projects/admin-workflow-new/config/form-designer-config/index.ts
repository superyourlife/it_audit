type FormDesignerConfig = {
  designer: {
    business: {
      // 在api目录下添加自定义的api
      // api: any;
      // 在global-content目录下添加自定义的global-content
      // globalContent: any;
    };
    design: {
      autoSaveInterval: number;
    };
    RendererPublicPath: string;
    // 高码组件开关
    withHighCode: boolean;
  };
  skeleton: {
    topArea: {
      page: {
        showOnly: boolean;
        pageName: string;
      };
      history: boolean;
    };
    leftArea: {
      bizCompPane: boolean;
      fieldCompPane: boolean;
      hcCompPane: boolean;
    };
  };
};
export default {
  // designer: {
  //   withHighCode: false,
  // },
  // skeleton: {
  //   leftArea: {
  //     bizCompPane: false,
  //   },
  // },
} as FormDesignerConfig;
