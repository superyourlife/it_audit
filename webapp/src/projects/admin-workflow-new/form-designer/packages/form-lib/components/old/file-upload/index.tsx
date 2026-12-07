import { defineComponent, getCurrentInstance, reactive, nextTick, onMounted, watch } from "vue";
import s from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
export default defineComponent({
  name: "FileUpload",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    action: {
      type: String,
      default: "/workflow/page/file/upload",
    },
    contractUrl: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { $confirm, $message } = getCurrentInstance()?.proxy!;
    const { api } = getEditor()?.get("business");
    const tableData = ref([]);

    const items = reactive([
      {
        prop: "fileName",
        label: "文件名称",
      },
      {
        prop: "creator",
        label: "上传人",
      },
      {
        prop: "operateTime",
        label: "上传时间",
        formatter: (row, column, value, index) => {
          return formatToDateTime(value);
        },
      },
      {
        prop: "fileSize",
        label: "大小（Kb）",
        formatter: (row, column, value, index) => {
          return Math.round((value / 1024) * 100) / 100;
        },
      },
      {
        type: "button",
        btns: [
          {
            text: "删除",
            click: handleRemoveFile,
          },
          {
            text: "替换",
            click: handleReplaceFile,
          },
        ],
      },
    ]);

    watch(
      () => props.modelValue,
      async () => {
        await nextTick();
        updateTableData();
      },
      {
        immediate: true,
      },
    );

    async function updateTableData() {
      if (!props.modelValue?.length) {
        tableData.value = [];
        return;
      }
      const { data } = await api.getFileListDetail({ fileCodeList: props.modelValue });
      tableData.value = data;
    }

    function formatToDateTime(dateStr) {
      const parts = dateStr.split(" ");
      // 将年月日时分秒分别提取出来
      const year = parts[0].slice(0, 4);
      const month = parts[0].slice(4, 6);
      const day = parts[0].slice(6, 8);
      const hour = parts[1].slice(0, 2);
      const minute = parts[1].slice(2, 4);
      const second = parts[1].slice(4, 6);
      // 创建一个新的日期对象
      const date = new Date();
      // 设置日期对象的年份、月份、日期、小时、分钟和秒数
      date.setFullYear(year);
      date.setMonth(parseInt(month) - 1); // 月份从0开始计数
      date.setDate(day);
      date.setHours(hour);
      date.setMinutes(minute);
      date.setSeconds(second);
      return date.toLocaleString();
    }

    function handleRemoveFile(file) {
      $confirm(`确认删除文件【${file.fileName}】吗`, "提示", {
        type: "warning",
        confirmButtonText: "确认",
        cancelButtonText: "取消",
      })
        .then((_) => {
          const fileCodeList = props.modelValue.filter((code) => code !== file.fileCode);
          emit("update:modelValue", fileCodeList);
        })
        .catch((_) => {});
    }

    const uploadBtnRef = ref();
    const uploadRef = ref();
    const fileReplaced = ref(null);
    function handleReplaceFile(file) {
      fileReplaced.value = file.fileCode;
      uploadRef.value?.$el?.querySelector(".el-upload__input")?.click();
    }

    async function uploadRequest(options) {
      const formData = new FormData();
      formData.append("file", options.file);
      const { data } = await api.handleUploadFile(formData);
      if (fileReplaced.value) {
        const newFileCodeList = [...props.modelValue];
        const index = newFileCodeList.findIndex((code) => code === fileReplaced.value);
        newFileCodeList.splice(index, 1, data);
        emit("update:modelValue", newFileCodeList);
        return;
      }
      emit("update:modelValue", [...props.modelValue, data]);
    }

    async function queryContract() {
      $message.info("需要自定义开发此功能");
    }
    onMounted(() => {
      // props.modelValue.length && updateTableData();
    });

    return () => (
      <div class={s["wf-file-upload"]}>
        <kui-upload ref={uploadRef} show-file-list={false} http-request={uploadRequest}>
          {{
            trigger: () => (
              <kui-button ref={uploadBtnRef} stop-click={false}>
                上传
              </kui-button>
            ),
            default: () => (
              <kui-button class={s["custom-btn"]} onClick={queryContract}>
                自动抓取合同
              </kui-button>
            ),
          }}
        </kui-upload>
        {<kui-table class={s["file-list-table"]} items={items} data={tableData.value}></kui-table>}
        {/* {!fileList.length ? null : <kui-table items={items}></kui-table>} */}
      </div>
    );
  },
});
