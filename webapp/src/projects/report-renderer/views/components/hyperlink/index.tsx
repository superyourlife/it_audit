import { useHyperlinkStoreWithOut } from "/@/projects/report-renderer/store/modules/Hyperlink";
import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "Hyperlink",
  setup() {
    const store = useHyperlinkStoreWithOut();
    const style = computed(() => {
      return {
        top: store.position.y,
        left: store.position.x,
      };
    });

    return () => {
      return (
        store.visible && (
          <div class="hyperlink-menu" style={style.value}>
            {store.hyperlinks.map((link) => {
              return (
                <div class="link-item" onClick={() => store.openLink(link)}>
                  {link.label}
                </div>
              );
            })}
          </div>
        )
      );
    };
  },
});
