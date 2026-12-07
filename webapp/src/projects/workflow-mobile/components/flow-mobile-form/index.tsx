/*
 * @Author: luoguo
 * @Date: 2024-10-15 09:36:16
 * @LastEditTime: 2024-10-16 10:53:39
 * @LastEditors: luoguo
 * @Description: 
 */
import { defineComponent, useAttrs } from "vue";
import FlowForm from "/@/projects/admin-workflow-new/workflow-base/components/FlowForm.vue";
import './index.scss'
export default defineComponent({
  name: "FlowMobileForm",
  components: {
    FlowForm,
  },
  setup() {
    const $attrs = useAttrs();
    const flowFormRef = ref(null);

    const formReadOnly = computed(() => {
      return $attrs.formReadOnly === 'false' ? false : true
    })

    window.addEventListener('message', handleMessages)

    async function handleMessages(event) {
      const { topic } = event.data;
      if (topic === 'GET_FORM_DATA') {
        const data = await flowFormRef.value?.getData();
        window.parent.postMessage({ topic: 'SEND_FORM_DATA', body: { formData: data } }, '*');
      }
    }

    onBeforeUnmount(() => {
      window.removeEventListener('message', handleMessages)
    })

    return () => <flow-form ref={flowFormRef} {...$attrs} form-read-only={formReadOnly.value}  is-mobile={true}></flow-form>;
  },
});
