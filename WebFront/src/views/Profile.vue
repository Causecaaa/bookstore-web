<template>
  <el-container>
    <el-header>
      <top-nav></top-nav>
    </el-header>

    <el-main>
      <div class="profile-container">
        <el-form
            label-width="120px"
            :model="form"
            :rules="rules"
            ref="formRef"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" disabled></el-input>
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="saveProfile">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-main>
  </el-container>
</template>

<script setup>
import { reactive, onMounted, ref } from 'vue';
import axios from 'axios';
import { useUserStore } from '@/store/UserStore';
import { ElMessage } from 'element-plus';
import TopNav from "@/components/TopNav.vue";

const userStore = useUserStore();
const formRef = ref(null);

const form = reactive({
  username: '',
  email: '',
  phone: ''
});

// 校验规则
const rules = {
  email: [
    { required: true, message: '邮箱不能为空', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: ['blur', 'change'] }
  ],
  phone: [
    { required: true, message: '手机号不能为空', trigger: 'blur' },
    {
      validator(rule, value) {
        const phoneRegex = /^\d{11}$/;
        if (!value) {
          return Promise.reject(new Error('手机号不能为空'));
        } else if (!phoneRegex.test(value)) {
          return Promise.reject(new Error('手机号必须为11位数字'));
        }
        return Promise.resolve();
      },
      trigger: ['blur', 'change']
    }
  ]
};

async function fetchUserInfo() {
  if (!userStore.token) {
    ElMessage.warning('未登录或token缺失');
    return;
  }
  try {
    const res = await axios.get('http://localhost:8181/user/info', {
      headers: {
        Authorization: `Bearer ${userStore.token}`
      }
    });
    if (res.data) {
      form.username = res.data.username || '';
      form.email = res.data.email || '';
      form.phone = res.data.phone || '';
    } else {
      ElMessage.warning('用户信息为空');
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败');
    console.error(error);
  }
}

function saveProfile() {
  if (!userStore.token) {
    ElMessage.warning('未登录或token缺失');
    return;
  }

  // 先校验表单
  formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('请先修正表单错误');
      return;
    }
    try {
      const res = await axios.post('http://localhost:8181/user/updateProfile', {
        username: form.username,
        email: form.email,
        phone: form.phone
      }, {
        headers: {
          Authorization: `Bearer ${userStore.token}`
        }
      });
      userStore.setStatus(1);
      ElMessage.success(res.data.message || '保存成功');
    } catch (error) {
      ElMessage.error('保存失败，请重试');
      console.error(error);
    }
  });
}

function logout() {
  userStore.token = '';
  window.location.href = '/login';
}

onMounted(() => {
  fetchUserInfo();
});
</script>

<style scoped>
.profile-container {
  max-width: 500px;
  margin: 20px auto;
  padding: 20px;
  background: #fff;
  box-shadow: 0 2px 12px rgb(0 0 0 / 0.1);
  border-radius: 8px;
}
</style>
