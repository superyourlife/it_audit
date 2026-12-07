<template>
  <div class="w-100%">
    <input-button
      icon="kui-icon-setting"
      class="mt-8px"
      :mold-props="{
        modelValue: inputText,
        showTooltip: true,
        variant: 'fill',
      }"
      @btnClick="openDialog"
      @clear="
        () =>
          emit('set-timeouthandler', {
            tasklisteners: [],
            duedatedefinition: '',
          })
      "
    />
    <kui-dialog
      v-model="dialogVisible"
      destroy-on-close
      title="超时设置"
      width="680px"
      :ok-callback="okCallback"
      :cancel-callback="closeDialog"
    >
      <kui-form ref="formRef" :model="model" :items="items">
        <template #day>
          当前节点停留
          <kui-number v-model="model.day" width="80px" class="mr-8px ml-8px" />天
        </template>
        <template #hour>
          <kui-number v-model="model.hour" width="80px" class="mr-8px" />时
        </template>
        <template #min> <kui-number v-model="model.min" width="80px" class="mr-8px" />分 </template>
      </kui-form>
    </kui-dialog>
  </div>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref, reactive, computed, watch, onMounted } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { InputButton } from "../";
  const emit = defineEmits(["set-timeouthandler"]);
  const props = defineProps({
    duedatedefinition: {
      type: String,
      default: "",
    },
    tasklisteners: {
      type: Object,
      default: () => null,
    },
    timeout: {
      type: Boolean,
      // default: false,
    },
    urgentNotifyConfig: {
      type: Boolean,
      default: false,
    },
  });
  const { proxy } = getCurrentInstance()!;
  const formRef = ref();
  const dialogVisible = ref(false);
  const inputText = ref("不处理");
  const ruleList = ref([]);
  const model = reactive({
    day: "",
    hour: "",
    min: "",
    type: "ignore",
    delayRule: "",
    callInterface: "",
    urgentNotifyConfig: false, // 催办处理人
  });

  const typeList = [
    { value: "ignore", label: "不处理" },
    { value: "delayTime", label: "不处理并延迟过期时间" },
    { value: "skip", label: "自动到下一个节点" },
    { value: "termination", label: "终止流程" },
    { value: "callInterface", label: "调用外部接口" },
  ];

  const items = computed(() => {
    const initItems = [
      {
        prop: "day",
        label: "超时时间",
        append: { text: "天" },
        rules: [{ valid: "pInt", trigger: "blur" }],
      },
      {
        prop: "hour",
        label: "",
        append: { text: "时" },
        rules: [{ valid: "pInt", trigger: "blur" }],
      },
      {
        prop: "min",
        label: "",
        append: { text: "分" },
        rules: [{ valid: "pInt", trigger: "blur" }],
      },
      {
        mold: "switch",
        prop: "urgentNotifyConfig",
        label: "催办处理人",
      },
      {
        mold: "select",
        prop: "type",
        label: "执行动作",
        width: "440px",
        options: typeList,
      },
      {
        mold: "select",
        prop: "delayRule",
        label: "延迟规则",
        valueKey: "beanId",
        labelKey: "beanName",
        width: "440px",
        options: ruleList.value,
      },
      {
        prop: "callInterface",
        label: "外部接口",
        width: "440px",
      },
    ];
    if (model.type === "delayTime") {
      return initItems.filter((item) => item.prop !== "callInterface");
    } else if (model.type === "callInterface") {
      return initItems.filter((item) => item.prop !== "delayRule");
    } else {
      return initItems.filter((item) => item.prop !== "delayRule" && item.prop !== "callInterface");
    }
  });

  const okCallback = () => {
    formRef.value.valid(() => {
      const { day, hour, min, type, delayRule, callInterface } = model;
      // 前后置监听的值
      const listenerArr = props.tasklisteners.taskListeners.filter(
        (item) => "delegateExpression" in item,
      );
      const obj = {};
      // 时间 duedatedefinition
      if (!day && !hour && !min) {
        obj.duedatedefinition = "";
      } else {
        const d = day ? `${day}D` : "";
        const h = hour ? `${hour}H` : "";
        const m = min ? `${min}M` : "";
        const T = hour || min ? "T" : ""; // 小时或者分钟存在时候需要加分隔符T
        obj.duedatedefinition = `P${d}${T}${h}${m}`;
      }
      // 规则 tasklisteners
      if (type === "ignore" && !model.urgentNotifyConfig) {
        obj.tasklisteners = {
          // 不处理
          taskListeners: [],
        };
      } else {
        const fieldMap = {
          ignore: [],
          // 不处理并延迟过期时间
          delayTime: [{ name: "delayDueDateExpression", expression: delayRule }],
          // 自动到下一个节点
          skip: [{ name: "taskOverdueStrategy", stringValue: type }],
          // 终止流程
          termination: [{ name: "taskOverdueStrategy", stringValue: type }],
          // 调用外部接口
          callInterface: [
            { name: "taskOverdueStrategy", stringValue: type },
            { name: "callInterfaceExpression", stringValue: callInterface },
          ],
          // 催办处理人
          urgentNotify: [{ name: "urgentNotifyConfig", stringValue: '{"enabled":true}' }],
        };
        obj.tasklisteners = {
          taskListeners: [
            ...listenerArr,
            {
              event: "create",
              className: "com.szkingdom.workflow.listener.UserTaskListener",
              fields: model.urgentNotifyConfig
                ? [...fieldMap[type], ...fieldMap.urgentNotify] // 顺序不能变，后续
                : fieldMap[type],
            },
          ],
        };
      }
      setInputText(type);
      emit("set-timeouthandler", obj);
      closeDialog();
    });
  };

  const setInputText = (val) => {
    // 同步到属性面板上面的input
    for (let i = 0; i < typeList.length; i++) {
      if (typeList[i].value === val) {
        if (model.urgentNotifyConfig) {
          if (val === "ignore") {
            inputText.value = "催办处理人";
          } else {
            inputText.value = (model.urgentNotifyConfig ? "催办处理人/" : "") + typeList[i].label;
          }
        } else {
          inputText.value = typeList[i].label;
        }

        return;
      }
    }
  };
  const closeDialog = () => {
    dialogVisible.value = false;
  };
  const openDialog = () => {
    dialogVisible.value = true;
  };

  const queryRules = async () => {
    const res: any = await (proxy as any)?.$http.get(ApiList.beanQuery, {
      type: 2,
    });
    ruleList.value = res.data;
  };
  // tasklisteners回填
  watch(
    () => props.tasklisteners,
    (newValue) => {
      // delegateExpression为前后置监听项，过滤掉
      const timeoutArr = newValue?.taskListeners?.filter((item) => !("delegateExpression" in item));
      // 不处理
      if (!timeoutArr || timeoutArr.length === 0) {
        model.type = "ignore";
        setInputText("ignore");
        return;
      }
      if (timeoutArr[0]?.fields?.find((item) => item.name === "urgentNotifyConfig")) {
        model.urgentNotifyConfig = true;
        setInputText(model.type);
      }
      const timeoutFields = timeoutArr[0]?.fields?.filter(
        (item) => item.name !== "urgentNotifyConfig",
      );
      if (timeoutFields?.length > 0) {
        // 不处理并延迟过期时间
        if (timeoutFields[0].name === "delayDueDateExpression") {
          model.type = "delayTime";
          setInputText("delayTime");
          model.delayRule = timeoutFields[0].expression;
        } else if (timeoutFields[0].name === "taskOverdueStrategy") {
          // 自动到下个节点/终止流程
          if (timeoutArr[0].fields.length === 1) {
            model.type = timeoutFields[0].stringValue;
            setInputText(timeoutFields[0].stringValue);
            return;
          }
          // 调用外部接口
          model.type = "callInterface";
          setInputText("callInterface");
          model.callInterface = timeoutFields[1].stringValue;
        }
      }
    },
    { immediate: true, deep: true },
  );
  // 天时分duedatedefinition 回填
  watch(
    () => props.duedatedefinition,
    (newValue) => {
      // 获取时分秒： P|D|T|H|M替换为@，用@分割，过滤空值 (P2DT4H5M)
      const numArr = newValue
        .replace(/P|D|T|H|M/g, "@")
        .split("@")
        .filter((item) => !!item);
      for (let i = 0; i < newValue.length; i++) {
        if (newValue[i] === "D") {
          model.day = Number(numArr[0]);
        }
        if (newValue[i] === "H") {
          const isD = newValue.indexOf("D");
          model.hour = isD !== -1 ? Number(numArr[1]) : Number(numArr[0]);
        }
        if (newValue[i] === "M") {
          model.min = Number(numArr[numArr.length - 1]);
        }
      }
    },
    { immediate: true, deep: true },
  );
  watch(
    () => props.timeout,
    (newValue) => {
      if (newValue === "false") {
        const listenerArr = newValue.taskListeners.filter((item) => "delegateExpression" in item);
        const obj = {
          duedatedefinition: "",
          tasklisteners: {
            taskListeners: listenerArr,
          },
        };
        emit("set-timeouthandler", obj);
      }
    },
    { immediate: true, deep: true },
  );

  onMounted(() => {
    queryRules();
  });
</script>
