<template>
  <div>
    <slot></slot>
  </div>
</template>

<script>
  import {
    getLocalStorage,
    setLocalStorage,
    removeLocalStorage,
  } from "@szkingdom.koca/template/utils";
  import { cloneDeep } from "lodash-es";
  import { useSystemStoreWithOut } from "/@/store/system";
  const systemStore = useSystemStoreWithOut();
  export default {
    name: "KuiChunkDownload",
    components: {},
    props: {
      maxPersistentFailureTime: {
        type: Number,
        required: false,
        default: 8,
      },
      onDownloadProgress: {
        type: Function,
        required: false,
        default: null,
      },
      chunkDownloadUrl: {
        type: String,
        required: false,
        default: "",
      },
      constants: {
        type: Object,
        required: false,
        default: () => ({
          UPLOAD_SIZE: 500,
          UPLOAD_CHUNK_SIZE: 10,
          DOWNLOAD_CHUNK_SIZE: 10,
          UPLOAD_TRY_TIME: 3,
          DOWNLOAD_TRY_TIME: 3,
          TIMEOUT: 10000
        }),
      },
      operateFileType: {
        type: String,
        default: "DOWNLOAD",
      },
    },
    data() {
      return {
        fileName: "",
        fileSize: 0,
        fileCode: 0,
        isSendErrorMessage: false,
        downloadSize: 1,
        tryTime: 0,
        downloadInterval: 0,
        flag: 0,
        fileLoaded: 0,
        lastFileLoaded: 0, // 上一次加载大小
        progressValue: 0, // 进度值
        persistentFailureTime: 0, // 连续失败次数
        isPause: false,
        taskType: "download",
        taskId: "",
        // tasksList: [],
      };
    },
    methods: {
      getTasksList() {
        return (this.tasksList = []);
      },
      initTasksList() {
        this.tasksList = [];
      },
      clearTasksList() {
        this.tasksList = [];
      },
      addTask(data) {
        const task = {
          taskId: this.randomString(8), // 任务id
          taskType: this.taskType, // 任务类型
          blobs: [],
          todoList: [], // 待办分片列表
          errorList: [], // 失败列表
          tryTime: 0, // 失败尝试次数
          flag: 0, // 指针
          isSendErrorMessage: false, // 是否已发送错误信息
          isPause: false, // 暂停状态
          handleDownload: null, // 下载方法
          fileName: data.fileName, // 文件名
          fileSize: data.fileSize, // 文件大小
          fileSizeShow:data.fileSizeShow, // 计算文件大小
          fileCode: data.fileCode, // 文件code
          fileType: data.fileType, // 文件类型
          fileLoaded: 0, // 当前加载大小
          lastFileLoaded: 0, // 上一次加载大小
          progressValue: 0, // 进度值
          persistentFailureTime: 0, // 连续失败次数
        };
        const taskList = cloneDeep(systemStore.taskList);
        taskList.push(task);
        systemStore.taskList = taskList;
        // this.tasksList.push(task);
        // const taskIndex = this.tasksList.length - 1;
        const taskIndex = systemStore.taskList.length - 1;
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
          this.tasksList[taskIndex]["isPause"] = true;
        }
      },
      continueTask(taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        if (task) {
          this.tasksList[taskIndex]["isPause"] = false;
          this.handleDownload(taskId);
        }
      },
      removeTask(taskId) {
        const task = this.getTask(taskId);
        const taskIndex = this.getTaskIndex(taskId);
        if (task) {
          systemStore.taskList[taskIndex]["isPause"] = true;
          const taskList = cloneDeep(systemStore.taskList);
          taskList.splice(taskIndex, 1);
          systemStore.taskList =  taskList;
        }
      },
      refresh(task){
        this.downloadFile(task,true);
      },
      downloadFile(data,refresh = false) {
        let task;
        if(refresh){
          task = data;
        }
        else {
          task = this.addTask(data);
        }
        const taskId = task.taskId;
        this.$emit("beforeDownloadFile", taskId, this.tasksList, task.fileName, task.fileSize);
        let start = 0;
        let index = 0;
        const gird = Number(this.constants.DOWNLOAD_CHUNK_SIZE) * 1024 * 1000;
        let end = Number(this.constants.DOWNLOAD_CHUNK_SIZE) * 1024 * 1000 - 1;

        while (Number(task.fileSize) > end) {
          this.chunkDownload(start, end, task.fileSize, task.fileName, index, false, taskId);
          start = start + gird;
          end = end + gird;
          index++;
        }
        this.chunkDownload(
          start,
          task.fileSize - 1,
          task.fileSize,
          task.fileName,
          index,
          true,
          taskId,
        );

        this.$emit("beforeHandleDownload", taskId, this);

        this.handleDownload(taskId);
      },

      chunkDownload(start, end, length, name, index, isEnd, taskId) {
        const task = this.getTask(taskId);
        console.log(task,"task")
        const param = {
          fileCode: task.fileCode,
        };
        const range = "bytes=" + start + "-" + end;
        const config = {
          headers: {
            Range: range,
            "Content-range": range,
            "responseType": "blob",
          },
          Range: range,
          "Content-range": range,
          "responseType": "blob",
          config: {
            Range: range,
            "Content-range": range,
            "responseType": "blob",
            timeout: this.constants.TIMEOUT,
            onDownloadProgress: (progress) => {
              if (this.onDownloadProgress) {
                this.onDownloadProgress(progress, start, end, length, name, index, isEnd, task);
              } else {
                let load = task.fileLoaded;
                if (progress.loaded >= end - start) {
                  load = task.fileLoaded + progress.loaded;
                  task.lastFileLoaded = task.fileLoaded;
                  task.fileLoaded += progress.loaded;
                } else {
                  load = task.fileLoaded + progress.loaded;
                }
                if ((load * 100) / length <= 100) {
                  task.progressValue = (load * 100) / length;
                } else {
                  task.progressValue = 100;
                }

                task.progressValue = Math.round(task.progressValue);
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

        task.todoList.push({
          index: index,
          api: this.chunkDownloadUrl,
          param: param,
          config: config,
          range: range,
          size: Number(end) - Number(start) + 1,
        });
      },
      handleDownload(taskId) {
        this.$emit("handleDownload", taskId);
        const task = this.getTask(taskId);
        const item = task.todoList[task.flag];
        if (task.isPause) return;
        this.$http
          .post(item.api, item.param, item.config)
          .then((res) => {
            if (this.$app.appSettings.JWT_TOKEN_ENABLE) {
              const token = res.response.headers["authorization"];
              if (token) {
                setLocalStorage("token", token);
              }
            }
            if (res && res.response.data.type === "application/octet-stream") {
              // 任务暂停
              if (task.isPause) return;
              task.persistentFailureTime = 0;
              task.blobs[item.index] = res.response.data;
              task.flag = task.flag + 1;
              if (task.flag > task.todoList.length - 1) {
                if (task.errorList.length === 0) {
                  if (!task.isSendErrorMessage) {
                    const url = window.URL.createObjectURL(new Blob(task.blobs));
                    if (this.operateFileType === "DOWNLOAD") {
                      const link = document.createElement("a");
                      link.href = url;
                      link.setAttribute("download", task.fileName); // 需要指定文件格式。
                      document.body.appendChild(link);
                      link.click();
                    } else if (this.operateFileType === "PREVIEW") {
                      this.$emit("handlePreview", task);
                    }
                    task.flag = 0;
                    task.lastFileLoaded = 0;
                    task.fileLoaded = 0;
                    task.progressValue = 100;
                    task.status = "";
                    this.$message.success("文件下载成功");
                    // this.$emit("handleDownloadSuccess", taskId);
                  }
                } else {
                  if (task.tryTime >= this.constants.DOWNLOAD_TRY_TIME) {
                    if (!task.isSendErrorMessage) {
                      // this.$emit(
                      //   "handleDownloadError",
                      //   taskId,
                      //   "文件下载失败",
                      // );
                      task.status = "fail"
                      this.$message.error("文件下载失败" + edMessage);
                    }
                    return null;
                  } else {
                    // this.$message.error("任务未完成,正在尝试重新下载...");
                    task.tryTime = task.tryTime + 1;
                    task.todoList = task.errorList;
                    task.errorList = [];
                    task.flag = 0;
                    setTimeout(() => {
                      this.$emit("handleBeforeDownloadNextChunk", taskId);
                      this.handleDownload(taskId);
                    }, this.downloadInterval);
                  }
                }
              } else {
                setTimeout(() => {
                  this.$emit("handleBeforeDownloadNextChunk", taskId);
                  this.handleDownload(taskId);
                }, this.downloadInterval);
              }
            } else {
              // 进度回滚
              task.fileLoaded = task.lastFileLoaded;
              // 任务暂停
              if (task.isPause) return;
              // 连续失败缓冲
              task.persistentFailureTime++;
              if (task.persistentFailureTime >= task.maxPersistentFailureTime) {
                if (!task.isSendErrorMessage) {
                  // this.$emit(
                  //   "handleDownloadError",
                  //   taskId,
                  //   "文件下载失败",
                  // );
                  task.status = "fail"
                  this.$message.error("文件下载失败" + edMessage);
                }
                return null;
              }

              if (res.status === 429) {
                task.errorList.push(item);
                task.flag = index + 1;
                index = task.flag;
                if (index > list.length - 1) {
                  if (task.tryTime >= this.constants.DOWNLOAD_TRY_TIME) {
                    if (!task.isSendErrorMessage) {
                      // this.$emit(
                      //   "handleDownloadError",
                      //   taskId,
                      //   "文件下载失败i",
                      // );
                      task.status = "fail"
                      this.$message.error("文件下载失败" + edMessage);
                    }
                    return null;
                  } else {
                    // this.$message.error("任务未完成,正在尝试重新下载...");
                    task.tryTime = task.tryTime + 1;
                    task.todoList = task.errorList;
                    task.errorList = [];
                    task.flag = 0;
                    setTimeout(() => {
                      this.$emit("handleBeforeDownloadNextChunk", taskId);
                      this.handleDownload(taskId);
                    }, this.downloadInterval);
                  }
                } else {
                  setTimeout(() => {
                    this.$emit("handleBeforeDownloadNextChunk", taskId);
                    this.handleDownload(taskId);
                  }, this.downloadInterval);
                }
              } else {
                if (res.response.data.code !== "0") {
                  const reader = new FileReader();
                  reader.readAsText(res.response.data, "utf-8");
                  reader.onload = () => {
                    const data = JSON.parse(reader.result);
                    // this.$emit("handleDownloadError", taskId, data.msg);
                    task.status = "fail"
                    this.$message.error("文件下载失败" + edMessage);
                  };
                  return null;
                }
              }
            }
          })
          .catch((e) => {
            // 进度回滚
            task.fileLoaded = task.lastFileLoaded;

            // 任务暂停
            if (task.isPause) {
              return null;
            }

            // 特殊失败情况处理
            if (e.response) {
              if (e.response.status === 401 || e.response.status === 404) {
                if (!task.isSendErrorMessage) {
                  let edMessage = "";
                  if (e.response.status === 401) {
                    edMessage = "，" + "没有访问权限，需要进行身份认证";
                  }
                  if (e.response.status === 404) {
                    edMessage = "，" + "接口不存在";
                  }
                  task.status = "fail"
                  this.$message.error("文件下载失败" + edMessage);
                  // this.$emit(
                  //   "handleDownloadError",
                  //   taskId,
                  //   "文件下载失败" + edMessage,
                  // );
                }
                return null;
              }
            }

            // 连续失败缓冲
            task.persistentFailureTime++;
            if (task.persistentFailureTime >= task.maxPersistentFailureTime) {
              if (!task.isSendErrorMessage) {
                // this.$emit(
                //   "handleDownloadError",
                //   taskId,
                //   "文件下载失败",
                // );
                task.status = "fail"
                this.$message.error("文件下载失败" + edMessage);
              }
              return null;
            }

            task.errorList.push(item);
            task.flag = task.flag + 1;
            if (task.flag > task.todoList.length - 1) {
              if (task.tryTime >= this.constants.DOWNLOAD_TRY_TIME) {
                if (!task.isSendErrorMessage) {
                  // this.$emit(
                  //   "handleDownloadError",
                  //   taskId,
                  //   "文件下载失败",
                  // );
                  task.status = "fail"
                  this.$message.error("文件下载失败" + edMessage);
                }
                return null;
              } else {
                // this.$message.error("任务未完成,正在尝试重新下载...");
                task.tryTime = task.tryTime + 1;
                task.todoList = task.errorList;
                task.errorList = [];
                task.flag = 0;
                setTimeout(() => {
                  this.handleDownload(taskId);
                }, this.downloadInterval);
              }
            } else {
              setTimeout(() => {
                this.handleDownload(taskId);
              }, this.downloadInterval);
            }
          });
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
<style lang="scss" scoped></style>
