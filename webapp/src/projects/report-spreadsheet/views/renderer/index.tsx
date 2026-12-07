import { Obj2Base64 } from "/@/projects/report-base/http/utils";
import { defineComponent } from "vue";
import { useRoute } from "vue-router";

export default defineComponent({
  name: "Renderer",
  setup() {
    const { query } = useRoute();

    return () => {
      return (
        <div style="height: 100%;margin:16px;padding: 12px;background:#ffffff;">
          <iframe
            src={`/renderer.html?data=${Obj2Base64(query)}`}
            frameborder="0"
            width="100%"
            height="100%"
          ></iframe>
        </div>
      );
    };
  },
});
