import { defineComponent } from "vue";
import { useVModel } from "@vueuse/core";
import ApiParams from "./api-params";
import FieldMapping from "./field-mapping";
export default defineComponent({
  name: "ApiEditor",
  components: {
    ApiParams,
    FieldMapping,
  },
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    const modelValue = useVModel(props, "modelValue", emit);
    return () => (
      <kui-form item-width="100%">
        <div>
          <kui-form-item label="名称" required>
            <kui-input v-model={modelValue.value.name}></kui-input>
          </kui-form-item>
        </div>
        <div>
          <kui-form-item label="接口地址" required>
            <kui-input v-model={modelValue.value.url}></kui-input>
          </kui-form-item>
        </div>
        <div>
          <kui-form-item label="请求方式" required>
            <kui-select v-model={modelValue.value.method}>
              <kui-option value="GET">GET</kui-option>
              <kui-option value="POST">POST</kui-option>
            </kui-select>
          </kui-form-item>
        </div>
        <div>
          <kui-form-item label="请求参数">
            <ApiParams v-model={modelValue.value.params} />
          </kui-form-item>
        </div>
        <div>
          <kui-form-item label="映射字段">
            {/* <kui-input v-model={modelValue.value.response}></kui-input> */}
            <FieldMapping v-model={modelValue.value.mapping} />
          </kui-form-item>
        </div>
      </kui-form>
    );
  },
});
