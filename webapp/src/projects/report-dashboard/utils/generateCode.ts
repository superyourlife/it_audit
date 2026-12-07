import stringifyObject from "stringify-object";

export function generateFullCode(biState, isFixed = false) {
  const data = JSON.parse(JSON.stringify(biState));
  const prettyConfig = stringifyObject(data, {
    indent: "  ",
    singleQuotes: false,
  });
  // 手动调整缩进，确保config对象内容正确缩进
  const indentedConfig = prettyConfig
    .split("\n")
    .map((line, index) => {
      if (index === 0) return line; // 第一行不需要额外缩进
      return line ? `    ${line}` : line; // 为非空行添加4个空格的缩进
    })
    .join("\n");

  // 大屏代码
  const fixedCode = `import { defineComponent, provide, ref, computed } from "vue";
import FixedRenderer from "/@/projects/report-dashboard/components/fixed-renderer";

export default defineComponent({
  setup() {
    const schema = ref<any>(${indentedConfig});
    
    const dashboardMeta = computed(() => {
      return {
        isFixed: schema.value?.settings?.isFixed ?? false,
        width: schema.value?.settings?.width ?? 1920,
        height: schema.value?.settings?.height ?? 1080,
      };
    });

    provide("settings", computed(() => schema.value.settings))
    
    return () => {
      return (
        <FixedRenderer
          layout={schema.value.layout}
          settings={schema.value.settings}
          dashboardMeta={dashboardMeta.value}
        />
      );
    };
  },
});
  `;

  // 仪表盘代码
  const code = `import { defineComponent, provide, ref, computed } from "vue";
import GridRenderer from "/@/projects/report-dashboard/components/grid-renderer";

export default defineComponent({
  setup() {
    const schema = ref<any>(${indentedConfig});

    provide("settings", computed(() => schema.value.settings))
    
    return () => {
      return (
        <GridRenderer
          layout={schema.value.layout}
          settings={schema.value.settings}
          is-draggable={false}
          is-resizable={false}
        />
      );
    };
  },
});
  `;
  return isFixed ? fixedCode : code;
}

export function generateViewCode(target) {
  const data = JSON.parse(JSON.stringify(target));
  const prettyConfig = stringifyObject(data.config, {
    indent: "  ",
    singleQuotes: false,
  });

  // 手动调整缩进，确保config对象内容正确缩进
  const indentedConfig = prettyConfig
    .split("\n")
    .map((line, index) => {
      if (index === 0) return line; // 第一行不需要额外缩进
      return line ? `  ${line}` : line; // 为非空行添加2个空格的缩进
    })
    .join("\n");

  const code = `import BiView from "/@/projects/report-dashboard/components/bi-view";

<BiView
  id="${target.i}"
  config={${indentedConfig}}
/>
`;
  return code;
}

export function generateTheme(target, t) {
  const data = JSON.parse(JSON.stringify(target));
  data.name = t('reportDashboard.generateCode.themeNamePlaceholder');
  data.value = t('reportDashboard.generateCode.themeValuePlaceholder');
  const prettyConfig = stringifyObject(data, {
    indent: "  ",
    singleQuotes: false,
  });
  // 手动调整缩进，确保config对象内容正确缩进
  const indentedConfig = prettyConfig
    .split("\n")
    .map((line, index) => {
      if (index === 0) return line; // 第一行不需要额外缩进
      return line ? `  ${line}` : line; // 为非空行添加2个空格的缩进
    })
    .join("\n");

  const code = `export default ${indentedConfig}
  `;
  return code;
}
