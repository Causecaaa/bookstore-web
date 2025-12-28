<script setup>
import { ref, onMounted } from "vue";
import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import TopNav from "@/components/TopNav.vue";
import { useUserStore } from "@/store/UserStore";
import { useRouter } from "vue-router";

const API_BASE = "http://localhost:8181/cart";
const ORDER_API = "http://localhost:8181/orders/submit";

const userStore = useUserStore();
const router = useRouter();

const cartItems = ref([]);
const totalAmount = ref(0);
const loading = ref(false);

async function fetchCartItems() {
  const token = userStore.token;
  if (!token) {
    ElMessage.error("请先登录");
    return;
  }
  try {
    const res = await axios.get(`${API_BASE}/user`, {
      headers: { Authorization: `Bearer ${token}` },
    });

    cartItems.value = res.data.map((item) => ({
      id: item.id,
      userId: item.user.id,
      bookId: item.book.id,
      name: item.book.name,
      author: item.book.author,
      price: item.book.price,
      quantity: item.quantity,
      imageUrl: item.book.imageUrl,
    }));

    updateTotalAmount();
  } catch (error) {
    if (error.response?.status === 401) {
      ElMessage.error("登录状态失效，请重新登录");
      userStore.logout?.();
      // 这里你可以跳转登录页
    } else {
      ElMessage.error("获取购物车数据失败");
    }
  }
}

async function removeItem(bookId) {
  const token = userStore.token;
  try {
    await ElMessageBox.confirm("确认删除该商品？", "操作提示", { type: "warning" });
    await axios.delete(`${API_BASE}/remove`, {
      params: { bookId },
      headers: { Authorization: `Bearer ${token}` },
    });
    ElMessage.success("删除成功");
    fetchCartItems();
  } catch (err) {
    if (err !== "cancel") {
      ElMessage.error("删除失败");
    }
  }
}

async function clearCart() {
  const token = userStore.token;
  try {
    await ElMessageBox.confirm("确认清空购物车？", "操作提示", { type: "warning" });
    await axios.delete(`${API_BASE}/clear`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    ElMessage.success("购物车已清空");
    cartItems.value = [];
    updateTotalAmount();
  } catch (err) {
    if (err !== "cancel") {
      ElMessage.error("清空购物车失败");
    }
  }
}

function updateTotalAmount() {
  totalAmount.value = cartItems.value.reduce(
      (sum, item) => sum + item.price * item.quantity,
      0
  );
}

// 转换购物车数据格式，合并相同 userId+bookId 数量
function transformCartToOrderPayload(items) {
  const map = new Map();
  items.forEach((item) => {
    const key = `${item.userId}-${item.bookId}`;
    if (map.has(key)) {
      map.get(key).quantity += item.quantity;
    } else {
      map.set(key, {
        userId: item.userId,
        bookId: item.bookId,
        quantity: item.quantity,
      });
    }
  });
  return Array.from(map.values());
}
async function clearCartSilently() {
  const token = userStore.token;
  try {
    await axios.delete(`${API_BASE}/clear`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    cartItems.value = [];
    updateTotalAmount();
  } catch (err) {
    console.error("后台清空购物车失败", err);
  }
}

async function submitOrder() {
  if (cartItems.value.length === 0) {
    ElMessage.warning("购物车为空，无法结算");
    return;
  }

  loading.value = true;
  const token = userStore.token;

  const payload = transformCartToOrderPayload(cartItems.value);

  try {
    const res = await axios.post(ORDER_API, payload, {
      headers: { Authorization: `Bearer ${token}` },
    });

    ElMessage.success("订单提交成功");

    await clearCartSilently();


    router.push("/orders");

  } catch (err) {
    ElMessage.error("订单提交失败");
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  fetchCartItems();
});
</script>

<template>
  <el-container>
    <el-header>
      <top-nav />
    </el-header>

    <el-main>
      <h2>购物车</h2>
      <el-table :data="cartItems" style="width: 100%">
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <img
                :src="row.imageUrl"
                alt="封面"
                style="height: 70px; object-fit: cover"
            />
          </template>
        </el-table-column>

        <el-table-column prop="name" label="书名" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="price" label="价格（元）">
          <template #default="{ row }">{{ row.price.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
                type="danger"
                size="small"
                @click="removeItem(row.bookId)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div
          style="margin-top: 20px; text-align: right; font-weight: bold; font-size: 18px;"
      >
        总金额：{{ totalAmount.toFixed(2) }} 元
      </div>

      <div style="margin-top: 15px; text-align: right;">
        <el-button type="danger" @click="clearCart">清空购物车</el-button>
        <el-button
            type="primary"
            :loading="loading"
            @click="submitOrder"
            style="margin-left: 10px;"
        >
          去结算
        </el-button>
      </div>
    </el-main>
  </el-container>
</template>

<style scoped>
.el-table {
  table-layout: fixed;
}
.el-table .cell {
  padding-left: 20px;
  padding-right: 20px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
