import { _ as _props, g as mixin, Q as getSystemInfoSync, ap as onNetworkStatusChange, aq as getNetworkType, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, h as withModifiers, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 页面文字提示
  tips: {
    type: String,
    default: _props.noNetwork.tips
  },
  // 一个z-index值，用于设置没有网络这个组件的层次，因为页面可能会有其他定位的元素层级过高，导致此组件被覆盖
  zIndex: {
    type: [String, Number],
    default: _props.noNetwork.zIndex
  },
  // image 没有网络的图片提示
  image: {
    type: String,
    default: _props.noNetwork.image
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-no-network",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      isConnected: true,
      // 是否有网络连接
      networkType: "none"
      // 网络类型
    };
  },
  mounted() {
    this.isIOS = getSystemInfoSync().platform === "ios";
    onNetworkStatusChange((res) => {
      this.isConnected = res.isConnected;
      this.networkType = res.networkType;
      this.emitEvent(this.networkType);
    });
    getNetworkType({
      success: (res) => {
        this.networkType = res.networkType;
        this.emitEvent(this.networkType);
        if (res.networkType == "none") {
          this.isConnected = false;
        } else {
          this.isConnected = true;
        }
      }
    });
  },
  methods: {
    retry() {
      getNetworkType({
        success: (res) => {
          this.networkType = res.networkType;
          this.emitEvent(this.networkType);
          if (res.networkType == "none") {
            uni.$koca.toast("无网络连接");
            this.isConnected = false;
          } else {
            uni.$koca.toast("网络已连接");
            this.isConnected = true;
          }
        }
      });
      this.$emit("retry");
    },
    // 发出事件给父组件
    emitEvent(networkType) {
      this.$emit(networkType === "none" ? "disconnected" : "connected");
    },
    async openSettings() {
      if (this.networkType == "none") {
        this.openSystemSettings();
        return;
      }
    },
    openAppSettings() {
      this.gotoAppSetting();
    },
    openSystemSettings() {
      if (this.isIOS) {
        this.gotoiOSSetting();
      } else {
        this.gotoAndroidSetting();
      }
    },
    network() {
      var result = null;
      var cellularData = plus.ios.newObject("CTCellularData");
      var state = cellularData.plusGetAttribute("restrictedState");
      if (state == 0) {
        result = null;
      } else if (state == 2) {
        result = 1;
      } else if (state == 1) {
        result = 2;
      }
      plus.ios.deleteObject(cellularData);
      return result;
    },
    gotoAppSetting() {
      if (this.isIOS) {
        var UIApplication = plus.ios.import("UIApplication");
        var application2 = UIApplication.sharedApplication();
        var NSURL2 = plus.ios.import("NSURL");
        var setting2 = NSURL2.URLWithString("app-settings:");
        application2.openURL(setting2);
        plus.ios.deleteObject(setting2);
        plus.ios.deleteObject(NSURL2);
        plus.ios.deleteObject(application2);
      } else {
        var Intent = plus.android.importClass("android.content.Intent");
        var Settings = plus.android.importClass("android.provider.Settings");
        var Uri = plus.android.importClass("android.net.Uri");
        var mainActivity = plus.android.runtimeMainActivity();
        var intent = new Intent();
        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        var uri = Uri.fromParts("package", mainActivity.getPackageName(), null);
        intent.setData(uri);
        mainActivity.startActivity(intent);
      }
    },
    gotoiOSSetting() {
      var UIApplication = plus.ios.import("UIApplication");
      var application2 = UIApplication.sharedApplication();
      var NSURL2 = plus.ios.import("NSURL");
      var setting2 = NSURL2.URLWithString("App-prefs:root=General");
      application2.openURL(setting2);
      plus.ios.deleteObject(setting2);
      plus.ios.deleteObject(NSURL2);
      plus.ios.deleteObject(application2);
    },
    gotoAndroidSetting() {
      var Intent = plus.android.importClass("android.content.Intent");
      var Settings = plus.android.importClass("android.provider.Settings");
      var mainActivity = plus.android.runtimeMainActivity();
      var intent = new Intent(Settings.ACTION_SETTINGS);
      mainActivity.startActivity(intent);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_text = index$j;
  const _component_kui_button = resolveComponent("kui-button");
  const _component_v_uni_view = index$h;
  const _component_kui_overlay = resolveComponent("kui-overlay");
  return openBlock(), createBlock(_component_kui_overlay, {
    show: !$data.isConnected,
    zIndex: _ctx.zIndex,
    onTouchmove: withModifiers(_ctx.noop, ["stop", "prevent"]),
    customStyle: {
      backgroundColor: "#fff",
      display: "flex",
      justifyContent: "center"
    }
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-no-network" }, {
        default: withCtx(() => [
          createVNode(_component_kui_icon, {
            name: _ctx.image,
            size: "150",
            imgMode: "widthFit",
            class: "u-no-network__error-icon"
          }, null, 8, ["name"]),
          createVNode(_component_v_uni_text, { class: "u-no-network__tips" }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.tips), 1)
            ]),
            _: 1
          }),
          createVNode(_component_v_uni_view, { class: "u-no-network__retry" }, {
            default: withCtx(() => [
              createVNode(_component_kui_button, {
                size: "mini",
                text: "重试",
                type: "primary",
                plain: "",
                onClick: $options.retry
              }, null, 8, ["onClick"])
            ]),
            _: 1
          })
        ]),
        _: 1
      })
    ]),
    _: 1
  }, 8, ["show", "zIndex", "onTouchmove"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-69db474e"]]);
export {
  index as default
};
