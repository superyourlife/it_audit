import { defineComponent, ref } from "vue";
import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
import s from "./index.module.scss";
import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
const ccStatusMap = {
  ALL: "",
  READ: "READ",
  TOREAD: "TOREAD",
};

const ccStatusObj = {
  TOREAD: {
    text: "未读",
    value: "TOREAD",
    type: "warning",
  },
  READ: {
    text: "已读",
    value: "READ",
    type: "success",
  },
};

type PaneType = keyof typeof ccStatusMap;
export default defineComponent({
  name: "MyDuplicatePane",
  components: { ListPage },
  emits: ["selection-change"],
  props: {
    formProp: {
      type: Object,
      default: () => {},
    },
    items: {
      type: Array,
      default: () => [],
    },
    type: {
      type: String as PropType<PaneType>,
      required: true,
    },
    queryParams: {
      type: Object,
      default: () => ({}),
    },
    btns: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { emit, attrs, expose, slots }) {
    const listPageRef = ref(null);

    const { renderCurrentNode } = useDynamicComponents();

    function beforeQuery(params) {
      if (params.createTime) {
        params.startTimeBefore = params.createTime[0];
        params.startTimeAfter = params.createTime[1];
      }
      delete params.createTime;
      params.ccStatus = ccStatusMap[props.type];
    }

    function handleSelectionChange(selection) {
      emit("selection-change", selection);
    }

    function queryPage(params) {
      listPageRef.value?.queryPage(params);
    }

    expose({
      queryPage,
      listPageRef,
    });

    return () => (
      <list-page
        ref={listPageRef}
        {...attrs}
        form-prop={props.formProp}
        items={props.items}
        query-params={props.queryParams}
        query-url={ApiList.ccTaskListPage}
        before-query={beforeQuery}
        onSelectionChange={handleSelectionChange}
      >
        {{
          headerTitle: () => (
            <div class={s["header-title-slot"]}>
              <kui-button-group btns={props.btns} />
            </div>
          ),
          currentTaskNodesLabel: () => renderCurrentNode(),
          processInstanceName: ({ data }) => (
            <div class="custom-title">
              <span class="title-content">{data.processInstanceName}</span>
              <ProcessStatusTag status={data.ccStatus ?? 0} enumObj={ccStatusObj} />
            </div>
          ),
          currentTaskNodes: ({ value }) => <span>{value.map((node) => node.name).join("、")}</span>,
          ...slots,
        }}
      </list-page>
    );
  },
});
