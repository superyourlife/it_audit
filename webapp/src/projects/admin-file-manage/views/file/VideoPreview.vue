<template>
  <div>
    <!-- 视频预览区域 -->
    <kui-dialog
      ref="playerDialog"
      v-model="videoVisible"
      class="player-container"
      :show-title="false"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      :show-footer="false"
      width="900"
      @close="closePlayerDialog"
    >
      <div v-show="videoVisible" id="dplayer"></div>
    </kui-dialog>
  </div>
</template>

<script>
  import DPlayer from "dplayer";
  export default {
    name: "VideoPreview",
    data() {
      return {
        videoVisible: false,
        player: null,
      };
    },
    methods: {
      previewVideo(url) {
        this.videoVisible = true;
        this.$nextTick(() => {
          this.player = new DPlayer({
            container: document.getElementById("dplayer"),
            video: {
              url,
              type: "auto",
            },
            autoplay: true,
          });
          document.querySelector("#dplayer").oncontextmenu = () => {
            document.querySelector(".dplayer-menu").style.display = "none";
            document.querySelector(".dplayer-mask").style.display = "none";
            return false;
          };
        });
      },
      closePlayerDialog() {
        this.player.pause();
      },
      // previewPPT(blobs) {
      //   this.officeVisible = true;
      //   this.officeDialogWidth = document.body.clientWidth * 0.75;
      //   this.$nextTick(() => {
      //     this.$refs.previewContent.innerHTML = "";
      //     const blob = new Blob(blobs, {
      //       type: "application/octet-stream;charset=UTF-8",
      //     });
      //     const file = new File(blobs, "ppt预览", {});

      //     const content = this.$el.querySelector("#previewContent");

      //     $("#previewContent").pptxToHtml({
      //       pptxFileUrl: "", //pptx文件地址
      //       fileInputId: "uploadFileInput",
      //       fileContent: file,
      //       slidesScale: "100%",
      //       slideMode: false,
      //       keyBoardShortCut: false,
      //     });
      //   })
      // }
    },
  };
</script>

<style lang="scss">
  body {
    .player-container,
    .office-container {
      .kui-dialog .el-dialog__body {
        padding: 0;
      }
    }
  }
</style>
