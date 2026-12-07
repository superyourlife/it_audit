import { defineComponent } from "vue";

export default defineComponent({
  name: "FormDialog",
  emits: ["submit", "close"],
  props: {
    title: {
      type: String,
      default: "区块-新增",
    },
  },
  setup(props, { emit, expose }) {
    const visible = ref(false);

    const items = computed(() => [
      {
        label: "名称",
        prop: "sectionName",
        rules: [{ valid: "length[1,64]", trigger: "blur" }],
        required: true,
        itemWidth: '100%',
        colspan: 1,
      },
      {
        label: "代码",
        prop: "sectionCode",
        required: true,
        rules: [{ valid: "en_[1,32]", trigger: "blur" }],
        itemWidth: '100%',
          colspan: 1,
      },
      {
        label: "分组",
        prop: "groupId",
        mold: "select",
        moldProps: {  options: [{ label: '默认分组', value: -1 }] },
        itemWidth: '100%',
        colspan: 1,
        disabled: true,
        tips: "默认分配到默认分组，组件管理页面中支持修改分组",
      },
      {
        mold: 'Textarea',
        label: "描述",
        prop: "description",
        rules: [{ valid: "length[1,255]", trigger: "blur" }],
        itemWidth: '100%',
        colspan: 1,
      },
    ]);

    const formRef = ref();

    const model = ref({
      sectionName: "",
      sectionCode: "",
      description: "",
      groupId: -1,
    });

    const resetForm = () => {
      model.value = {
        sectionName: "",
        sectionCode: "",
        description: "",
        groupId: -1,
      };
    };

    const submitForm = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          visible.value = false;
          emit("submit", {...model.value, groupId: -1});
        }
      });
    };
    const closeForm = () => {
      visible.value = false;
      emit("close");
    };

    expose({
      show() {
        resetForm();
        visible.value = true;
      },
      hide() {
        visible.value = false;
      },
    });

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={props.title}
          okCallback={submitForm}
          cancelCallback={closeForm}
        >
          <kui-form ref={formRef} model={model.value} items={items.value}></kui-form>
        </kui-dialog>
      );
    };
  },
});
