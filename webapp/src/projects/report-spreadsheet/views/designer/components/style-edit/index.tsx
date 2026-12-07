import { defineComponent } from "vue";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import "./index.scss";


export default defineComponent({
  name: "StyleEdit",
  props: {
    styleObj: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    return () => {
      return (
        <div class="style-setter">
          <div class="item">
            <SvgIcon name="bold" />
          </div>
          <div class="item">
            <SvgIcon name="italic" />
          </div>
          <div class="item">
            <SvgIcon name="slash-line" />
          </div>
          <div class="item">
            <SvgIcon name="underline" />
          </div>
          <div class="item">
            <kui-color-picker></kui-color-picker>
          </div>
          <div class="item">
            <kui-color-picker></kui-color-picker>
          </div>
        </div>
      );
    };
  },
});
