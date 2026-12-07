import { Y as chooseFile$1, W as chooseVideo, V as chooseImage, _ as _props, g as mixin, v as previewImage, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, l as createElementBlock, p as renderList, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, h as withModifiers, F as Fragment, k as renderSlot, z as normalizeClass, y as index$r, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./resize-sensor.e7233ed3.js";
import "./swiper.c12304a9.js";
import "./swiper-item.83fd0f5a.js";
import "./movable-view.4d7c1637.js";
import "./image.37801764.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
function pickExclude(obj, keys) {
  if (!["[object Object]", "[object File]"].includes(Object.prototype.toString.call(obj))) {
    return {};
  }
  return Object.keys(obj).reduce((prev, key) => {
    if (!keys.includes(key)) {
      prev[key] = obj[key];
    }
    return prev;
  }, {});
}
function formatImage(res) {
  return res.tempFiles.map((item) => ({
    ...pickExclude(item, ["path"]),
    type: "image",
    url: item.path,
    thumb: item.path,
    size: item.size,
    name: item.name
  }));
}
function formatVideo(res) {
  return [
    {
      ...pickExclude(res, ["tempFilePath", "thumbTempFilePath", "errMsg"]),
      type: "video",
      url: res.tempFilePath,
      thumb: res.thumbTempFilePath,
      size: res.size,
      name: res.name
    }
  ];
}
function formatFile(res) {
  return res.tempFiles.map((item) => ({
    ...pickExclude(item, ["path"]),
    url: item.path,
    size: item.size,
    name: item.name,
    type: item.type
  }));
}
function chooseFile({
  accept,
  multiple,
  capture,
  compressed,
  maxDuration,
  sizeType,
  camera,
  maxCount
}) {
  return new Promise((resolve, reject) => {
    switch (accept) {
      case "image":
        chooseImage({
          count: multiple ? Math.min(maxCount, 9) : 1,
          sourceType: capture,
          sizeType,
          success: (res) => resolve(formatImage(res)),
          fail: reject
        });
        break;
      case "video":
        chooseVideo({
          sourceType: capture,
          compressed,
          maxDuration,
          camera,
          success: (res) => resolve(formatVideo(res)),
          fail: reject
        });
        break;
      case "file":
        chooseFile$1({
          count: multiple ? maxCount : 1,
          type: accept,
          success: (res) => resolve(formatFile(res)),
          fail: reject
        });
        break;
      default:
        chooseFile$1({
          count: multiple ? maxCount : 1,
          type: "all",
          success: (res) => resolve(formatFile(res)),
          fail: reject
        });
    }
  });
}
const _mixin = {
  watch: {
    // 监听accept的变化，判断是否符合个平台要求
    // 只有微信小程序才支持选择媒体，文件类型，所以这里做一个判断提示
    accept: {
      immediate: true,
      handler(val) {
        if (val === "all" || val === "media") {
          uni.$koca.error("只有微信小程序才支持把accept配置为all、media之一");
        }
      }
    }
  }
};
const props = {
  // 接受的文件类型, 可选值为all media image file video
  accept: {
    type: String,
    default: _props.upload.accept
  },
  // 	图片或视频拾取模式，当accept为image类型时设置capture可选额外camera可以直接调起摄像头
  capture: {
    type: [String, Array],
    default: _props.upload.capture
  },
  // 当accept为video时生效，是否压缩视频，默认为true
  compressed: {
    type: Boolean,
    default: _props.upload.compressed
  },
  // 当accept为video时生效，可选值为back或front
  camera: {
    type: String,
    default: _props.upload.camera
  },
  // 当accept为video时生效，拍摄视频最长拍摄时间，单位秒
  maxDuration: {
    type: Number,
    default: _props.upload.maxDuration
  },
  // 上传区域的图标，只能内置图标
  uploadIcon: {
    type: String,
    default: _props.upload.uploadIcon
  },
  // 上传区域的图标的颜色，默认
  uploadIconColor: {
    type: String,
    default: _props.upload.uploadIconColor
  },
  // 是否开启文件读取前事件
  useBeforeRead: {
    type: Boolean,
    default: _props.upload.useBeforeRead
  },
  // 读取后的处理函数
  afterRead: {
    type: Function,
    default: null
  },
  // 读取前的处理函数
  beforeRead: {
    type: Function,
    default: null
  },
  // 是否显示组件自带的图片预览功能
  previewFullImage: {
    type: Boolean,
    default: _props.upload.previewFullImage
  },
  // 最大上传数量
  maxCount: {
    type: [String, Number],
    default: _props.upload.maxCount
  },
  // 是否启用
  disabled: {
    type: Boolean,
    default: _props.upload.disabled
  },
  // 预览上传的图片时的裁剪模式，和image组件mode属性一致
  imageMode: {
    type: String,
    default: _props.upload.imageMode
  },
  // 标识符，可以在回调函数的第二项参数中获取
  name: {
    type: String,
    default: _props.upload.name
  },
  // 所选的图片的尺寸, 可选值为original compressed
  sizeType: {
    type: Array,
    default: _props.upload.sizeType
  },
  // 是否开启图片多选，部分安卓机型不支持
  multiple: {
    type: Boolean,
    default: _props.upload.multiple
  },
  // 是否展示删除按钮
  deletable: {
    type: Boolean,
    default: _props.upload.deletable
  },
  // 文件大小限制，单位为byte
  maxSize: {
    type: [String, Number],
    default: _props.upload.maxSize
  },
  // 显示已上传的文件列表
  fileList: {
    type: Array,
    default: _props.upload.fileList
  },
  // 上传区域的提示文字
  uploadText: {
    type: String,
    default: _props.upload.uploadText
  },
  // 内部预览图片区域和选择图片按钮的区域宽度
  width: {
    type: [String, Number],
    default: _props.upload.width
  },
  // 内部预览图片区域和选择图片按钮的区域高度
  height: {
    type: [String, Number],
    default: _props.upload.height
  },
  // 是否在上传完成后展示预览图
  previewImage: {
    type: Boolean,
    default: _props.upload.previewImage
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-upload",
  mixins: [mpMixin, mixin, _mixin],
  props,
  data() {
    return {
      lists: [],
      isInCount: true
    };
  },
  watch: {
    // 监听文件列表的变化，重新整理内部数据
    fileList: {
      immediate: true,
      handler() {
        this.formatFileList();
      }
    }
  },
  methods: {
    formatFileList() {
      const { fileList = [], maxCount } = this;
      const lists = fileList.map(
        (item) => Object.assign(Object.assign({}, item), {
          // 如果item.url为本地选择的blob文件的话，无法判断其为video还是image，此处优先通过accept做判断处理
          isImage: this.accept === "image" || uni.$koca.test.image(item.url || item.thumb),
          isVideo: this.accept === "video" || uni.$koca.test.video(item.url || item.thumb),
          deletable: typeof item.deletable === "boolean" ? item.deletable : this.deletable
        })
      );
      this.lists = lists;
      this.isInCount = lists.length < maxCount;
    },
    chooseFile() {
      const { maxCount, multiple, lists, disabled } = this;
      if (disabled)
        return;
      let capture;
      try {
        capture = uni.$koca.test.array(this.capture) ? this.capture : this.capture.split(",");
      } catch (e) {
        capture = [];
      }
      chooseFile(
        Object.assign(
          {
            accept: this.accept,
            multiple: this.multiple,
            capture,
            compressed: this.compressed,
            maxDuration: this.maxDuration,
            sizeType: this.sizeType,
            camera: this.camera
          },
          {
            maxCount: maxCount - lists.length
          }
        )
      ).then((res) => {
        this.onBeforeRead(multiple ? res : res[0]);
      }).catch((error) => {
        this.$emit("error", error);
      });
    },
    // 文件读取之前
    onBeforeRead(file) {
      const { beforeRead, useBeforeRead } = this;
      let res = true;
      if (uni.$koca.test.func(beforeRead)) {
        res = beforeRead(file, this.getDetail());
      }
      if (useBeforeRead) {
        res = new Promise((resolve, reject) => {
          this.$emit(
            "beforeRead",
            Object.assign(
              Object.assign(
                {
                  file
                },
                this.getDetail()
              ),
              {
                callback: (ok) => {
                  ok ? resolve() : reject();
                }
              }
            )
          );
        });
      }
      if (!res) {
        return;
      }
      if (uni.$koca.test.promise(res)) {
        res.then((data) => this.onAfterRead(data || file));
      } else {
        this.onAfterRead(file);
      }
    },
    getDetail(index2) {
      return {
        name: this.name,
        index: index2 == null ? this.fileList.length : index2
      };
    },
    onAfterRead(file) {
      const { maxSize, afterRead } = this;
      const oversize = Array.isArray(file) ? file.some((item) => item.size > maxSize) : file.size > maxSize;
      if (oversize) {
        this.$emit(
          "oversize",
          Object.assign(
            {
              file
            },
            this.getDetail()
          )
        );
        return;
      }
      if (typeof afterRead === "function") {
        afterRead(file, this.getDetail());
      }
      this.$emit(
        "afterRead",
        Object.assign(
          {
            file
          },
          this.getDetail()
        )
      );
    },
    deleteItem(index2) {
      this.$emit(
        "delete",
        Object.assign(Object.assign({}, this.getDetail(index2)), {
          file: this.fileList[index2]
        })
      );
    },
    // 预览图片
    onPreviewImage(item) {
      if (!item.isImage || !this.previewFullImage)
        return;
      previewImage({
        // 先filter找出为图片的item，再返回filter结果中的图片url
        urls: this.lists.filter(
          (item2) => this.accept === "image" || uni.$koca.test.image(item2.url || item2.thumb)
        ).map((item2) => item2.url || item2.thumb),
        current: item.url || item.thumb,
        fail() {
          uni.$koca.toast("预览图片失败");
        }
      });
    },
    onPreviewVideo(event) {
      if (!this.data.previewFullImage)
        return;
      const { index: index2 } = event.currentTarget.dataset;
      const { lists } = this.data;
      wx.previewMedia({
        sources: lists.filter((item) => isVideoFile(item)).map(
          (item) => Object.assign(Object.assign({}, item), {
            type: "video"
          })
        ),
        current: index2,
        fail() {
          uni.$koca.toast("预览视频失败");
        }
      });
    },
    onClickPreview(event) {
      const { index: index2 } = event.currentTarget.dataset;
      const item = this.data.lists[index2];
      this.$emit(
        "clickPreview",
        Object.assign(Object.assign({}, item), this.getDetail(index2))
      );
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_image = index$r;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-upload",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-upload__wrap" }, {
        default: withCtx(() => [
          _ctx.previewImage ? (openBlock(true), createElementBlock(Fragment, { key: 0 }, renderList($data.lists, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              class: "u-upload__wrap__preview",
              key: index2
            }, {
              default: withCtx(() => [
                item.isImage || item.type && item.type === "image" ? (openBlock(), createBlock(_component_v_uni_image, {
                  key: 0,
                  src: item.thumb || item.url,
                  mode: _ctx.imageMode,
                  class: "u-upload__wrap__preview__image",
                  onClick: ($event) => $options.onPreviewImage(item),
                  style: normalizeStyle([
                    {
                      width: _ctx.$koca.addUnit(_ctx.width),
                      height: _ctx.$koca.addUnit(_ctx.height)
                    }
                  ])
                }, null, 8, ["src", "mode", "onClick", "style"])) : (openBlock(), createBlock(_component_v_uni_view, {
                  key: 1,
                  class: "u-upload__wrap__preview__other"
                }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_icon, {
                      color: "#80CBF9",
                      size: "52",
                      name: item.isVideo || item.type && item.type === "video" ? "movie" : "folder"
                    }, null, 8, ["name"]),
                    createVNode(_component_v_uni_text, { class: "u-upload__wrap__preview__other__text" }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(item.isVideo || item.type && item.type === "video" ? "视频" : "文件"), 1)
                      ]),
                      _: 2
                    }, 1024)
                  ]),
                  _: 2
                }, 1024)),
                item.status === "uploading" || item.status === "failed" ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 2,
                  class: "u-upload__status"
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { class: "u-upload__status__icon" }, {
                      default: withCtx(() => [
                        item.status === "failed" ? (openBlock(), createBlock(_component_kui_icon, {
                          key: 0,
                          name: "close-circle",
                          color: "#ffffff",
                          size: "50"
                        })) : (openBlock(), createBlock(_component_kui_loading_icon, {
                          key: 1,
                          size: "44",
                          mode: "circle",
                          color: "#ffffff"
                        }))
                      ]),
                      _: 2
                    }, 1024),
                    item.message ? (openBlock(), createBlock(_component_v_uni_text, {
                      key: 0,
                      class: "u-upload__status__message"
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(item.message), 1)
                      ]),
                      _: 2
                    }, 1024)) : createCommentVNode("", true)
                  ]),
                  _: 2
                }, 1024)) : createCommentVNode("", true),
                item.status !== "uploading" && (_ctx.deletable || item.deletable) ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 3,
                  class: "u-upload__deletable",
                  onClick: withModifiers(($event) => $options.deleteItem(index2), ["stop"])
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { class: "u-upload__deletable__icon" }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_icon, {
                          name: "close",
                          color: "#ffffff",
                          size: "20"
                        })
                      ]),
                      _: 1
                    })
                  ]),
                  _: 2
                }, 1032, ["onClick"])) : createCommentVNode("", true),
                item.status === "success" ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 4,
                  class: "u-upload__success"
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { class: "u-upload__success__icon" }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_icon, {
                          name: "checkmark",
                          color: "#ffffff",
                          size: "24"
                        })
                      ]),
                      _: 1
                    })
                  ]),
                  _: 1
                })) : createCommentVNode("", true)
              ]),
              _: 2
            }, 1024);
          }), 128)) : createCommentVNode("", true),
          $data.isInCount ? (openBlock(), createElementBlock(Fragment, { key: 1 }, [
            _ctx.$slots.default || _ctx.$slots.$default ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              onClick: $options.chooseFile
            }, {
              default: withCtx(() => [
                renderSlot(_ctx.$slots, "default", {}, void 0, true)
              ]),
              _: 3
            }, 8, ["onClick"])) : (openBlock(), createBlock(_component_v_uni_view, {
              key: 1,
              class: normalizeClass(["u-upload__button", [_ctx.disabled && "u-upload__button--disabled"]]),
              "hover-class": !_ctx.disabled ? "u-upload__button--hover" : "",
              "hover-stay-time": "150",
              onClick: $options.chooseFile,
              style: normalizeStyle([
                {
                  width: _ctx.$koca.addUnit(_ctx.width),
                  height: _ctx.$koca.addUnit(_ctx.height)
                }
              ])
            }, {
              default: withCtx(() => [
                createVNode(_component_kui_icon, {
                  name: _ctx.uploadIcon,
                  size: "52",
                  color: _ctx.uploadIconColor
                }, null, 8, ["name", "color"]),
                _ctx.uploadText ? (openBlock(), createBlock(_component_v_uni_text, {
                  key: 0,
                  class: "u-upload__button__text"
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(_ctx.uploadText), 1)
                  ]),
                  _: 1
                })) : createCommentVNode("", true)
              ]),
              _: 1
            }, 8, ["hover-class", "onClick", "class", "style"]))
          ], 64)) : createCommentVNode("", true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-e2d01f08"]]);
export {
  index as default
};
