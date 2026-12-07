import "./text.99ce2b32.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, f as createTextVNode, t as toDisplayString, n as normalizeStyle, q as index$j } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 开始的数值，默认从0增长到某一个数
  startVal: {
    type: [String, Number],
    default: _props.countTo.startVal
  },
  // 要滚动的目标数值，必须
  endVal: {
    type: [String, Number],
    default: _props.countTo.endVal
  },
  // 滚动到目标数值的动画持续时间，单位为毫秒（ms）
  duration: {
    type: [String, Number],
    default: _props.countTo.duration
  },
  // 设置数值后是否自动开始滚动
  autoplay: {
    type: Boolean,
    default: _props.countTo.autoplay
  },
  // 要显示的小数位数
  decimals: {
    type: [String, Number],
    default: _props.countTo.decimals
  },
  // 是否在即将到达目标数值的时候，使用缓慢滚动的效果
  useEasing: {
    type: Boolean,
    default: _props.countTo.useEasing
  },
  // 十进制分割
  decimal: {
    type: [String, Number],
    default: _props.countTo.decimal
  },
  // 字体颜色
  color: {
    type: String,
    default: _props.countTo.color
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.countTo.fontSize
  },
  // 是否加粗字体
  bold: {
    type: Boolean,
    default: _props.countTo.bold
  },
  // 千位分隔符，类似金额的分割(￥23,321.05中的",")
  separator: {
    type: String,
    default: _props.countTo.separator
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-count-to",
  data() {
    return {
      localStartVal: this.startVal,
      displayValue: this.formatNumber(this.startVal),
      printVal: null,
      paused: false,
      // 是否暂停
      localDuration: Number(this.duration),
      startTime: null,
      // 开始的时间
      timestamp: null,
      // 时间戳
      remaining: null,
      // 停留的时间
      rAF: null,
      lastTime: 0
      // 上一次的时间
    };
  },
  mixins: [mpMixin, mixin],
  props,
  computed: {
    countDown() {
      return this.startVal > this.endVal;
    }
  },
  watch: {
    startVal() {
      this.autoplay && this.start();
    },
    endVal() {
      this.autoplay && this.start();
    }
  },
  mounted() {
    this.autoplay && this.start();
  },
  methods: {
    easingFn(t, b, c, d) {
      return c * (-Math.pow(2, -10 * t / d) + 1) * 1024 / 1023 + b;
    },
    requestAnimationFrame(callback) {
      const currTime = (/* @__PURE__ */ new Date()).getTime();
      const timeToCall = Math.max(0, 16 - (currTime - this.lastTime));
      const id = setTimeout(() => {
        callback(currTime + timeToCall);
      }, timeToCall);
      this.lastTime = currTime + timeToCall;
      return id;
    },
    cancelAnimationFrame(id) {
      clearTimeout(id);
    },
    // 开始滚动数字
    start() {
      this.localStartVal = this.startVal;
      this.startTime = null;
      this.localDuration = this.duration;
      this.paused = false;
      this.rAF = this.requestAnimationFrame(this.count);
    },
    // 暂定状态，重新再开始滚动；或者滚动状态下，暂停
    reStart() {
      if (this.paused) {
        this.resume();
        this.paused = false;
      } else {
        this.stop();
        this.paused = true;
      }
    },
    // 暂停
    stop() {
      this.cancelAnimationFrame(this.rAF);
    },
    // 重新开始(暂停的情况下)
    resume() {
      if (!this.remaining)
        return;
      this.startTime = 0;
      this.localDuration = this.remaining;
      this.localStartVal = this.printVal;
      this.requestAnimationFrame(this.count);
    },
    // 重置
    reset() {
      this.startTime = null;
      this.cancelAnimationFrame(this.rAF);
      this.displayValue = this.formatNumber(this.startVal);
    },
    count(timestamp) {
      if (!this.startTime)
        this.startTime = timestamp;
      this.timestamp = timestamp;
      const progress = timestamp - this.startTime;
      this.remaining = this.localDuration - progress;
      if (this.useEasing) {
        if (this.countDown) {
          this.printVal = this.localStartVal - this.easingFn(
            progress,
            0,
            this.localStartVal - this.endVal,
            this.localDuration
          );
        } else {
          this.printVal = this.easingFn(
            progress,
            this.localStartVal,
            this.endVal - this.localStartVal,
            this.localDuration
          );
        }
      } else {
        if (this.countDown) {
          this.printVal = this.localStartVal - (this.localStartVal - this.endVal) * (progress / this.localDuration);
        } else {
          this.printVal = this.localStartVal + (this.endVal - this.localStartVal) * (progress / this.localDuration);
        }
      }
      if (this.countDown) {
        this.printVal = this.printVal < this.endVal ? this.endVal : this.printVal;
      } else {
        this.printVal = this.printVal > this.endVal ? this.endVal : this.printVal;
      }
      this.displayValue = this.formatNumber(this.printVal) || 0;
      if (progress < this.localDuration) {
        this.rAF = this.requestAnimationFrame(this.count);
      } else {
        this.$emit("end");
      }
    },
    // 判断是否数字
    isNumber(val) {
      return !isNaN(parseFloat(val));
    },
    formatNumber(num) {
      num = Number(num);
      num = num.toFixed(Number(this.decimals));
      num += "";
      const x = num.split(".");
      let x1 = x[0];
      const x2 = x.length > 1 ? this.decimal + x[1] : "";
      const rgx = /(\d+)(\d{3})/;
      if (this.separator && !this.isNumber(this.separator)) {
        while (rgx.test(x1)) {
          x1 = x1.replace(rgx, "$1" + this.separator + "$2");
        }
      }
      return x1 + x2;
    },
    destroyed() {
      this.cancelAnimationFrame(this.rAF);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_text, {
    class: "u-count-num",
    style: normalizeStyle({
      fontSize: _ctx.$koca.addUnit(_ctx.fontSize),
      fontWeight: _ctx.bold ? "bold" : "normal",
      color: _ctx.color
    })
  }, {
    default: withCtx(() => [
      createTextVNode(toDisplayString($data.displayValue), 1)
    ]),
    _: 1
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-630b206e"]]);
export {
  index as default
};
