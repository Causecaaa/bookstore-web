<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/UserStore'
import TopNav from "@/components/Admin_TOP.vue"

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const categoryList = ref([])  // 动态加载，初始空数组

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
const bookId = route.params.id

// 页面加载时异步加载分类列表和书籍详情
onMounted(async () => {
  try {
    // 先加载分类列表
    const categoryRes = await axios.get('http://localhost:8181/category/all')
    categoryList.value = categoryRes.data

    // 加载书籍详情
    if (!bookId) {
      ElMessage.error('缺少书籍ID')
      router.back()
      return
    }
    const res = await axios.get(`http://localhost:8181/book/getBookById/${bookId}`, {
      headers: { Authorization: `Bearer ${userStore.token}` }
    })
    const data = res.data
    form.name = data.name
    form.author = data.author
    form.price = data.price
    form.stock = data.stock
    form.description = data.description
    form.imageUrl = data.imageUrl
    form.categoryId = data.category?.id || null
  } catch (error) {
    ElMessage.error('加载数据失败，请稍后重试')
    router.back()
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
      await axios.put(`http://localhost:8181/book/updateBookById/${bookId}`, payload, {
        headers: { Authorization: `Bearer ${userStore.token}` }
      })
      ElMessage.success('修改成功！')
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
    <top-nav />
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
            <el-input-number
                v-model="form.price"
                :min="0"
                :step="0.1"
                placeholder="请输入价格"
                style="width: 100%;"
            />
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
              <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="onSubmit" style="width: 100%;">提交修改</el-button>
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
