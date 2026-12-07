import "./text.99ce2b32.js";
import { d as defineComponent, m as mergeDefaults, G as computed$1, s as ref, w as watch, a as openBlock, c as createBlock, b as withCtx, f as createTextVNode, t as toDisplayString, n as normalizeStyle, q as index$j } from "./index.11e532eb.js";
const props = {
  value: 0,
  // label: 值
  precision: 2,
  // label: 精度
  isRoundUp: true,
  // label: 是否四舍五入
  hasSeparator: false,
  // label: 是否显示分隔符
  separator: ",",
  // label: 分隔符
  isCapital: false,
  // label: 中文大写
  preSymbol: "",
  // label: 前缀
  sufSymbol: "",
  // label: 后缀
  size: "28rpx",
  // label: 字体尺寸
  color: "#212121"
  // label: 字体颜色
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    value: null,
    precision: null,
    isRoundUp: { type: Boolean },
    hasSeparator: { type: Boolean },
    separator: null,
    isCapital: { type: Boolean },
    preSymbol: null,
    sufSymbol: null,
    size: null,
    color: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    computed$1(() => {
      return props2.precision && props2.precision > 0 ? props2.precision : 0;
    });
    const doPrecision = (value, precision, isRoundUp) => {
      const exponentialForm = Number(`${value}e${precision}`);
      const rounded = isRoundUp ? Math.round(exponentialForm) : Math.floor(exponentialForm);
      return Number(`${rounded}e-${precision}`).toFixed(precision);
    };
    const doFormat = (value, hasSeparator, separator) => {
      if (!hasSeparator)
        return value;
      const numberParts = (value + "").split(".");
      let integerValue = numberParts[0];
      const decimalValue = numberParts[1] || "";
      let sign = "";
      if (integerValue.startsWith("-")) {
        integerValue = integerValue.substring(1);
        sign = "-";
      }
      const rgx = /(\d+)(\d{3})/;
      if (separator && !uni.$koca.test.number(separator)) {
        while (rgx.test(integerValue)) {
          integerValue = integerValue.replace(rgx, "$1" + separator + "$2");
        }
      }
      return decimalValue ? `${sign}${integerValue}.${decimalValue}` : `${sign}${integerValue}`;
    };
    const displayValue = ref("");
    const doDisplay = () => {
      if (props2.isCapital) {
        displayValue.value = uni.$koca.capital(props2.value);
      } else {
        const value1 = doPrecision(props2.value, props2.precision, props2.isRoundUp);
        displayValue.value = doFormat(value1, props2.hasSeparator, props2.separator);
      }
    };
    doDisplay();
    watch(props2, () => {
      doDisplay();
    });
    return (_ctx, _cache) => {
      const _component_v_uni_text = index$j;
      return openBlock(), createBlock(_component_v_uni_text, {
        style: normalizeStyle({ fontSize: props2.size, color: props2.color })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(props2.preSymbol + displayValue.value + props2.sufSymbol), 1)
        ]),
        _: 1
      }, 8, ["style"]);
    };
  }
});
export {
  _sfc_main as default
};
