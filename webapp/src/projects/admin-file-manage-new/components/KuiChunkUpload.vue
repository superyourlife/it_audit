<template>
  <kui-button
    :is-test="true"
    test-id="upload-btn"
    :disabled="uploadInputDisabled"
    :icon="Upload"
    @click="handleClick"
    >上传文件</kui-button
  >
  <input
    ref="upload"
    type="file"
    class="file-input"
    accept="all"
    :is-test="true"
    test-id="upload-input"
    @change="fileChange"
  />
</template>

<script>
  import { hex_md5 } from "./md5";
  import {
    getLocalStorage,
    setLocalStorage,
    removeLocalStorage,
  } from "@szkingdom.koca/template/utils";
  import { Upload } from "@element-plus/icons-vue";
  import { cloneDeep } from "lodash-es";
  import { useSystemStoreWithOut } from "/@/store/system";
  const systemStore = useSystemStoreWithOut();
  export default {
    name: "KuiChunkUpload",
    inject:['getCurrentNode',"refreshTree"],
    components: {},
    props: {
      maxPersistentFailureTime: {
        type: Number,
        required: false,
        default: 8,
      },
      onUploadProgress: {
        type: Function,
        required: false,
        default: null,
      },
      chunkUploadUrl: {
        type: String,
        required: false,
        default: "",
      },
      chunkUploadProgress: {
        type: String,
        required: false,
        default: "",
      },
      constants: {
        type: Object,
        required: false,
        default: () => ({
          UPLOAD_SIZE: 500,
          UPLOAD_CHUNK_SIZE: 1,
          DOWNLOAD_CHUNK_SIZE: 1,
          UPLOAD_TRY_TIME: 3,
          DOWNLOAD_TRY_TIME: 3,
          TIMEOUT: 10000,
        }),
      },
    },
    data() {
      return {
        Upload,
        isSendErrorMessage: false,
        tryTime: 0,
        flag: 0,
        fileLoaded: 0,
        lastFileLoaded: 0, // 上一次加载大小
        progressValue: 0, // 进度值
        persistentFailureTime: 0, // 连续失败次数
        isPause: false,
        taskType: "upload",
        taskId: "",
        prohibitArr: ["exe", "c", "java", "jar", "py", "php", "sh", "bat"],
        uploadInputDisabled: false,
      };
    },
    computed: {
      tasksList() {
        return systemStore.taskList;
      },
      nodeData(){
        return {
          projectCode:this.getCurrentNode()?.projectCode,
          folderCode:this.getCurrentNode()?.folderCode
        }
      }
    },
    methods: {
      handleClick() {
        this.$refs.upload.click();
      },
      addTask(data) {
        const taskId =
          hex_md5(data.fileName + "_" + data.fileSize) +
          "_" +
          (this.$user && this.$user.userInfo ? this.$user.userInfo.userNo : "admin");
        const task = {
          taskId: taskId, // 任务id
          taskType: this.taskType, // 任务类型
          md5: data.md5 || "",
          blobs: [],
          todoList: [], // 待办分片列表
          errorList: [], // 失败列表
          tryTime: 0, // 失败尝试次数
          flag: 0, // 指针
          isSendErrorMessage: false, // 是否已发送错误信息
          isPause: false, // 暂停状态
          handleUpload: null, // 下载方法
          fileName: data.fileName, // 文件名
          fileSize: data.fileSize, // 文件大小
          file: data.file,
          status: "success", //默认为成功
          fileLoaded: 0, // 当前加载大小
          lastFileLoaded: 0, // 上一次加载大小
          progressValue: 0, // 进度值
          persistentFailureTime: 0, // 连续失败次数
        };
        // 任务去重
        const sameTaskIndex = systemStore.taskList.findIndex((item) => {
          return item.taskId === taskId;
        });
        if (sameTaskIndex === -1) {
          // this.tasksList.push(task);
          const taskList = cloneDeep(systemStore.taskList);
          taskList.push(task);
          systemStore.taskList = taskList;
        } else {
          // this.tasksList[sameTaskIndex] = task;
          systemStore.taskList[sameTaskIndex] = task;
        }
        const taskIndex = systemStore.taskList.length - 1;
        // this.tasksList[taskIndex]["taskIndex"] = taskIndex;
        systemStore.taskList[taskIndex]["taskIndex"] = taskIndex;
        this.$emit("changeCurrentTaskIndex", taskIndex);
        this.$emit("changeCurrentTaskId", task.taskId);
        this.$emit("changeCurrentTask", task);
        return task;
      },
      getTask(taskId) {
        return systemStore.taskList.find((item) => item.taskId === taskId);
      },
      getTaskIndex(taskId) {
        return systemStore.taskList.findIndex((task) => task.taskId === taskId);
      },
      pauseTask(taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        if (task) {
          systemStore.taskList[taskIndex]["isPause"] = true;
        }
      },
      continueTask(taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        if (task) {
          systemStore.taskList[taskIndex]["isPause"] = false;
          this.handleUpload(taskId);
        }
      },
      removeTask(taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        if (task) {
          systemStore.taskList[taskIndex]["isPause"] = true;
          const taskList = cloneDeep(systemStore.taskList);
          taskList.splice(taskIndex, 1);
          systemStore.taskList = taskList;
        }
      },
      // 选择文件变化时触发
      fileChange() {
        this.$emit("beforeUploadFile", this);
        if (this.$refs.upload.files[0]) {
          const file = this.$refs.upload.files[0];
          if (file.size > Number(this.constants.UPLOAD_SIZE) * 1024 * 1024) {
            this.$message.warning("上传文件大小限制为" + this.constants.UPLOAD_SIZE + "m");
            this.clearInputFile(this.$refs.upload);
            return;
          }
          const fileName = file.name.split(".");
          if (fileName.length) {
            const fileSuffix = fileName[fileName.length - 1];
            if (this.prohibitArr.indexOf(fileSuffix.toLowerCase()) !== -1) {
              this.$message.warning("文件类型不支持");
              this.clearInputFile(this.$refs.upload);
              return;
            }
          }
          const data = {
            fileName: file.name,
            fileSize: file.size,
            file,
          };
          const task = this.addTask(data);
          const chunks = this.sliceFile(file);
          this.handleChunksUpload(chunks, task.taskId);
        }
      },
      refresh(task) {
        const chunks = this.sliceFile(task.file);
        this.handleChunksUpload(chunks, task.taskId);
      },
      handleChunksUpload(chunks, taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        const ed = new Date().getTime() + "";
        const currentSpace = systemStore.currentSpace;
        if (chunks.length === 0) {
          this.$message.warning("文件太小或不存在");
          return null;
        }
        const size = chunks[0].size;
        const config = {
          headers: {
            contentType: false, // 改成 false 就会改掉之前默认的数据格式，在上传文件时不报错
            processData: false, // 上传文件的时候，则不需要把其转换为字符串，因此要改成false
          },
          config: {
            timeout: this.constants.TIMEOUT,
            onUploadProgress: (progress) => {
              if (this.onUploadProgress) {
                this.onUploadProgress(progress, taskId);
              } else {
                let load = task.fileLoaded;
                if (progress.loaded >= progress.total) {
                  load = task.fileLoaded + progress.loaded;
                  task.lastFileLoaded = task.fileLoaded;
                  task.fileLoaded += progress.loaded;
                } else {
                  load = task.fileLoaded + progress.loaded;
                }
                if ((load * 100) / Number(task.fileSize) <= 100) {
                  task.progressValue = (load * 100) / Number(task.fileSize);
                } else {
                  task.progressValue = 100;
                }
                task.progressValue = Math.round(task.progressValue);
                systemStore.taskList[taskIndex] = task;
                this.$emit("changeProgressValue", task, task.progressValue);
              }
            },
          },
        };

        if (this.$app.appSettings.JWT_TOKEN_ENABLE) {
          if (getLocalStorage("token") !== null && getLocalStorage("token") !== "") {
            const Authorization = "Bearer " + (getLocalStorage("token") || "");
            config.headers["Authorization"] = Authorization;
          }
        } else {
          removeLocalStorage("token");
        }

        chunks.forEach((chunk, index) => {
          const fd = new FormData();
          fd.append("file", chunk);
          fd.append("fileName", task.fileName);
          // 传递切片索引值
          fd.append("chunk", index.toString());
          fd.append("taskId", taskId);
          fd.append("size", chunk.size);
          fd.append("totalSize", task.fileSize);
          fd.append("chunkTotal", chunks.length);
          if (currentSpace.spaceCode) fd.append("bizParam[SPACE_CODE]", currentSpace.spaceCode);
          if (this.nodeData.projectCode)
            fd.append("bizParam[PROJECT_CODE]", this.nodeData.projectCode);
          if (this.nodeData.folderCode) fd.append("bizParam[FOLDER_CODE]", this.nodeData.folderCode);
          const item = {
            index: index.toString(),
            fd: fd,
            config: config,
          };
          task.todoList.push(item);
        });
        this.clearInputFile(this.$refs.upload);

        this.$emit("beforeHandleUpload", taskId, task.file, systemStore.taskList);
        this.$http
          .post(this.chunkUploadProgress, {
            taskId: taskId,
          })
          .then((res) => {
            if (res && res.data) {
              const startChunkIndex = res.data.chunk;
              const task = this.getTask(taskId);
              task.flag = Number(startChunkIndex);
              task.fileLoaded = task.lastFileLoaded = task.flag * size;
              this.handleUpload(taskId);
            }
          });
      },
      handleUpload(taskId) {
        this.$emit("handleUpload", taskId);
        const task = this.getTask(taskId);
        const item = task.todoList[task.flag];
        if (task.isPause) {
          return null;
        }
        this.$http
          .post(this.chunkUploadUrl, item.fd, item.config)
          .then((res) => {
            if (this.$app.appSettings.JWT_TOKEN_ENABLE) {
              const token = res.response.headers["authorization"];
              if (token) {
                setLocalStorage("token", token);
              }
            }
            task.persistentFailureTime = 0;
            task.flag += 1;
            // 任务暂停
            if (task.isPause) return;
            if (task.flag > task.todoList.length - 1) {
              // 任务指针超过任务长度
              if (task.errorList.length === 0) {
                // 错误列表为空抛出成功
                task.flag = 0;
                task.lastFileLoaded = 0;
                task.fileLoaded = 0;
                // task.progressValue = 0;
                task.progressValue = 100;
                this.clearInputFile(this.$refs.upload);

                this.$message.success("上传文件成功！");
                const nodeData = this.getCurrentNode();
                this.refreshTree(nodeData,true,false)
                // this.$emit("handleUploadSuccess", taskId);
              } else {
                if (task.tryTime >= this.constants.DOWNLOAD_TRY_TIME) {
                  // 超过重试次数抛出上传失败
                  if (!task.isSendErrorMessage) {
                    this.clearInputFile(this.$refs.upload);
                    this.isSendErrorMessage = true;
                    this.$message.warning("上传文件失败！");
                    task.status = "fail";
                    // this.$emit(
                    //   "handleUploadError",
                    //   task.taskId,
                    //   "文件上传失败",
                    // );
                  }
                  return null;
                } else {
                  // 未超出继续尝试
                  // this.$message.error("任务未完成,正在尝试重新上传...");
                  task.tryTime = tryTime + 1;
                  task.todoList = task.errorList;
                  task.errorList = [];
                  task.flag = 0;
                  this.$emit("handleBeforeUploadNextChunk", task.taskId);
                  this.handleUpload(task.taskId);
                }
              }
            } else {
              this.$emit("handleBeforeUploadNextChunk", task.taskId);
              this.handleUpload(task.taskId);
            }
          })
          .catch((err) => {
            if (err.code == "120363") {
              this.removeTask(taskId);
            } else {
              // 其他失败
              task.status = "fail";
            }
          });
      },
      // 文件分片
      sliceFile(file, piece = 1024 * 1000 * Number(this.constants.UPLOAD_CHUNK_SIZE)) {
        const totalSize = file.size; // 文件总大小
        let start = 0; // 每次上传的开始字节
        let end = start + piece; // 每次上传的结尾字节
        const chunks = [];
        while (start < totalSize) {
          // 根据长度截取每次需要上传的数据
          // File对象继承自Blob对象，因此包含slice方法
          const blob = file.slice(start, end);
          chunks.push(blob);
          start = end;
          end = start + piece;
        }
        return chunks;
      },
      clearInputFile(f) {
        f = f || this.$refs.upload;
        if (f.value) {
          try {
            f.value = ""; // for IE11, latest Chrome/Firefox/Opera...
            // eslint-disable-next-line no-empty
          } catch (err) {}
          if (f.value) {
            // for IE5 ~ IE10
            const form = document.createElement("form");
            const ref = f.nextSibling;
            form.appendChild(f);
            form.reset();
            ref.parentNode.insertBefore(f, ref);
          }
        }
      },
      createTaskId(file, time) {
        return (
          time +
          "-" +
          file.size +
          "-" +
          (file.name.length > 100
            ? file.name.substring(file.name.length - 100, file.name.length)
            : file.name)
        );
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
<style lang="scss" scoped>
  .file-input {
    display: none;
  }
  .file-input button {
    cursor: pointer;
  }
</style>
