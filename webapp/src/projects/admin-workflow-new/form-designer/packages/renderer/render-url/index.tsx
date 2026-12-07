import { computed, defineComponent, onUnmounted, reactive, ref } from "vue";

export default defineComponent({
  props: {
    url: String,
    activityId: String,
    formInfo: Object,
    formDatas: Object,
    processInfo: Object,
  },
  setup(props) {
    const ifrRef = ref<any>(null);

    const iframeContentHeight = ref("100%");

    const iframeStyle = reactive({
      border: "none",
      width: "100%",
      height: "100%",
    });

    const iframeUrl = computed(() => {
      const params = buildRuntimeQuery();
      return appendQuery(props.url || "", params);
    });

    function updateBgColor() {
      var iframeDoc =
        ifrRef.value?.contentDocument || ifrRef.value?.contentWindow.document;
      const kframeLayout = iframeDoc
        ?.querySelector("body")
        .querySelector(".kframe-default-layout");
      if (kframeLayout) {
        kframeLayout.style.backgroundColor = "#fff";
      }
    }

    function getInfoFromIframe(event: MessageEvent) {
      if (!event.data || typeof event.data !== "object") {
        return;
      }
      const { url, height } = event.data;
      if (!url || !height) {
        return;
      }
      if (iframeUrl.value?.includes(url)) {
        iframeContentHeight.value = height + "px";
        ifrRef.value.style.height = height + "px";
      }
      updateBgColor();
    }

    onUnmounted(() => {
      window.removeEventListener("message", getInfoFromIframe);
    });

    window.addEventListener("message", getInfoFromIframe);

    function buildRuntimeQuery() {
      const formInfo = (props.formInfo || {}) as Record<string, any>;
      const formDatas = (props.formDatas || {}) as Record<string, any>;
      const processInfo = (props.processInfo || {}) as Record<string, any>;
      const processDefinitionInfo = formInfo.processDefinitionInfo || processInfo.processDefinitionInfo || {};
      const businessKey = formInfo.businessKey || processInfo.businessKey;
      const processDefinitionKey = processDefinitionInfo.processDefinitionKey || processInfo.processDefinitionKey;
      return {
        activityId: props.activityId || formInfo.activityId,
        taskId: formInfo.id,
        formId: formInfo.formId,
        processInstanceId: formInfo.processInstanceId || processInfo.processInstanceId,
        businessKey,
        bizKey: businessKey,
        bizType: processDefinitionKey,
        processDefinitionKey,
        processInstanceName: formInfo.processInstanceName || processInfo.processInstanceName,
        workflowStatus: formInfo.status || processInfo.status,
        noticeId: formDatas.noticeId,
        receiptId: formDatas.receiptId || businessKey,
        noticeNo: formDatas.noticeNo,
        title: formDatas.title,
        orgCode: formDatas.orgCode,
        orgName: formDatas.orgName,
        tenantId: formDatas.tenantId,
        workflowNode: formDatas.workflowNode,
      };
    }

    function appendQuery(url: string, params: Record<string, any>) {
      const query = Object.entries(params)
        .filter(([, value]) => value !== undefined && value !== null && value !== "")
        .filter(([key]) => !hasQueryKey(url, key))
        .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`);
      if (!query.length) {
        return url;
      }
      const queryString = query.join("&");
      const hashIndex = url.indexOf("#");
      if (hashIndex >= 0) {
        const beforeHash = url.substring(0, hashIndex);
        const hashPath = url.substring(hashIndex);
        return `${beforeHash}${hashPath}${hashPath.includes("?") ? "&" : "?"}${queryString}`;
      }
      return `${url}${url.includes("?") ? "&" : "?"}${queryString}`;
    }

    function hasQueryKey(url: string, key: string) {
      return new RegExp(`[?&]${key}=`).test(url);
    }

    return () => (
      <div
        style={{ height: iframeContentHeight.value, backgroundColor: "#fff" }}
      >
        <iframe
          ref={ifrRef}
          style={iframeStyle}
          src={iframeUrl.value}
          frameborder="0"
        ></iframe>
      </div>
    );
  },
});
