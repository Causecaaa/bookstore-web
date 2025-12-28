<script setup>
import { ref } from "vue";
import axios from "axios";
import router from "@/router";
import "@/assets/styles/LRcss.css";
import { useUserStore } from "@/store/UserStore";

const username = ref("");
const password = ref("");
const isAdmin = ref(false); // 新增管理员勾选状态
const response = ref(null);

const userStore = useUserStore();

const handleLogin = async () => {
  try {
    const data = {
      username: username.value,
      password: password.value,
    };

    const url = isAdmin.value
        ? "http://localhost:8181/admin/login"
        : "http://localhost:8181/user/login";

    const res = await axios.post(url, data);

    if (res.data.success) {
      response.value = true;

      userStore.setToken(res.data.token);
      userStore.setUsername(username.value);
      userStore.setUserId(res.data.userId);
      userStore.setRole(res.data.role);
      userStore.setStatus(res.data.status);

      router.push("/book");
    } else {
      response.value = false;
    }
  } catch (error) {
    console.error("登录失败:", error);
    response.value = false;
  }
};
</script>

<template>
  <div class="container">
    <div class="login-links">
      <router-link to="/login" class="login-link">登录</router-link>
      <router-link to="/register" class="register-link">注册</router-link>
    </div>
    <div class="login-wrapper">
      <div class="header">Login</div>
      <div class="form-wrapper">
        <form @submit.prevent="handleLogin">
          <div class="form-group">
            <label for="username">账号：</label>
            <input v-model="username" required id="username" type="text" />
          </div>
          <div class="form-group">
            <label for="password">密码：</label>
            <input v-model="password" required id="password" type="password" />
          </div>
          <a href="revise.jsp" class="forgot-password">忘记密码？</a>
          <label for="isAdmin">
            <input v-model="isAdmin" type="checkbox" id="isAdmin" name="isAdmin" class="checkboxes" /> 管理员
          </label>
          <div class="btn">
            <button type="submit">登录</button>
          </div>
        </form>
        <p v-if="response !== null">
          {{ response ? "登录成功" : "登录失败，请检查用户名和密码" }}
        </p>
      </div>
    </div>
  </div>
</template>
