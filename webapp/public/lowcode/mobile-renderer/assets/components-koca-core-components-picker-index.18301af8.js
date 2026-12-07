import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, j as createCommentVNode, n as normalizeStyle, l as createElementBlock, p as renderList, F as Fragment, f as createTextVNode, t as toDisplayString, q as index$j, aw as PickerViewColumn, ax as PickerView, i as index$h } from "./index.11e532eb.js";
import "./picker-view-column.ff7403e1.js";
import "./resize-sensor.e7233ed3.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const pickerView = "";
const props = {
  // 是否展示picker弹窗
  show: {
    type: Boolean,
    default: _props.picker.show
  },
  // 是否展示顶部的操作栏
  showToolbar: {
    type: Boolean,
    default: _props.picker.showToolbar
  },
  // 顶部标题
  title: {
    type: String,
    default: _props.picker.title
  },
  // 对象数组，设置每一列的数据
  columns: {
    type: Array,
    default: _props.picker.columns
  },
  // 是否显示加载中状态
  loading: {
    type: Boolean,
    default: _props.picker.loading
  },
  // 各列中，单个选项的高度
  itemHeight: {
    type: [String, Number],
    default: _props.picker.itemHeight
  },
  // 取消按钮的文字
  cancelText: {
    type: String,
    default: _props.picker.cancelText
  },
  // 确认按钮的文字
  confirmText: {
    type: String,
    default: _props.picker.confirmText
  },
  // 取消按钮的颜色
  cancelColor: {
    type: String,
    default: _props.picker.cancelColor
  },
  // 确认按钮的颜色
  confirmColor: {
    type: String,
    default: _props.picker.confirmColor
  },
  // 每列中可见选项的数量
  visibleItemCount: {
    type: [String, Number],
    default: _props.picker.visibleItemCount
  },
  // 选项对象中，需要展示的属性键名
  keyName: {
    type: String,
    default: _props.picker.keyName
  },
  // 是否允许点击遮罩关闭选择器
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.picker.closeOnClickOverlay
  },
  // 各列的默认索引
  defaultIndex: {
    type: Array,
    default: _props.picker.defaultIndex
  },
  // 是否在手指松开时立即触发 change 事件。若不开启则会在滚动动画结束后触发 change 事件，只在微信2.21.1及以上有效
  immediateChange: {
    type: Boolean,
    default: _props.picker.immediateChange
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-picker",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 上一次选择的列索引
      lastIndex: [],
      // 索引值 ，对应picker-view的value
      innerIndex: [],
      // 各列的值
      innerColumns: [],
      // 上一次的变化列索引
      columnIndex: 0
    };
  },
  watch: {
    // 监听默认索引的变化，重新设置对应的值
    defaultIndex: {
      immediate: true,
      handler(n) {
        this.setIndexs(n, true);
      }
    },
    // 监听columns参数的变化
    columns: {
      immediate: true,
      handler(n) {
        this.setColumns(n);
      }
    }
  },
  methods: {
    // 获取item需要显示的文字，判别为对象还是文本
    getItemText(item) {
      if (uni.$koca.test.object(item)) {
        return item[this.keyName];
      } else {
        return item;
      }
    },
    // 关闭选择器
    closeHandler() {
      if (this.closeOnClickOverlay) {
        this.$emit("close");
      }
    },
    // 点击工具栏的取消按钮
    cancel() {
      this.$emit("cancel");
    },
    // 点击工具栏的确定按钮
    confirm() {
      this.$emit("confirm", {
        indexs: this.innerIndex,
        value: this.innerColumns.map(
          (item, index2) => item[this.innerIndex[index2]]
        ),
        values: this.innerColumns
      });
    },
    // 选择器某一列的数据发生变化时触发
    changeHandler(e) {
      const { value } = e.detail;
      let index2 = 0, columnIndex = 0;
      for (let i = 0; i < value.length; i++) {
        let item = value[i];
        if (item !== (this.lastIndex[i] || 0)) {
          columnIndex = i;
          index2 = item;
          break;
        }
      }
      this.columnIndex = columnIndex;
      const values = this.innerColumns;
      this.setLastIndex(value);
      this.setIndexs(value);
      this.$emit("change", {
        // 微信小程序不能传递this，会因为循环引用而报错
        picker: this,
        value: this.innerColumns.map((item, index3) => item[value[index3]]),
        index: index2,
        indexs: value,
        // values为当前变化列的数组内容
        values,
        columnIndex
      });
    },
    // 设置index索引，此方法可被外部调用设置
    setIndexs(index2, setLastIndex) {
      this.innerIndex = uni.$koca.deepClone(index2);
      if (setLastIndex) {
        this.setLastIndex(index2);
      }
    },
    // 记录上一次的各列索引位置
    setLastIndex(index2) {
      this.lastIndex = uni.$koca.deepClone(index2);
    },
    // 设置对应列选项的所有值
    setColumnValues(columnIndex, values) {
      this.innerColumns.splice(columnIndex, 1, values);
      let tmpIndex = uni.$koca.deepClone(this.innerIndex);
      for (let i = 0; i < this.innerColumns.length; i++) {
        if (i > this.columnIndex) {
          tmpIndex[i] = 0;
        }
      }
      this.setIndexs(tmpIndex);
    },
    // 获取对应列的所有选项
    getColumnValues(columnIndex) {
      (async () => {
        await uni.$koca.sleep();
      })();
      return this.innerColumns[columnIndex];
    },
    // 设置整体各列的columns的值
    setColumns(columns) {
      this.innerColumns = uni.$koca.deepClone(columns);
      if (this.innerIndex.length === 0) {
        this.innerIndex = new Array(columns.length).fill(0);
      }
    },
    // 获取各列选中值对应的索引
    getIndexs() {
      return this.innerIndex;
    },
    // 获取各列选中的值
    getValues() {
      (async () => {
        await uni.$koca.sleep();
      })();
      return this.innerColumns.map(
        (item, index2) => item[this.innerIndex[index2]]
      );
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_toolbar = resolveComponent("kui-toolbar");
  const _component_v_uni_text = index$j;
  const _component_v_uni_picker_view_column = PickerViewColumn;
  const _component_v_uni_picker_view = PickerView;
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_v_uni_view = index$h;
  const _component_kui_popup = resolveComponent("kui-popup");
  return openBlock(), createBlock(_component_kui_popup, {
    show: _ctx.show,
    onClose: $options.closeHandler
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-picker" }, {
        default: withCtx(() => [
          _ctx.showToolbar ? (openBlock(), createBlock(_component_kui_toolbar, {
            key: 0,
            cancelColor: _ctx.cancelColor,
            confirmColor: _ctx.confirmColor,
            cancelText: _ctx.cancelText,
            confirmText: _ctx.confirmText,
            title: _ctx.title,
            onCancel: $options.cancel,
            onConfirm: $options.confirm
          }, null, 8, ["cancelColor", "confirmColor", "cancelText", "confirmText", "title", "onCancel", "onConfirm"])) : createCommentVNode("", true),
          createVNode(_component_v_uni_picker_view, {
            class: "u-picker__view",
            indicatorStyle: `height: ${_ctx.$koca.addUnit(_ctx.itemHeight)}`,
            value: $data.innerIndex,
            immediateChange: _ctx.immediateChange,
            style: normalizeStyle({
              height: `${_ctx.$koca.addUnit(_ctx.visibleItemCount * _ctx.itemHeight)}`
            }),
            onChange: $options.changeHandler
          }, {
            default: withCtx(() => [
              (openBlock(true), createElementBlock(Fragment, null, renderList($data.innerColumns, (item, index2) => {
                return openBlock(), createBlock(_component_v_uni_picker_view_column, {
                  key: index2,
                  class: "u-picker__view__column"
                }, {
                  default: withCtx(() => [
                    _ctx.$koca.test.array(item) ? (openBlock(true), createElementBlock(Fragment, { key: 0 }, renderList(item, (item1, index1) => {
                      return openBlock(), createBlock(_component_v_uni_text, {
                        class: "u-picker__view__column__item u-line-1",
                        key: index1,
                        style: normalizeStyle({
                          height: _ctx.$koca.addUnit(_ctx.itemHeight),
                          lineHeight: _ctx.$koca.addUnit(_ctx.itemHeight),
                          fontWeight: index1 === $data.innerIndex[index2] ? "bold" : "normal"
                        })
                      }, {
                        default: withCtx(() => [
                          createTextVNode(toDisplayString($options.getItemText(item1)), 1)
                        ]),
                        _: 2
                      }, 1032, ["style"]);
                    }), 128)) : createCommentVNode("", true)
                  ]),
                  _: 2
                }, 1024);
              }), 128))
            ]),
            _: 1
          }, 8, ["indicatorStyle", "value", "immediateChange", "style", "onChange"]),
          _ctx.loading ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 1,
            class: "u-picker--loading"
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_loading_icon, { mode: "circle" })
            ]),
            _: 1
          })) : createCommentVNode("", true)
        ]),
        _: 1
      })
    ]),
    _: 1
  }, 8, ["show", "onClose"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-22ed82ee"]]);
export {
  index as default
};
