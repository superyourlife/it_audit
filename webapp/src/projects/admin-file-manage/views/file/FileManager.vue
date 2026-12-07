<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block is-part aside-width="232" class="file-manager">
      <template #aside>
        <kui-field :loading="fieldLoading1">
          <kui-input
            v-model="treeSearchKey"
            :width="190"
            :placeholder="t('file.FileManager.qingshuru_guanjianzi_chaxun')"
            :suffix-icon="Search"
          />
          <kui-tree
            ref="tree"
            style="margin-top: 16px"
            :data="treeData"
            :width="190"
            :label-width="170"
            :props="{ label: 'label' }"
            icon-key="icon"
            node-key="id"
            highlight-current
            :expand="false"
            :filter-node-method="filterNode"
            @node-click="nodeClick"
            @node-expand="nodeExpand"
            @node-collapse="nodeCollapse"
          />
        </kui-field>
      </template>
      <kui-layout class="profile-manager-main">
        <kui-field class="query-form" :loading="fieldLoading2" is-block>
          <kui-form-page
            :model="formPageModel"
            :items="formPageItems"
            :btns="btns2"
            :is-test="true"
          />
        </kui-field>
        <kui-divider style="margin-top: 0px; margin-bottom: 12px"/>
        <kui-field class="file-list" :loading="fieldLoading3" is-block>
          <div id="realBtn" class="file-label">
            <kui-chunk-upload
              ref="kuiChunkUpload"
              :chunk-upload-url="ApiList.chunkUpload"
              :chunk-upload-progress="ApiList.uploadProgress"
              :constants="constants"
              @beforeHandleUpload="beforeHandleUpload"
              @handleUploadSuccess="handleUploadSuccess"
              @handleUploadError="handleUploadError"
              @changeProgressValue="changeProgressValue"
              @changeCurrentTask="changeCurrentTask"
            />
          </div>
          <div v-if="files.length" style="flex: 1; overflow: auto">
            <template v-for="(file, index) in _files" :key="`file_${index}`">
              <file
                :data="file"
                @emitFileQuery="emitFileQuery(arguments)"
                @downloadFile="downloadFile"
              />
            </template>
          </div>
          <kui-empty v-else style="margin: 50px"/>
          <kui-pagination
            :total="total"
            :page-num="pageNum"
            :page-size="pageSize"
            :page-sizes="pageSizes"
            style="margin-top: 10px"
            :is-test="true"
            @size-change="sizeChange"
            @current-change="currentChange"
          />
        </kui-field>
      </kui-layout>
    </kui-layout>
    <kui-dialog
      v-model="progressDialogVisible"
      :title="dialogTitle"
      top="100px"
      width="500px"
      :modal="true"
      :show-footer="true"
      :show-ok-btn="false"
      :show-cancel-btn="false"
      :btns="progressDialogBtns"
      @close="resetProgressDialogBtns"
    >
      <span
        :style="{
          width: '70px',
          height: '70px',
          padding: '0px',
          textAlign: 'center',
          display: 'inline-block',
        }"
      >
        <img
          ref="img"
          :style="{
            width: '100%',
            height: '100%',
            padding: '4px',
            textAlign: 'center',
          }"
          :src="imgSrc"
        />
      </span>
      <span
        :style="{
          display: 'inline-block',
          float: 'right',
          height: '70px',
          width: 'calc(100% - 70px)',
        }"
      >
        <!-- 文件信息 -->
        <div style="margin-top: 3px">
          <kui-tooltip :open-delay="0" placement="top-start" :content="dialogFileName">
            <span
              :style="{
                position: 'absolute',
                'word-break': 'break-all',
                'word-wrap': 'break-word',
                'white-space': 'pre-line',
                height: '20px',
                'line-height': '20px',
                width: '50%',
                color: '#000',
                'text-overflow': 'ellipsis',
                'line-clamp': '1',
                overflow: 'hidden',
              }"
              >{{
                (dialogFileName.length > 15
                  ? "..." +
                    dialogFileName.substring(dialogFileName.length - 15, dialogFileName.length)
                  : dialogFileName) || t("file.FileManager.wenjianming")
              }}</span
            >
          </kui-tooltip>
          <span style="float: right; margin-right: 50px">{{
            dialogFileSize || t("file.FileManager.wenjian_daxiao")
          }}</span>
          <br />
          <span class="blink" style="float: right; margin-right: 180px">{{ dialogFileState }}</span>
        </div>
        <!-- 进度条 -->
        <file-progress ref="progress" :value="progressValue" max="100" />
      </span>
    </kui-dialog>
    <file-task
      :tasks="tasks"
      @stopTask="stopTask"
      @pauseTask="pauseTask"
      @continueTask="continueTask"
    />
    <kui-chunk-download
      ref="kuiChunkDownload"
      :chunk-download-url="ApiList.chunkDownload"
      :constants="constants"
      :operateFileType="operateFileType"
      @beforeDownloadFile="beforeDownloadFile"
      @handleDownloadSuccess="handleDownloadSuccess"
      @handleDownloadError="handleDownloadError"
      @changeProgressValue="changeProgressValue"
      @changeCurrentTask="changeCurrentTask"
      @handlePreview="handlePreview"
    />
    <!-- 视频预览 -->
    <video-preview ref="videoPreview" />
    <!-- 图片预览 -->
    <el-image-viewer
      v-if="showImgViewer"
      ref="imgPreview"
      :url-list="imgPreviewSrcList"
      :initial-index="imgPreviewIndex"
      @close="
        () => {
          showImgViewer = false;
        }
      "
    />
    <!-- docx/excel/pdf文件预览 -->
    <kui-preview ref="preview" :data="previewData" />
  </page-wrapper>
