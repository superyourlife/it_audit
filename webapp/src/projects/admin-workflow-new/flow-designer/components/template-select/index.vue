<template>
  <kui-tooltip content="模板" placement="top">
    <kui-tag class="template-trigger" @click="toggleTemplate">
      <kui-svg-icon :data="templateIcon" color="#333333" size="16px" original />
    </kui-tag>
  </kui-tooltip>
  <div :class="`process-template ${modelValue ? 'show' : ''}`">
    <div v-if="modelValue" class="top-content">
      <p>直接新建 或者选择一个模板</p>
      <div class="close template-btn" @click="toggleTemplate">
        收起
        <kui-icon class="kui-icon-arrow-down" />
      </div>
    </div>
    <div v-if="modelValue" class="bottom-box">
      <div
        class="template-item"
        @click="() => selectTemplate(item.modelJson)"
        v-for="(item, index) in templateList"
        :key="item.name + index"
      >
        <div class="img-box">
          <kui-process-designer
            :width="180"
            :height="140"
            :background="{ color: 'rgba(255, 255, 255, 0.5)' }"
            :readonly="true"
            :fit="true"
            :show-stencil="false"
            :data="item.graphData"
          />
        </div>
        <div class="item-title">{{ item.name }}</div>
      </div>
      <div v-if="totalTemplate > 4" class="template-item-more">
        <div
          class="bg-white w-20px ml-16px text-#333 text-center template-btn"
          @click="toggleDialog"
        >
          更多
          <kui-icon class="kui-icon-arrow-down" />
        </div>
      </div>
    </div>
    <kui-dialog width="1100px" v-model="dialogVisible" title="流程图模板">
      <div class="template-list-wrapper">
        <div class="template-list-category">
          <ProcessCategoryTree :show-search="false" />
        </div>
        <div class="template-list-content">
          <div
            class="template-item"
            @click="() => selectTemplate(item.modelJson)"
            v-for="(item, index) in dialogTemplateList"
            :key="item.name + index"
          >
            <div class="img-box">
              <kui-process-designer
                :width="240"
                :height="224"
                :background="{ color: 'rgba(255, 255, 255, 0.5)' }"
                :readonly="true"
                :fit="true"
                :show-stencil="false"
                :data="item.graphData"
              />
            </div>
            <div class="info-box">
              <div class="item-title">{{ item.name }}</div>
              <div class="date">创建时间：{{ item.createTime }}</div>
            </div>
          </div>
          <div class="w-100%">
            <kui-pagination
              :total="totalTemplate"
              layout="prev, pager, next, total"
              @current-change="pageChange"
            />
          </div>
        </div>
      </div>
    </kui-dialog>
  </div>
</template>

