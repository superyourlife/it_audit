import { ref, onMounted, watch } from "vue"
import { ModeMap } from "./config";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { KuiMessageBox } from "@szkingdom.koca/ui";

export enum TypeEnum {
  every = "1", // 每秒|每分|每时|每日|每月|每周|每年
  cycle =  "2", // 周期
  loop = "3", // 循环
  appoint = "4", // 指定
  noset= "5", // 不指定
  last="6", // 最后 本月最后一天， 本月最后一周
  appointWeek = "7", // 指定周
  workday= "8", // 工作日
}
export const useModeModel = (mode: 'minute' | 'second' |'hour' |'day' | 'month' | 'week' | 'year',
   model, options ) => {
   const {
    type,
    appoint,
    appointOptions,
    cycle,
    loop,
    work,
    week,
    last
   } = options

  const resultArr = computed(() => {
    const result: string[] = [];
    switch (type.value) {
      case TypeEnum.every: // 每秒
        result.push("*");
        break;
      case TypeEnum.cycle: // 年期
        result.push(`${cycle.value.start}-${cycle.value.end}`);
        break;
      case TypeEnum.loop: // 循环
        result.push(`${loop.value.start}/${loop.value.end}`);
        break;
      case TypeEnum.appoint: // 指定
        result.push(appoint.value.join(","));
        break;
      case TypeEnum.noset: // 不指定
        result.push("?");
        break;
      case TypeEnum.last: // 最后
        result.push(`${last.value === 0 ? "" : last.value}L`);
        break;
      case TypeEnum.appointWeek: // 指定周
        result.push(`${week.value.start}#${week.value.end}`);
        break;
      case TypeEnum.workday: // 工作日
        result.push(`${work.value}W`);
        break;
      default: // 不指定
        result.push("?");
        break;
    }
    return result;
  });

  function initAppointOptions () {
    const rangeEnd = ModeMap[mode].appointEnd;
    const rangeStart = ModeMap[mode].appointStart;
    if(rangeEnd){
      for( let i = rangeStart || 0;i<rangeEnd;i++){
        if(i < 10){
          appointOptions.value.push({
            label: `0${i}`,
            value: `0${i}`,
          });
        }else{
          appointOptions.value.push({
            label: i.toString(),
            value: i.toString(),
          });
        }
      }
    }
    
  }

  const isWeek = computed(() => mode === 'week')

  function parseValue(value: string) {
    return isWeek.value ? Number(value) : value;
  }

  function initData() {
    if (!model.value) {
      return;
    }
    if (model.value === "?") {
      // 5 不指定
      type.value = TypeEnum.noset;
    } else if (model.value.indexOf("-") !== -1) {
      // 2周期
      if (model.value.split("-").length === 2) {
        type.value = TypeEnum.cycle;
        cycle.value.start = parseValue(model.value.split("-")[0])
        cycle.value.end = parseValue(model.value.split("-")[1])
      }
    } else if (model.value.indexOf("/") !== -1) {
      // 3循环
      if (model.value.split("/").length === 2) {
        type.value = TypeEnum.loop;
        loop.value.start = model.value.split("/")[0];
        loop.value.end = model.value.split("/")[1];
      }
    } else if (model.value.indexOf("*") !== -1) {
      // 1每
      type.value = TypeEnum.every;
    } else if (model.value.indexOf("L") !== -1) {
      // 6最后
      type.value = TypeEnum.last;
      last.value = parseValue(model.value.replace("L", ""))
      console.log('last.value', model.value.replace("L", ""), last.value)
    } else if (model.value.indexOf("#") !== -1) {
      // 7指定周
      if (model.value.split("#").length === 2) {
        type.value = TypeEnum.appointWeek;
        week.value.start = parseValue(model.value.split("#")[0])
        week.value.end = parseValue(model.value.split("#")[1])
      }
    } else if (model.value.indexOf("W") !== -1) {
      // 8工作日
      type.value = TypeEnum.workday;
      work.value = model.value.replace("W", "");
    } else {
      // *
      type.value = TypeEnum.appoint;
      appoint.value =model.value.split(",").map(parseValue);
    }
  }

  watch(
    () => resultArr.value,
    () => {
      model.value = resultArr.value.join(",");
    },
  );

  watch(() => model.value, () => {
    initData();
  })

  watch(
    () => appoint?.value,
    (val) => {
      if (!val.length && type.value === TypeEnum.appoint) {
        type.value = TypeEnum.every;
      } else if(val.length){
        type.value = TypeEnum.appoint;
      }
    },
  );

  // type change 时， 清理数据
  watch(
    () => type.value,
    (val) => {
      if(val !== "4" && appoint){
        appoint.value = []
      }
      if(val !== "2" && cycle){
        cycle.value = { start: 1, end: 2}
      }
      if(val !== "3" && loop){
        loop.value = { start: 0, end: 1}
      }
    },
  );

  onMounted(() => {
    initAppointOptions();
    initData();
    if(mode === 'month'){
      cycle.value = { start: 1, end: 2}
      loop.value = { start: 1, end: 1} // 第一天开始，每天执行一次
    }else if(mode === 'hour'){
      loop.value = { start: 0, end: 2}
    }
    
  })
  return { type, appointOptions, appoint,
    loop,
    cycle,
    work,
    week,
    last,
   }
}

