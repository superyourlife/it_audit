<template>
  <kui-form ref="formRef" style="width: 700px" :model="mentform" item-width="600" label-width="110">
    <kui-form-item :label="t('datasource.form.driverName')" labelTooltip required prop="driverId">
      <kui-select
        v-model="mentform.driverId"
        :options="options"
        width="400px"
        :disabled="edit"
        filterable
        label-key="name"
        value-key="id"
        @select-change="driverChange"
        @change="queryTag"
      />
    </kui-form-item>
    <kui-form-item
      v-if="isKAFKA"
      :label="t('datasource.form.url')"
      labelTooltip
      required
      prop="url"
    >
      <kui-input
        v-model="mentform.url"
        width="400px"
        :placeholder="t('datasource.form.pleaseInputHostPort')"
      />
    </kui-form-item>
    <kui-form-item :label="t('datasource.form.connectionName')" labelTooltip required prop="name">
      <kui-input v-model="mentform.name" width="400px" />
    </kui-form-item>
    <kui-form-item
      :label="t('datasource.form.applicationId')"
      labelTooltip
      required
      prop="applicationId"
    >
      <kui-tree-select v-model="mentform.applicationId" width="400px" :data="applicationOpts" />
    </kui-form-item>
    <kui-form-item
      v-if="!isKAFKA"
      :label="t('datasource.form.server')"
      labelTooltip
      required
      prop="server"
    >
      <kui-input v-model="mentform.server" width="400px" @blur="changeUrl" />
    </kui-form-item>
    <kui-form-item
      v-if="!isKAFKA"
      :label="t('datasource.form.port')"
      labelTooltip
      required
      prop="port"
    >
      <kui-input v-model="mentform.port" width="400px" @blur="changeUrl" />
    </kui-form-item>
    <kui-form-item
      v-if="categoryAdd && !isKAFKA"
      labelTooltip
      :label="t('datasource.form.metaDataConnectionId')"
      prop="metaDataConnectionId"
    >
      <kui-select
        v-model="mentform.metaDataConnectionId"
        :options="hivConIdOption"
        width="400px"
        clearable
        label-key="name"
        value-key="id"
      />
    </kui-form-item>
    <kui-form-item
      v-if="
        (category !== '17' &&
          !isKAFKA &&
          category !== '8' &&
          category !== '9' &&
          category !== '10') ||
        category === '25'
      "
      :label="
        category === '8' || category === '9' || category === '10'
          ? t('datasource.form.dataFormat')
          : t('datasource.form.database')
      "
      labelTooltip
      :required="category !== '8' && category !== '9' && category !== '10' && category !== '25'"
      prop="database"
    >
      <kui-select
        v-if="category === '8' || category === '9' || category === '10'"
        v-model="mentform.database"
        width="400px"
        dict="58034"
      />
      <kui-input v-else v-model="mentform.database" width="400px" @blur="changeUrl" />
    </kui-form-item>
    <kui-form-item
      v-if="(!isKAFKA && category !== '8' && category !== '10') || category === '25'"
      :label="t('datasource.form.userName')"
      :required="category !== '25'"
      labelTooltip
      prop="userName"
    >
      <kui-input v-model="mentform.userName" width="400px" />
    </kui-form-item>
    <kui-form-item
      v-if="(!isKAFKA && category !== '8' && category !== '10') || category === '25'"
      :label="t('datasource.form.password')"
      :required="category !== '25'"
      labelTooltip
      prop="password"
    >
      <kui-input v-model="mentform.password" type="password" width="400px" :show-password="false" />
    </kui-form-item>
    <kui-form-item
      v-if="['16', '24'].includes(category) && mentform.metaDataConnectionId === ''"
      :required="mentform.metaDataConnectionId === ''"
      :label="t('datasource.form.resourceFiles')"
      labelTooltip
      prop="resourceFiles"
    >
      <kui-select
        v-model="mentform.resourceFiles"
        width="400px"
        value-key="fileCode"
        label-key="fileName"
        :collapse-tags="true"
        :show-tag-tooltip="false"
        multiple
        use-virtual
        :options="resourceList"
      />
    </kui-form-item>
    <kui-form-item
      v-if="['16', '24', '26'].includes(category)"
      :label="t('datasource.form.kerberosFlag')"
      labelTooltip
      prop="kerberosFlag"
    >
      <kui-select v-model="mentform.kerberosFlag" width="400px" dict="41040" />
    </kui-form-item>
    <kui-form-item
      v-if="['16', '24', '26'].includes(category) && mentform.kerberosFlag === '1'"
      :label="t('datasource.form.systemProperties')"
      labelTooltip
      prop="systemProperties"
    >
      <ui-com-table
        ref="tableRef"
        style="width: 400px"
        class="editClass"
        :data="mentform.systemProperties"
        :columns="columns"
        :create-button="true"
        @on-create-click="handleAddRow"
      />
    </kui-form-item>
    <kui-form-item
      v-if="['16', '24', '26'].includes(category) && mentform.kerberosFlag === '1'"
      :required="mentform.kerberosFlag === '1'"
      :label="t('datasource.form.userKeytab')"
      labelTooltip
      prop="userKeytab"
    >
      <kui-input v-model="mentform.userKeytab" width="400px" />
    </kui-form-item>
    <kui-form-item
      v-if="['16', '24', '26'].includes(category) && mentform.kerberosFlag === '1'"
      :required="mentform.kerberosFlag === '1'"
      :label="t('datasource.form.userKeytabPath')"
      labelTooltip
      prop="userKeytabPath"
    >
      <kui-input v-model="mentform.userKeytabPath" width="400px" />
    </kui-form-item>
    <kui-form-item
      v-if="!isKAFKA && category !== '8' && category !== '10'"
      :label="t('datasource.form.url')"
      labelTooltip
      prop="url"
    >
      <kui-input v-model="mentform.url" width="400px" :disabled="!mentform.autoSetUrl" />
    </kui-form-item>
    <kui-form-item :label="t('datasource.form.tags')" labelTooltip prop="tags">
      <kui-select
        v-model="mentform.tags"
        width="400px"
        value-key="tagId"
        label-key="tagName"
        :collapse-tags="true"
        :show-tag-tooltip="false"
        multiple
        use-virtual
        :options="tagData"
      />
    </kui-form-item>
    <kui-form-item
      v-if="!isKAFKA && category !== '8' && category !== '10'"
      :label="t('datasource.form.autoSetUrl')"
      labelTooltip
      prop="autoSetUrl"
    >
      <kui-switch v-model="mentform.autoSetUrl" />
    </kui-form-item>
  </kui-form>
