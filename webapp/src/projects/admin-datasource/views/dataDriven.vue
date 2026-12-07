<template>
  <page-wrapper fixed-height content-full-height class="dataDriven">
    <ui-com-split :left-fold="true">
      <template #left>
        <div class="leftareal">
          <!-- <ui-com-container type="split"> -->
          <span style="margin: 8px 0px 0px 8px; font-size: 1.2rem">{{
            t("datasource.driver.driverManagement")
          }}</span>
          <kui-input
            v-model="driverName"
            style="width: calc(100% - 5px); margin: 10px 5px"
            :placeholder="t('datasource.driver.enterDriverName')"
          >
            <template #append>
              <kui-button
                :type="null"
                icon="kui-icon-search"
                :loading="queryLoad"
                @click="queryList"
            /></template>
          </kui-input>
          <!-- 暂不新增驱动 -->
          <!-- <kui-button id="addBtn" icon="kui-icon-plus" :type="null" @click="addhandle"></kui-button> -->
          <ul class="sourcelist">
            <li
              v-for="(item, idx0) in datalist"
              :key="idx0"
              class="datasource"
              style="height: 40px; line-height: 28px; padding: 6px 10px; margin: 0.5px 0px"
            >
              <div @click="changeSelsect(item, idx0)">
                <kui-image
                  style="width: 18px; height: 18px; margin-right: 6px; vertical-align: middle"
                  :src="dynamicSrc(item.logo)"
                />
                <span>{{ item.name }}</span>
              </div>
              <kui-button
                v-show="false"
                type="text"
                icon="kui-icon-delete"
                color="#FF0000"
                @click="deleteProject(item)"
              />
            </li>
          </ul>
          <!-- </ui-com-container> -->
        </div>
      </template>
      <template #right>
        <div class="formShow">
          <div class="maincontent">
            <kui-field is-block>
              <template #title>
                <span style="margin-left: 10px">
                  <kui-image
                    style="width: 25px; height: 25px; margin-right: 10px; vertical-align: middle"
                    :src="dynamicSrc(driverlogo)"
                  />
                  <span style="font-weight: 800; color: #0082cf; letter-spacing: 2px">
                    {{ title }}
                  </span>
                </span>
              </template>

              <kui-form
                ref="formRef"
                :model="form"
                :items="items"
                style="height: 100%"
                label-width="120"
                item-width="700"
              />
            </kui-field>
          </div>
          <div class="btnareal">
            <kui-button :type="null" @click="resetForm">{{
              t("datasource.common.reset")
            }}</kui-button>
            <!-- <kui-button :loading="saveLoad" :auth="permissionObj.dataDriven.save" @click="saveForm" -->
            <kui-button
              :loading="saveLoad"
              :auth="permissionObj.dataDriven.save"
              @click="saveForm"
              >{{ t("datasource.common.save") }}</kui-button
            >
          </div>
        </div>
      </template>
    </ui-com-split>
    <!-- 新增编辑弹框 -->
    <kui-dialog
      v-model="visible"
      class="addDialog"
      width="830"
      destroy-on-close
      @closed="resetFormAdd"
    >
      <template #title>{{ t("datasource.driver.addDriverInfo") }}</template>
      <div>
        <kui-form
          ref="formDialogRef"
          :model="formadd"
          :items="itemsadd"
          item-width="700"
          label-width="120"
        />
        <kui-table v-show="false" :data="tableDataadd" style="width: 100%" max-height="150">
          <kui-table-column :label="t('datasource.common.serialNumber')" width="150" align="center">
            <template #default="{ scope }">
              <span>{{ scope.$index + 1 }}</span>
            </template>
          </kui-table-column>
          <kui-table-column
            prop="jarname"
            :label="t('datasource.driver.jarFileName')"
            align="center"
          />
          <kui-table-column :label="t('datasource.common.operation')" width="150" align="center">
            <template #default="{ scope }">
              <kui-button size="default" type="danger" @click="addhandleDelete(scope.row)">{{
                t("datasource.common.delete")
              }}</kui-button>
              >
            </template>
          </kui-table-column>
        </kui-table>
      </div>
      <template #footer>
        <kui-button :type="null" @click="visible = false">{{
          t("datasource.common.cancel")
        }}</kui-button>
        <kui-button @click="saveNew">{{ t("datasource.common.save") }}</kui-button>
      </template>
    </kui-dialog>
  </page-wrapper>
</template>

