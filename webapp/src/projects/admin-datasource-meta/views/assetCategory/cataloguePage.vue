<template>
  <!-- <div> -->
  <ui-com-form
    v-if="contentVisible"
    ref="formRef"
    :visible="true"
    :title="title"
    :form-model="{}"
    :form-items="[]"
    :is-dialog="false"
    :is-group="true"
    :is-show-anchor="true"
    :is-show-button="true"
    :extend-anchor-list="extendAnchorList"
    :action="action"
    :submit-btn-loading="submitload"
    :submitBtnText="t('kace.common.queren')"
    :cancelBtnText="t('kace.common.quxiao')"
    @on-submit="handleConfirm"
    @on-cancel="handleCancel"
  >
    <template #otherSlot>
      <div>
        <basicInfo id="basicInfo" ref="basicInfoRef" />
        <fldInfo id="fldInfo" ref="fldInfoRef" />
        <mainKeyInfo v-show="form.type !== 'V'" id="mainKeyInfo" ref="mainKeyInfoRef" />
        <partitionInfo v-show="form.type !== 'V'" id="partitionInfo" ref="partitionInfoRef" />
      </div>
    </template>
  </ui-com-form>
  <!-- </div> -->
</template>

<script setup name="cataloguePage" lang="ts">
  import { nextTick, onMounted, provide, reactive, ref, getCurrentInstance, computed } from "vue";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage } from "element-plus";
  import { cloneDeep } from "lodash-es";
  import { useI18n } from "@szkingdom.koca/template/hooks";

  const { t } = useI18n();
  import { ActionMsg } from "@/projects/admin-datasource-meta/config/globalEnum";
  import * as api from "@/projects/admin-datasource-meta/api/api.js";
  import basicInfo from "./basicInfo.vue";
  import fldInfo from "./fldInfo.vue";
  import mainKeyInfo from "./mainKeyInfo.vue";
  import partitionInfo from "./partitionInfo.vue";
  const { proxy } = getCurrentInstance()!;
  const emit = defineEmits(["change-show-main-page"]);

  const fltTypeOps = ref([]);
  const category = ref("");
  const conlist = ref([]);
  const action = ref("A");
  const submitload = ref(false);
  const basicInfoRef = ref();
  const fldInfoRef = ref();
  const mainKeyInfoRef = ref();
  const partitionInfoRef = ref();
  const contentVisible = ref(false);
  const formRef = ref();
  const form = reactive({
    id: "",
    name: "",
    schemaName: "",
    connectionId: "",
    type: "",
    chineseName: "",
    location: "",
    fieldDelim: "",
    metaDataColumnEntities: [],
    metaDataKeyEntities: [],
    metaDataPartitionEntities: [],
  });

  //computed
  const title = computed(
    () => t("datasourceMeta.cataloguePage.titlePrefix") + ActionMsg[action.value],
  );

  const extendAnchorList = computed(() => {
    const arr = [
      {
        id: "basicInfo",
        groupName: t("datasourceMeta.cataloguePage.basicInfo"),
      },
      {
        id: "fldInfo",
        groupName: t("datasourceMeta.cataloguePage.fieldInfo"),
      },
    ];
    if (form.type === "V") {
      return arr;
    } else {
      return [
        ...arr,
        {
          id: "mainKeyInfo",
          groupName: t("datasourceMeta.cataloguePage.keyInfo"),
        },
        {
          id: "partitionInfo",
          groupName: t("datasourceMeta.cataloguePage.partitionInfo"),
        },
      ];
    }
  });

  //function
  const handleConfirm = async () => {
    const basic = await basicInfoRef.value?.getValid();
    const fldinfo = await fldInfoRef.value?.getValid();
    const mainKeyInfo = await mainKeyInfoRef.value?.getValid();
    const partitionInfo = await partitionInfoRef.value?.getValid();
    if (basic && fldinfo && mainKeyInfo && partitionInfo) {
      submitload.value = true;
      const param = cloneDeep(form);
      const url = action.value === "A" ? api.metaDataAdd : api.metaDataModify;
      httpClient
        .post(url, param)
        .then(() => {
          ElMessage({
            message:
              action.value === "A"
                ? t("datasourceMeta.cataloguePage.addSuccess")
                : t("datasourceMeta.cataloguePage.updateSuccess"),
            type: "success",
          });
          submitload.value = false;
          contentVisible.value = false;
          emit("change-show-main-page");
        })
        .catch(() => {
          submitload.value = false;
        });
    } else {
      ElMessage({
        message: t("datasourceMeta.cataloguePage.checkData"),
        type: "info",
      });
    }
  };

  const handleCancel = () => {
    contentVisible.value = false;
    emit("change-show-main-page");
  };

  const changeShowStatus = async (flag = true, action0 = "A", init = { category: "" }) => {
    await getConList();
    for (const key in form) {
      if (Object.hasOwnProperty.call(form, key)) {
        if (key === "fieldDelim" && action0 !== "A") {
          const str = JSON.stringify(init[key]).replace(/[\\""]/g, "");
          init[key] = str;
        }
        form[key] = init[key] || "";
      }
    }
    if (action0 === "A") {
      form.metaDataColumnEntities = [];
      form.metaDataKeyEntities = [];
      form.metaDataPartitionEntities = [];
    }
    category.value = init.category;
    action.value = action0;
    contentVisible.value = flag;
    nextTick(() => {
      (basicInfoRef.value as any).category = init.category;
    });
  };

  const getConList = async () => {
    const { data } = await httpClient.post(api.dapDataSourceConnectionQuery, {
      name: "",
    });
    conlist.value = data;
  };

  defineExpose({
    changeShowStatus,
  });
  const theme = computed(() => {
    return {
      fltTypeOps: fltTypeOps.value,
      formRef: formRef.value,
      form: form,
      action: action.value,
      category: category.value,
      conlist: conlist.value,
    };
  });
  onMounted(() => {
    // const { proxy } = getCurrentInstance()!;
    console.log(proxy.$.setupState);
    // const instance = getCurrentInstance() as any;
    // const theme = { ...instance.setupState };
    // provide("theme", proxy.$.setupState);
  });
  provide("theme", theme);
</script>
