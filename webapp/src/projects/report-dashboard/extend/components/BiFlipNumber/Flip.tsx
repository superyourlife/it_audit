import { defineComponent, ref, computed, watch } from "vue";
import FlipNumber from "./FlipNumber.vue";

export default defineComponent({
  name: "Flip",
  props: {
    digitNumber: {
      type: Number,
      default: 10,
    },
    modelValue: {
      type: Number,
      default: 0,
    },
  },
  setup(props) {
    const numberRef = ref<any[]>([]);

    const numberList = computed(() => {
      return Array.from({ length: props.digitNumber }, () => 0);
    });

    watch(
      () => props.modelValue,
      (newVal, oldValue) => {
        const newV = getValList(newVal);
        const oldV = getValList(oldValue);
        for (let i = 0; i < props.digitNumber; i++) {
          if (+newV[i] === +oldV[i]) {
            continue;
          }
          // 翻牌时，前牌显示旧值，后牌显示新值
          numberRef.value[i].flipDown(oldV[i], newV[i]);
        }
      },
    );

    const getValList = (val) => {
      const r: string[] = String(val || 0).split("");
      while (r.length < props.digitNumber) {
        r.unshift("0");
      }
      return r;
    };

    return () => {
      return (
        <div style="display: flex; align-items: center; gap: var(--flip-gap, 6px)">
          {numberList.value.map((v, index) => {
            return <FlipNumber initFrontText={v} ref={(v) => (numberRef.value[index] = v)} />;
          })}
        </div>
      );
    };
  },
});
