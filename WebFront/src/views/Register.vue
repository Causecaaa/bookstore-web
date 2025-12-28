<script>
import { ref } from "vue";
import axios from "axios";
import "@/assets/styles/LRcss.css";
import {showToast, Toast} from "@nutui/nutui";
import router from "@/router";

export default {
  name: "Register",
  setup() {
    const username = ref("");
    const password = ref("");
    const confirmPassword = ref("");

    const registerUser = async () => {
      if (!username.value || !password.value || !confirmPassword.value) {
        showToast.fail("请填写所有字段！");
        return;
      }
      if (password.value !== confirmPassword.value) {
        showToast.fail("密码与确认密码不一致！");
        return;
      }

      try {
        const response = await axios.post("http://localhost:8181/user/register", {
          username: username.value,
          password: password.value,
        });

        showToast.success("注册成功，请完善资料后启用账号");
        router.push("/login");
      } catch (error) {
        console.error(error);
        showToast.fail("注册失败，请稍后重试");
      }
    };

    return {
      username,
      password,
      confirmPassword,
      registerUser,
    };
  },
};
</script>


<template>
  <div class="container">
    <div class="login-links">
      <router-link to="/login" class="login-link">登录</router-link>
      <router-link to="/register" class="register-link">注册</router-link>
    </div>
    <div class="login-wrapper">
      <div class="header">Register</div>
      <div class="form-wrapper">
        <form @submit.prevent="registerUser">
          <div class="form-group">
            <label for="username">账号：</label>
            <input required v-model="username" id="username" type="text" />
          </div>
          <div class="form-group">
            <label for="pwd">密码：</label>
            <input required v-model="password" id="pwd" type="password" />
          </div>
          <div class="form-group">
            <label for="pwd2">确认密码：</label>
            <input required v-model="confirmPassword" id="pwd2" type="password" />
          </div>
          <div class="btn">
            <button type="submit">注册</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>


<style scoped>
/* 添加样式 */
</style>
