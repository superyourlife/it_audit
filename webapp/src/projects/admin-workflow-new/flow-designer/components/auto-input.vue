<template>
  <kui-input
    :placeholder="placeholder"
    v-model="model"
    @blur="blur"
    clearable
    :disabled="disabled"
  >
    <template #append>
      <span @click="generateId" style="cursor: pointer">自动填充</span>
    </template>
  </kui-input>
</template>

<script lang="ts">
import { customAlphabet } from "nanoid";

export default defineComponent({
  name: "AutoInput",
  emits: ["update:modelValue", "blur"],
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    placeholder: {
      type: String,
      default: "",
    },
    prefix: {
      type: String,
      default: "",
    },
    autocomplete: {
      type: Boolean,
      default: true,
    },
    disabled: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { emit }) {
    const model = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });
    function blur(e) {
      emit("blur", e);
    }

    function change(value) {
      emit("update:modelValue", value);
    }

    function generateId() {
      const genId = customAlphabet(
        "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz",
        6
      );
      emit("update:modelValue", props.prefix + genId());
    }

    onMounted(() => {
      if (props.autocomplete && !props.modelValue) {
        generateId();
      }
    });

    return {
      blur,
      change,
      generateId,
      model,
      disabled: props.disabled,
    };
  },
});
</script>
