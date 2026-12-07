<template>
  <el-form
    ref="leaveForm"
    :model="leave"
    label-width="100px"
    @submit.native.prevent="submitForm"
  >
    <el-form-item label="姓名" required prop="name">
      <el-input v-model="leave.name" placeholder="请输入姓名"></el-input>
    </el-form-item>
    <el-form-item label="请假类型">
      <el-select v-model="leave.type" placeholder="请选择请假类型">
        <el-option label="事假" value="personal"></el-option>
        <el-option label="病假" value="sick"></el-option>
        <el-option label="年假" value="annual"></el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="请假开始时间">
      <el-date-picker
        v-model="leave.startDate"
        type="date"
        placeholder="请选择开始时间"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
      ></el-date-picker>
    </el-form-item>
    <el-form-item label="请假结束时间">
      <el-date-picker
        v-model="leave.endDate"
        type="date"
        placeholder="请选择结束时间"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
      ></el-date-picker>
    </el-form-item>
    <el-form-item label="请假理由">
      <el-input
        type="textarea"
        v-model="leave.reason"
        placeholder="请输入请假理由"
      ></el-input>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="submitForm">提交</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
import { ref, onMounted, getCurrentInstance } from "vue";

export default {
  name: "LeaveForm",
  setup() {
    const leave = ref({
      name: "",
      type: "",
      startDate: "",
      endDate: "",
      reason: "",
    });

    const { $http, $message } = getCurrentInstance().proxy;

    const leaveForm = ref(null);

    const submitForm = () => {
      leaveForm.value.validate((valid) => {
        if (valid) {
          // 表单验证通过，可以发送请假请求或者做其他处理
          $http.post("");
        } else {
          // 表单验证失败，可以提示用户
          $message.warning("验证失败");
          return false;
        }
      });
    };

    onMounted(() => {
      window.parent.postMessage(
        { height: 400, url: window.location.hash },
        "http://localhost:3100/"
      );
    });

    onUnmounted(() => {});

    return {
      leave,
      leaveForm,
      submitForm,
    };
  },
};
</script>

<style scoped>
.el-form {
  margin: 20px;
  background-color: #fff;
}
:deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>
