<script lang="ts" setup name="SsoLogin">
  import { onMounted } from "vue";
  import { useRouter, useRoute } from "vue-router";
  import axios from "axios";
  onMounted(async () => {
    const route = useRoute();
    const router = useRouter();

    // 如果没有token，跳转到统一认真登录的页面页面，这里为 http://127.0.0.1:5173
    // 需要将当前页面路径作为 target 参数
    if (!route.query.token) {
      window.location.href = `http://127.0.0.1:5173/?target=${encodeURIComponent(
        `${location.origin}/#/sso-login`,
      )}`;
      return;
    }

    // 校验token的接口，这里换成自己项目的逻辑，下面只是举例
    await axios.post(
      "/api/admin/front/user/parameter",
      {
        parCode: "FRONT_PANEL_CONFIG_v3",
        userNo: "admin",
      },
      {
        headers: {
          authorization: route.query.token as string,
        },
      },
    );

    // 鉴权完毕，跳回首页，设置是sso类型的跳转，并且携带token
    router.push({
      path: "/",
      query: {
        token: "放置token",
        loginType: "sso",
      },
    });
  });
</script>