export const useCronValue = (model) => {
  const sValue = ref("*");
  const mValue = ref("*");
  const hValue = ref("*");
  const dValue = ref("?");
  const monthValue = ref("*");
  const weekValue = ref("*");
  const yearValue = ref("*");
  const yearStr = computed(() => {
    let val = "";
    if (yearValue.value.includes("*")) {
      val = "每年";
    } else if (yearValue.value === "") {
      val = ``;
    } else if (yearValue.value.includes("-")) {
      let data = yearValue.value.split("-");
      val = `${data[0]}至${data[1]}年`;
    }
    return val;
  });
  const monthStr = computed(() => {
    let val = "";
    if (monthValue.value.includes("*")) {
      val = "每月";
    } else if (monthValue.value.includes("-")) {
      let data = monthValue.value.split("-");
      val = `${data[0]}至${data[1]}月`;
    } else if (monthValue.value.includes("/")) {
      let data = monthValue.value.split("/");
      val = `从${data[0]}月起每隔${data[1]}月`;
    } else if (monthValue.value.includes("?")) {
      val = "";
    } else {
      val = `${monthValue.value}月`;
    }
    return val;
  });
  const dayStr = computed(() => {
    let val = "";
    if (dValue.value.includes("*")) {
      val = "每天";
    } else if (dValue.value.includes("?")) {
      val = ``;
    } else if (dValue.value.includes("-")) {
      let data = dValue.value.split("-");
      val = `${data[0]}至${data[1]}日`;
    } else if (dValue.value.includes("/")) {
      let data = dValue.value.split("/");
      val = `从${data[0]}日起每隔${data[1]}日`;
    } else if (dValue.value.includes("L")) {
      val = "最后一天";
    } else {
      val = `${dValue.value}日`;
    }
    return val;
  });
  const hourStr = computed(() => {
    let val = "";
    if (hValue.value.includes("*")) {
      val = "每小时";
    } else if (hValue.value.includes("-")) {
      let data = hValue.value.split("-");
      val = `${data[0]}至${data[1]}时`;
    } else if (hValue.value.includes("/")) {
      let data = hValue.value.split("/");
      val = `从${data[0]}时起每隔${data[1]}小时`;
    } else if (hValue.value.includes("?")) {
      val = "";
    } else {
      val = `${hValue.value}小时`;
    }
    return val;
  });
  const minStr = computed(() => {
    let val = "";
    if (mValue.value.includes("*")) {
      val = "每分钟";
    } else if (mValue.value.includes("-")) {
      let data = mValue.value.split("-");
      val = `${data[0]}至${data[1]}分钟`;
    } else if (mValue.value.includes("/")) {
      let data = mValue.value.split("/");
      val = `从${data[0]}分钟起每隔${data[1]}分钟`;
    } else if (mValue.value.includes("?")) {
      val = "";
    } else {
      val = `${mValue.value}分钟`;
    }
    return val;
  });
  const secStr = computed(() => {
    let val = "";
    if (sValue.value.includes("*")) {
      val = "每秒";
    } else if (sValue.value.includes("-")) {
      let data = sValue.value.split("-");
      val = `${data[0]}至${data[1]}秒`;
    } else if (sValue.value.includes("/")) {
      let data = sValue.value.split("/");
      val = `从${data[0]}秒起每隔${data[1]}秒`;
    } else if (sValue.value.includes("?")) {
      val = "";
    } else {
      val = `${sValue.value}秒`;
    }
    return val;
  });
  const weekStr = computed(() => {
    let val = "";
    if (weekValue.value.includes("*")) {
      val = "每周";
    } else if (weekValue.value.includes("?")) {
      val = ``;
    } else if (weekValue.value.includes("-")) {
      let data = weekValue.value.split("-");
      val = `从周${data[0]}至周${data[1]}`;
    } else if (weekValue.value.includes("/")) {
      let data = weekValue.value.split("/");
      val = `从周${data[0]}起每隔${data[1]}天执行一次`;
    } else if (weekValue.value.includes("#")) {
      let data = weekValue.value.split("#");
      val = `本月第${data[0]}周，星期${data[1]}`;
    } else if (weekValue.value.includes("L")) {
      let data = weekValue.value.replace(/L/g, "");
      val = `本月最后一个星期${data}`;
    } else {
      val = `周${weekValue.value}`;
    }
    return val;
  });

  const tableData = computed(() => {
    return [
      {
        sVal: sValue.value,
        mVal: mValue.value,
        hVal: hValue.value,
        dVal: dValue.value,
        monthVal: monthValue.value,
        weekVal: weekValue.value,
        yearVal: yearValue.value,
      },
    ];
  });
  const cronValue = computed(() => {
    return `${yearStr.value} ${monthStr.value} ${weekStr.value} ${dayStr.value} ${hourStr.value} ${minStr.value} ${secStr.value} 执行`;
  });

  const setData = () => {
    const { t } = useI18n();

    if (!dValue.value && !weekValue.value) {
      return "";
    }
    if (dValue.value === "?" && weekValue.value === "?") {
      KuiMessageBox({
        message: t("job.job.mess1"),
        type: "error",
      });
      return;
    }
    if (dValue.value !== "?" && weekValue.value !== "?") {
      KuiMessageBox({
        message: t("job.job.mess2"),
        type: "error",
      });
      return;
    }
    let v = `${sValue.value} ${mValue.value} ${hValue.value} ${dValue.value} ${monthValue.value} ${weekValue.value} ${yearValue.value}`;
    if (v !== model.value) {
      model.value = v;
    }
    return v;
  };

  function resetCron() {
    sValue.value = "*";
    mValue.value = "*";
    hValue.value = "*";
    dValue.value = "?";
    monthValue.value = "*";
    weekValue.value = "*";
    yearValue.value = "*";
  }

  function updateVal() {
    if (!model.value) {
      return;
    }
    let arrays = model.value.split(" ");
    sValue.value = arrays[0];
    mValue.value = arrays[1];
    hValue.value = arrays[2];
    dValue.value = arrays[3];
    monthValue.value = arrays[4];
    weekValue.value = arrays[5];
    yearValue.value = arrays[6] || "?";
  }

  

  watch(
    () => model.value,
    () => {
      updateVal();
    },
    {
      immediate: true
    }
  );


  return {
    cronValue,
    resetCron,
    tableData,
    setData,
    sValue,
    mValue,
    hValue,
    dValue,
    monthValue,
    weekValue,
    yearValue,
  }
}

export const getCnStr = (value) => {
  const transModel = ref(value);
  const { cronValue} = useCronValue(transModel);
  return cronValue.value;
}