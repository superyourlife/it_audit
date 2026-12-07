<template>
  <page-wrapper fixed-height content-full-height>
    <kui-splitpanes class="default-theme" style="height: 100%">
      <kui-pane collapsable size="25" min-size="25" max-size="40">
        <!-- 左侧树形部分 -->
        <ui-com-container style="padding: 8px 5px 0px 5px" type="split">
          <div class="left-areal">
            <div class="search">
              <kui-input
                v-model="name"
                class="searchinput"
                :placeholder="t('datasourceMeta.dict.placeholderPropertyName')"
              >
                <template #append>
                  <kui-button :type="null" icon="kui-icon-search" @click="queryList" />
                </template>
              </kui-input>
              <kui-button icon="kui-icon-plus" :type="null" @click="handleAdd('1')" />
            </div>
            <div class="sourcelist">
              <kui-empty v-show="sourceTreeData.length === 0" />
              <kui-list
                v-if="sourceTreeData.length > 0"
                :data="sourceTreeData"
                :current-node-key="queryForm.dictCode"
                style="width: calc(100% + 5px)"
                value-key="dictCode"
                label-key="dictName"
                :btns="treeBtns"
                :max-btn-num="2"
                :icon="setIcon"
                :height="listHeight"
                :row-height="26"
                size="mini"
                @node-click="queryTableList"
              />
            </div>
          </div>
        </ui-com-container>
      </kui-pane>
      <kui-pane>
        <ui-com-page
          ref="page"
          :form-model="queryForm"
          :form-items="tableForm"
          :columns="columns"
          :query-url="ApiUrl.metadataDictItemPageList"
          :btns="btns"
          search-form-position="bottom"
          :auto-query="false"
          @selection-change="handleRowSelect"
        />
      </kui-pane>
    </kui-splitpanes>
    <!-- </ui-com-form> -->
    <ui-com-form
      ref="form"
      :visible="contentVisible"
      :title="attrTitle"
      :form-model="formConfg"
      :form-items="formItemsDialog"
      :is-dialog="true"
      :is-group="false"
      :is-show-anchor="false"
      :is-show-button="true"
      :action="action"
      @on-submit="handleConfirm"
      @on-cancel="handleCancelAttr"
    />
    <import-dialog ref="importDialog" accept="xlsx" @success-action="importSuccess" />
  </page-wrapper>
</template>

