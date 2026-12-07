import { d as defineComponent, m as mergeDefaults, a as openBlock, l as createElementBlock, k as renderSlot, n as normalizeStyle, H as unref } from "./index.11e532eb.js";
const padding = 24;
const margin = 0;
const props = {
  kuiMeta: {},
  padding,
  paddingTop: void 0,
  paddingRight: void 0,
  paddingBottom: void 0,
  paddingLeft: void 0,
  margin,
  marginTop: void 0,
  marginRight: void 0,
  marginBottom: void 0,
  marginLeft: void 0,
  customStyle: {}
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    padding: null,
    paddingTop: null,
    paddingRight: null,
    paddingBottom: null,
    paddingLeft: null,
    margin: null,
    marginTop: null,
    marginRight: null,
    marginBottom: null,
    marginLeft: null,
    customStyle: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    const addUnit = uni.$koca.css.addUnit;
    return (_ctx, _cache) => {
      return openBlock(), createElementBlock("div", {
        class: "",
        style: normalizeStyle([
          {
            paddingTop: unref(addUnit)(props2.paddingTop == void 0 ? props2.padding : props2.paddingTop),
            paddingRight: unref(addUnit)(props2.paddingRight == void 0 ? props2.padding : props2.paddingRight),
            paddingBottom: unref(addUnit)(
              props2.paddingBottom == void 0 ? props2.padding : props2.paddingBottom
            ),
            paddingLeft: unref(addUnit)(props2.paddingLeft == void 0 ? props2.padding : props2.paddingLeft),
            marginTop: unref(addUnit)(props2.marginTop == void 0 ? props2.margin : props2.marginTop),
            marginRight: unref(addUnit)(props2.marginRight == void 0 ? props2.margin : props2.marginRight),
            marginBottom: unref(addUnit)(props2.marginBottom == void 0 ? props2.margin : props2.marginBottom),
            marginLeft: unref(addUnit)(props2.marginLeft == void 0 ? props2.margin : props2.marginLeft)
          },
          _ctx.$koca.addStyle(props2.customStyle)
        ])
      }, [
        renderSlot(_ctx.$slots, "default")
      ], 4);
    };
  }
});
export {
  _sfc_main as default
};