<script setup name="DataDriven" lang="ts">
  import { nextTick, onMounted, reactive, ref } from "vue";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage, ElMessageBox } from "element-plus";
  // 保留原有模块初始化和样式副作用。
  import "@/projects/admin-datasource/config/system_const";
  import * as api from "@/projects/admin-datasource/api/api.js";
  import permission from "@/projects/admin-datasource/config/permission";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  const { t } = useI18n();
  // Define reactive data
  const index = ref(0);
  const permissionObj = ref(permission);
  const queryLoad = ref(false);
  const saveLoad = ref(false);
  const visible = ref(false);
  const driverName = ref("");
  const datalist = ref<any[]>([]);
  const title = ref("DB2");
  const driverlogo = ref("db2_name.jpg");
  const form = reactive({
    id: "",
    type: "",
    category: "",
    name: "",
    className: "",
    url: "",
    port: "",
    hivePort: "",
    hiveUrl: "",
    flag: "",
  });
  const formadd = reactive({
    type: "",
    category: "",
    name: "",
    className: "",
    url: "",
    hivePort: "",
    hiveUrl: "",
    port: "",
    flag: "",
  });
  const items = reactive([
    {
      mold: "select",
      label: t("datasource.driver.resourceType"),
      prop: "type",
      labelEllipsis: true,
      labelTooltip: true,
      dict: "DATABASETYPE",
      required: true,
    },
    {
      mold: "select",
      label: t("datasource.driver.driverType"),
      prop: "category",
      dict: "DATABASEDRIVERTYPE",
      disabled: true,
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
      onChange: (val) => {
        // console.log(val);
        if (val === "17" || val === "18") {
          formRef.value.hideFields();
          const arrItem =
            val === "17"
              ? ["type", "category", "name", "className", "port", "url"]
              : ["type", "category", "name"];
          formRef.value.showFields(arrItem);
          items[3].label = t("datasource.driver.clusterName");
          items[3]["placeholder"] = t("datasource.driver.enterClusterName");
        } else {
          formRef.value.showFields();
          items[3].label = t("datasource.driver.driverClassName");
          items[3]["placeholder"] = t("datasource.driver.enterDriverClassName");
        }
        if (val !== "15") {
          formRef.value.hideFields(["hiveUrl", "hivePort"]);
        } else {
          formRef.value.showFields(["hiveUrl", "hivePort"]);
        }
      },
    },
    {
      label: t("datasource.driver.driverName"),
      prop: "name",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.driverClassName"),
      prop: "className",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.urlTemplate"),
      prop: "url",
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
    },
    {
      label: t("datasource.driver.defaultPort"),
      prop: "port",
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
    },
    {
      label: t("datasource.driver.hiveUrlTemplate"),
      prop: "hiveUrl",
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
    },
    {
      label: t("datasource.driver.hivePort"),
      prop: "hivePort",
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
    },
    // {
    //   mold: "select",
    //   label: "启用状态",
    //   prop: "flag",
    //   dict: "DRIVERFLAG",
    //   required: true,
    // },
  ]);
  const itemsadd = reactive([
    {
      mold: "select",
      label: t("datasource.driver.resourceType"),
      prop: "type",
      dict: "DATABASETYPE",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      mold: "select",
      label: t("datasource.driver.driverType"),
      prop: "category",
      dict: "DATABASEDRIVERTYPE",
      required: true,
      labelEllipsis: true,
      labelTooltip: true,
      change: (val) => {
        if (val === "17" || val === "18") {
          formDialogRef.value.hideFields();
          const arrItem =
            val === "17"
              ? ["type", "category", "name", "className", "port", "url"]
              : ["type", "category", "name"];
          // console.log(val, arrItem);
          formDialogRef.value.showFields(arrItem);
          // formDialogRef.showFields(["type","category","name","className","port","flag","url"]);
          itemsadd[3].label = t("datasource.driver.clusterName");
          itemsadd[3]["placeholder"] = t("datasource.driver.enterClusterName");
        } else {
          formDialogRef.value.showFields();
          itemsadd[3].label = t("datasource.driver.driverClassName");
          itemsadd[3]["placeholder"] = t("datasource.driver.enterDriverClassName");
        }
        if (val !== "15") {
          formDialogRef.value.hideFields(["hiveUrl", "hivePort"]);
        } else {
          formDialogRef.value.showFields(["hiveUrl", "hivePort"]);
        }
      },
    },
    {
      label: t("datasource.driver.driverName"),
      prop: "name",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.driverClassName"),
      prop: "className",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.urlTemplate"),
      prop: "url",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.defaultPort"),
      prop: "port",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.hiveUrlTemplate"),
      prop: "hiveUrl",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    {
      label: t("datasource.driver.hivePort"),
      prop: "hivePort",
      labelEllipsis: true,
      labelTooltip: true,
      required: true,
    },
    // {
    //   label: '连接超时(秒)',
    //   prop: 'flag',
    //   required: true,
    // }
  ]);
  const tableData = ref([
    { jarname: "jar包测试名称" },
    // More table data...
  ]);
  const tableDataadd = ref([
    { jarname: "jar包测试名称" },
    // More table data...
  ]);
  const formRef = ref();
  const formDialogRef = ref();

  // Define computed property
  // const psrc = computed(() => {
  //   let re = window.__WUJIE_PUBLIC_PATH__
  //     ? window.__WUJIE_PUBLIC_PATH__ + import.meta.env.VITE_PUBLIC_PATH
  //     : import.meta.env.VITE_PUBLIC_PATH;
  //   re = re.replace(/([^:]\/)\/+/g, "$1");
  //   return re;
  // });
  const dynamicSrc = (imageName) => {
    let re = new URL(`../images/db/${imageName}`, import.meta.url);
    return re.href;
  };
  // 界面引导方法
  // const openProcess = () => {
  //   if (window.localStorage.getItem('dataDriven') === '2') return;
  //   const h = this.$createElement;
  //   const notice = this.$kuiNotify({
  //     title: '开始界面引导',
  //     message: h('div', { style: { display: 'flex' } }, [
  //       // Elements for the notification
  //     ]),
  //   });
  // };

  const resetForm = () => {
    // Reset form and table data
    for (const key in form) {
      if (key in form) {
        if (key !== "category") form[key] = "";
      }
    }
    tableData.value = [];
  };

  // const showInstruction = () => {
  //   setTimeout(() => {
  //     this.$driver.highlight({
  //       element: '#addBtn',
  //       popover: {
  //         title: '新增',
  //         description: '点击新增驱动信息',
  //         position: 'right',
  //       },
  //     });
  //   }, 300);
  // };

  const saveForm = () => {
    formRef.value.valid(() => {
      saveLoad.value = true;
      httpClient
        .post(api.dipDataSourceDriverModify, form)
        .then(() => {
          ElMessage({
            message: t("datasource.driver.modifySaveSuccess"),
            type: "success",
          });
          queryList();
          saveLoad.value = false;
        })
        .catch(() => {
          saveLoad.value = false;
        });
    });
  };

  // const addhandle = () => {
  //   visible.value = true;
  //   formadd.type = '1';
  //   formadd.category = '2';
  //   nextTick(() => {
  //     itemsadd[3].label = '驱动类名';
  //     itemsadd[3]['placeholder'] = '请输入驱动类名';
  //     formDialogRef.value.hideFields(['hiveUrl', 'hivePort']);
  //   });
  // };

  const queryList = () => {
    queryLoad.value = true;
    httpClient
      .post(api.dipDataSourceDriverQuery, { name: driverName.value })
      .then((res) => {
        datalist.value = res.data;
        queryLoad.value = false;
        // console.log(res.data.length);
        if (res.data.length === 0) return;
        let idx = 0;
        for (let i = 0, l = res.data.length; i < l; i++) {
          if (res.data[i].id === form.id) {
            idx = i;
            break;
          }
        }
        // console.log("dusaydhsuahdisao范德萨范德萨");
        nextTick(() => {
          // console.log("dusaydhsuahdisao");
          changeSelsect(res.data[idx], idx);
        });
      })
      .catch(() => {
        queryLoad.value = false;
      });
  };

  const deleteProject = (obj) => {
    ElMessageBox.confirm(t("datasource.driver.deleteConfirmMessage"), t("datasource.common.tip"), {
      confirmButtonText: t("datasource.common.confirm"),
      cancelButtonText: t("datasource.common.cancel"),
      type: "warning",
    })
      .then(() => {
        httpClient.post(api.dipDataSourceDriverRemove, obj).then(() => {
          ElMessage({
            message: t("datasource.common.deleteSuccess"),
            type: "success",
          });
          queryList();
        });
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: t("datasource.driver.deleteOperationCancelled"),
        });
      });
  };


  const addhandleDelete = (row) => {
    ElMessageBox.confirm(t("datasource.driver.deleteConfirmMessage"), t("datasource.common.tip"), {
      confirmButtonText: t("datasource.common.confirm"),
      cancelButtonText: t("datasource.common.cancel"),
      type: "warning",
    })
      .then(() => {
        // console.log(row);
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: t("datasource.driver.deleteOperationCancelled"),
        });
      });
  };

  const saveNew = () => {
    formDialogRef.value.valid(() => {
      httpClient.post(api.dipDataSourceDriverAdd, formadd).then(() => {
        visible.value = false;
        ElMessage({
          message: t("datasource.common.addSuccess"),
          type: "success",
        });
        queryList();
      });
    });
  };

  const changeSelsect = (obj, idx) => {
    try {
      // console.log(obj, idx);
      const arrDom = document.getElementsByClassName("datasource");
      arrDom[index.value].classList.remove("sourceClick");
      arrDom[idx].classList.add("sourceClick");
      index.value = idx;
      title.value = obj.name;
      driverlogo.value = obj.logo;
      for (const key in form) {
        if (key in obj) {
          form[key] = obj[key];
        } else {
          form[key] = "";
        }
      }
      console.log(form);
    } catch (err) {
      console.log();
    }
  };

  const resetFormAdd = () => {
    for (const key in formadd) {
      if (key in formadd) {
        formadd[key] = "";
      }
    }
  };

  // Lifecycle hook
  onMounted(() => {
    if (window.localStorage.getItem("dataDriven") === null) {
      window.localStorage.setItem("dataDriven", "1");
    }
    queryList();
    // openProcess();
  });
