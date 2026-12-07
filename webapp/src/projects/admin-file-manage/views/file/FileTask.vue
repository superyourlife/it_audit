<template>
  <div ref="fileTask" :class="['file-task-box']" :style="getDomStyle">
    <div
      v-if="!showDetail"
      ref="fileTaskContent"
      :class="['file-task-content']"
      :style="{
        height: '50px',
        width: '150px',
      }"
      @click="showDetailInfo"
    >
      <span class="file-task-icon-box" >
        <kui-icon :size="20">
          <List />
        </kui-icon>
      </span>
      <span class="file-task-content-text">{{ t("file.FileManager.wode_renwu") }}</span>
      <kui-badge v-if="tasks.length" status="warning" :count="tasks.length" />
    </div>
    <div
      v-if="showDetail"
      ref="fileTaskDetail"
      :class="['file-task-detail-content']"
      :style="{
        height: '300px',
        width: '350px',
      }"
    >
      <div :class="['file-task-detail-top-box']">
        <span :class="['file-task-detail-close-btn', 'kui-icon-close']" @click="closeDetailInfo">
        </span>
        <span>
          {{ t("file.FileManager.wode_renwu") }}
        </span>
      </div>
      <div
        :class="['file-task-detail-main']"
        :style="{
          height: 'calc(100% - 40px)',
        }"
      >
        <div :class="['file-task-detail-main-header']">
          <span style="flex: 3">
            {{ t("file.FileManager.wenjianming") }}
          </span>
          <span>
            {{ t("file.FileManager.leixing") }}
          </span>
          <span>
            {{ t("file.FileManager.jindu") }}
          </span>
          <span style="flex: 2">
            {{ t("file.FileManager.caozuo") }}
          </span>
        </div>
        <ul :class="['file-task-detail-ul']">
          <li v-for="(task, index) in tasks" :key="index" :class="['file-task-detail-li']">
            <span style="flex: 3">
              <kui-tooltip placement="top-end">
                <template #content>
                  <span>
                    {{ t("file.FileManager.wenjianming") + "：" + task.fileName }}
                  </span>
                  <br />
                  <span>
                    {{ t("file.FileManager.wenjian_daxiao") + "：" + getFileSize(task.fileSize) }}
                  </span>
                </template>
                <span>
                  {{
                    (task.fileName.length > 12
                      ? "..." +
                        task.fileName.substring(task.fileName.length - 12, task.fileName.length)
                      : task.fileName) || ""
                  }}
                </span>
              </kui-tooltip>
            </span>
            <span>
              {{
                task.taskType === "download"
                  ? t("file.FileManager.xiazai")
                  : task.taskType === "upload"
                  ? t("file.FileManager.shangchuan")
                  : ""
              }}
            </span>
            <span>
              {{ Math.round(task.progressValue) + "%" }}
            </span>
            <span :class="['file-task-detail-li-btn']" style="flex: 2">
              <kui-button
                v-if="task.isPause"
                class="file-task-btn"
                :icon="VideoPlay"
                type="text"
                circle
                @click="continueTask(task)"
              />
              <kui-button
                v-if="!task.isPause"
                class="file-task-btn"
                :icon="VideoPause"
                type="text"
                circle
                @click="pauseTask(task)"
              />
              <kui-button
                :icon="CircleCloseFilled"
                class="file-task-btn"
                type="text"
                style="color: red"
                circle
                @click="stopTask(task)"
              />
            </span>
          </li>
        </ul>
        <kui-empty v-if="tasks.length === 0" style="padding: 20px"/>
      </div>
    </div>
  </div>
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { List, VideoPlay, VideoPause, CircleCloseFilled } from "@element-plus/icons-vue";
  const { t } = useI18n();
  export default {
    name: "FileTask",
    components: {
      List
    },
    props: {
      tasks: {
        type: Array,
        required: true,
        default: null,
      },
    },
    data() {
      return {
        List,
        VideoPlay,
        VideoPause,
        CircleCloseFilled,
        t,
        showDetail: false,
      };
    },
    computed: {
      _tasks() {
        return this.tasks;
      },
      getDomStyle() {
        return this.showDetail
          ? { height: "300px", width: "350px" }
          : { height: "50px", width: "150px" };
      },
    },
    methods: {
      showDetailInfo() {
        this.showDetail = true;
      },
      closeDetailInfo() {
        this.showDetail = false;
      },
      stopTask(task) {
        this.$emit("stopTask", task.taskId);
      },
      continueTask(task) {
        this.$emit("continueTask", task.taskId);
      },
      pauseTask(task) {
        this.$emit("pauseTask", task.taskId);
      },
      getFileSize(fileByte) {
        const fileSizeByte = Number(fileByte);
        let fileSizeMsg = "";
        if (fileSizeByte < 1048576) fileSizeMsg = (fileSizeByte / 1024).toFixed(2) + "KB";
        else if (fileSizeByte === 1048576) fileSizeMsg = "1MB";
        else if (fileSizeByte > 1048576 && fileSizeByte < 1073741824)
          fileSizeMsg = (fileSizeByte / (1024 * 1024)).toFixed(2) + "MB";
        else if (fileSizeByte > 1048576 && fileSizeByte === 1073741824) fileSizeMsg = "1GB";
        else if (fileSizeByte > 1073741824 && fileSizeByte < 1099511627776)
          fileSizeMsg = (fileSizeByte / (1024 * 1024 * 1024)).toFixed(2) + "GB";
        else fileSizeMsg = "文件超过1TB";
        return fileSizeMsg;
      },
    },
  };