</template>

<script setup name="mentForm" lang="ts">
  import { ref, resolveComponent, computed, onMounted } from "vue";
  import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import { useDictStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { encrypt_ECB } from "@szkingdom.koca/template/utils";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage } from "element-plus";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource/config/system_const";
  import {
    dapAssetsMenuDictItem,
    dipDataSourceConnectionAdd,
    dipDataSourceConnectionModify,
    dipDataSourceConnectionTest,
    dipDataSourceDriverQuery,
    queryConnectionByCategory,
    listAllTags,
  } from "@/projects/admin-datasource/api/api.js";

  const { t } = useI18n();

  const dictStore = useDictStoreWithOut();
  const appStore = useAppStoreWithOut();

  const formRef = ref();
  const tableRef = ref();

  const mentform = ref({
    id: "",
    driverId: "",
    name: "",
    server: "",
    port: "",
    hivePort: "",
    database: "",
    applicationId: "",
    userName: "",
    password: "",
    maxConnectCount: "",
    metaDataConnectionId: "",
    url: "",
    urlModel: "",
    hiveUrl: "",
    hiveUrlModel: "",
    resourceFiles: [],
    tags: [],
    kerberosFlag: "2",
    systemProperties: [],
    userKeytabPath: "",
    userKeytab: "",
    autoSetUrl: false,
  });

  const options = ref([]);
  const tagData = ref([]);
  const applicationOpts: any = ref([]);
  const hivConIdOption = ref([]);
  const resourceList = ref([]);
  const category = ref("");
  const edit = ref(false);
  const oldPwd = ref("");
  const columns = ref([
    {
      prop: "index",
      label: t("datasource.common.index"),
      width: "50px",
      align: "center",
      render: (h, { row, $index }) => renderRow(h, row, "index", $index),
    },
    {
      prop: "key",
      label: t("datasource.form.key"),
      minWidth: "130px",
      showOverflowTooltip: true,
      render: (h, { row, $index }) => renderRow(h, row, "key", $index),
    },
    {
      prop: "value",
      label: t("datasource.form.value"),
      minWidth: "130px",
      align: "center",
      showOverflowTooltip: true,
      render: (h, { row, $index }) => renderRow(h, row, "value", $index),
    },
    {
      prop: "operation",
      label: t("datasource.common.operation"),
      width: "90",
      align: "center",
      render: renderTableBtns,
    },
  ]);
  const isKAFKA = computed(() => {
    return ["18", "25", "26"].includes(category.value);
  });
  const categoryAdd = computed(() => {
    return ["16", "24"].includes(category.value);
  });

  async function queryListName() {
    const { data } = await httpClient.post(dipDataSourceDriverQuery, {
      name: "",
    });
    options.value = data;
  }

  async function queryApplication() {
    let { data } = await httpClient.post(dapAssetsMenuDictItem, {});
    data = data.map((el) => {
      el.value = el.id;
      el.label = el.name;
      return el;
    });
    const treeData = dictStore.getOpts("DATASOURCEGROUP").map((item) => {
      return {
        value: `_${item.dictItem}`,
        label: item.dictItemName,
        children: data.filter((el) => el.type === item.dictItem),
      };
    });
    const showTreeData = treeData.filter((el) => el.children.length !== 0);
    applicationOpts.value = showTreeData;
  }

  async function queryHiveCon() {
    const { data } = await httpClient.post(queryConnectionByCategory, {
      driverCategorys: ["1"],
    });
    hivConIdOption.value = data;
  }

  function driverChange(val, item) {
    mentform.value.urlModel = item.url;
    mentform.value.hiveUrlModel = item.hiveUrl;
    let url = item.url;
    let hiveUrl = item.hiveUrl;
    if (
      item.port !== "" &&
      item.category !== "17" &&
      item.category !== "18" &&
      item.category !== "26"
    ) {
      mentform.value.port = item.port;
      url = replaceStr(url, "{port}", mentform.value.port);
    }
    if (["15", "16", "24"].includes(item.category)) {
      if (item.hivePort !== "") {
        mentform.value.hivePort = item.hivePort;
        hiveUrl = replaceStr(hiveUrl, "{port}", mentform.value.hivePort);
      }
    }
    mentform.value.hiveUrl = hiveUrl;
    mentform.value.url = url;
    category.value = item.category;
    mentform.value.userName = "";
    mentform.value.password = "";
  }

  function replaceStr(mode, oldVal, newVal) {
    if (mode && mode.indexOf(oldVal) > -1) {
      return mode.replace(oldVal, newVal);
    } else {
      return mode;
    }
  }

  function changeUrl(val) {
    let url = mentform.value.urlModel;
    let hiveUrl = mentform.value.hiveUrlModel;
    if (url !== "") {
      if (mentform.value.server !== "") url = replaceStr(url, "{host}", mentform.value.server);
      if (mentform.value.port !== "") url = replaceStr(url, "{port}", mentform.value.port);
      if (mentform.value.database !== "")
        url = replaceStr(url, "{database}", mentform.value.database);
    }
    if (hiveUrl !== "") {
      if (mentform.value.server !== "")
        hiveUrl = replaceStr(hiveUrl, "{host}", mentform.value.server);
      if (mentform.value.hivePort !== "")
        hiveUrl = replaceStr(hiveUrl, "{port}", mentform.value.hivePort);
      if (mentform.value.database !== "")
        hiveUrl = replaceStr(hiveUrl, "{database}", mentform.value.database);
    }
    mentform.value.url = url;
    mentform.value.hiveUrl = hiveUrl;
  }

  function testConnect() {
    formRef.value.valid(() => {
      const param = JSON.parse(JSON.stringify(mentform.value));
      if (param.password !== oldPwd.value) {
        param.password = pwdlimit(param.password);
      }
      httpClient.post(dipDataSourceConnectionTest, param).then(() => {
        ElMessage({
          message: t("datasource.common.connectSuccess"),
          type: "success",
        });
      });
    });
  }

  function saveForm(callback = (param) => {}) {
    formRef.value.valid(() => {
      const param = JSON.parse(JSON.stringify(mentform.value));
      if (param.password !== oldPwd.value) {
        param.password = pwdlimit(param.password);
      }
      httpClient
        .post(edit.value ? dipDataSourceConnectionModify : dipDataSourceConnectionAdd, param)
        .then(() => {
          ElMessage({
            message: edit.value
              ? t("datasource.common.modifySuccess")
              : t("datasource.common.addSuccess"),
            type: "success",
          });
          callback(param);
        });
    });
  }

  function pwdlimit(pwd) {
    let passwordEncrypt = "";
    let randomCode = "";
    httpClient
      .get(appStore.apiPrefix.AUTH_URL_PREFIX + "randomCode", {}, { waiting_tip: 2 })
      .then((res) => {
        randomCode = res.data;
      });
    passwordEncrypt = encrypt_ECB(pwd, randomCode);
    return passwordEncrypt;
  }

  function initForm(data) {
    edit.value = true;
    queryListName();
    // querySourceList();
    oldPwd.value = data.password;
    category.value = data.category;
    for (const key in mentform.value) {
      if (Object.hasOwnProperty.call(mentform.value, key)) {
        if (key === "resourceFiles" || key === "systemProperties" || key === "tags") {
          mentform.value[key] = data[key] === "" ? [] : data[key];
        } else {
          mentform.value[key] = data[key] || "";
        }
        if (key === "autoSetUrl") mentform.value[key] = false;
      }
    }
    clearValidate();
  }

  function renderRow(h, row, prop, index) {
    if (prop == "index") {
      return h("div", {}, index + 1);
    } else {
      const type = "kui-input";
      return h(resolveComponent(type), {
        class: "formClass",
        modelValue: row[prop],
        clearable: true,
        "show-tooltip": true,
        maxlength: 32,
        placeholder: t("datasource.common.pleaseInput"),
        props: {
          width: "100%",
        },
        style: {
          width: "100%",
        },
        onInput: (val) => {
          row[prop] = val;
        },
      });
    }
  }

  function renderTableBtns(h, { row, $index }) {
    return h("span", [
      h(resolveComponent("kui-button"), {
        type: "text",
        icon: SYS_PAGE_CONST.STYLE.BTN_DEL_CIRCLE_ICON,
        tip: t("datasource.common.delete"),
        color: "red",
        style: {
          "font-size": "16px",
        },
        onClick: () => {
          handleDelete(row, $index);
        },
      }),
    ]);
  }

  function handleDelete(row, index) {
    mentform.value.systemProperties.splice(index, 1);
  }

  function handleAddRow() {
    const temp = {
      key: "",
      value: "",
    };
    (mentform.value.systemProperties as any).push(temp);
  }

  function clearValidate() {
    formRef.value.clearValidate();
  }
  async function queryTag(val) {
    const { data } = await httpClient.post(listAllTags, {
      // driverId: val,
      pageNum: 1,
      pageSize: 0,
    });
    tagData.value = data;
  }
  onMounted(async () => {
    await queryListName();
    await queryApplication();
    await queryHiveCon();
    // await querySourceList();
  });
  defineExpose({
    testConnect,
    saveForm,
    initForm,
  });
</script>

<style lang="scss" scoped></style>