</script>

<style lang="scss" scoped>
  // @import '@/assets/scss/mixin/layout-variables.scss';
  .dataDriven {
    :deep(.kui-field.is-block > .field-header) {
      margin-left: 10px;
      padding-right: 0px;
      height: 44px;
      line-height: 44px;
    }

    :deep(.kui-field.is-block > .field-body) {
      padding: 3px 3px;
    }
    :deep(.kui-aside) {
      padding: 3px 6px;
      .field-title {
        font-weight: 400 !important;
        color: #0082cf !important;
      }
    }
    :deep(.kui-layout.is-block > .kui-main, .kui-layout.is-block > .kui-header, .kui-layout.is-block
        > .kui-aside, .kui-layout.is-block > .kui-footer) {
      background-color: #fff;
      padding: 3px 6px;
    }
    :deep(.kui-list) {
      // overflow-y: scroll;
      .list-node {
        height: 36px !important;
        line-height: 36px !important;
      }
    }
    :deep(.el-table .kui-header-row) th {
      background-color: #f7f7f7 !important;
      padding: 3px 0 !important;
      color: #8e9095;
      font-size: 12px;
    }
  }
  .formShow :deep(.el-form) {
    margin-top: 20px;
    margin-bottom: 20px;
    margin-left: 100px;
    .el-form-item__content .el-select,
    .el-input {
      width: 400px !important;
    }
  }
  .addDialog {
    :deep(.el-table .kui-header-row) th {
      background-color: #f7f7f7 !important;
      padding: 3px 0 !important;
      color: #8e9095;
      font-size: 12px;
    }
  }
  .addDialog :deep(.el-form) {
    margin-bottom: 20px;
    margin-left: 100px;
    .el-form-item__content .el-select,
    .el-input {
      width: 400px !important;
    }
  }
  .dataDriven :deep(.kui-icon-circle-plus-outline) {
    font-size: 18px;
  }
  .dataDriven :deep(.kui-icon-delete) {
    font-size: 16px;
  }
  .datasource:hover {
    cursor: pointer;
    background-color: rgba($--color-primary, 0.1);
    .kui-button {
      display: block;
    }
  }
  .datasource {
    box-sizing: border-box;
    display: flex;
    align-items: center;
    > div {
      // width: 92%;
      flex: 1;
      display: inline-block;
    }
    .kui-button {
      display: none;
    }
  }
  ul .sourceClick {
    background-color: rgba($--color-primary, 0.1);
    color: $--color-primary;
  }
  .leftareal {
    height: 100%;
    width: 100%;
    display: flex;
    flex-direction: column;
    .sourcelist {
      flex: 1;
      overflow: hidden;
      width: calc(100% + 8px);
      overflow-x: hidden;
      overflow-y: auto;
      padding: 0px 5px 5px 5px;
    }
  }
  .formShow {
    display: flex;
    height: 100%;
    flex-direction: column;
    .maincontent {
      flex: 1;
      // height: 100%;
      overflow: hidden;
      // overflow-y: scroll;
    }
  }
  :deep(.search-left) .list {
    overflow: hidden !important;
  }
  .btnareal {
    padding: 10px 20px;
    border-top: 1px solid var(--top-border-color);
  }
</style>