</template>

<script>
  import { Search } from "@szkingdom.koca/icons-vue";
  import { PageWrapper } from "@szkingdom.koca/template/components/Page";
  import { useI18n } from "@szkingdom.koca/template/hooks";

  import { PERMISSIONS } from "../../permissions";
  import constants from "./constant";
  import file from "./File.vue";
  import fileImg from "./fileIcon/file.png";
  import fileProgress from "./FileProgress.vue";
  import fileTask from "./FileTask.vue";
  import KuiChunkDownload from "./KuiChunkDownload.vue";
  import KuiChunkUpload from "./KuiChunkUpload.vue";
  import ApiList from "./url.config";
  import VideoPreview from "./VideoPreview.vue";
  const { t } = useI18n();
  export default {
    name: "FileManager",
    components: {
      file,
      fileProgress,
      fileTask,
      KuiChunkUpload,
      KuiChunkDownload,
      PageWrapper,
      VideoPreview,
    },
    data() {
      return {
        showImgViewer: false,
        imgPreviewIndex: 0,
        previewData: {
          type: "",
          src: "",
        },
        ApiList,
        t,
        Search,
        PERMISSIONS: Object.freeze(PERMISSIONS),
        constants,
        curData: null,
        downloadFileData: {
          fileName: "",
          fileSize: "",
          fileCode: "",
          fileType: "",
        },
        treeSearchKey: "",
        treeId: 0,
        files: [],
        otherFiles: [],
        downloadTasksList: [],
        uploadTasksList: [],
        currentTaskId: 0,
        dialogFile: null,
        dialogFileInfo: {
          name: "",
          size: "",
        },
        imgSrc: null,
        expands: [],
        pageNum: 1,
        pageSize: 10,
        pageSizes: [5, 10, 20, 50, 100],
        total: 0,
        progressDialogVisible: false,
        progressValue: 0,
        maxTaskCount: 5,
        dialogTitle: "",
        dialogFileState: "",
        loading: false,
        treeHeight: 600,
        bodyHeight: 600,
        treeData: [],
        fieldLoading1: false,
        fieldLoading2: false,
        fieldLoading3: false,
        fieldLoading4: false,
        previewImages: [], // 预览过的图片集合
        previewVideos: [], // 预览过的视频集合
        operateFileType: "DOWNLOAD",
        btns2: [
          {
            key: "query",
            text: t("file.FileManager.chaxun"),
            click: this.formPageQuery,
            auth: PERMISSIONS["FileMananger:query"],
          },
        ],
        progressDialogBtns: [
          {
            key: "pauseTask",
            text: t("file.FileManager.zanting_renwu"),
            click: this.pauseTask,
          },
          {
            key: "stopTask",
            text: t("file.FileManager.tingzhi_renwu"),
            click: this.stopTask,
          },
        ],
        disabled: false,
        formPageModel: {
          fileName: "",
          fileType: "",
        },
        formPageItems: [
          {
            mold: "input",
            prop: "fileName",
            label: t("file.FileManager.wenjian_mingcheng"),
            maxlength: 255,
            rules: { valid: "length[0,255]" },
            clearable: true,
          },
          {
            mold: "select",
            prop: "fileType",
            label: t("file.FileManager.wenjian_leixing"),
            clearable: true,
            remoteMethod: null,
            options: [
              {
                label: t("file.FileManager.quanbu"),
                value: "*",
              },
              {
                label: t("file.FileManager.doc_wendang"),
                value: "doc",
              },
              {
                label: t("file.FileManager.xls_wendang"),
                value: "xls",
              },
              {
                label: t("file.FileManager.ppt_wendang"),
                value: "ppt",
              },
            ],
          },
        ],
      };
    },
    computed: {
      dialogFileName() {
        return this.dialogFileInfo.name
          ? this.dialogFileInfo.name
          : this.dialogFile
          ? this.dialogFile.name
          : t("file.FileManager.wenjian_mingcheng");
      },
      dialogFileSize() {
        return this.dialogFileInfo.size
          ? this.getFileSize(this.dialogFileInfo.size)
          : this.dialogFile
          ? this.getFileSize(this.dialogFile.size)
          : t("file.FileManager.wenjian_daxiao");
      },
      _files() {
        return this.files.concat(this.otherFiles);
      },
      tasks() {
        // 组合下载任务和上传任务
        const re = [];
        for (let i = 0; i < this.downloadTasksList.length; i++) {
          re.push(this.downloadTasksList[i]);
        }
        for (let i = 0; i < this.uploadTasksList.length; i++) {
          re.push(this.uploadTasksList[i]);
        }
        return re;
      },
      imgPreviewSrcList() {
        return this.previewImages.map((item) => item.url);
      },
    },
    watch: {
      treeSearchKey(val) {
        this.$refs.tree.filter(val);
      },
    },
    created() {},
    mounted() {
      this.$nextTick(async () => {
        // 获取组件内下载任务和上传任务的引用
        this.downloadTasksList = this.$refs.kuiChunkDownload.tasksList;
        this.uploadTasksList = this.$refs.kuiChunkUpload.tasksList;
        await this.queryTree();
        // 选择第一条数据
        this.$refs.tree.setCurrentKey(0);
        this.nodeClick(this.treeData[0]);
      });
    },
    methods: {
      filterNode(value, data) {
        if (!value) return true;
        return data.label?.indexOf(value) !== -1;
      },
      queryTree(postData = {}, expand = true) {
        this.loading = true;
        return this.$http
          .post(this.ApiList.queryTree, postData || {})
          .then((res) => {
            this.mapData(res.data);
            this.loading = false;
            this.$nextTick(() => {
              if (this.currentNodeId !== undefined) {
                const curDataId = this.curData.id + "";
                const curNodeData = this.getNodeDataById(this.treeData, curDataId);
                if (curNodeData) {
                  const curNode = this.getNodeById(curNodeData);
                  curNode.isCurrent = true;
                }
              }
              // 设置isLeaf图标
              this.setNodeLeaf();

              if (!expand) {
                this.expands = [];
                // for (let i = 0; i < Object.keys(this.$refs.tree.nodesMap).length; i++) {
                //   const key = Object.keys(this.$refs.tree.nodesMap)[i];
                //   const node = this.$refs.tree.nodesMap[key];
                //   if (!node.data.isLeaf) {
                //     node.expanded = false;
                //   }
                // }
              } else {
                if (this.expands) {
                  // for (let i = 0; i < Object.keys(this.$refs.tree.nodesMap).length; i++) {
                  //   const key = Object.keys(this.$refs.tree.nodesMap)[i];
                  //   const node = this.$refs.tree.nodesMap[key];
                  //   if (!node.data.isLeaf) {
                  //     if (this.expands.indexOf(node.data.id + "") !== -1) {
                  //       node.expanded = true;
                  //     } else {
                  //       node.expanded = false;
                  //     }
                  //   }
                  // }
                }
              }
            });
          })
          .catch(() => {
            this.loading = false;
          });
      },
      // 重新构造树型结构
      mapData(data) {
        this.treeId = 0;
        let curNode = null;
        if (this.treeData.length) {
          // 获取当前选中节点
          curNode = this.getNodeDataById(this.treeData, this.curData.id);
          // 添加默认子节点列表
          curNode.children = [];
        }
        // dir为空时，代表一级结构的数据
        if (data.length && data[0].dir === "") {
          this.treeData = [];
        }
        // 倒序
        data = this.reverseOrder(data);
        // 遍历添加子节点
        data.forEach((item) => {
          item.label = item.bizType;
          item.isLeaf = !item.hasChild;
          if (item.bizType) {
            item.label = item.bizType;
            if (item.label === "*") {
              item.label = t("file.FileManager.moren");
            }
          }
          if (item.dirName && item.dir) {
            item.label = item.dirName;
            item.id = this.curData.id + "-" + this.treeId++;
            if (curNode) {
              item.level = Number(curNode.type) + 1;
              // ToDo:缺少图标
              // item.icon = "kui-icon-items";
              curNode.children.push(item);
            }
          } else {
            item.level = 1;
            item.id = this.treeId++;
            this.treeData.push(item);
          }
        });
      },
      reverseOrder(data) {
        if (data.length) {
          const newArr = [];
          for (let i = 0; i < data.length; i++) {
            newArr.unshift(data[i]);
          }
          data = newArr;
        }
        return data;
      },
      setNodeLeaf() {
        if (this.$refs.tree.nodesMap) {
          for (let i = 0; i < Object.keys(this.$refs.tree.nodesMap).length; i++) {
            const key = Object.keys(this.$refs.tree.nodesMap)[i];
            const node = this.$refs.tree.nodesMap[key];
            if (node.data.isLeaf) {
              node.isLeaf = true;
            } else {
              node.isLeaf = false;
            }
          }
        }
      },
      getNodeDataById(data, id) {
        if (data.length) {
          for (let i = 0; i < data.length; i++) {
            const item = data[i];
            if (item.id + "" === id + "") {
              return item;
            }
            if (item.children && item.children.length) {
              const re = this.getNodeDataById(item.children, id);
              if (re) {
                return re;
              }
            }
          }
        }
      },
      getNodeById(data) {
        if (this.$refs.tree.nodesMap) {
          for (let i = 0; i < Object.keys(this.$refs.tree.nodesMap).length; i++) {
            const key = Object.keys(this.$refs.tree.nodesMap)[i];
            const node = this.$refs.tree.nodesMap[key];
            if (node.data.id === data.id) {
              return node;
            }
          }
        }
      },
      queryFiles(postData) {
        this.fieldLoading3 = true;
        if (postData && postData.pageNum) {
          this.pageNum = postData.pageNum;
        }
        return this.$http
          .post(this.ApiList.query, postData || {})
          .then((res) => {
            this.total = res.total;
            this.files = res.data;
            this.fieldLoading3 = false;
          })
          .catch(() => {
            this.fieldLoading3 = false;
          });
      },
      queryType(postData) {
        return this.$http
          .post(this.ApiList.queryType, postData || {})
          .then((res) => {
            this.fileTypes = [];
            if (res.data.length) {
              for (let i = 0; i < res.data.length; i++) {
                const type = res.data[i];
                const re = {
                  value: type,
                  label: type,
                };
                this.fileTypes.push(re);
              }
            }
            this.formPageItems[1].options = this.fileTypes;
          })
          .catch(() => {});
      },
      emitFileQuery() {
        if (this.files.length <= 1 && this.pageNum > 1) {
          this.pageNum--;
        }
        this.queryFiles({
          bizType: this.curData ? this.curData.bizType : "",
          fileName: this.formPageModel.fileName,
          storagePath: this.curData ? this.curData.dir : "",
          fileType: this.formPageModel.fileType,
          pageNum: this.pageNum,
          pageSize: this.pageSize,
        });
      },
      formPageQuery() {
        this.queryFiles({
          bizType: this.curData ? this.curData.bizType : "",
          fileName: this.formPageModel.fileName,
          storagePath: this.curData ? this.curData.dir : "",
          fileType: this.formPageModel.fileType,
          pageNum: 1,
          pageSize: this.pageSize,
        });
      },
      showDownloadProgressDialog(data) {
        this.isShowUploadProgressDialog = false;
        this.isShowDownloadProgressDialog = true;
        this.progressDialogVisible = true;
        this.dialogFileInfo.name = data[0];
        this.dialogFileInfo.size = data[1];
        this.dialogTitle =
          this.operateFileType === "PREVIEW"
            ? t("file.FileManager.wenjian_yulan_xinxi")
            : t("file.FileManager.wenjian_xaizai_xinxi");
        this.dialogFileState =
          this.operateFileType === "PREVIEW"
            ? t("file.FileManager.zhengzai_jiazai")
            : t("file.FileManager.zhengzai_xiazai");
        this.progressValue = 0;
        this.$nextTick(() => {});
      },
      changeProgressValue(task, value) {
        if (!task.isPause) {
          if (task.taskId === this.currentTaskId) {
            this.progressValue = value;
          }
        }

        // 更改每个文件的上传进度显示
        const otherFileId = task.otherFileId;
        if (otherFileId !== null && otherFileId !== undefined) {
          for (let k = 0; k < this.otherFiles.length; k++) {
            if (this.otherFiles[k].otherFileId === otherFileId) {
              this.otherFiles[k].percentage = Math.round(task.progressValue);
            }
          }
        }
      },
      changeCurrentTask(task) {
        this.currentTaskId = task.taskId;
      },
      closeProgressDialog() {
        this.progressDialogVisible = false;
      },
      showPreviewFile (tasksList, taskId) {
        if (tasksList.length) {
          const task = tasksList.find((item) => {
            return item.taskId === taskId;
          });
          task.otherFileId = taskId;
          const sameTaskIndex = this.otherFiles.findIndex((item) => {
            return item.otherFileId === task.otherFileId;
          });
          if (sameTaskIndex === -1) {
            this.otherFiles.push({
              otherFileId: task.otherFileId,
              bizKey: "",
              bizParam: "",
              bizType: this.curData ? this.curData.bizType : "*",
              downloadCount: 0,
              fileCode: "",
              fileName: task.fileName,
              fileSize: task.fileSize,
              fileType: "",
              operateTime: "",
              operator: "",
              isPreview: true,
              percentage: task.progressValue,
            });
          }
        }
      },
      removePreviewFile(task) {
        // 移除预显示文件
        const otherFileId = task.otherFileId;
        if (otherFileId !== null && otherFileId !== undefined) {
          for (let k = 0; k < this.otherFiles.length; k++) {
            if (this.otherFiles[k].otherFileId === otherFileId) {
              this.otherFiles.splice(k, 1);
            }
          }
        }
      },
      beforeHandleUpload(taskId, file, tasksList) {
        if (tasksList.length >= this.maxTaskCount) {
          return null;
        }

        // 显示上传提示框
        this.progressDialogVisible = true;
        this.isShowUploadProgressDialog = true;
        this.isShowDownloadProgressDialog = false;
        this.dialogTitle = t("file.FileManager.wenjian_shangchuan_xinxi");
        this.dialogFileState = t("file.FileManager.zhengzai_shangchuan");
        this.progressValue = 0;
        this.dialogFileInfo.name = file.name;
        this.dialogFileInfo.size = file.size;
        if (this.dialogFileInfo.name.indexOf(".") !== -1) {
          const arr = this.dialogFileInfo.name.split(".");
          this.mapIcon(arr[arr.length - 1]);
        }

        this.currentTaskId = taskId;
        this.currentTaskType = "upload";
        this.$refs.kuiChunkUpload.uploadInputDisabled = false;
        // 添加预览文件
        this.showPreviewFile(tasksList, taskId);
      },
      handleUploadSuccess(taskId) {
        this.$message.success(t("file.FileManager.wenjian_shangchuan_chenggong"));
        this.closeProgressDialog();
        setTimeout(() => {
          this.queryFiles({
            bizType: this.curData ? this.curData.bizType : "",
            fileName: this.formPageModel.fileName,
            storagePath: this.curData.dir,
            fileType: this.formPageModel.fileType,
            pageNum: this.pageNum,
            pageSize: this.pageSize,
          });
          this.queryType({
            bizType: this.curData.bizType,
            storagePath: this.curData.dir,
          });
        }, 1000);

        // 移除预显示文件
        const task = this.$refs.kuiChunkUpload.getTask(taskId);
        this.removePreviewFile(task);

        this.$refs.kuiChunkUpload.removeTask(taskId);
      },
      handleUploadError(taskId, msg) {
        this.$message.error(msg);
        this.closeProgressDialog();

        // 移除预显示文件
        const task = this.$refs.kuiChunkUpload.getTask(taskId);
        this.removePreviewFile(task);

        this.$refs.kuiChunkUpload.removeTask(taskId);
      },
      removeTask(taskId) {
        // 移除预显示文件
        const task = this.$refs.kuiChunkUpload.getTask(taskId);
        if (task) {
          this.removePreviewFile(task);
        }

        this.$refs.kuiChunkUpload.removeTask(taskId);
        this.$refs.kuiChunkDownload.removeTask(taskId);

        this.$refs.kuiChunkUpload.uploadInputDisabled = false;
      },
      // 每页数量改变，回到第一页，重新加载
      sizeChange(pageSize) {
        this.pageNum = 1;
        this.pageSize = pageSize;
        this.queryFiles({
          bizType: this.curData.bizType,
          storagePath: this.curData.dir,
          pageNum: this.pageNum,
          pageSize: this.pageSize,
        });
      },
      // 页码改变
      currentChange(pageNum) {
        this.pageNum = pageNum;
        this.queryFiles({
          bizType: this.curData.bizType,
          storagePath: this.curData.dir,
          pageNum: this.pageNum,
          pageSize: this.pageSize,
        });
      },
      setCurRowData(data) {
        this.curRowData = data;
      },
      // 树节点点击事件
      nodeClick(data) {
        this.curData = data;
        //this.type = data.type;
        if (data.bizType && data.dir === "") {
          this.queryTree({
            bizType: data.bizType,
          });
          this.queryFiles({
            bizType: data.bizType,
            storagePath: data.dir,
            fileName: this.formPageModel ? this.formPageModel.fileName : "",
            fileType: this.formPageModel ? this.formPageModel.fileType : "",
            pageNum: 1,
            pageSize: this.pageSize,
          });
          this.queryType({
            bizType: data.bizType,
            storagePath: data.dir,
          });
        }
        if (data.bizType && data.dir) {
          this.queryTree({
            bizType: data.bizType,
            dir: data.dir,
          });
          this.queryFiles({
            bizType: data.bizType,
            storagePath: data.dir,
            fileName: this.formPageModel ? this.formPageModel.fileName : "",
            fileType: this.formPageModel ? this.formPageModel.fileType : "",
            pageNum: 1,
            pageSize: this.pageSize,
          });
          this.queryType({
            bizType: data.bizType,
            storagePath: data.dir,
          });
        }
      },
      nodeExpand(data) {
        this.curData = data;
        const curDataId = this.curData.id + "";
        const curNodeData = this.getNodeDataById(this.treeData, curDataId);
        if (curNodeData) {
          const curNode = this.getNodeById(curNodeData);
          if (curNode) {
            curNode.isCurrent = true;
          }
        }
        this.type = data.type;
        this.queryTree({
          bizType: data.bizType,
          storagePath: data.dir,
        });
        // 记录历史展开列表
        if (this.expands.indexOf(this.curData.id + "") === -1) {
          this.expands.push(this.curData.id + "");
        }
      },
      nodeCollapse(data) {
        if (this.expands.length) {
          for (let i = 0; i < this.expands.length; i++) {
            const id = this.expands[i];
            if (id === data.id + "") {
              this.expands.splice(i, 1);
            }
          }
        }
      },
      getFileSize(fileByte) {
        const fileSizeByte = fileByte;
        let fileSizeMsg = "";
        if (fileSizeByte < 1048576) {
          fileSizeMsg = (fileSizeByte / 1024).toFixed(2) + "KB";
        } else if (fileSizeByte === 1048576) fileSizeMsg = "1MB";
        else if (fileSizeByte > 1048576 && fileSizeByte < 1073741824) {
          fileSizeMsg = (fileSizeByte / (1024 * 1024)).toFixed(2) + "MB";
        } else if (fileSizeByte > 1048576 && fileSizeByte === 1073741824) {
          fileSizeMsg = "1GB";
        } else if (fileSizeByte > 1073741824 && fileSizeByte < 1099511627776) {
          fileSizeMsg = (fileSizeByte / (1024 * 1024 * 1024)).toFixed(2) + "GB";
        } else fileSizeMsg = "文件超过1TB";
        return fileSizeMsg;
      },
      mapIcon(type) {
        const allows = ["doc", "xls", "ppt", "pdf", "html", "txt", "rar", "mp3", "video", "png"];
        let name = type.toLowerCase();
        if (name === "doc" || name === "docx") {
          name = "doc";
        }
        if (name === "jpg" || name === "png" || name === "jpeg" || name === "JPG") {
          name = "png";
        }
        if (name === "xls" || name === "xlsx") {
          name = "xls";
        }
        if (name === "zip" || name === "rar") {
          name = "rar";
        }
        if (name === "avi" || name === "mp4" || name === "rmvb" || name === "mov") {
          name = "video";
        }
        if (allows.indexOf(name) !== -1) {
          this.imgSrc = new URL(`./fileIcon/${name}.png`, import.meta.url).href;
        } else {
          this.imgSrc = fileImg;
        }
      },
      pauseTask(taskId) {
        taskId = taskId || this.currentTaskId;
        const task =
          this.$refs.kuiChunkUpload.getTask(taskId) ||
          this.$refs.kuiChunkDownload.getTask(taskId) ||
          this.currentTaskType;
        task.isPause = true;
        if (task.taskType === "upload") {
          if (taskId === this.currentTaskId) {
            this.dialogFileState = t("file.FileManager.shangchuan_yizanting");
          }
        }
        if (task.taskType === "download") {
          if (taskId === this.currentTaskId) {
            this.dialogFileState =
              this.operateFileType === "PREVIEW"
                ? t("file.FileManager.jiazai_yizanting")
                : t("file.FileManager.xiazai_yizanting");
          }
        }

        // 切换按钮
        if (this.progressDialogVisible) {
          this.progressDialogBtns[0] = {
            key: "continueTask",
            text: t("file.FileManager.jixurenwu"),
            click: this.continueTask,
          };
        }
      },
      continueTask(taskId) {
        taskId = taskId || this.currentTaskId;

        const task =
          this.$refs.kuiChunkUpload.getTask(taskId) ||
          this.$refs.kuiChunkDownload.getTask(taskId) ||
          this.currentTaskType;
        if (task.taskType === "upload") {
          this.$refs.kuiChunkUpload.continueTask(taskId);
          // task.handleUpload(taskId);
          if (taskId === this.currentTaskId) {
            this.dialogFileState = t("file.FileManager.wenjian_shangchuanzhong");
          }
        }
        if (task.taskType === "download") {
          this.$refs.kuiChunkDownload.continueTask(taskId);
          // task.handleDownload(taskId);
          if (taskId === this.currentTaskId) {
            this.dialogFileState =
              this.operateFileType === "PREVIEW"
                ? t("file.FileManager.zhengzai_jiazai")
                : t("file.FileManager.zhengzai_xiazai");
          }
        }

        // 切换按钮
        if (this.progressDialogVisible) {
          this.progressDialogBtns[0] = {
            key: "pauseTask",
            text: t("file.FileManager.zanting_renwu"),
            click: this.pauseTask,
          };
        }
      },
      stopTask(taskId) {
        taskId = taskId || this.currentTaskId;
        const task =
          this.$refs.kuiChunkUpload.getTask(taskId) ||
          this.$refs.kuiChunkDownload.getTask(taskId) ||
          this.currentTaskType;
        this.$confirm(
          t("file.FileManager.queren_tingzhi") +
            (task.taskType === "upload"
              ? t("file.FileManager.wenjian_shangchuan")
              : task.taskType === "download"
              ? t("file.FileManager.wenjian_xiazai")
              : t("file.FileManager.renwu")),
          t("file.FileManager.tishi"),
          {
            type: "warning",
          },
        ).then(() => {
          this.closeProgressDialog();
          this.$refs.kuiChunkUpload.clearInputFile();
          this.removeTask(taskId);
        });
      },
      /**
       * 判断当前文件是否被预览过
       * @param {*} data 当前预览的文件数据
       * @return {boolean} 当前文件是否被预览过
       */
      checkFileIsPreview(data) {
        let fileType = "image";
        let previewFileData = [];
        if (this.constants.VIDEO_TYPE.includes(data.fileType)) {
          fileType = "video";
        }
        switch (fileType) {
          case "image":
            previewFileData = this.previewImages;
            break;
          case "video":
            previewFileData = this.previewVideos;
            break;
        }
        const previewFileCode = previewFileData.map((item) => item.fileCode);
        if (previewFileCode.length) {
          const index = previewFileCode.findIndex((item) => item === data.fileCode);
          if (index >= 0) {
            if (fileType === "image") {
              this.imgPreviewIndex = index;
              this.showImgViewer = true;
            } else if (fileType === "video") {
              this.$refs["videoPreview"].previewVideo(previewFileData[index].url);
            }
            return true;
          }
        }
        return false;
      },
      downloadFile(data, type) {
        if (type === "PREVIEW" && this.checkFileIsPreview(data)) {
          return false;
        }
        this.downloadFileData = data;
        this.operateFileType = type;
        this.$refs.kuiChunkDownload.fileName = data.fileName;
        this.$refs.kuiChunkDownload.fileSize = data.fileSize;
        this.$refs.kuiChunkDownload.fileCode = data.fileCode;
        this.$refs.kuiChunkDownload.downloadFile(this.downloadFileData);
      },
      beforeDownloadFile(taskId, tasksList, fileName, fileSize) {
        if (tasksList.length >= this.maxTaskCount) {
          return null;
        }

        if (fileName.indexOf(".") !== -1) {
          const arr = fileName.split(".");
          this.mapIcon(arr[arr.length - 1]);
        }

        this.currentTaskId = taskId;
        this.currentTaskType = "download";

        this.showDownloadProgressDialog([fileName, fileSize]);
      },
      handleDownloadSuccess(taskId) {
        if (this.operateFileType === "DOWNLOAD") {
          this.$message.success(t("file.FileManager.wenjian_xiazai_chenggong"));
        }
        this.closeProgressDialog();
        this.$refs.kuiChunkDownload.removeTask(taskId);
      },
      handleDownloadError(taskId, msg) {
        if (msg && this.operateFileType === "DOWNLOAD") {
          this.$message.error(msg);
        }
        this.closeProgressDialog();
        this.$refs.kuiChunkDownload.removeTask(taskId);
      },
      // 根据文件格式获取对应的文件预览格式
      getPreviewType() {
        const type = this.downloadFileData.fileType;
        let res = "";
        if (this.constants.IMAGE_TYPE.includes(type)) {
          res = "image";
        } else if (this.constants.VIDEO_TYPE.includes(type)) {
          res = "video";
        } else if (this.constants.DOC_TYPE.includes(type)) {
          res = "docx";
        } else if (this.constants.EXCEL_TYPE.includes(type)) {
          res = "excel";
        } else if (this.constants.PDF_TYPE.includes(type)) {
          res = "pdf";
        }
        return res;
      },
      // 处理文件预览
      handlePreview(blobs) {
        const url = window.URL.createObjectURL(new Blob(blobs));
        const type = this.getPreviewType();
        if (type) {
          switch (type) {
            case "image":
              this.dealPreviewImages(url);
              break;
            case "video":
              this.dealPreviewVideos(url);
              break;
            case "docx":
              this.dealPreview("docx", blobs);
              break;
            case "excel":
              this.dealPreview("excel", blobs);
              break;
            case "pdf":
              this.dealPreview("pdf", blobs);
              break;
          }
        } else {
          this.$message({
            message: "该文件格式暂不支持预览",
            type: "warning",
          });
        }
      },
      // 图片文件预览
      dealPreviewImages(url) {
        this.previewImages.push({
          fileCode: this.downloadFileData.fileCode,
          url,
        });
        setTimeout(() => {
          this.imgPreviewIndex = this.imgPreviewSrcList.length - 1;
          this.showImgViewer = true;
        });
      },
      // 视频文件预览
      dealPreviewVideos(url) {
        this.previewVideos.push({
          fileCode: this.downloadFileData.fileCode,
          url,
        });
        this.$refs["videoPreview"].previewVideo(url);
      },
      // docx,excel,pdf文件预览
      dealPreview(type, blobs) {
        this.previewData.type = type;
        this.previewData.src = blobs;
        this.$refs.preview.handleShow(true);
      },
      resetProgressDialogBtns() {
        this.progressDialogBtns[0] = {
          key: "pauseTask",
          text: t("file.FileManager.zanting_renwu"),
          click: this.pauseTask,
        };
      },
      randomString(len) {
        len = len || 32;
        const $chars =
          "ABCDEFGHJKMNPQRSTWXYZabcdefhijkmnprstwxyz2345678"; /** **默认去掉了容易混淆的字符oOLl,9gq,Vv,Uu,I1****/
        const maxPos = $chars.length;
        let pwd = "";
        for (let i = 0; i < len; i++) {
          pwd += $chars.charAt(Math.floor(Math.random() * maxPos));
        }
        return pwd;
      },
    },
  };
