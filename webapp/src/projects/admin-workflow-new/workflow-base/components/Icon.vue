<template>
  <el-icon
    ref="elRef"
    :class="[$attrs.class, 'app-iconify kuiicon', spin && 'app-iconify-spin']"
    :size="size"
    :color="color"
  >
    <component :is="icon" />
  </el-icon>
</template>
<script lang="ts">
  import { propTypes } from "@szkingdom.koca/template/utils/propTypes";
  import type { PropType } from "vue";
  import { computed, CSSProperties, defineComponent, ref } from "vue";

  export default defineComponent({
    name: "Icon",
    props: {
      // icon name
      icon: String,
      // icon color
      color: String,
      // icon size
      size: {
        type: [String, Number] as PropType<string | number>,
        default: 14,
      },
      spin: propTypes.bool.def(false),
      prefix: {
        type: String,
        default: '',
      },
    },
    setup(props) {
      const elRef = ref(null);

      const getWrapStyle = computed((): CSSProperties => {
        const { size, color } = props;
        let fs = size;
        if (typeof size === 'string') {
          fs = parseInt(size, 10);
        }

        return {
          fontSize: `${fs}px`,
          color: color,
          display: "inline-flex",
        };
      });

      return { elRef, getWrapStyle };
    },
  });
</script>
