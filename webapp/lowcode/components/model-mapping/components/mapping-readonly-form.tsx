import { ElDescriptions, ElDescriptionsItem, ElTooltip, ElIcon } from "element-plus";
import { InfoFilled, MilkTea, Burger } from "@element-plus/icons-vue";
import { defineComponent, reactive, computed } from "vue";

export default defineComponent({
  name: "MappingReadonlyForm",
  props: {
    modelMap: {
      type: Object,
      default: () => ({}),
    },
    extraModelItems: {
      type: Array,
      default: () => [],
    },
  },

  setup(props) {
    const originModelProps = reactive<any[]>([
      {
        prop: "prop",
        label: "字段名",
        tips: "表格：对应列data内容的字段名；表单：输入项绑定 form 中model的 key 值, 存在子对象（支持一层子对象）时候为[parentKey].[childKey]",
      },
      {
        prop: "label",
        label: "标题",
        tips: "表格：列显示的标题；表单：标签文字",
      },
      {
        prop: "size",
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
      {
        prop: "moldProps",
        label: "表单控件额外属性",
        icon: Burger,
        tips: "详见对应控件文档 http://10.202.63.24:9099/components/",
      },
    ]);

    /**
     * 合并两个数组，如果prop相等，则用arr1中的项覆盖arr2中的项
     * @param {Array} arr1 - 第一个数组
     * @param {Array} arr2 - 第二个数组
     * @param {string} prop - 用于比较的属性
     * @returns {Array} - 合并后的数组
     */
    function mergeArraysByProp(arr1, arr2, prop) {
      const mergedArray = [...arr2];
      // 遍历arr1
      arr1.forEach((item1) => {
        const index = arr2.findIndex((item2) => item2[prop] === item1[prop]);
        if (index !== -1) {
          mergedArray[index] = item1;
        } else {
          // 如果没有找到相等的项，则直接添加item1
          mergedArray.push(item1);
        }
      });

      return mergedArray;
    }

    const modelItems = computed(() => {
      const mergedModelItems = mergeArraysByProp(props.extraModelItems, originModelProps, "prop");
      return mergedModelItems;
    });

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

    return () => {
      return (
        <div style={{ height: "100%", "overflow-y": "scroll" }}>
          <ElDescriptions title="组件属性映射规则" column={1}>
            {{
              default: () => {
                return modelItems.value.map((mI) => {
                  return (
                    <ElDescriptionsItem key={mI.prop}>
                      {{
                        default: () => props.modelMap[mI.prop] || "未设置",
                        label: () => {
                          return renderLabel(mI);
                        },
                      }}
                    </ElDescriptionsItem>
                  );
                });
              },
            }}
          </ElDescriptions>
        </div>
      );
    };
  },
});
