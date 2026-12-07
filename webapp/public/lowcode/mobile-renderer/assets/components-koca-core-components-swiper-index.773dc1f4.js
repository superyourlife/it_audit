import { _ as _props, g as mixin, as as createVideoContext, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, l as createElementBlock, p as renderList, j as createCommentVNode, f as createTextVNode, t as toDisplayString, F as Fragment, z as normalizeClass, k as renderSlot, i as index$h, y as index$r, at as index$e, q as index$j, al as SwiperItem, am as Swiper } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import "./video.aeba19b1.js";
import "./text.99ce2b32.js";
import "./swiper-item.83fd0f5a.js";
import "./swiper.c12304a9.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const logo = "data:image/png;base64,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";
const koca = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAARsAAABkCAYAAAC2LpSBAAAACXBIWXMAAC4jAAAuIwF4pT92AAAGYGlUWHRYTUw6Y29tLmFkb2JlLnhtcAAAAAAAPD94cGFja2V0IGJlZ2luPSLvu78iIGlkPSJXNU0wTXBDZWhpSHpyZVN6TlRjemtjOWQiPz4gPHg6eG1wbWV0YSB4bWxuczp4PSJhZG9iZTpuczptZXRhLyIgeDp4bXB0az0iQWRvYmUgWE1QIENvcmUgNi4wLWMwMDYgNzkuZGFiYWNiYiwgMjAyMS8wNC8xNC0wMDozOTo0NCAgICAgICAgIj4gPHJkZjpSREYgeG1sbnM6cmRmPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5LzAyLzIyLXJkZi1zeW50YXgtbnMjIj4gPHJkZjpEZXNjcmlwdGlvbiByZGY6YWJvdXQ9IiIgeG1sbnM6eG1wPSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvIiB4bWxuczpkYz0iaHR0cDovL3B1cmwub3JnL2RjL2VsZW1lbnRzLzEuMS8iIHhtbG5zOnBob3Rvc2hvcD0iaHR0cDovL25zLmFkb2JlLmNvbS9waG90b3Nob3AvMS4wLyIgeG1sbnM6eG1wTU09Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9tbS8iIHhtbG5zOnN0RXZ0PSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvc1R5cGUvUmVzb3VyY2VFdmVudCMiIHhtcDpDcmVhdG9yVG9vbD0iQWRvYmUgUGhvdG9zaG9wIDIyLjQgKE1hY2ludG9zaCkiIHhtcDpDcmVhdGVEYXRlPSIyMDIyLTA4LTI1VDE1OjM2OjQ3KzA4OjAwIiB4bXA6TW9kaWZ5RGF0ZT0iMjAyMi0wOS0yMFQxNDo0NzoxNSswODowMCIgeG1wOk1ldGFkYXRhRGF0ZT0iMjAyMi0wOS0yMFQxNDo0NzoxNSswODowMCIgZGM6Zm9ybWF0PSJpbWFnZS9wbmciIHBob3Rvc2hvcDpDb2xvck1vZGU9IjMiIHBob3Rvc2hvcDpJQ0NQcm9maWxlPSJzUkdCIElFQzYxOTY2LTIuMSIgeG1wTU06SW5zdGFuY2VJRD0ieG1wLmlpZDo4OGU4NTEzMC1kMTczLTQ3OGEtODM3OC1hZDU4MzNkNDA4MDYiIHhtcE1NOkRvY3VtZW50SUQ9ImFkb2JlOmRvY2lkOnBob3Rvc2hvcDozYmM3MWY5Yi01NGJiLWZhNDAtYWFiYS1iMzM0Y2Q3MWYxOTQiIHhtcE1NOk9yaWdpbmFsRG9jdW1lbnRJRD0ieG1wLmRpZDpkOTUxZGY3MS04MzliLTRkNzItYTJjZS00ZmRhZGI2MTIxNjIiPiA8eG1wTU06SGlzdG9yeT4gPHJkZjpTZXE+IDxyZGY6bGkgc3RFdnQ6YWN0aW9uPSJjcmVhdGVkIiBzdEV2dDppbnN0YW5jZUlEPSJ4bXAuaWlkOmQ5NTFkZjcxLTgzOWItNGQ3Mi1hMmNlLTRmZGFkYjYxMjE2MiIgc3RFdnQ6d2hlbj0iMjAyMi0wOC0yNVQxNTozNjo0NyswODowMCIgc3RFdnQ6c29mdHdhcmVBZ2VudD0iQWRvYmUgUGhvdG9zaG9wIDIyLjQgKE1hY2ludG9zaCkiLz4gPHJkZjpsaSBzdEV2dDphY3Rpb249ImNvbnZlcnRlZCIgc3RFdnQ6cGFyYW1ldGVycz0iZnJvbSBhcHBsaWNhdGlvbi92bmQuYWRvYmUucGhvdG9zaG9wIHRvIGltYWdlL3BuZyIvPiA8cmRmOmxpIHN0RXZ0OmFjdGlvbj0ic2F2ZWQiIHN0RXZ0Omluc3RhbmNlSUQ9InhtcC5paWQ6ODhlODUxMzAtZDE3My00NzhhLTgzNzgtYWQ1ODMzZDQwODA2IiBzdEV2dDp3aGVuPSIyMDIyLTA5LTIwVDE0OjQ3OjE1KzA4OjAwIiBzdEV2dDpzb2Z0d2FyZUFnZW50PSJBZG9iZSBQaG90b3Nob3AgMjIuNCAoTWFjaW50b3NoKSIgc3RFdnQ6Y2hhbmdlZD0iLyIvPiA8L3JkZjpTZXE+IDwveG1wTU06SGlzdG9yeT4gPC9yZGY6RGVzY3JpcHRpb24+IDwvcmRmOlJERj4gPC94OnhtcG1ldGE+IDw/eHBhY2tldCBlbmQ9InIiPz6RBMkWAAAMu0lEQVR42u2d31XjSBPF73A4/fopg/VEsCIC7AjWE8HYEQxEAESAiUAmAjwRoIkATQRoI0Dz2i/sg8ofwthY3WpJ3dL9ncPZ4SyWpf5zVVXdVf0FA0BrHQGIAUwB/AVgIr9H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";
const pngs = {
  logo,
  koca
};
const props = {
  // 列表数组，元素可为字符串，如为对象可通过keyName指定目标属性名
  list: {
    type: Array,
    default: _props.swiper.list
  },
  // 是否显示面板指示器
  indicator: {
    type: Boolean,
    default: _props.swiper.indicator
  },
  // 指示器非激活颜色
  indicatorActiveColor: {
    type: String,
    default: _props.swiper.indicatorActiveColor
  },
  // 指示器的激活颜色
  indicatorInactiveColor: {
    type: String,
    default: _props.swiper.indicatorInactiveColor
  },
  // 指示器样式，可通过bottom，left，right进行定位
  indicatorStyle: {
    type: [String, Object],
    default: _props.swiper.indicatorStyle
  },
  // 指示器模式，line-线型，dot-点型
  indicatorMode: {
    type: String,
    default: _props.swiper.indicatorMode
  },
  // 是否自动切换
  autoplay: {
    type: Boolean,
    default: _props.swiper.autoplay
  },
  // 当前所在滑块的 index
  current: {
    type: [String, Number],
    default: _props.swiper.current
  },
  // 当前所在滑块的 item-id ，不能与 current 被同时指定
  currentItemId: {
    type: String,
    default: _props.swiper.currentItemId
  },
  // 滑块自动切换时间间隔
  interval: {
    type: [String, Number],
    default: _props.swiper.interval
  },
  // 滑块切换过程所需时间
  duration: {
    type: [String, Number],
    default: _props.swiper.duration
  },
  // 播放到末尾后是否重新回到开头
  circular: {
    type: Boolean,
    default: _props.swiper.circular
  },
  // 前边距，可用于露出前一项的一小部分，nvue和支付宝不支持
  previousMargin: {
    type: [String, Number],
    default: _props.swiper.previousMargin
  },
  // 后边距，可用于露出后一项的一小部分，nvue和支付宝不支持
  nextMargin: {
    type: [String, Number],
    default: _props.swiper.nextMargin
  },
  // 当开启时，会根据滑动速度，连续滑动多屏，支付宝不支持
  acceleration: {
    type: Boolean,
    default: _props.swiper.acceleration
  },
  // 同时显示的滑块数量，nvue、支付宝小程序不支持
  displayMultipleItems: {
    type: Number,
    default: _props.swiper.displayMultipleItems
  },
  // 指定swiper切换缓动动画类型，有效值：default、linear、easeInCubic、easeOutCubic、easeInOutCubic
  // 只对微信小程序有效
  easingFunction: {
    type: String,
    default: _props.swiper.easingFunction
  },
  // list数组中指定对象的目标属性名
  keyName: {
    type: String,
    default: _props.swiper.keyName
  },
  // 图片的裁剪模式
  imgMode: {
    type: String,
    default: _props.swiper.imgMode
  },
  // 组件高度
  height: {
    type: [String, Number],
    default: _props.swiper.height
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.swiper.bgColor
  },
  // 组件圆角，数值或带单位的字符串
  radius: {
    type: [String, Number],
    default: _props.swiper.radius
  },
  // 是否加载中（骨架屏展示方式）
  skeletonLoading: {
    type: Boolean,
    default: false
  },
  // 骨架屏展示时的logo
  skeletonLogo: {
    type: String,
    default: pngs.koca
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: _props.swiper.loading
  },
  // 是否显示标题，要求数组对象中有title属性
  showTitle: {
    type: Boolean,
    default: _props.swiper.showTitle
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-swiper",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      currentIndex: 0
    };
  },
  watch: {
    current(val, preVal) {
      if (val === preVal)
        return;
      this.currentIndex = val;
    }
  },
  computed: {
    itemStyle() {
      return (index2) => {
        const style = {};
        if (this.nextMargin && this.previousMargin) {
          style.borderRadius = uni.$koca.addUnit(this.radius);
          if (index2 !== this.currentIndex)
            style.transform = "scale(0.92)";
        }
        return style;
      };
    }
  },
  methods: {
    getItemType(item) {
      if (typeof item === "string")
        return uni.$koca.test.video(this.getSource(item)) ? "video" : "image";
      if (typeof item === "object" && this.keyName) {
        if (!item.type)
          return uni.$koca.test.video(this.getSource(item)) ? "video" : "image";
        if (item.type === "image")
          return "image";
        if (item.type === "video")
          return "video";
        return "image";
      }
    },
    // 获取目标路径，可能数组中为字符串，对象的形式，额外可指定对象的目标属性名keyName
    getSource(item) {
      if (!item)
        return "";
      if (typeof item === "string")
        return item;
      if (typeof item === "object" && this.keyName)
        return item[this.keyName];
      else
        uni.$koca.error("请按格式传递列表参数");
      return "";
    },
    // 轮播切换事件
    change(e) {
      const { current } = e.detail;
      this.pauseVideo(this.currentIndex);
      this.currentIndex = current;
      this.$emit("change", e.detail);
    },
    // 切换轮播时，暂停视频播放
    pauseVideo(index2) {
      const lastItem = this.getSource(this.list[index2]);
      if (uni.$koca.test.video(lastItem)) {
        const video = createVideoContext(`video-${index2}`, this);
        video.pause();
      }
    },
    // 当一个轮播item为视频时，获取它的视频海报
    getPoster(item) {
      return typeof item === "object" && item.poster ? item.poster : "";
    },
    // 点击某个item
    clickHandler(index2) {
      this.$emit("clicked", index2);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_image = index$r;
  const _component_v_uni_video = index$e;
  const _component_v_uni_text = index$j;
  const _component_v_uni_swiper_item = SwiperItem;
  const _component_kui_image = resolveComponent("kui-image");
  const _component_v_uni_swiper = Swiper;
  const _component_kui_swiper_indicator = resolveComponent("kui-swiper-indicator");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-swiper",
    style: normalizeStyle({
      backgroundColor: _ctx.bgColor,
      height: _ctx.$koca.addUnit(_ctx.height),
      borderRadius: _ctx.$koca.addUnit(_ctx.radius)
    })
  }, {
    default: withCtx(() => [
      _ctx.loading ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-swiper__loading"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_loading_icon, { mode: "circle" })
        ]),
        _: 1
      })) : (openBlock(), createBlock(_component_v_uni_swiper, {
        key: 1,
        class: "u-swiper__wrapper",
        style: normalizeStyle({
          height: _ctx.$koca.addUnit(_ctx.height)
        }),
        onChange: $options.change,
        circular: _ctx.circular,
        interval: _ctx.interval,
        duration: _ctx.duration,
        autoplay: _ctx.autoplay,
        current: _ctx.current,
        currentItemId: _ctx.currentItemId,
        previousMargin: _ctx.$koca.addUnit(_ctx.previousMargin),
        nextMargin: _ctx.$koca.addUnit(_ctx.nextMargin),
        acceleration: _ctx.acceleration,
        displayMultipleItems: _ctx.displayMultipleItems,
        easingFunction: _ctx.easingFunction
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.skeletonLoading ? [] : _ctx.list, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_swiper_item, {
              class: "u-swiper__wrapper__item",
              key: index2
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: "u-swiper__wrapper__item__wrapper",
                  style: normalizeStyle([$options.itemStyle(index2)])
                }, {
                  default: withCtx(() => [
                    $options.getItemType(item) === "image" ? (openBlock(), createBlock(_component_v_uni_image, {
                      key: 0,
                      class: "u-swiper__wrapper__item__wrapper__image",
                      src: $options.getSource(item),
                      mode: _ctx.imgMode,
                      onClick: ($event) => $options.clickHandler(index2),
                      style: normalizeStyle({
                        height: _ctx.$koca.addUnit(_ctx.height),
                        borderRadius: _ctx.$koca.addUnit(_ctx.radius)
                      })
                    }, null, 8, ["src", "mode", "onClick", "style"])) : createCommentVNode("", true),
                    $options.getItemType(item) === "video" ? (openBlock(), createBlock(_component_v_uni_video, {
                      key: 1,
                      class: "u-swiper__wrapper__item__wrapper__video",
                      id: `video-${index2}`,
                      "enable-progress-gesture": false,
                      src: $options.getSource(item),
                      poster: $options.getPoster(item),
                      title: _ctx.showTitle && _ctx.$koca.test.object(item) && item.title ? item.title : "",
                      style: normalizeStyle({
                        height: _ctx.$koca.addUnit(_ctx.height)
                      }),
                      controls: "",
                      onClick: ($event) => $options.clickHandler(index2)
                    }, null, 8, ["id", "src", "poster", "title", "style", "onClick"])) : createCommentVNode("", true),
                    _ctx.showTitle && _ctx.$koca.test.object(item) && item.title && _ctx.$koca.test.image($options.getSource(item)) ? (openBlock(), createBlock(_component_v_uni_text, {
                      key: 2,
                      class: "u-swiper__wrapper__item__wrapper__title u-line-1"
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(item.title), 1)
                      ]),
                      _: 2
                    }, 1024)) : createCommentVNode("", true)
                  ]),
                  _: 2
                }, 1032, ["style"])
              ]),
              _: 2
            }, 1024);
          }), 128)),
          (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.skeletonLoading ? 3 : 0, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_swiper_item, {
              class: "u-swiper__wrapper__item",
              key: index2
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: "u-swiper__wrapper__item__wrapper",
                  style: normalizeStyle([$options.itemStyle(index2)])
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { class: "position-a-full flex flex-center" }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_image, {
                          src: _ctx.skeletonLogo,
                          width: 136,
                          mode: "widthFix"
                        }, null, 8, ["src"])
                      ]),
                      _: 1
                    }),
                    createVNode(_component_v_uni_view, {
                      class: normalizeClass(["width-full swiper-skeleton", _ctx.skeletonLoading && "animate"]),
                      style: normalizeStyle({
                        height: _ctx.$koca.addUnit(_ctx.height)
                      })
                    }, null, 8, ["class", "style"])
                  ]),
                  _: 2
                }, 1032, ["style"])
              ]),
              _: 2
            }, 1024);
          }), 128))
        ]),
        _: 1
      }, 8, ["style", "onChange", "circular", "interval", "duration", "autoplay", "current", "currentItemId", "previousMargin", "nextMargin", "acceleration", "displayMultipleItems", "easingFunction"])),
      createVNode(_component_v_uni_view, {
        class: "u-swiper__indicator",
        style: normalizeStyle([_ctx.$koca.addStyle(_ctx.indicatorStyle)])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "indicator", {}, () => [
            !_ctx.loading && _ctx.indicator && !_ctx.showTitle || _ctx.skeletonLoading ? (openBlock(), createBlock(_component_kui_swiper_indicator, {
              key: 0,
              indicatorActiveColor: _ctx.indicatorActiveColor,
              indicatorInactiveColor: _ctx.indicatorInactiveColor,
              length: _ctx.list.length || (_ctx.skeletonLoading ? 3 : 0),
              current: $data.currentIndex,
              indicatorMode: _ctx.indicatorMode
            }, null, 8, ["indicatorActiveColor", "indicatorInactiveColor", "length", "current", "indicatorMode"])) : createCommentVNode("", true)
          ], true)
        ]),
        _: 3
      }, 8, ["style"])
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-76dbca72"]]);
export {
  index as default
};
