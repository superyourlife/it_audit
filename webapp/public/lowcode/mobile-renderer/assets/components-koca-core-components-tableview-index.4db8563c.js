import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, s as ref, w as watch, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, j as createCommentVNode, e as createVNode, l as createElementBlock, p as renderList, f as createTextVNode, t as toDisplayString, F as Fragment, H as unref, D as nextTick, i as index$h, q as index$j, C as getCurrentInstance } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { M as MescrollBody } from "./mescroll-body.8ed631db.js";
import { e as emptyIcon } from "./koca-empty@2x.d71c1e24.js";
import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  kuiMeta: {
    apiUrl: "",
    // label: API地址
    method: "POST",
    // label: 请求方法
    pageSize: 10,
    // label: 单页数量
    // label: 查询参数
    params: {},
    // label: 接口对应键名
    keys: {
      reqPageKey: "pagenum",
      // label: 请求页数键名
      reqPageSizeKey: "pagesize",
      // label: 请求单页数量键名
      //resPageKey: 'pageNum', // label: 响应页数键名
      //resPageSizeKey: 'pageSize', // label: 响应单页数量键名
      resTotalKey: "total",
      // label: 响应列表总数量键名
      resContentKey: "list",
      // label: 响应列表数据键名
      resPrimaryKey: "id"
      // label: 响应列表数据唯一主键名
    },
    sort: null
    // label: 排序函数 tips: 对数据进行本地排序，回调参数为已有的列表数据 例: function (datas) { return uni.$koca.randomArray(datas) }
  },
  titles: ["基金代码", "基金名字"],
  colkeys: ["fundcode", "fundname"],
  colWidths: ["100px", "auto"],
  // label: 每列宽度 tips: 支持百分比、具体值、自动
  emptyShow: true,
  // label: 是否显示空列表
  emptyIcon,
  // label: 空列表图标
  emptyIconWidth: "",
  // label: 空图标宽度
  emptyIconHeight: "",
  // label: 空图标高度
  emptyText: "暂无相关数据",
  // label: 空列表提示
  emptyBtnText: "",
  // label: 空列表按钮提示
  emptyBtnShape: "circle",
  // label: 空列表按钮形状
  errorShow: true,
  // label: 是否在请求出错且无数据时显示错误提示
  errorIcon: emptyIcon,
  // label: 错误图标
  errorIconWidth: "",
  // label: 错误图标宽度
  errorIconHeight: "",
  // label: 错误图标高度
  errorText: "请求出错啦",
  // label: 错误提示
  errorBtnText: "",
  // label: 错误按钮提示
  errorBtnShape: "circle",
  // label: 错误按钮形状
  textNoMore: "-- 没有更多了 --",
  // label: 没有更多数据的提示文本
  showSkeleton: false,
  // label: 是否展示骨架屏 tips: 注意骨架的视图在插槽中自己实现，内部只处理显示与否的逻辑
  hideHeaderWhenShowSkeleton: true,
  // label: 是否在显示骨架屏时隐藏header部分
  hideHeaderWhenShowEmpty: true
  // label: 是否在显示空页面时隐藏header部分
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    titles: null,
    colkeys: null,
    colWidths: null,
    emptyShow: { type: Boolean },
    emptyIcon: null,
    emptyIconWidth: null,
    emptyIconHeight: null,
    emptyText: null,
    emptyBtnText: null,
    emptyBtnShape: null,
    errorShow: { type: Boolean },
    errorIcon: null,
    errorIconWidth: null,
    errorIconHeight: null,
    errorText: null,
    errorBtnText: null,
    errorBtnShape: null,
    resPrimaryKey: null,
    showSkeleton: { type: Boolean },
    hideHeaderWhenShowSkeleton: { type: Boolean },
    hideHeaderWhenShowEmpty: { type: Boolean },
    textNoMore: null
  }, {
    ...props
  }),
  emits: [
    "kuiOutput",
    "refresh",
    "emptyIconClick",
    "emptyBtnClick",
    "errorIconClick",
    "errorBtnClick"
  ],
  setup(__props, { expose, emit }) {
    const props$1 = __props;
    const instance = getCurrentInstance();
    const kuiMeta = uni.$koca.useKuiMeta(props$1, props);
    const mescrollRef = ref(null);
    const mescroll = ref(null);
    const datas = ref([]);
    const mescrollInitByRef = () => {
      if (!mescroll.value || !mescroll.value.resetUpScroll) {
        if (mescrollRef.value)
          mescroll.value = mescrollRef.value.mescroll;
      }
    };
    const mescrollInit = (ms) => {
      mescroll.value = ms;
      mescrollInitByRef();
    };
    const { http } = uni.$koca;
    const loading = ref(false);
    const hideLoadingIfNeeds = () => {
      if (props$1.showSkeleton && datas.value.length == 0 && loading.value) {
        mescroll.value.hideUpScroll();
      }
    };
    const onDownHandle = () => {
      emit("refresh");
      if (mescroll.value.optUp.use) {
        mescroll.value.resetUpScroll();
      } else {
        mescroll.value.resetUpScroll();
        onUpHandle({ num: 1, size: kuiMeta.value.pageSize });
      }
      hideLoadingIfNeeds();
    };
    const total = ref(-1);
    const onUpHandle = async (page) => {
      setTimeout(hideLoadingIfNeeds, 300);
      if (!kuiMeta.value.apiUrl) {
        mescroll.value.endSuccess(1, true);
        return;
      }
      if (loading.value)
        return;
      loading.value = true;
      const params = uni.$koca.deepClone(kuiMeta.value.params) || {};
      params[kuiMeta.value.keys.reqPageKey] = page.num;
      params[kuiMeta.value.keys.reqPageSizeKey] = page.size;
      const resp = await http.request({
        method: kuiMeta.value.method,
        url: kuiMeta.value.apiUrl,
        data: params
      });
      if (mescrollRef.value)
        mescrollRef.value.showError(!!resp.error && datas.value.length == 0);
      if (resp.error) {
        mescroll.value.endErr();
        loading.value = false;
        return;
      }
      const list = resp.data[kuiMeta.value.keys.resContentKey];
      total.value = resp.data[kuiMeta.value.keys.resTotalKey];
      mescroll.value.endBySize(list.length, total.value);
      let tempDatas = [];
      if (page.num == 1)
        datas.value = [];
      tempDatas = datas.value.concat(list);
      if (kuiMeta.value.sort && uni.$koca.test.func(kuiMeta.value.sort)) {
        datas.value = kuiMeta.value.sort(tempDatas);
      } else {
        datas.value = tempDatas;
      }
      if (datas.value.length < total.value) {
        autoLoadNextPageIfNeeds();
      }
      emit("kuiOutput", {
        list: datas.value,
        pageList: list
        //page: resp.data[kuiMeta.value.keys.resPageKey],
        //pageSize: resp.data[kuiMeta.value.keys.resPageSizeKey]
      });
      loading.value = false;
    };
    const autoLoadNextPageIfNeeds = () => {
      nextTick(async () => {
        const mescrollBody = await uni.$koca.measureViewByClass(
          ".mescroll-body",
          instance
        );
        const mescrollBodyContent = await uni.$koca.measureViewByClass(
          ".mescroll-body-content",
          instance
        );
        if (mescrollBody && !mescrollBody.error && mescrollBodyContent && !mescrollBodyContent.error && mescrollBody.height > mescrollBodyContent.height) {
          if (mescroll.value)
            mescroll.value.triggerUpScroll();
        }
      });
    };
    watch(
      () => props$1.kuiMeta,
      () => {
        kuiMeta.value = uni.$koca.useKuiMeta(props$1, props).value;
      }
    );
    const reload = () => {
      if (mescroll.value) {
        mescroll.value.scrollTo(0, 0);
        datas.value = [];
        mescroll.value.resetUpScroll();
      }
    };
    const end = () => {
      if (mescroll.value)
        mescroll.value.endBySize(1, 1);
    };
    const onPageScroll = (e) => {
      if (mescroll.value)
        mescroll.value.onPageScroll(e);
    };
    const onReachBottom = () => {
      if (mescroll.value)
        mescroll.value.onReachBottom();
    };
    expose({
      mescroll,
      reload,
      end,
      onPageScroll,
      onReachBottom
    });
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_v_uni_text = index$j;
      const _component_kui_th = resolveComponent("kui-th");
      const _component_kui_tr = resolveComponent("kui-tr");
      const _component_kui_td = resolveComponent("kui-td");
      const _component_kui_table = resolveComponent("kui-table");
      return openBlock(), createBlock(MescrollBody, {
        ref_key: "mescrollRef",
        ref: mescrollRef,
        up: {
          page: {
            size: unref(kuiMeta).pageSize
          },
          empty: {
            use: props$1.emptyShow,
            icon: props$1.emptyIcon,
            iconWidth: props$1.emptyIconWidth,
            iconHeight: props$1.emptyIconHeight,
            tip: props$1.emptyText,
            btnText: props$1.emptyBtnText,
            btnShape: props$1.emptyBtnShape
          },
          error: {
            use: props$1.errorShow,
            icon: props$1.errorIcon,
            iconWidth: props$1.errorIconWidth,
            iconHeight: props$1.errorIconHeight,
            tip: props$1.errorText,
            btnText: props$1.errorBtnText,
            btnShape: props$1.errorBtnShape
          },
          textNoMore: props$1.textNoMore
        },
        onInit: mescrollInit,
        onDown: onDownHandle,
        onUp: onUpHandle,
        onEmptyIconClick: _cache[0] || (_cache[0] = ($event) => emit("emptyIconClick")),
        onEmptyBtnClick: _cache[1] || (_cache[1] = ($event) => emit("emptyBtnClick")),
        onErrorIconClick: _cache[2] || (_cache[2] = ($event) => emit("errorIconClick")),
        onErrorBtnClick: _cache[3] || (_cache[3] = ($event) => emit("errorBtnClick"))
      }, {
        default: withCtx(() => [
          !props$1.hideHeaderWhenShowSkeleton && props$1.showSkeleton && datas.value.length == 0 && loading.value || (total.value == 0 && !props$1.hideHeaderWhenShowEmpty || total.value > 0) && !(props$1.showSkeleton && datas.value.length == 0 && loading.value) ? renderSlot(_ctx.$slots, "header", { key: 0 }) : createCommentVNode("", true),
          props$1.showSkeleton && datas.value.length == 0 && loading.value ? (openBlock(), createBlock(_component_v_uni_view, { key: 1 }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "skeleton")
            ]),
            _: 3
          })) : createCommentVNode("", true),
          datas.value.length ? (openBlock(), createBlock(_component_kui_table, { key: 2 }, {
            default: withCtx(() => [
              createVNode(_component_kui_tr, null, {
                default: withCtx(() => [
                  (openBlock(true), createElementBlock(Fragment, null, renderList(props$1.titles, (t, i) => {
                    return openBlock(), createBlock(_component_kui_th, {
                      key: t,
                      width: props$1.colWidths[i]
                    }, {
                      default: withCtx(() => [
                        createVNode(_component_v_uni_text, { class: "" }, {
                          default: withCtx(() => [
                            createTextVNode(toDisplayString(t), 1)
                          ]),
                          _: 2
                        }, 1024)
                      ]),
                      _: 2
                    }, 1032, ["width"]);
                  }), 128))
                ]),
                _: 1
              }),
              (openBlock(true), createElementBlock(Fragment, null, renderList(datas.value, (item, index) => {
                return openBlock(), createBlock(_component_kui_tr, {
                  key: unref(kuiMeta).keys.resPrimaryKey ? item[unref(kuiMeta).keys.resPrimaryKey] : index
                }, {
                  default: withCtx(() => [
                    (openBlock(true), createElementBlock(Fragment, null, renderList(props$1.colkeys, (c, i) => {
                      return openBlock(), createBlock(_component_kui_td, {
                        key: c,
                        width: props$1.colWidths[i]
                      }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_text, { class: "" }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(item[c]), 1)
                            ]),
                            _: 2
                          }, 1024)
                        ]),
                        _: 2
                      }, 1032, ["width"]);
                    }), 128))
                  ]),
                  _: 2
                }, 1024);
              }), 128))
            ]),
            _: 1
          })) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["up"]);
    };
  }
});
export {
  _sfc_main as default
};