</script>
<style lang="scss">
  [data-theme="dark"] {
    @import "../../asset/admin-file-manage-dark-theme-style.scss";
  }
</style>
<style lang="scss" scoped>
  :deep(.file-manager) {
    .kui-aside {
      .field-body {
        padding: 0;
      }
      .kui-tree {
        .node-label {
          display: flex;
          align-items: center;
        }
        .circle-icon {
          display: inline-block;
          width: 7px;
          height: 7px;
          border: 1px solid #33c0c3;
          border-radius: 50%;
        }
      }
    }
    .kui-empty {
      flex: 1;
    }
    .el-pagination {
      justify-content: flex-start;
      .el-pagination__rightwrapper {
        flex: 0;
      }
    }
    .query-form {
      .field-body {
        padding: 16px 0px;
      }
    }
    .profile-manager-main {
      .kui-main {
        display: flex;
        flex-direction: column;
        height: 100%;
      }
      .kui-main-content {
        height: 100%;
        display: flex;
        flex-direction: column;
      }
      .file-list {
        flex: 1;
        .field-wrap,
        .field-body {
          height: 100%;
          padding: 0px;
          display: flex;
          flex-direction: column;
        }
      }
    }
  }
  .upload-class {
    text-align: right;
    margin-top: 0px;
  }
  .file-label {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 10px;
    position: relative;
  }
  /* 定义keyframe动画，命名为blink */
  @keyframes blink {
    0% {
      opacity: 1;
    }
    50% {
      opacity: 0;
    }
    100% {
      opacity: 1;
    }
  }
  .blink {
    color: rgb(64, 158, 255);
    animation: blink 1s linear infinite;
    /* 其它浏览器兼容性前缀 */
    -webkit-animation: blink 2s linear infinite;
    -moz-animation: blink 2s linear infinite;
    -ms-animation: blink 2s linear infinite;
    -o-animation: blink 2s linear infinite;
  }
</style>
