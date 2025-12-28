<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import TopNav from '@/components/Admin_TOP.vue';
import { useUserStore } from '@/store/UserStore';
import { computed } from 'vue';

const categoryList = ref([]);
const loading = ref(false);
const editingId = ref(null);
const editedName = ref('');

const userStore = useUserStore();

async function loadCategories() {
  loading.value = true;
  try {
    const res = await axios.get('http://localhost:8181/category/all');
    categoryList.value = res.data;
  } catch (err) {
    ElMessage.error('获取分类失败：' + (err.response?.data || err.message));
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadCategories(); // ✅ 加上这句
});

async function updateCategory(id, name) {
  try {
    const token = userStore.token;
    const res = await axios.put(`http://localhost:8181/category/update/${id}`, {
      name
    }, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    ElMessage.success('更新成功');
    await loadCategories();
    editingId.value = null;
  } catch (err) {
    ElMessage.error('更新失败：' + (err.response?.data || err.message));
  }
}

function startEditing(category) {
  editingId.value = category.id;
  editedName.value = category.name;
}

function cancelEdit() {
  editingId.value = null;
  editedName.value = '';
}

function confirmEdit(category) {
  if (!editedName.value.trim()) {
    ElMessage.warning('分类名称不能为空');
    return;
  }
  updateCategory(category.id, editedName.value.trim());
}

const splitCategories = computed(() => {
  const result = [[], []]; // 两列
  categoryList.value.forEach((item, index) => {
    const colIndex = Math.floor(index / 10); // 每10个换列
    if (colIndex < 2) {
      result[colIndex].push(item);
    }
  });
  return result;
});
</script>


<template>
  <el-container>
    <el-header>
      <top-nav />
    </el-header>

    <el-main>
      <h2>分类管理</h2>

      <div class="category-grid" v-loading="loading">
        <div class="column" v-for="(col, colIndex) in splitCategories" :key="colIndex">
          <div class="category-item" v-for="item in col" :key="item.id">
            <template v-if="editingId === item.id">
              <el-input v-model="editedName" size="small" style="width: 160px; margin-right: 8px;" />
              <el-button type="primary" size="small" @click="confirmEdit(item)">保存</el-button>
              <el-button size="small" @click="cancelEdit">取消</el-button>
            </template>
            <template v-else>
              <span>{{ item.name }}</span>
              <el-button type="text" size="small" @click="startEditing(item)">修改</el-button>
            </template>
          </div>
        </div>
      </div>


      <div v-if="!categoryList.length && !loading" style="text-align: center; margin-top: 40px;">
        暂无分类数据~
      </div>
    </el-main>
  </el-container>
</template>

<style scoped>
h2 {
  font-size: 22px;
  font-weight: bold;
}
.category-grid {
  display: flex;
  gap: 40px;
  margin-top: 20px;
}

.column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-item {
  display: flex;
  align-items: center;
}
.category-grid {
  display: flex;
  gap: 40px;
  margin-top: 20px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 16px;
  background: #fff;
}

/* 给第一列加右边框，第二列不加 */
.column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-right: 20px;
  border-right: 1px solid #ebeef5;
}

.column:last-child {
  border-right: none;
  padding-right: 0;
}

/* 每个分类项底部加线 */
.category-item {
  display: flex;
  align-items: center;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}
.category-grid {
  display: flex;
  gap: 40px;
  margin-top: 20px;

  /* 新增居中样式 */
  justify-content: center;  /* 水平居中 */
  /* 如果你想让容器本身有固定宽度，也可以加 max-width */
  max-width: 600px;         /* 或者你想要的宽度 */
  margin-left: auto;
  margin-right: auto;

  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 16px;
  background: #fff;
}

/* 最后一项不要底线 */
.column > .category-item:last-child {
  border-bottom: none;
}

</style>