</script>
<style>
  .file-task-box {
    border: 1px solid #ccc;
    position: absolute;
    right: 0px;
    bottom: 0px;
    box-sizing: content-box;
    margin: 0;
    padding: 0;
    background-color: #fff;
    border-radius: 2px;
    box-shadow: 1px 1px 8px rgba(0, 0, 0, 0.3);
    z-index: 90;
  }

  .file-task-box .file-task-content {
    position: relative;
    line-height: 40px;
    cursor: pointer;
    border-radius: 3px;
    padding: 5px 10px;
    white-space: nowrap;
    display: flex;
    align-items: center;
  }

  .file-task-box .file-task-icon-box {
    width: 40px;
    height: 40px;
    border-radius: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .file-task-box .file-task-content-text {
    width: auto;
    max-width: 120px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    flex: 1;
    cursor: pointer;
    font-size: 14px;
    margin-left: 10px;
  }

  .file-task-box .file-task-detail-content {
    z-index: 20;
  }

  .file-task-box .file-task-detail-top-box {
    border-bottom: 1px solid #ccc;
    background: #eceef4;
    height: 40px;
    line-height: 40px;
    width: 100%;
    vertical-align: middle;
    padding-left: 10px;
    padding-right: 10px;
  }

  .file-task-box .file-task-detail-close-btn {
    vertical-align: middle;
    position: absolute;
    right: 10px;
    padding: 0;
    background: 0 0;
    border: none;
    outline: 0;
    cursor: pointer;
    font-size: 16px;
    line-height: 40px;
  }
  .file-task-box .file-task-detail-close-btn:hover {
    color: red;
  }

  .file-task-box .file-task-detail-li {
    position: relative;
    display: flex;
    height: 40px;
    line-height: 40px;
    font-size: 12px;
    vertical-align: middle;
  }

  .file-task-box .file-task-detail-li span {
    flex: 1;
    text-align: center;
  }

  .file-task-box .file-task-detail-main-header {
    display: flex;
    height: 40px;
    line-height: 40px;
    border-bottom: 1px solid #ccc;
  }
  .file-task-box .file-task-detail-main-header span {
    flex: 1;
    text-align: center;
  }
  .file-task-box .file-task-btn {
    font-size: 20px;
    padding: 0 !important;
  }
</style>
