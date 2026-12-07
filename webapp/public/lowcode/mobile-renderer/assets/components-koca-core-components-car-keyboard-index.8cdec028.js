import "./text.99ce2b32.js";
import { g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, p as renderList, z as normalizeClass, e as createVNode, f as createTextVNode, j as createCommentVNode, F as Fragment, t as toDisplayString, h as withModifiers, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否打乱键盘按键的顺序
  random: {
    type: Boolean,
    default: false
  },
  // 输入一个中文后，是否自动切换到英文
  autoChange: {
    type: Boolean,
    default: false
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-keyboard",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 车牌输入时，abc=true为输入车牌号码，bac=false为输入省份中文简称
      abc: false
    };
  },
  computed: {
    areaList() {
      let data = [
        "京",
        "沪",
        "粤",
        "津",
        "冀",
        "豫",
        "云",
        "辽",
        "黑",
        "湘",
        "皖",
        "鲁",
        "苏",
        "浙",
        "赣",
        "鄂",
        "桂",
        "甘",
        "晋",
        "陕",
        "蒙",
        "吉",
        "闽",
        "贵",
        "渝",
        "川",
        "青",
        "琼",
        "宁",
        "挂",
        "藏",
        "港",
        "澳",
        "新",
        "使",
        "学"
      ];
      let tmp = [];
      if (this.random)
        data = uni.$koca.randomArray(data);
      tmp[0] = data.slice(0, 10);
      tmp[1] = data.slice(10, 20);
      tmp[2] = data.slice(20, 30);
      tmp[3] = data.slice(30, 36);
      return tmp;
    },
    engKeyBoardList() {
      let data = [
        1,
        2,
        3,
        4,
        5,
        6,
        7,
        8,
        9,
        0,
        "Q",
        "W",
        "E",
        "R",
        "T",
        "Y",
        "U",
        "I",
        "O",
        "P",
        "A",
        "S",
        "D",
        "F",
        "G",
        "H",
        "J",
        "K",
        "L",
        "Z",
        "X",
        "C",
        "V",
        "B",
        "N",
        "M"
      ];
      let tmp = [];
      if (this.random)
        data = uni.$koca.randomArray(data);
      tmp[0] = data.slice(0, 10);
      tmp[1] = data.slice(10, 20);
      tmp[2] = data.slice(20, 30);
      tmp[3] = data.slice(30, 36);
      return tmp;
    }
  },
  methods: {
    // 点击键盘按钮
    carInputClick(i, j) {
      let value = "";
      if (this.abc)
        value = this.engKeyBoardList[i][j];
      else
        value = this.areaList[i][j];
      if (!this.abc && this.autoChange)
        uni.$koca.sleep(200).then(() => this.abc = true);
      this.$emit("change", value);
    },
    // 修改汽车牌键盘的输入模式，中文|英文
    changeCarInputMode() {
      this.abc = !this.abc;
    },
    // 点击退格键
    backspaceClick() {
      this.$emit("backspace");
      clearInterval(this.timer);
      this.timer = null;
      this.timer = setInterval(() => {
        this.$emit("backspace");
      }, 250);
    },
    clearTimer() {
      clearInterval(this.timer);
      this.timer = null;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_icon = resolveComponent("kui-icon");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-keyboard",
    onTouchmove: withModifiers(_ctx.noop, ["stop", "prevent"])
  }, {
    default: withCtx(() => [
      (openBlock(true), createElementBlock(Fragment, null, renderList($data.abc ? $options.engKeyBoardList : $options.areaList, (group, i) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          key: i,
          class: normalizeClass(["u-keyboard__button", [i + 1 === 4 && "u-keyboard__button--center"]]),
          index: i
        }, {
          default: withCtx(() => [
            i === 3 ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "u-keyboard__button__inner-wrapper"
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: "u-keyboard__button__inner-wrapper__left",
                  "hover-class": "u-hover-class",
                  "hover-stay-time": 200,
                  onClick: $options.changeCarInputMode
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_text, {
                      class: normalizeClass(["u-keyboard__button__inner-wrapper__left__lang", [
                        !$data.abc && "u-keyboard__button__inner-wrapper__left__lang--active"
                      ]])
                    }, {
                      default: withCtx(() => [
                        createTextVNode("中")
                      ]),
                      _: 1
                    }, 8, ["class"]),
                    createVNode(_component_v_uni_text, { class: "u-keyboard__button__inner-wrapper__left__line" }, {
                      default: withCtx(() => [
                        createTextVNode("/")
                      ]),
                      _: 1
                    }),
                    createVNode(_component_v_uni_text, {
                      class: normalizeClass(["u-keyboard__button__inner-wrapper__left__lang", [
                        $data.abc && "u-keyboard__button__inner-wrapper__left__lang--active"
                      ]])
                    }, {
                      default: withCtx(() => [
                        createTextVNode("英")
                      ]),
                      _: 1
                    }, 8, ["class"])
                  ]),
                  _: 1
                }, 8, ["onClick"])
              ]),
              _: 1
            })) : createCommentVNode("", true),
            (openBlock(true), createElementBlock(Fragment, null, renderList(group, (item, j) => {
              return openBlock(), createBlock(_component_v_uni_view, {
                class: "u-keyboard__button__inner-wrapper",
                key: j
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_view, {
                    class: "u-keyboard__button__inner-wrapper__inner",
                    "hover-stay-time": 200,
                    onClick: ($event) => $options.carInputClick(i, j),
                    "hover-class": "u-hover-class"
                  }, {
                    default: withCtx(() => [
                      createVNode(_component_v_uni_text, { class: "u-keyboard__button__inner-wrapper__inner__text" }, {
                        default: withCtx(() => [
                          createTextVNode(toDisplayString(item), 1)
                        ]),
                        _: 2
                      }, 1024)
                    ]),
                    _: 2
                  }, 1032, ["onClick"])
                ]),
                _: 2
              }, 1024);
            }), 128)),
            i === 3 ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 1,
              onTouchstart: $options.backspaceClick,
              onTouchend: $options.clearTimer,
              class: "u-keyboard__button__inner-wrapper"
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: "u-keyboard__button__inner-wrapper__right",
                  "hover-class": "u-hover-class",
                  "hover-stay-time": 200
                }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_icon, {
                      size: "56",
                      name: "backspace",
                      color: "#303133"
                    })
                  ]),
                  _: 1
                })
              ]),
              _: 1
            }, 8, ["onTouchstart", "onTouchend"])) : createCommentVNode("", true)
          ]),
          _: 2
        }, 1032, ["index", "class"]);
      }), 128))
    ]),
    _: 1
  }, 8, ["onTouchmove"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-12aca019"]]);
export {
  index as default
};
