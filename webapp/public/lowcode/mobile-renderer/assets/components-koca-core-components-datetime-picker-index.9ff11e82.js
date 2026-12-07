import { _ as _props, m as mixin, e as dayjs } from "./index.58997a42.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { resolveComponent, openBlock, createBlock } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否打开组件
  show: {
    type: Boolean,
    default: _props.datetimePicker.show
  },
  // 是否展示顶部的操作栏
  showToolbar: {
    type: Boolean,
    default: _props.datetimePicker.showToolbar
  },
  // 绑定值
  modelValue: {
    type: [String, Number],
    default: _props.datetimePicker.value
  },
  // 顶部标题
  title: {
    type: String,
    default: _props.datetimePicker.title
  },
  // 展示格式，mode=date为日期选择，mode=time为时间选择，mode=year-month为年月选择，mode=datetime为日期时间选择
  mode: {
    type: String,
    default: _props.datetimePicker.mode
  },
  // 可选的最大时间
  maxDate: {
    type: Number,
    // 最大默认值为后10年
    default: _props.datetimePicker.maxDate
  },
  // 可选的最小时间
  minDate: {
    type: Number,
    // 最小默认值为前10年
    default: _props.datetimePicker.minDate
  },
  // 可选的最小小时，仅mode=time有效
  minHour: {
    type: Number,
    default: _props.datetimePicker.minHour
  },
  // 可选的最大小时，仅mode=time有效
  maxHour: {
    type: Number,
    default: _props.datetimePicker.maxHour
  },
  // 可选的最小分钟，仅mode=time有效
  minMinute: {
    type: Number,
    default: _props.datetimePicker.minMinute
  },
  // 可选的最大分钟，仅mode=time有效
  maxMinute: {
    type: Number,
    default: _props.datetimePicker.maxMinute
  },
  // 选项过滤函数
  filter: {
    type: [Function, null],
    default: _props.datetimePicker.filter
  },
  // 选项格式化函数
  formatter: {
    type: [Function, null],
    default: _props.datetimePicker.formatter
  },
  // 是否显示加载中状态
  loading: {
    type: Boolean,
    default: _props.datetimePicker.loading
  },
  // 各列中，单个选项的高度
  itemHeight: {
    type: [String, Number],
    default: _props.datetimePicker.itemHeight
  },
  // 取消按钮的文字
  cancelText: {
    type: String,
    default: _props.datetimePicker.cancelText
  },
  // 确认按钮的文字
  confirmText: {
    type: String,
    default: _props.datetimePicker.confirmText
  },
  // 取消按钮的颜色
  cancelColor: {
    type: String,
    default: _props.datetimePicker.cancelColor
  },
  // 确认按钮的颜色
  confirmColor: {
    type: String,
    default: _props.datetimePicker.confirmColor
  },
  // 每列中可见选项的数量
  visibleItemCount: {
    type: [String, Number],
    default: _props.datetimePicker.visibleItemCount
  },
  // 是否允许点击遮罩关闭选择器
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.datetimePicker.closeOnClickOverlay
  },
  // 各列的默认索引
  defaultIndex: {
    type: Array,
    default: _props.datetimePicker.defaultIndex
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
function times(n, iteratee) {
  let index2 = -1;
  const result = Array(n < 0 ? 0 : n);
  while (++index2 < n) {
    result[index2] = iteratee(index2);
  }
  return result;
}
const _sfc_main = {
  name: "datetime-picker",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      columns: [],
      innerDefaultIndex: [],
      innerFormatter: (type, value) => value
    };
  },
  watch: {
    show(newValue, oldValue) {
      if (newValue) {
        this.updateColumnValue(this.innerValue);
      }
    },
    propsChange() {
      this.init();
    }
  },
  computed: {
    // 如果以下这些变量发生了变化，意味着需要重新初始化各列的值
    propsChange() {
      return [
        this.mode,
        this.maxDate,
        this.minDate,
        this.minHour,
        this.maxHour,
        this.minMinute,
        this.maxMinute,
        this.filter
      ];
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.innerValue = this.correctValue(this.value);
      this.updateColumnValue(this.innerValue);
    },
    // 在微信小程序中，不支持将函数当做props参数，故只能通过ref形式调用
    setFormatter(e) {
      this.innerFormatter = e;
    },
    // 关闭选择器
    close() {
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
      this.$emit("update:modelValue", this.innerValue);
      this.$emit("confirm", {
        value: this.innerValue,
        mode: this.mode
      });
    },
    //用正则截取输出值,当出现多组数字时,抛出错误
    intercept(e, type) {
      let judge = e.match(/\d+/g);
      if (judge.length > 1) {
        uni.$koca.error("请勿在过滤或格式化函数时添加数字");
        return 0;
      } else if (type && judge[0].length == 4) {
        return judge[0];
      } else if (judge[0].length > 2) {
        uni.$koca.error("请勿在过滤或格式化函数时添加数字");
        return 0;
      } else {
        return judge[0];
      }
    },
    // 列发生变化时触发
    change(e) {
      const { indexs, values } = e;
      let selectValue = "";
      if (this.mode === "time") {
        selectValue = `${this.intercept(values[0][indexs[0]])}:${this.intercept(
          values[1][indexs[1]]
        )}`;
      } else {
        const year = parseInt(this.intercept(values[0][indexs[0]], "year"));
        const month = parseInt(this.intercept(values[1][indexs[1]]));
        let date = parseInt(
          values[2] ? this.intercept(values[2][indexs[2]]) : 1
        );
        let hour = 0, minute = 0;
        const maxDate = dayjs(`${year}-${month}`).daysInMonth();
        if (this.mode === "year-month") {
          date = 1;
        }
        date = Math.min(maxDate, date);
        if (this.mode === "datetime") {
          hour = parseInt(this.intercept(values[3][indexs[3]]));
          minute = parseInt(this.intercept(values[4][indexs[4]]));
        }
        selectValue = Number(new Date(year, month - 1, date, hour, minute));
      }
      selectValue = this.correctValue(selectValue);
      this.innerValue = selectValue;
      this.updateColumnValue(selectValue);
      this.$emit("change", {
        value: selectValue,
        // 微信小程序不能传递this实例，会因为循环引用而报错
        picker: this.$refs.picker,
        mode: this.mode
      });
    },
    // 更新各列的值，进行补0、格式化等操作
    updateColumnValue(value) {
      this.innerValue = value;
      this.updateColumns();
      this.updateIndexs(value);
    },
    // 更新索引
    updateIndexs(value) {
      let values = [];
      const formatter = this.formatter || this.innerFormatter;
      const padZero = uni.$koca.padZero;
      if (this.mode === "time") {
        const timeArr = value.split(":");
        values = [
          formatter("hour", timeArr[0]),
          formatter("minute", timeArr[1])
        ];
      } else {
        values = [
          formatter("year", `${dayjs(value).year()}`),
          // 月份补0
          formatter("month", padZero(dayjs(value).month() + 1))
        ];
        if (this.mode === "date") {
          values.push(formatter("day", padZero(dayjs(value).date())));
        }
        if (this.mode === "datetime") {
          values.push(
            formatter("day", padZero(dayjs(value).date())),
            formatter("hour", padZero(dayjs(value).hour())),
            formatter("minute", padZero(dayjs(value).minute()))
          );
        }
      }
      const indexs = this.columns.map((column, index2) => {
        return Math.max(
          0,
          column.findIndex((item) => item === values[index2])
        );
      });
      this.innerDefaultIndex = indexs;
    },
    // 更新各列的值
    updateColumns() {
      const formatter = this.formatter || this.innerFormatter;
      const results = this.getOriginColumns().map(
        (column) => column.values.map((value) => formatter(column.type, value))
      );
      this.columns = results;
    },
    getOriginColumns() {
      const results = this.getRanges().map(({ type, range }) => {
        let values = times(range[1] - range[0] + 1, (index2) => {
          let value = range[0] + index2;
          value = type === "year" ? `${value}` : uni.$koca.padZero(value);
          return value;
        });
        if (this.filter) {
          values = this.filter(type, values);
        }
        return { type, values };
      });
      return results;
    },
    // 通过最大值和最小值生成数组
    generateArray(start, end) {
      return Array.from(new Array(end + 1).keys()).slice(start);
    },
    // 得出合法的时间
    correctValue(value) {
      const isDateMode = this.mode !== "time";
      if (isDateMode && !uni.$koca.test.date(value)) {
        value = this.minDate;
      } else if (!isDateMode && !value) {
        value = `${uni.$koca.padZero(this.minHour)}:${uni.$koca.padZero(
          this.minMinute
        )}`;
      }
      if (!isDateMode) {
        if (String(value).indexOf(":") === -1)
          return uni.$koca.error("时间错误，请传递如12:24的格式");
        let [hour, minute] = value.split(":");
        hour = uni.$koca.padZero(
          uni.$koca.range(this.minHour, this.maxHour, Number(hour))
        );
        minute = uni.$koca.padZero(
          uni.$koca.range(this.minMinute, this.maxMinute, Number(minute))
        );
        return `${hour}:${minute}`;
      } else {
        value = dayjs(value).isBefore(dayjs(this.minDate)) ? this.minDate : value;
        value = dayjs(value).isAfter(dayjs(this.maxDate)) ? this.maxDate : value;
        return value;
      }
    },
    // 获取每列的最大和最小值
    getRanges() {
      if (this.mode === "time") {
        return [
          {
            type: "hour",
            range: [this.minHour, this.maxHour]
          },
          {
            type: "minute",
            range: [this.minMinute, this.maxMinute]
          }
        ];
      }
      const { maxYear, maxDate, maxMonth, maxHour, maxMinute } = this.getBoundary("max", this.innerValue);
      const { minYear, minDate, minMonth, minHour, minMinute } = this.getBoundary("min", this.innerValue);
      const result = [
        {
          type: "year",
          range: [minYear, maxYear]
        },
        {
          type: "month",
          range: [minMonth, maxMonth]
        },
        {
          type: "day",
          range: [minDate, maxDate]
        },
        {
          type: "hour",
          range: [minHour, maxHour]
        },
        {
          type: "minute",
          range: [minMinute, maxMinute]
        }
      ];
      if (this.mode === "date")
        result.splice(3, 2);
      if (this.mode === "year-month")
        result.splice(2, 3);
      return result;
    },
    // 根据minDate、maxDate、minHour、maxHour等边界值，判断各列的开始和结束边界值
    getBoundary(type, innerValue) {
      const value = new Date(innerValue);
      const boundary = new Date(this[`${type}Date`]);
      const year = dayjs(boundary).year();
      let month = 1;
      let date = 1;
      let hour = 0;
      let minute = 0;
      if (type === "max") {
        month = 12;
        date = dayjs(value).daysInMonth();
        hour = 23;
        minute = 59;
      }
      if (dayjs(value).year() === year) {
        month = dayjs(boundary).month() + 1;
        if (dayjs(value).month() + 1 === month) {
          date = dayjs(boundary).date();
          if (dayjs(value).date() === date) {
            hour = dayjs(boundary).hour();
            if (dayjs(value).hour() === hour) {
              minute = dayjs(boundary).minute();
            }
          }
        }
      }
      return {
        [`${type}Year`]: year,
        [`${type}Month`]: month,
        [`${type}Date`]: date,
        [`${type}Hour`]: hour,
        [`${type}Minute`]: minute
      };
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_picker = resolveComponent("kui-picker");
  return openBlock(), createBlock(_component_kui_picker, {
    ref: "picker",
    show: _ctx.show,
    closeOnClickOverlay: _ctx.closeOnClickOverlay,
    columns: $data.columns,
    title: _ctx.title,
    itemHeight: _ctx.itemHeight,
    showToolbar: _ctx.showToolbar,
    visibleItemCount: _ctx.visibleItemCount,
    defaultIndex: $data.innerDefaultIndex,
    cancelText: _ctx.cancelText,
    confirmText: _ctx.confirmText,
    cancelColor: _ctx.cancelColor,
    confirmColor: _ctx.confirmColor,
    onClose: $options.close,
    onCancel: $options.cancel,
    onConfirm: $options.confirm,
    onChange: $options.change
  }, null, 8, ["show", "closeOnClickOverlay", "columns", "title", "itemHeight", "showToolbar", "visibleItemCount", "defaultIndex", "cancelText", "confirmText", "cancelColor", "confirmColor", "onClose", "onCancel", "onConfirm", "onChange"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-6e372ffc"]]);
export {
  index as default
};
