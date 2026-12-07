<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block aside-width="232">
      <template #aside>
        <kui-input
          v-model="filterVal"
          width="100%"
          :placeholder="t('demo.layout2.shuru_guanjianzi_guolv')"
        >
          <template #append><kui-button :icon="Search" /></template>
        </kui-input>
        <kui-tree
          ref="treeRef"
          style="margin-top: 12px"
          :loading="loading"
          :data="data"
          :label-width="160"
          :props="{ label: 'orgName' }"
          value-key="orgCode"
          label-key="orgName"
          node-key="orgCode"
          :filter-node-method="filterNode"
          @node-click="nodeClick"
        >
          <template #btns="{ node }">
            <kui-tooltip :content="tooltip">
              <kui-button :icon="Plus" type="text" @click="addSonItem(node.data)" />
            </kui-tooltip>
          </template>
        </kui-tree>
      </template>
      <div style="height: 100%">
        <kui-field
          height="calc(100% - 49px)"
          :loading="formLoading"
          :title="fieldTitle"
          style="overflow: auto"
        >
          <kui-form ref="formRef" :model="model" :items="items" :label-width="95" :col-num="2" />
        </kui-field>
        <kui-divider margin="8" />
        <div>
          <kui-button
            v-if="showEditBtn"
            key="edit"
            :icon="Edit"
            :text="t('demo.layout2.bian_ji')"
            @click="goOrgEdit"
          />
          <kui-button
            v-if="!showEditBtn"
            key="back"
            :type="null"
            :text="t('demo.layout2.qu_xiao')"
            @click="returnOrgInfo"
          />
          <kui-button
            v-if="!showEditBtn"
            key="collection"
            :text="t('demo.layout2.bao_cun')"
            @click="saveOrgInfo"
          />
        </div>
      </div>
    </kui-layout>
  </page-wrapper>
</template>
<script>
  import { Edit, Plus, Search } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { cloneDeep, isEqual } from "lodash-es";

  import getApiList from "../utils/url.config";

  const { t } = useI18n();

  export default {
    name: "TreeForm",
    data() {
      return {
        // PERMISSIONS: Object.freeze(PERMISSIONS),
        Search,
        Plus,
        Edit,
        t,
        getApiList,
        tooltip: t("demo.layout2.tianjia_zijigou"),
        title: t("demo.layout2.jigou_renyuan_xinxi"),
        filterVal: "",
        loading: false,
        formLoading: false,
        data: [],
        fieldTitle: t("demo.layout2.zengjia_jigou_xinxi"),
        model: {
          orgCode: "",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "",
          orgName: "",
          orgFullName: "",
          address: "",
          zipCode: "",
          tel: "",
          remark: "",
        },
        items: [
          {
            prop: "orgCode",
            label: t("demo.layout2.jigou_daima"),
            required: true,
            rules: { valid: "num[1,8]" },
          },
          {
            mold: "select",
            prop: "orgStatus",
            label: t("demo.layout2.jigou_zhuangtai"),
            required: true,
            dict: "ORG_STATUS",
          },
          {
            prop: "orgName",
            label: t("demo.layout2.jigou_mingcheng"),
            rules: [{ valid: "chEnNum[1,32]" }],
            required: true,
            width: 435,
            colspan: 2,
          },
          {
            mold: "textarea",
            prop: "remark",
            label: t("demo.layout2.beizhu_xinxi"),
            width: 445,
            colspan: 2,
            maxlength: 64,
            rules: { valid: "length[1,64]" },
          },
        ],
        editFlag: false,
        curNode: null,
        showEditBtn: true,
      };
    },
    watch: {
      filterVal(val) {
        this.$refs.treeRef.filter(val);
      },
    },
    created() {
      this.originalModel = cloneDeep(this.model);
    },
    mounted() {
      this.$nextTick(() => {
        this.queryTreeData();
      });
    },
    methods: {
      async queryTreeData(orgCode) {
        this.filterVal = "";
        this.loading = true;
        const res = await this.$http.post(this.getApiList.queryOrgTreeUrl, {});
        this.loading = false;
        if (Array.isArray(res.data)) {
          const curOrgCode = orgCode || res.data[0].orgCode;
          this.data = res.data;
          this.$nextTick(() => {
            this.$refs.treeRef.setCurrentKey(curOrgCode);
            this.curNode = this.$refs.treeRef.getCurrentNode();
            this.showOrgInfo(this.curNode);
          });
        }
      },
      showOrgInfo(data) {
        if (data.orgCode) {
          this.$refs.formRef.clearValidate();
          this.formLoading = true;
          this.$http.post(this.getApiList.queryOrgDetail, { orgCode: data.orgCode }).then((res) => {
            const re = cloneDeep(res.data);
            this.model = Object.assign(cloneDeep(this.originalModel), re);
            this.formLoading = false;
            this.fieldTitle = `${t("demo.layout2.ji_gou")}【${data.orgName}】${t(
              "demo.layout2.xin_xi",
            )}`;
            this.$refs.formRef.disabledFields();
            this.showEditBtn = true;
          });
        }
      },
      filterNode(value, data) {
        if (!value) return true;
        return data.orgName.indexOf(value) !== -1;
      },
      addSonItem(data) {
        this.editFlag = false;
        this.showEditBtn = false;
        this.fieldTitle = `${t("demo.layout2.ji_gou")}【${data.orgName}】-${t(
          "user.org.tianjia_zijigou",
        )}`;
        this.$refs.formRef.resetFields();
        this.$refs.formRef.enabledFields([
          "orgCode",
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
        this.model.parentOrg = data.orgCode;
      },
      goOrgEdit() {
        this.editFlag = true;
        this.showEditBtn = false;
        this.fieldTitle = `${t("demo.layout2.ji_gou")}【${this.curNode.orgName}】${t(
          "user.org.xin_xi",
        )}-${t("demo.layout2.xiu_gai")}`;
        this.$refs.formRef.enabledFields([
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
      },
      saveOrgInfo() {
        const url = this.editFlag ? this.getApiList.updateOrgInfo : this.getApiList.addOrgInfo;
        if (!isEqual(this.model, this.curNode)) {
          this.$refs.formRef.valid(() => {
            this.$http.post(url, this.model).then(() => {
              this.$message.success(t("demo.layout2.shuju_baocun_chenggong"));
              this.queryTreeData(this.model.orgCode);
            });
          });
        } else {
          this.$message.warning(t("demo.layout2.shuju_meiyou_xiugai"));
        }
      },
      returnOrgInfo() {
        this.showOrgInfo(this.curNode);
      },
      nodeClick(data) {
        this.curNode = data;
        this.showOrgInfo(data);
      },
    },
  };
</script>
