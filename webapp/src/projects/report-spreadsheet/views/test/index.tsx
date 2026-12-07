import { defineComponent, reactive } from "vue";
import "./index.scss";

export default defineComponent({
  name: "testDemo",
  setup() {
    const state = reactive({
      model: {
        name: "",
      },
      flag: true,
    });

    const mockAreaData = [
      {
        id: "1",
        label: "华东地区",
        children: [
          {
            id: "1-1",
            label: "上海",
          },
          {
            id: "1-2",
            label: "江苏",
            children: [
              {
                id: "1-2-1",
                label: "南京",
              },
              {
                id: "1-2-2",
                label: "苏州",
              },
            ],
          },
        ],
      },
      {
        id: "2",
        label: "华北地区",
        children: [
          {
            id: "2-1",
            label: "北京",
          },
          {
            id: "2-2",
            label: "天津",
          },
        ],
      },
    ];

    const renderItem = () => {
      return state.flag ? (
        <kui-input v-model={state.model.name} />
      ) : (
        <kui-tree-select
          v-model={state.model.name}
          data={mockAreaData}
          nodeKey="id"
          valueKey="id"
          labelKey="label"
        />
      );
    };

    return () => {
      return (
        <kui-form model={state.model}>
          <kui-form-item prop="name" label="名称">
            {renderItem()}
          </kui-form-item>
          <kui-form-item>
            <kui-button type="primary" onClick={() => (state.flag = !state.flag)}>
              提交
            </kui-button>
          </kui-form-item>
        </kui-form>
      );
    };
  },
});
