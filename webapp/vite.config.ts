/*
 * @Author: penghq penghq@szkingdom.com
 * @Date: 2024-06-20 14:21:49
 * @LastEditors: penghq penghq@szkingdom.com
 * @LastEditTime: 2024-07-29 18:48:42
 * @FilePath: /template-v3/vite.config.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import defineApplicationConfig from "@szkingdom.koca/bundler-vite";
import { createSvgIconsPlugin } from "vite-plugin-svg-icons";
// }
//   return resolve(process.cwd(), ".", dir);
// function pathResolve(dir: string) {
// import { resolve } from "path";
import postCssPxToRem from "postcss-pxtorem";
// import defineApplicationConfig from "./internal/build/dist/vite.base.config.mjs";
import { resolve } from "path";
import { AntDesignVueResolver } from "unplugin-vue-components/resolvers";
import Components from "unplugin-vue-components/vite";
import minifyPublicJson from "./config/plugins/minify-public-json";
// import defineApplicationConfig from "./internal/build/dist/vite.base.config";

export default defineApplicationConfig({
  resolve: {
    alias: [],
  },
  /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */

  plugins: [
    createSvgIconsPlugin({
      // Specify the icon folder to be cached
      iconDirs: [resolve(process.cwd(), "src/assets/icons")],
      // Specify symbolId format
      symbolId: "icon-[dir]-[name]",
    }),
    Components({
      resolvers: [
        AntDesignVueResolver({
          importStyle: false, // css in js
        }),
      ],
    }),
    minifyPublicJson(),
  ],
  /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
  build: {
    rollupOptions: {
      input: {
        entry: resolve(__dirname, "index.html"),
        /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */
        card: resolve(__dirname, "card.html"),
        renderer: resolve(__dirname, "renderer.html"),
        bi: resolve(__dirname, "bi.html"),
        /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
      },
    },
  },
  optimizeDeps: {
    // 在预构建中强制包含或排除的项
    // 默认情况下，不在 node_modules 中的，链接的包不会被预构建。使用此选项可强制预构建链接的包// @iconify/iconify: The dependency is dynamically and virtually loaded by @purge-icons/generated, so it needs to be specified explicitly
    include: [
      /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */
      "@szkingdom.koca/lowcode-engine",
      "dayjs",
      "dayjs/plugin/*.js",
      "compress-json",
      "virtual:svg-icons-register",
      /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
    ],
    exclude: [
      /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */
      "@szkingdom.koca/eco-client-sdk/lowcode",
      "@szkingdom.koca.plugin/eco-component-card",
      /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
    ],
  },
  css: {
    /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_START__  IDENTIFIER TAG  FORBIDDEN DELETE */
    preprocessorOptions: {
      scss: {
        additionalData: `
        @use "/src/assets/config/config.scss" as *;
        $--color-primary: #4A83dc;
        `,
      },
    },
    /**  __INJECT_EXTRA_VITE_CONFIG_HELPER_END__  IDENTIFIER TAG  FORBIDDEN DELETE */
  },
});
