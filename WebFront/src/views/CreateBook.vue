<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/UserStore'
import TopNav from "@/components/Admin_TOP.vue";

const router = useRouter()
const userStore = useUserStore()

// 初始化为空数组，后续从后端加载
const categoryList = ref([])

const form = reactive({
  name: '',
  author: '',
  price: null,
  stock: null,
  description: '',
  imageUrl: '',
  categoryId: null,
})

const rules = {
  name: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择类别', trigger: 'change' }],
}

const formRef = ref(null)

// 页面加载时获取分类列表
onMounted(async () => {
  try {
    const res = await axios.get('http://localhost:8181/category/all')
    categoryList.value = res.data
  } catch (error) {
    ElMessage.error('获取分类失败，请稍后重试')
  }
})

const onSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return

    if (!userStore.token) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }

    try {
      const payload = {
        name: form.name,
        author: form.author,
        price: form.price,
        stock: form.stock,
        description: form.description,
        imageUrl: form.imageUrl,
        category: { id: form.categoryId },
      }
      await axios.post('http://localhost:8181/book/saveBookById/1', payload, {
        headers: { Authorization: `Bearer ${userStore.token}` }
      })
      ElMessage.success('添加成功！')
      router.back()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '提交失败，请稍后重试')
    }
  })
}

const goBack = () => {
  router.back()
}
</script>


<template>
  <el-header>
    <top-nav/>
  </el-header>

  <el-container style="padding: 24px; max-width: 600px; margin: auto;">

    <el-main>
      <el-card shadow="hover" class="form-card">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" status-icon>
          <el-form-item label="书名" prop="name">
            <el-input v-model="form.name" placeholder="请输入书名" />
          </el-form-item>

          <el-form-item label="作者" prop="author">
            <el-input v-model="form.author" placeholder="请输入作者" />
          </el-form-item>

          <el-form-item label="价格" prop="price">
            <el-input-number v-model="form.price" :min="0" :step="0.1" placeholder="请输入价格" style="width: 100%;" />
          </el-form-item>

          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="form.stock" :min="0" placeholder="请输入库存" style="width: 100%;" />
          </el-form-item>

          <el-form-item label="描述">
            <el-input
                type="textarea"
                v-model="form.description"
                placeholder="请输入描述"
                rows="3"
                show-word-limit
                maxlength="200"
            />
          </el-form-item>

          <el-form-item label="封面图片">
            <el-input v-model="form.imageUrl" placeholder="请输入封面图片 URL" />
          </el-form-item>

          <el-form-item label="类别" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择类别" filterable>
              <el-option
                  v-for="item in categoryList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="onSubmit" style="width: 100%;">提交</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-main>
  </el-container>
</template>

<style scoped>
.form-card {
  padding: 20px 30px;
}
</style>
