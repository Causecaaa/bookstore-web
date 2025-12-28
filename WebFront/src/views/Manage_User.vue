<script setup>
import { ref, onMounted } from "vue";
import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import TopNav from "@/components/Admin_TOP.vue";
import { useUserStore } from "@/store/UserStore";

const userStore = useUserStore();
const users = ref([]);
const loading = ref(false);

async function fetchUsers() {
  loading.value = true;
  try {
    const token = userStore.token;
    const res = await axios.get("http://localhost:8181/admin/userList", {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    users.value = res.data;
  } catch (err) {
    ElMessage.error("获取用户列表失败：" + (err.response?.data || err.message));
  } finally {
    loading.value = false;
  }
}

// 删除用户
async function deleteUser(userId) {
  try {
    await ElMessageBox.confirm(
        `确认删除用户ID为 ${userId} 的用户吗？此操作不可撤销！`,
        '删除确认',
        {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning',
        }
    );

    const token = userStore.token;
    await axios.delete(`http://localhost:8181/admin/user/delete/${userId}`, {
      headers: {Authorization: `Bearer ${token}`}
    });

    ElMessage.success("删除成功");
    // 重新加载用户列表
    fetchUsers();
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error("删除失败：" + (err.response?.data || err.message));
    }
  }
}

onMounted(() => {
  fetchUsers();
});
</script>

<template>
  <el-container>
    <el-header>
      <top-nav/>
    </el-header>

    <div style="height: calc(100vh - 60px); overflow-y: auto;">
      <el-main>
        <h2>用户管理</h2>
        <el-table
            :data="users"
            v-loading="loading"
            style="width: 100%; margin-top: 16px;"
            border
        >
          <el-table-column prop="id" label="ID" width="80"/>
          <el-table-column prop="username" label="用户名"/>
          <el-table-column prop="email" label="邮箱"/>
          <el-table-column prop="phone" label="手机号"/>
          <el-table-column
              prop="status"
              label="状态"
              :formatter="row => row.status === 1 ? '已激活' : '未完善资料'"
          />
          <el-table-column
              prop="createdAt"
              label="注册时间"
              width="180"
              :formatter="row => row.createdAt?.substring(0, 19).replace('T', ' ')"
          />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button
                  type="danger"
                  size="small"
                  @click="deleteUser(row.id)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div
            v-if="!users.length && !loading"
            style="text-align: center; margin-top: 40px; color: #888;"
        >
          暂无用户数据~
        </div>
      </el-main>
    </div>
  </el-container>
</template>

<style scoped>
h2 {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 12px;
}
</style>
