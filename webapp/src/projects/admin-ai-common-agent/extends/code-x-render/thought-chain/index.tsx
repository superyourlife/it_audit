import { defineComponent } from "vue";

export default defineComponent({
  name: "JavaScriptRender",
  props: {
    raw: {
      type: Object,
      required: true,
    },
  },
  setup(props) {
    const thinkingItems: any[] = [
      {
        codeId: "1",
        status: "success",
        isCanExpand: true,
        isDefaultExpand: true,
        title: "成功-主标题",
        thinkTitle: "思考内容标题-默认展开",
        thinkContent: "进行搜索文字".repeat(10),
      },
      {
        codeId: "2",
        title: "加载中-主标题",
        status: "loading",
        isCanExpand: true,
        isDefaultExpand: false,
        thinkTitle: "思考内容标题",
        thinkContent: "进行搜索文字".repeat(10),
      },
      {
        codeId: "3",
        title: "失败-主标题",
        status: "error",
        isCanExpand: true,
        isDefaultExpand: false,
        thinkTitle: "思考内容标题",
        thinkContent: "进行搜索文字".repeat(10),
      },
      {
        codeId: "4",
        title: "失败-主标题",
        status: "error",
        isCanExpand: true,
        isDefaultExpand: true,
        thinkTitle: "思考内容标题",
        thinkContent: "进行搜索文字".repeat(10),
      },
    ];
    return () => (
      <div class="javascript-render mt-2">
        <thought-chain thinking-items={thinkingItems} row-key="codeId" />
      </div>
    );
  },
});
