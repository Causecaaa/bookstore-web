<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/UserStore'
import TopNav from "@/components/TopNav.vue";

const route = useRoute()
const router = useRouter()
const book = ref({})
const userStore = useUserStore()

const reviews = ref([])
const averageRating = ref(0)

const goBack = () => {
  router.back()
}

const addToCart = async () => {
  if (!userStore.token) {
    ElMessage.error('请先登录！11122')
    router.push('/login')
    return
  }
  if (!userStore?.status) {
    ElMessage.error('请先前往个人页面完成信息填写！')
    return
  }
  try {
    const cartItem = {
      book: { id: book.value.id },
      user: {},
      quantity: 1,
    }
    await axios.post('http://localhost:8181/cart/add', cartItem, {
      headers: {
        Authorization: `Bearer ${userStore.token}`,
      },
    })
    ElMessage.success('已加入购物车！')
  } catch (error) {
    if (error.response?.status === 401) {
      ElMessage.error('登录已失效，请重新登录！')
      userStore.clearToken()
      router.push('/login')
    } else {
      ElMessage.error('添加失败，请稍后重试！')
    }
  }
}

const fetchBookDetail = async () => {
  try {
    const res = await axios.get(`http://localhost:8181/book/getBookById/${route.params.id}`)
    book.value = res.data
  } catch (error) {
    ElMessage.error('获取图书详情失败')
  }
}

const fetchReviews = async () => {
  try {
    const res = await axios.get(`http://localhost:8181/reviews/book/${route.params.id}`)
    if (res.data.code === 200) {
      reviews.value = res.data.reviews
      averageRating.value = res.data.averageRating
    }
  } catch (error) {
    ElMessage.error('获取评论失败')
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString()
}

onMounted(() => {
  fetchBookDetail()
  fetchReviews()
})
</script>

<template>
  <el-header>
    <top-nav></top-nav>
  </el-header>
  <el-container class="book-detail-container">
    <el-main class="main-flex">
      <!-- 图书卡片 -->
      <el-card shadow="hover" class="book-card">
        <div class="book-info">
          <img :src="book.imageUrl" alt="封面" class="book-image" />
          <div class="book-content">
            <h2>{{ book.name }}</h2>
            <p><strong>作者：</strong>{{ book.author }}</p>
            <p><strong>价格：</strong>￥{{ book.price }}</p>
            <p><strong>库存：</strong>{{ book.stock }}</p>
            <p><strong>分类：</strong>{{ book.category?.name }}</p>
            <p><strong>简介：</strong>{{ book.description }}</p>

            <!-- 加入购物车按钮 -->
            <el-button type="primary" icon="el-icon-shopping-cart-full" @click="addToCart" class="buy-button">
              加入购物车
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- 评论区 -->
      <el-card shadow="hover" class="review-card">
        <div class="review-header">
          <h3>用户评论</h3>
          <div>平均评分：<el-rate :model-value="averageRating" :max="5" disabled show-score /></div>
        </div>

        <el-scrollbar class="review-list">
          <div v-if="reviews.length === 0" class="no-review">暂无评论</div>
          <el-divider v-for="review in reviews" :key="review.id" />
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <el-rate :model-value="review.rating" :max="5" disabled />
            <p class="review-comment">{{ review.comment }}</p>
            <small class="review-date">{{ formatDate(review.createdAt) }}</small>
          </div>
        </el-scrollbar>
      </el-card>
    </el-main>
  </el-container>
</template>

<style scoped>
.book-detail-container {
  padding: 20px 40px; /* 左右加大空隙 */
  display: flex;
  justify-content: center;
  position: relative;
}

.main-flex {
  display: flex;
  gap: 24px; /* 两块区域间距 */
  width: 100%;  /* 占满整个容器宽度 */
  max-width: 1400px; /* 最大宽度控制，防止太宽 */
}

/* 两个区域都稍微大一点 */
.book-card,
.review-card {
  width: 49%; /* 49% 占满更多空间 */
  padding: 20px;
}


/* 评论区宽度调小 */
.review-card {
  width: 48%;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

/* 下面保持原样 */
.book-info {
  display: flex;
  gap: 20px;
}

.book-image {
  width: 300px;  /* 图片相应缩小 */
  height: auto;
  border-radius: 8px;
  object-fit: cover;
}

.book-content {
  flex: 1;
  position: relative;
}

.book-content h2 {
  margin-bottom: 10px;
}

.buy-button {
  margin-top: 20px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.review-list {
  max-height: 300px;
  overflow-y: auto;
  padding-right: 10px;
  flex: 1;
}

.review-item {
  margin-bottom: 10px;
}

.review-comment {
  margin: 5px 0;
}

.review-date {
  color: #999;
  font-size: 12px;
}

.no-review {
  text-align: center;
  color: #999;
  font-style: italic;
  padding: 20px 0;
}

/* 返回按钮保持绝对定位 */
.back-button {
  position: absolute;
  top: 10px;
  left: 10px;
}
</style>