<script lang="ts">
  import { h, resolveComponent } from "vue";
  import { Component, Vue } from "vue-facing-decorator";
  import { Star } from "@szkingdom.koca/icons-vue";
  import axios from "axios";
  import { cloneDeep } from "lodash-es";
  import {
    CONTENT_HEIGHT,
    SYS_PAGE_CONST,
  } from "@/projects/admin-datasource-meta/config/system_const";
  import importDialog from "@/projects/admin-datasource-meta/components/import-dialog.vue";
  import { getApiList } from "../api/url.config";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  const { t } = useI18n();
  @Component({
    name: "indicator-dict-manege",
    components: {
      importDialog,
    },
  })
  export default class indicatorDictManege extends Vue {
    // title = "编辑"; //标题
    action: any = "A";
    name = "";
    type = "1";
    importType = "1";
    contentVisible = false;
    formConfg: any = {
      dictCode: "",
      dictName: "",
      itemCode: "",
      itemName: "",
    };
    queryForm: any = {
      dictCode: "",
      itemName: "",
    };
    sourceTreeData: any = [];
    selectData: any = [];
    get listHeight() {
      return CONTENT_HEIGHT() - 130;
    }
    get t() {
      return t;
    }
    get tableForm() {
      return [
        {
          type: "kui-input",
          prop: "itemName",
          labelEllipsis: true,
          labelTooltip: true,
          label: t("datasourceMeta.dict.dictName"),
          props: {
            placeholder: t("datasourceMeta.dict.placeholderItemCodeName"),
          },
        },
      ];
    }
    get treeBtns() {
      return [
        {
          tip: t("datasourceMeta.dict.edit"),
          type: "text",
          icon: SYS_PAGE_CONST.TABLE.UPD_ICON,
          size: "mini",
          click: (row) => {
            this.handleUpdate("1", row);
          },
        },
        {
          tip: t("datasourceMeta.dict.delete"),
          type: "text",
          icon: "kui-icon-delete",
          size: "mini",
          click: (row) => {
            this.$confirm(t("datasourceMeta.dict.confirmDelete"), t("datasourceMeta.dict.tip"), {
              confirmButtonText: t("datasourceMeta.dict.confirm"),
              cancelButtonText: t("datasourceMeta.dict.cancel"),
              type: "warning",
            })
              .then(() => {
                this.$http
                  .post(this.ApiUrl.metadataDictDeleteById, row)
                  .then(() => {
                    // this.getResults(res.data,'删除');
                    this.$message.success(t("datasourceMeta.dict.deleteSuccess"));
                    this.queryList();
                  })
                  .catch(() => {});
              })
              .catch(() => {
                this.$message({
                  type: "info",
                  message: t("datasourceMeta.dict.cancelDelete"),
                });
              });
          },
        },
      ];
    }
    get ApiUrl() {
      return getApiList(this);
    }
    get attrTitle() {
      return this.type === "1" ? t("datasourceMeta.dict.dict") : t("datasourceMeta.dict.dictItem");
    }
    get formItemsDialog() {
      return [
        {
          type: "kui-input",
          prop: "dictCode",
          label: t("datasourceMeta.dict.dictCode"),
          visible: this.type === "1",
          required: true,
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            disabled: this.action !== "A",
            placeholder: t("datasourceMeta.dict.placeholderDictCode"),
          },
        },
        {
          type: "kui-input",
          prop: "dictName",
          label: t("datasourceMeta.dict.dictName"),
          visible: this.type === "1",
          required: true,
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            placeholder: t("datasourceMeta.dict.placeholderDictName"),
          },
        },
        {
          type: "kui-input",
          prop: "itemCode",
          label: t("datasourceMeta.dict.itemCode"),
          visible: this.type === "2",
          required: true,
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            disabled: this.action !== "A",
            placeholder: t("datasourceMeta.dict.placeholderItemCode"),
          },
        },
        {
          type: "kui-input",
          prop: "itemName",
          label: t("datasourceMeta.dict.itemName"),
          visible: this.type === "2",
          required: true,
          labelEllipsis: true,
          labelTooltip: true,
          props: {
            placeholder: t("datasourceMeta.dict.placeholderItemName"),
          },
        },
      ];
    }
    get columns() {
      return [
        {
          type: "selection",
          align: "center",
        },
        {
          type: "index",
          align: "center",
          label: t("datasourceMeta.dict.serialNumber"),
          width: 100,
        },
        {
          prop: "itemCode",
          label: t("datasourceMeta.dict.dictCode"),
          minWidth: "180",
          align: "center",
        },
        {
          prop: "itemName",
          label: t("datasourceMeta.dict.dictCodeName"),
          minWidth: "180",
          align: "left",
        },
        {
          prop: "operation",
          label: t("datasourceMeta.dict.operation"),
          width: 90,
          align: "center",
          fixed: "left",
          render: this.renderAction,
        },
      ];
    }
    get btns() {
      return [
        {
          label: t("datasourceMeta.dict.add"),
          type: "primary",
          disabled: this.sourceTreeData.length === 0,
          click: () => this.handleAdd("2"),
        },
        {
          label: t("datasourceMeta.dict.batchDelete"),
          type: null,
          class: "btn-hover-danger",
          disabled: this.selectData.length === 0,
          click: this.deleteData,
        },
        {
          label: t("datasourceMeta.dict.import"),
          type: null,
          click: () => {
            (this.$refs.importDialog as any).changeShowStatus(true);
          },
        },
        {
          label: t("datasourceMeta.dict.export"),
          type: null,
          click: () => {
            this.$http.post(this.ApiUrl.metadataDictExportDicts, {}, { downloadFile: true });
          },
        },
        {
          label: t("datasourceMeta.dict.templateDownload"),
          type: null,
          click: () => {
            axios
              .get("/admin-datasource-meta/dict_template.xlsx", {
                responseType: "blob",
              })
              .then((res) => {
                const url = window.URL.createObjectURL(new Blob([res.data]));
                const link = document.createElement("a");
                link.href = url;
                link.target = "_blank";
                link.setAttribute(
                  "download",
                  `${t("datasourceMeta.dict.dictImportTemplate")}.xlsx`,
                );
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                URL.revokeObjectURL(url);
                // blobDownload(res.data, "字典导入模板.xlsx");
              });
          },
        },
      ];
    }
    created() {
      this.queryList();
    }
    setIcon(obj) {
      return h(resolveComponent("kui-icon"), null, h(Star));
    }
    renderAction(h, { row }) {
      return h("p", [
        h(resolveComponent("kui-button"), {
          // props: {
          type: SYS_PAGE_CONST.TABLE.UPD_TYPE,
          // text: '限权用户',
          tip: t("datasourceMeta.dict.edit"),
          icon: SYS_PAGE_CONST.TABLE.UPD_ICON,
          class: "operate-icon",
          // },
          style: {
            // marginRight: '5px',
            padding: "0",
            height: "100%",
          },
          // on: {
          onClick: () => {
            this.handleUpdate("2", row);
          },
          // },
        }),
      ]);
    }

    handleUpdate(type = "1", row: any = null) {
      this.type = type;
      this.action = "U";
      if (type === "1") {
        this.formConfg.dictCode = row.dictCode;
        this.formConfg.dictName = row.dictName;
        this.formConfg.itemCode = "";
        this.formConfg.itemName = "";
      } else {
        this.formConfg.dictName = "";
        this.formConfg.itemCode = row.itemCode;
        this.formConfg.itemName = row.itemName;
        this.formConfg.dictCode = row.dictCode;
      }
      this.contentVisible = true;
    }
    queryTableList(node = null) {
      if (node) this.queryForm.dictCode = node.dictCode;
      this.queryForm.itemName = "";
      (this.$refs.page as any).handleQuery();
    }
    queryList() {
      this.$http
        .post(this.ApiUrl.metadataDictList, {
          dictName: this.name,
          pageNum: 1,
          pageSize: 0,
        })
        .then((res) => {
          if (res.data.length && !this.queryForm.dictCode) {
            this.queryForm.dictCode = res.data[0].dictCode;
          }
          this.sourceTreeData = res.data.map((item) => {
            // item.isCurrent = item.dictCode === this.queryForm.dictCode;
            item.value = item.dictCode;
            return item;
          });
          if (res.data.length > 0) (this.$refs.page as any).handleQuery();
        });
    }
    handleAdd(type = "1") {
      this.action = "A";
      this.type = type;
      this.formConfg = {
        dictCode: this.type === "1" ? "" : this.queryForm.dictCode,
        dictName: "",
        itemCode: "",
        itemName: "",
      };
      this.contentVisible = true;
    }
    handleConfirm() {
      const param = cloneDeep(this.formConfg);
      param.action = this.action;
      // if(this.type === '2'){
      //   param.dictCode = this.queryForm.dictCode;
      // }
      const url =
        this.type === "1" ? this.ApiUrl.metadataDictSave : this.ApiUrl.metadataDictItemSave;
      this.$http.post(url, param).then(() => {
        this.$message.success(
          this.action === "A"
            ? t("datasourceMeta.dict.addSuccess")
            : t("datasourceMeta.dict.updateSuccess"),
        );
        if (this.type === "1") this.queryList();
        if (this.type === "2") (this.$refs.page as any).handleQuery();
        this.contentVisible = false;
      });
    }
    handleCancelAttr() {
      this.contentVisible = false;
    }
    handleRowSelect(data) {
      this.selectData = data;
    }
    deleteData() {
      this.$confirm(t("datasourceMeta.dict.confirmDelete"), t("datasourceMeta.dict.tip"), {
        confirmButtonText: t("datasourceMeta.dict.confirm"),
        cancelButtonText: t("datasourceMeta.dict.cancel"),
        type: "warning",
      })
        .then(() => {
          this.$http
            .post(this.ApiUrl.metadataDictItemDeleteBatch, {
              dictCode: this.queryForm.dictCode,
              itemCodes: this.selectData.map((i) => i.itemCode),
            })
            .then(() => {
              this.$message.success(t("datasourceMeta.dict.deleteSuccess"));
              (this.$refs.page as any).handleQuery();
              // this.handleUpdate(this.selectData,'U');
            })
            .catch(() => {});
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: t("datasourceMeta.dict.cancelDelete"),
          });
        });
    }
    importSuccess(res) {
      // const h = this.$createElement;
      (this.$refs.importDialog as any).changeShowStatus(false);
      // this.$confirm('增量覆盖: 仅相同代码或名称会被清空,并新增其余导入的增项;全量覆盖:全部清空后写入', '写入方式', {
      //   confirmButtonText: '增量覆盖',
      //   cancelButtonText: '全量覆盖',
      //   type: 'success'
      // }).then(() => {
      //   this.$http.post(this.ApiUrl.metadataDictImportDicts,{fileCode: res.body.fileCode,type: '1'}).then(response=>{
      //     this.queryList();
      //   }).catch(() => {});
      // }).catch(() => {
      //   this.$http.post(this.ApiUrl.metadataDictImportDicts,{fileCode: res.body.fileCode,type: '2'}).then(response=>{
      //     this.queryList();
      //   }).catch(() => {});
      // });
      this.$msgbox({
        title: t("datasourceMeta.dict.writeMethod"),
        customClass: "dida-msg-box",
        message: h("div", null, [
          h("p", null, t("datasourceMeta.dict.incrementalOverride")),
          h("p", null, t("datasourceMeta.dict.fullOverride")),
          h("p", null, t("datasourceMeta.dict.associatedDictInfo")),
        ]),
        showCancelButton: true,
        distinguishCancelAndClose: true,
        confirmButtonText: t("datasourceMeta.dict.confirmButtonText"),
        cancelButtonText: t("datasourceMeta.dict.cancelButtonText"),
        type: "success",
        beforeClose: (action, instance, done) => {
          console.log(action);
          if (action === "confirm" || action === "close") {
            this.$http
              .post(this.ApiUrl.metadataDictImportDicts, {
                fileCode: res.body.fileCode,
                type: "1",
              })
              .then(() => {
                done();
                this.queryList();
                this.$message({
                  type: "success",
                  message: t("datasourceMeta.dict.dataWriteSuccess"),
                });
              })
              .catch(() => {
                if (action === "close") done();
              });
          } else {
            this.$http
              .post(this.ApiUrl.metadataDictImportDicts, {
                fileCode: res.body.fileCode,
                type: "2",
              })
              .then(() => {
                done();
                this.queryList();
                this.$message({
                  type: "success",
                  message: t("datasourceMeta.dict.dataWriteSuccess"),
                });
              })
              .catch(() => {
                // done();
              });
          }
        },
      });
    }
  }
</script>
<style lang="scss" scoped>
  :deep(.page-form-scrollbar) {
    padding: 0px !important;
  }
  .left-areal {
    height: 100%;
    // width: 100%;
    display: flex;
    flex-direction: column;
    .sourcelist {
      flex: 1;
      margin-top: 8px;
      overflow: hidden;
      // overflow-y: scroll;
      :deep(.list-node) {
        .kui-btn-group {
          display: none;
        }
        &.is-current {
          .kui-btn-group {
            display: inline-block;
          }
        }
        &:hover {
          .kui-btn-group {
            display: inline-block;
          }
        }
      }
    }
    .search {
      display: flex;
      // margin-top: 10px;
      .searchinput {
        margin-right: 5px;
        flex: 1;
      }
    }
  }
  :deep(.ui-com-page) .form-toolbar {
    padding-top: 0px !important;
  }
  :deep(.dida-msg-box) {
    width: 480px !important;
  }
  :deep(.el-message-box__headerbtn) {
    display: none !important;
  }
</style>
