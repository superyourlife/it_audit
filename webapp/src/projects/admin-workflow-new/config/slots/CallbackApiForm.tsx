import { defineComponent, ref, inject } from "vue";
import { useApi } from "./useApi";
export default defineComponent({
  name: "CallbackApiForm",
  props: {
    callbackType: {
      type: String,
      required: true,
    },
  },
  setup() {
    const { lazyLoad, apiChange } = useApi();
    // const formModel = ref({
    //   api: "",
    //   apiParam: "",
    // });

    const { formModel } = inject("CALLBACK_ITEM_COMP");

    const options = [
      {
        orgCode: "1",
        orgStatus: "0",
        orgType: "0",
        parentOrg: "-1",
        orgName: "金证股份",
        orgFullName: "金证股份",
        prevOrg: "",
        children: [
          {
            orgCode: "100000",
            orgStatus: "0",
            orgType: "0",
            parentOrg: "1",
            orgName: "子公司",
            orgFullName: "子公司",
            prevOrg: "",
            children: [
              {
                orgCode: "110001",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "100000",
                orgName: "金证引擎",
                orgFullName: "深圳金证引擎科技有限公司",
                prevOrg: "",
                children: [
                  {
                    orgCode: "111000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "110001",
                    orgName: "金证引擎研发中心",
                    orgFullName: "金证引擎研发中心",
                    prevOrg: "",
                  },
                ],
              },
              {
                orgCode: "120000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "100000",
                orgName: "金证财富",
                orgFullName: "金证财富",
                prevOrg: "",
                children: [
                  {
                    orgCode: "121000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "120000",
                    orgName: "金证财富深圳研发中心",
                    orgFullName: "金证财富深圳研发中心",
                    prevOrg: "",
                    children: [
                      {
                        orgCode: "121001",
                        orgStatus: "0",
                        orgType: "0",
                        parentOrg: "121000",
                        orgName: "金证财富深圳研发中心研发一部",
                        orgFullName: "金证财富深圳研发中心研发一部",
                        prevOrg: "",
                      },
                      {
                        orgCode: "121002",
                        orgStatus: "0",
                        orgType: "0",
                        parentOrg: "121000",
                        orgName: "金证财富深圳研发中心研发二部",
                        orgFullName: "金证财富深圳研发中心研发二",
                        prevOrg: "",
                      },
                    ],
                  },
                  {
                    orgCode: "122000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "120000",
                    orgName: "金证财富成都产品事业部",
                    orgFullName: "金证财富成都产品事业部",
                    prevOrg: "",
                  },
                ],
              },
              {
                orgCode: "130000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "100000",
                orgName: "融汇通金",
                orgFullName: "融汇通金",
                prevOrg: "",
                children: [
                  {
                    orgCode: "131000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "130000",
                    orgName: "融汇通金基础研发部",
                    orgFullName: "融汇通金基础研发部",
                    prevOrg: "",
                  },
                ],
              },
              {
                orgCode: "140000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "100000",
                orgName: "金微蓝",
                orgFullName: "金微蓝",
                prevOrg: "",
                children: [
                  {
                    orgCode: "141000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "140000",
                    orgName: "金微蓝综合产品部",
                    orgFullName: "金微蓝综合产品部",
                    prevOrg: "",
                  },
                ],
              },
            ],
          },
          {
            orgCode: "200000",
            orgStatus: "0",
            orgType: "0",
            parentOrg: "1",
            orgName: "金证科技06",
            orgFullName: "金证科技06",
            prevOrg: "",
            children: [
              {
                orgCode: "210000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "200000",
                orgName: "研发中心",
                orgFullName: "研发中心",
                prevOrg: "",
                children: [
                  {
                    orgCode: "211001",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "210000",
                    orgName: "研发中心测试部",
                    orgFullName: "研发中心测试部",
                    prevOrg: "",
                  },
                  {
                    orgCode: "212001",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "210000",
                    orgName: "研发中心平台三部",
                    orgFullName: "研发中心平台三部",
                    prevOrg: "",
                  },
                  {
                    orgCode: "212002",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "210000",
                    orgName: "研发中心平台二部",
                    orgFullName: "研发中心平台二部",
                    prevOrg: "",
                  },
                  {
                    orgCode: "212003",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "210000",
                    orgName: "研发中心平台一部",
                    orgFullName: "研发中心平台一部",
                    prevOrg: "",
                  },
                ],
              },
              {
                orgCode: "220000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "200000",
                orgName: "证券软件总部",
                orgFullName: "证券软件总部",
                prevOrg: "",
                children: [
                  {
                    orgCode: "221000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "220000",
                    orgName: "证券软件总部创新产品群",
                    orgFullName: "证券软件总部创新产品群",
                    prevOrg: "",
                    children: [
                      {
                        orgCode: "221001",
                        orgStatus: "0",
                        orgType: "0",
                        parentOrg: "221000",
                        orgName: "产品一部",
                        orgFullName: "产品一部",
                        prevOrg: "",
                      },
                      {
                        orgCode: "221002",
                        orgStatus: "0",
                        orgType: "0",
                        parentOrg: "221000",
                        orgName: "产品二部",
                        orgFullName: "产品二部",
                        prevOrg: "",
                      },
                    ],
                  },
                ],
              },
              {
                orgCode: "230000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "200000",
                orgName: "信息技术部",
                orgFullName: "信息技术部",
                prevOrg: "",
                children: [
                  {
                    orgCode: "231000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "230000",
                    orgName: "信息技术信息安全部",
                    orgFullName: "信息技术信息安全部",
                    prevOrg: "",
                  },
                ],
              },
              {
                orgCode: "240000",
                orgStatus: "0",
                orgType: "0",
                parentOrg: "200000",
                orgName: "质量管理总部",
                orgFullName: "质量管理总部",
                prevOrg: "",
                children: [
                  {
                    orgCode: "241000",
                    orgStatus: "0",
                    orgType: "0",
                    parentOrg: "240000",
                    orgName: "质量保证部",
                    orgFullName: "质量保证部",
                    prevOrg: "",
                  },
                ],
              },
            ],
          },
        ],
      },
    ];

    const formItems = ref([
      {
        mold: "cascader",
        prop: "api",
        label: "第三方接口",
        colspan: 2,
        moldProps: {
          options: options,
          props: { value: "orgCode", label: "orgName" },
          onChange: handleApiChange,
        },
      },
      {
        prop: "apiParam",
        label: "回调参数",
        colspan: 2,
        mold: "jsonEditor",
      },
    ]);

    const editor = ref(null);
    const formRef = ref(null);
    function handleApiChange(val) {
      formModel.value.apiParam = JSON.stringify({ a: "222" }, null, 2);
      editor.value?.setData(formModel.value.apiParam);
    }
    return () => (
      <kui-form col-num={2} ref={formRef} items={formItems.value} model={formModel.value}>
        {{
          apiParam: () => (
            <kui-json-editor
              ref={editor}
              v-model={formModel.value.apiParam}
              type="json"
            ></kui-json-editor>
          ),
        }}
      </kui-form>
    );
  },
});
