import { defineComponent, reactive } from "vue";
import { queryImagePage } from "../../apis";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ImageList",
  props: {
    selectImgUri: {
      type: String,
      default: "",
    },
  },
  emits: ["selectChange"],
  setup(props, { emit }) {
    const state = reactive<any>({
      imgList: [],
      pageSize: 9,
      pageNum: 1,
      total: 0,
      sel: null,
    });
    const { t } = useI18n();

    const queryImageList = async () => {
      const { data, total } = await queryImagePage({
        pageSize: state.pageSize,
        pageNum: state.pageNum,
      });
      state.imgList = data;
      state.total = total;
    };
    const handleCurrentChange = (val) => {
      state.pageNum = val;
      queryImageList();
    };
    onMounted(async () => {
      await queryImageList();
      init();
    });

    const init = () => {
      if (props.selectImgUri) {
        const item = state.imgList.find((img) => img.imgUri == props.selectImgUri);
        state.sel = item;
      }
    };

    const selectImg = (img) => {
      state.sel = img;
      emit("selectChange", img.imgUri);
    };

    return () => {
      return (
        <div class="oss-image-list">
          <div class="title">{t("attr.picture.oss")}</div>
          <div class="img-list">
            {state.imgList.map((img) => {
              return (
                <div
                  class={["item", state.sel?.imgCode == img.imgCode ? "sel" : ""]}
                  onClick={() => selectImg(img)}
                >
                  <img src={img.imgUri} alt="" srcset="" />
                </div>
              );
            })}
          </div>
          <kui-pagination
            size="small"
            total={state.total}
            current-page={state.pageNum}
            layout="prev,pager,next,total"
            onCurrentChange={handleCurrentChange}
          ></kui-pagination>
        </div>
      );
    };
  },
});
