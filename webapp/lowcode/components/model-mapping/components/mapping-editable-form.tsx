import { defineComponent, ref, reactive } from "vue";
import { InfoFilled, MilkTea, Burger } from "@element-plus/icons-vue";
import {
  ElFormItem,
  ElIcon,
  ElForm,
  ElInput,
  ElButton,
  ElContainer,
  ElMain,
  ElFooter,
  ElDialog,
  ElSelect,
  ElOption,
  ElMessage,
} from "element-plus";
import styles from "./mapping-editable-form.module.scss";
export default defineComponent({
  name: "MappingEditableForm",
  props: {
    index: {
      type: Number,
      default: 4,
    },
  },
  emits: ["editSubmit"],
  setup(props, { emit }) {
    const formRef = ref();
    const originModelMap = ref<Record<string, any>>({
      prop: "prop",
      label: "label",
      moldProps: {},
    });
    const addVis = ref(false);
    const originModelProps = reactive<any[]>([
      {
        prop: "prop",
        label: "字段名",
        tips: "表格：对应列data内容的字段名；表单：输入项绑定 form 中model的 key 值, 存在子对象（支持一层子对象）时候为[parentKey].[childKey]",
        required: true,
      },
      {
        prop: "label",
        label: "标题",
        tips: "表格：列显示的标题；表单：标签文字",
        required: true,
      },
      {
        size: "size",
        label: "尺寸",
      },
      {
        prop: "dict",
        label: "翻译字典",
      },
      {
        prop: "width",
        label: "宽度",
        icon: MilkTea,
      },
      {
        prop: "minWidth",
        label: "最小宽度",
        icon: MilkTea,
      },

      {
        prop: "sortable",
        label: "是否可排序",
        icon: MilkTea,
      },
      {
        prop: "align",
        label: "对齐方式",
        tips: "单元格内容对齐方式，	left/center/right",
        icon: MilkTea,
      },
      {
        prop: "mold",
        label: "表单控件类型",
        tips: "表单项类型，如：input、select、date、textarea等，仅支持kui组件",
        icon: Burger,
      },
      {
        prop: "itemVisible",
        label: "是否显示",
        tips: "表单项是否展示？（设为false时节点不会渲染）",
        icon: Burger,
      },
      {
        prop: "required",
        label: "必填",
        icon: Burger,
      },
      {
        prop: "disabled",
        label: "禁用",
        icon: Burger,
      },
      {
        prop: "rules",
        label: "校验规则",
        tips: "表单项的校验规则，例如[{ valid: “numEn[1,8]” }]，{ valid: “ch[1,8]” }",
        icon: Burger,
      },
    ]);

    const selectedMolds = ref([]);

    const moldOpts = ref<Array<any>>([
      {
        label: "选项列表数组",
        value: "options",
      },
      {
        label: "选择后 value 的 key",
        value: "value-key",
      },
      {
        label: "展示项 label 的 key",
        value: "label-key",
      },
      {
        label: "提示信息",
        value: "tips",
      },
      {
        label: "控件为空时文字提示",
        value: "placeholder",
      },
      {
        label: "最大输入长度",
        value: "maxlength",
      },
      {
        label: "最小输入长度",
        value: "minlength",
      },
      {
        label: "浏览器原生autocomplete属性",
        value: "autocomplete",
      },
      {
        label: "最大值",
        value: "max",
      },
      {
        label: "最小值",
        value: "min",
      },
      {
        label: "是否只读",
        value: "readonly",
      },
    ]);

    const moldPropsItems = ref<any[]>([]);

    const renderLabel = (mI: any) => {
      const iconComp = mI.icon;
      const icon = iconComp ? (
        <ElIcon>
          <iconComp />
        </ElIcon>
      ) : null;
      return (
        <>
          {icon}
          {mI?.tips ? (
            <span>
              {mI.label}
              <ElTooltip placement="top" content={mI.tips}>
                <ElIcon>
                  <InfoFilled />
                </ElIcon>
              </ElTooltip>
            </span>
          ) : (
            mI.label
          )}
        </>
      );
    };

    const renderDeleteFormItem = (item, index) => {
      return (
        <ElFormItem prop={item.value}>
          {{
            label: () => {
              return renderLabel(item);
            },
            default: () => {
              return (
                <div class={styles.deletableItem}>
                  <ElInput v-model={originModelMap.value.moldProps[item.value]}></ElInput>
                  <ElButton onClick={() => handleDeleteItem(index)}>删除</ElButton>
                </div>
              );
            },
          }}
        </ElFormItem>
      );
    };

    const handleDeleteItem = (index) => {
      if (index !== -1) {
        moldPropsItems.value.splice(index, 1);
      }
    };

    const applyAdd = () => {
      if (selectedMolds.value && selectedMolds.value.length) {
        moldPropsItems.value = [];
        selectedMolds.value.forEach((item) => {
          const parse: object =
            typeof JSON.parse(item) === "object"
              ? JSON.parse(item)
              : {
                  value: item,
                  label: item,
                };

          moldPropsItems.value.push(parse);
        });
      }
      toggleDialogVis();
    };

    const toggleDialogVis = () => {
      addVis.value = !addVis.value;
    };

    const renderFormItems = () => {
      const originI = originModelProps.map((item) => {
        return (
          <ElFormItem prop={item.prop} required={item.required}>
            {{
              label: () => renderLabel(item),
              default: () => <ElInput v-model={originModelMap.value[item.prop]}></ElInput>,
            }}
          </ElFormItem>
        );
      });

      const moldI = moldPropsItems.value.map((item, index) => {
        return renderDeleteFormItem(item, index);
      });

      return [...originI, ...moldI];
    };

    const handleSubmit = () => {
      formRef.value.validate((valid: boolean) => {
        if (valid) {
          emit("editSubmit", originModelMap.value, props.index);
        } else {
          ElMessage.warning("请检查必填项");
        }
      });
    };

    return () => {
      return (
        <div class={styles.MappingEditableFormContainer}>
          <ElContainer>
            <ElMain height="calc(100% - 64px)">
              <ElForm ref={formRef} model={originModelMap.value} labelWidth="150px">
                {{
                  default: () => renderFormItems(),
                }}
              </ElForm>
            </ElMain>
            <ElFooter height="64px">
              <div>
                找不到对应的属性？点击
                <ElButton type="text" onClick={toggleDialogVis}>
                  添加
                </ElButton>
              </div>
              <ElButton type="primary" onClick={handleSubmit}>
                应用
              </ElButton>
            </ElFooter>
          </ElContainer>
          <ElDialog v-model={addVis.value}>
            {{
              default: () => (
                <ElSelect v-model={selectedMolds.value} multiple clearable filterable allow-create>
                  {{
                    default: () => {
                      return moldOpts.value.map((item) => {
                        const value = JSON.stringify(item);
                        return <ElOption label={item.label} value={value}></ElOption>;
                      });
                    },
                  }}
                </ElSelect>
              ),
              footer: () => (
                <div>
                  <ElButton onClick={toggleDialogVis}>取消</ElButton>
                  <ElButton type="primary" onClick={applyAdd}>
                    应用
                  </ElButton>
                </div>
              ),
            }}
          </ElDialog>
        </div>
      );
    };
  },
});
