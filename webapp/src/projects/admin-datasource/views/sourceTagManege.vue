<template>
  <!-- Bex服务表格内容 -->
  <page-wrapper fixed-height content-full-height>
    <ui-com-page
      ref="page"
      :form-model="formModel"
      :form-items="formItems"
      :columns="columns"
      search-form-position="bottom"
      :query-url="queryUrl"
      @selection-change="handleRowSelect"
    >
      <template #tableTopLeft>
        <kui-button
          :auth="permissionObj.add"
          type="primary"
          icon="kui-icon-plus"
          :text="t('datasource.common.add')"
          @click="handleAdd"
        />
        <kui-button
          :auth="permissionObj.del"
          :type="null"
          style="margin-left: 5px"
          icon="kui-icon-delete"
          class="btn-hover-danger"
          :text="t('datasource.tag.batchDelete')"
          @click="handleDelete"
        />
      </template>
    </ui-com-page>
    <ui-com-form
      ref="form"
      :visible="visible"
      :title="title"
      :form-model="form"
      :form-items="formItemsEdit"
      :action="action"
      :submit-btn-loading="submitload"
      @on-submit="handleConfirm"
      @on-cancel="handleCancel"
    />
  </page-wrapper>
  <!-- 详情或编辑弹窗 -->
</template>
<script lang="ts">
  import { Vue, Component } from "vue-facing-decorator";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import permission from "@/projects/admin-datasource/config/permission";
  import {
    listAllTags,
    addTag,
    deleteTag,
    modifyTag,
  } from "@/projects/admin-datasource/api/api.js";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource/config/system_const";

  @Component({
    name: "sourceTagManege",
    components: {},
  })
  export default class sourceTagManege extends Vue {
    action = "A";
    visible = false;
    submitload = false;
    selectDatas: any = [];
    form: any = {
      tagId: "",
      tagName: "",
      tagDesc: "",
    };
    formModel: any = {
      tagName: "",
    };

    get t() {
      return useI18n().t;
    }
    get title() {
      return this.action === "A"
        ? this.t("datasource.common.add")
        : this.action === "U"
        ? this.t("datasource.common.modify")
        : this.t("datasource.common.detail");
    }
    get formItemsEdit() {
      return [
        {
          prop: "tagName",
          label: this.t("datasource.tag.tagName"),
          required: true,
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            placeholder: this.t("datasource.tag.enterTagName"),
          },
        },
        {
          prop: "tagDesc",
          label: this.t("datasource.tag.tagDescription"),
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            placeholder: this.t("datasource.tag.enterTagDescription"),
          },
        },
      ];
    }
    get formItems() {
      return [
        {
          prop: "tagName",
          label: this.t("datasource.tag.tagName"),
          props: {
            placeholder: this.t("datasource.tag.enterTagName"),
          },
        },
      ];
    }
    get queryUrl() {
      return listAllTags;
    }
    get columns() {
      return [
        {
          type: "selection",
        },
        {
          type: "index",
          label: this.t("datasource.tag.serialNumber"),
          align: "center",
          width: 100,
          index: (idx: number) => {
            return idx + 1;
          },
        },
        { prop: "tagName", label: this.t("datasource.tag.tagName"), minWidth: 120, align: "left" },
        {
          prop: "tagDesc",
          label: this.t("datasource.tag.tagDescription"),
          minWidth: 120,
          align: "center",
        },
        {
          prop: "createTime",
          label: this.t("datasource.tag.createTime"),
          minWidth: 180,
          align: "center",
        },
        {
          prop: "updateTime",
          label: this.t("datasource.tag.updateTime"),
          minWidth: 180,
          align: "center",
        },
        {
          prop: "operate",
          width: 90,
          label: this.t("datasource.common.operation"),
          fixed: "left",
          align: "center",
          showOverflowTooltip: false,
          render: (h, { row }) => [
            h(resolveComponent("kui-button"), {
              type: SYS_PAGE_CONST.TABLE.UPD_TYPE,
              tip: this.t("datasource.common.edit"),
              icon: SYS_PAGE_CONST.TABLE.UPD_ICON,

              style: {
                class: "operate-icon",
                marginRight: "5px",
                padding: "0",
                height: "100%",
              },
              onClick: () => {
                // console.log(row);
                this.form.tagDesc = row.tagDesc;
                this.form.tagId = row.tagId;
                this.form.tagName = row.tagName;
                this.action = "U";
                this.visible = true;
                // addApplication(row);
              },
            }),
            // h(resolveComponent("kui-button"), {
            //   type: SYS_PAGE_CONST.TABLE.DEL_TYPE,
            //   tip: SYS_PAGE_CONST.TABLE.DEL_TEXT,
            //   icon: SYS_PAGE_CONST.TABLE.DEL_ICON,

            //   style: {
            //     class: "operate-icon",
            //     marginRight: "5px",
            //     padding: "0",
            //     height: "100%",
            //   },
            //   onClick: () => {
            //     this.form.tagDesc = row.tagDesc;
            //     this.form.tagName = row.tagName;
            //     this.form.tagId = row.tagId;
            //     this.action = "V";
            //     this.visible = true;
            //     // handleDelete(row);
            //   },
            // }),
          ],
        },
      ];
    }
    get permissionObj() {
      return permission.sourceTagManege;
    }
    handleRowSelect(data) {
      this.selectDatas = data;
    }
    handleAdd() {
      this.action = "A";
      this.form.tagName = "";
      this.form.tagId = "";
      this.form.tagDesc = "";
      this.visible = true;
      // console.log();
    }
    handleDelete() {
      this.$confirm(
        this.t("datasource.tag.deleteConfirmMessage"),
        this.t("datasource.common.tip"),
        {
          confirmButtonText: this.t("datasource.common.confirm"),
          cancelButtonText: this.t("datasource.common.cancel"),
          type: "warning",
        },
      )
        .then(() => {
          this.$http
            .post(deleteTag, {
              tagIds: this.selectDatas.map((item) => item.tagId),
            })
            .then(() => {
              // this.getResults(res.data,'删除');
              (this.$refs.page as any).handleQuery();
            })
            .catch(() => {});
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: this.t("datasource.tag.deleteOperationCancelled"),
          });
        });
    }
    handleConfirm() {
      // console.log();
      this.$http.post(this.action === "A" ? addTag : modifyTag, this.form).then(() => {
        this.$message.success(this.t("datasource.common.operationSuccess"));
        this.visible = false;
        (this.$refs.page as any).handleQuery();
      });
    }
    handleCancel() {
      this.visible = false;
      // console.log();
    }
  }
</script>