<script lang="ts">
  import { defineComponent, getCurrentInstance, ref } from "vue";
  import { templateIcon } from "/@/projects/admin-workflow-new/assets/icons";
  import ProcessCategoryTree from "/@/projects/admin-workflow-new/components/process-category-tree/index";
  import { useBPMN } from "../../use-bpmn";
  import { KuiProcessDesigner } from "@szkingdom.koca.pro/process-designer";
  import "@szkingdom.koca.pro/process-designer/dist/es/style.css";
  import dayjs from "dayjs";
  export default defineComponent({
    name: "TemplateSelect",
    components: {
      ProcessCategoryTree,
      KuiProcessDesigner,
    },
    props: {
      modelValue: Boolean,
      testValue: Boolean,
      queryUrl: {
        type: String,
        default: "",
      },
    },
    emits: ["update:modelValue", "select"],
    setup(props, { emit }) {
      const { $http } = getCurrentInstance()?.proxy!;
      const templateList = ref([]);
      const dialogTemplateList = ref([]);
      const categoryId = ref("");
      const dialogVisible = ref(false);
      const totalTemplate = ref(0);

      async function queryProcessTemplate(pageNum = 1, pageSize = 4) {
        const { data, total } = await $http.post(props.queryUrl, {
          withBytes: true,
          pageNum,
          pageSize,
        });
        totalTemplate.value = total;
        return data.map((item) => {
          // 旧版流程图模版不可选
          return {
            ...item,
            graphData: getGraphData(item.modelJson?.model),
            // graphData: tmpData,
            createTime: dayjs(item.createTime).format("YYYY-MM-DD"),
            disabled: item.paintTool !== "antvx6",
          };
        });
      }

      const { getGraphData } = useBPMN();

      function toggleTemplate() {
        emit("update:modelValue", !props.modelValue);
      }

      function selectTemplate(modelJson) {
        emit("select", modelJson);
      }

      async function toggleDialog() {
        dialogVisible.value = !dialogVisible.value;
        dialogTemplateList.value = await queryProcessTemplate(1, 9);
      }

      async function pageChange(pageNum) {
        dialogTemplateList.value = await queryProcessTemplate(pageNum, 9);
      }
      onMounted(async () => {
        templateList.value = await queryProcessTemplate();
      });
      return {
        templateList,
        selectTemplate,
        toggleTemplate,
        dialogVisible,
        toggleDialog,
        categoryId,
        totalTemplate,
        templateIcon,
        dialogTemplateList,
        pageChange,
      };
    },
  });
</script>

<style lang="scss" scoped>
  .process-template {
    position: absolute;
    left: 140px;
    bottom: 10px;
    display: none;
    // margin: auto;
    max-width: calc(100% - 300px);
    transition: left 0.3s;
    &.show {
      display: block;
    }
    .top-content {
      padding: 0 40px;
      color: #6c7d8f;
      font-size: 12px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
    }

    .template-btn {
      cursor: pointer;
    }
    .bottom-box {
      justify-content: space-between;
      padding: 0 30px;
      align-items: center;
      display: flex;
    }
  }
  .template-item {
    & + .template-item {
      margin-left: 16px;
    }
    .img-box {
      width: 180px;
      height: 140px;
      border-radius: 4px;
      background: rgba(255, 255, 255, 0.85);
      box-shadow: 0px 1px 6px 0px rgba(0, 0, 0, 0.06);
    }
    .item-title {
      text-align: center;
      color: #333;
      line-height: 18px;
      padding-top: 10px;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
      font-size: 12px;
      width: 180px;
      padding: 8px 16px;
    }
    .template-item-more {
      cursor: pointer;
    }
  }
  .template-list-wrapper {
    display: flex;
    .template-list-category {
      width: 230px;
      background: #f7f9fb;
      padding: 20px 8px;
      :deep(.el-tree) {
        background: #f7f9fb;
      }
    }
    .template-list-content {
      display: flex;
      flex-wrap: wrap;
      flex: 1;
      justify-content: flex-start;
      .template-item {
        width: 240px;
        height: 284px;
        margin-left: 20px;
        margin-bottom: 20px;
        border: 1px solid #e0e1e4;
        border-radius: 8px;
        box-sizing: content-box;
        .img-box {
          height: 224px;
          width: 100%;
          background: #f2f4f8;
          box-shadow: none;
          border-radius: 8px 8px 0px 0px;
        }
        .info-box {
          width: 100%;
          background: #fff;
          height: 60px;
          border-radius: 0px 0px 8px 8px;
          padding: 10px 16px;
          .item-title {
            font-weight: bold;
            font-size: 14px;
            text-align: left;
          }
          .date {
            color: rgba(0, 0, 0, 0.32);
            line-height: 12px;
            font-size: 12px;
          }
        }
        &:nth-of-type(3n + 1) {
          // margin-left: 0;
        }
      }
    }
  }
  .template-trigger {
    background-color: transparent;
    border: none;
    color: #333;
    padding: 4px;
    position: absolute;
    bottom: 6px;
    right: 212px;
    font-size: 16px;
    font-weight: bold;
  }
</style>
