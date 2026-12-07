import { _ as _props, g as mixin, v as previewImage, x as getImageInfo, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, p as renderList, F as Fragment, n as normalizeStyle, e as createVNode, j as createCommentVNode, y as index$r, i as index$h } from "./index.11e532eb.js";
import "./resize-sensor.e7233ed3.js";
import "./swiper.c12304a9.js";
import "./swiper-item.83fd0f5a.js";
import "./movable-view.4d7c1637.js";
import "./image.37801764.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 图片地址，Array<String>|Array<Object>形式
  urls: {
    type: Array,
    default: _props.album.urls
  },
  // 指定从数组的对象元素中读取哪个属性作为图片地址
  keyName: {
    type: String,
    default: _props.album.keyName
  },
  // 单图时，图片长边的长度
  singleSize: {
    type: [String, Number],
    default: _props.album.singleSize
  },
  // 多图时，图片边长
  multipleSize: {
    type: [String, Number],
    default: _props.album.multipleSize
  },
  // 多图时，图片水平和垂直之间的间隔
  space: {
    type: [String, Number],
    default: _props.album.space
  },
  // 单图时，图片缩放裁剪的模式
  singleMode: {
    type: String,
    default: _props.album.singleMode
  },
  // 多图时，图片缩放裁剪的模式
  multipleMode: {
    type: String,
    default: _props.album.multipleMode
  },
  // 最多展示的图片数量，超出时最后一个位置将会显示剩余图片数量
  maxCount: {
    type: [String, Number],
    default: _props.album.maxCount
  },
  // 是否可以预览图片
  previewFullImage: {
    type: Boolean,
    default: _props.album.previewFullImage
  },
  // 每行展示图片数量，如设置，singleSize和multipleSize将会无效
  rowCount: {
    type: [String, Number],
    default: _props.album.rowCount
  },
  // 超出maxCount时是否显示查看更多的提示
  showMore: {
    type: Boolean,
    default: _props.album.showMore
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-album",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 单图的宽度
      singleWidth: 0,
      // 单图的高度
      singleHeight: 0,
      // 单图时，如果无法获取图片的尺寸信息，让图片宽度默认为容器的一定百分比
      singlePercent: 0.6
    };
  },
  watch: {
    urls: {
      immediate: true,
      handler(newVal) {
        if (newVal.length === 1) {
          this.getImageRect();
        }
      }
    }
  },
  computed: {
    imageStyle() {
      return (index1, index2) => {
        const { space, rowCount, multipleSize, urls } = this, { addUnit, addStyle } = uni.$koca, rowLen = this.showUrls.length;
        this.urls.length;
        const style = {
          marginRight: addUnit(space),
          marginBottom: addUnit(space)
        };
        if (index1 === rowLen)
          style.marginBottom = 0;
        if (index2 === rowCount || index1 === rowLen && index2 === this.showUrls[index1 - 1].length)
          style.marginRight = 0;
        return style;
      };
    },
    // 将数组划分为二维数组
    showUrls() {
      const arr = [];
      this.urls.map((item, index2) => {
        if (index2 + 1 <= this.maxCount) {
          const itemIndex = Math.floor(index2 / this.rowCount);
          if (!arr[itemIndex]) {
            arr[itemIndex] = [];
          }
          arr[itemIndex].push(item);
        }
      });
      return arr;
    },
    imageWidth() {
      return uni.$koca.addUnit(
        this.urls.length === 1 ? this.singleWidth : this.multipleSize
      );
    },
    imageHeight() {
      return uni.$koca.addUnit(
        this.urls.length === 1 ? this.singleHeight : this.multipleSize
      );
    },
    // 此变量无实际用途，仅仅是为了利用computed特性，让其在urls长度等变化时，重新计算图片的宽度
    // 因为用户在某些特殊的情况下，需要让文字与相册的宽度相等，所以这里事件的形式对外发送
    albumWidth() {
      let width = 0;
      if (this.urls.length === 1) {
        width = this.singleWidth;
      } else {
        width = this.showUrls[0].length * this.multipleSize + this.space * (this.showUrls[0].length - 1);
      }
      this.$emit("albumWidth", width);
      return width;
    }
  },
  methods: {
    // 预览图片
    onPreviewTap(url) {
      const urls = this.urls.map((item) => {
        return this.getSrc(item);
      });
      previewImage({
        current: url,
        urls
      });
    },
    // 获取图片的路径
    getSrc(item) {
      return uni.$koca.test.object(item) ? this.keyName && item[this.keyName] || item.src : item;
    },
    // 单图时，获取图片的尺寸
    // 在小程序中，需要将网络图片的的域名添加到小程序的download域名才可能获取尺寸
    // 在没有添加的情况下，让单图宽度默认为盒子的一定宽度(singlePercent)
    getImageRect() {
      const src = this.getSrc(this.urls[0]);
      getImageInfo({
        src,
        success: (res) => {
          const isHorizotal = res.width >= res.height;
          this.singleWidth = isHorizotal ? this.singleSize : res.width / res.height * this.singleSize;
          this.singleHeight = !isHorizotal ? this.singleSize : res.height / res.width * this.singleWidth;
        },
        fail: () => {
          this.getComponentWidth();
        }
      });
    },
    // 获取组件的宽度
    async getComponentWidth() {
      await uni.$koca.sleep(30);
      this.$uGetRect(".u-album__row").then((size) => {
        this.singleWidth = size.width * this.singlePercent;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_image = index$r;
  const _component_kui_text = resolveComponent("kui-text");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-album" }, {
    default: withCtx(() => [
      (openBlock(true), createElementBlock(Fragment, null, renderList($options.showUrls, (arr, index2) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          class: "u-album__row",
          ref_for: true,
          ref: "u-album__row",
          forComputedUse: $options.albumWidth,
          key: index2
        }, {
          default: withCtx(() => [
            (openBlock(true), createElementBlock(Fragment, null, renderList(arr, (item, index1) => {
              return openBlock(), createBlock(_component_v_uni_view, {
                class: "u-album__row__wrapper",
                key: index1,
                style: normalizeStyle([$options.imageStyle(index2 + 1, index1 + 1)]),
                onClick: ($event) => _ctx.previewFullImage ? $options.onPreviewTap($options.getSrc(item)) : ""
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_image, {
                    src: $options.getSrc(item),
                    mode: _ctx.urls.length === 1 ? $options.imageHeight > 0 ? _ctx.singleMode : "widthFix" : _ctx.multipleMode,
                    style: normalizeStyle([
                      {
                        width: $options.imageWidth,
                        height: $options.imageHeight
                      }
                    ])
                  }, null, 8, ["src", "mode", "style"]),
                  _ctx.showMore && _ctx.urls.length > _ctx.rowCount * $options.showUrls.length && index2 === $options.showUrls.length - 1 && index1 === $options.showUrls[$options.showUrls.length - 1].length - 1 ? (openBlock(), createBlock(_component_v_uni_view, {
                    key: 0,
                    class: "u-album__row__wrapper__text"
                  }, {
                    default: withCtx(() => [
                      createVNode(_component_kui_text, {
                        text: `+${_ctx.urls.length - _ctx.maxCount}`,
                        color: "#fff",
                        size: _ctx.multipleSize * 0.3,
                        align: "center",
                        customStyle: "justify-content: center"
                      }, null, 8, ["text", "size"])
                    ]),
                    _: 1
                  })) : createCommentVNode("", true)
                ]),
                _: 2
              }, 1032, ["style", "onClick"]);
            }), 128))
          ]),
          _: 2
        }, 1032, ["forComputedUse"]);
      }), 128))
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-5acba4d0"]]);
export {
  index as default
};
