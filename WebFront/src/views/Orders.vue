<script setup>
import { ref, onMounted } from "vue";
import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import TopNav from "@/components/TopNav.vue";
import { useUserStore } from "@/store/UserStore";

const API_ORDERS = "http://localhost:8181/orders/user";
const userStore = useUserStore();

const orders = ref([]);
const loading = ref(false);
const orderAddresses = ref({});

async function fetchOrders() {
  const token = userStore.token;
  const userId = userStore.userId;
  if (!token || !userId) {
    ElMessage.error("请先登录");
    return;
  }
  try {
    loading.value = true;
    const res = await axios.get(`${API_ORDERS}/${userId}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    orders.value = res.data;
    orders.value.forEach(order => {
      orderAddresses.value[order.id] = order.address || "";
    });
  } catch (error) {
    ElMessage.error("获取订单失败");
  } finally {
    loading.value = false;
  }
}

async function payOrder(orderId) {
  try {
    await ElMessageBox.confirm("确认付款？", "操作提示", { type: "warning" });

    const updatedOrder = {
      status: "paid",
      address: orderAddresses.value[orderId]
    };

    const token = userStore.token;
    const res = await axios.put(
        `http://localhost:8181/orders/${orderId}`,
        updatedOrder,
        { headers: { Authorization: `Bearer ${token}` } }
    );

    const updated = res.data;
    const index = orders.value.findIndex(o => o.id === orderId);
    if (index !== -1) {
      orders.value[index] = updated;
      orderAddresses.value[orderId] = updated.address || "";
    }

    ElMessage.success("付款成功");

  } catch (err) {
    if (err !== "cancel") {
      // 尝试读取后端返回的具体错误信息
      let msg = "付款失败";
      if (err.response && err.response.data && err.response.data.message) {
        msg += "：" + err.response.data.message;
      }
      ElMessage.error(msg);
    }
  }
}


async function deleteOrder(orderId) {
  try {
    await ElMessageBox.confirm("确认删除该订单？", "操作提示", {type: "warning"});
    const token = userStore.token;
    await axios.delete(`http://localhost:8181/orders/${orderId}`, {
      headers: {Authorization: `Bearer ${token}`}
    });
    ElMessage.success("删除成功");
    fetchOrders();
  } catch (err) {
    if (err !== "cancel") {
      ElMessage.error("删除失败");
    }
  }
}

onMounted(() => {
  fetchOrders();
});
</script>

<template>
  <el-container>
    <el-header>
      <top-nav/>
    </el-header>

    <div style="height: calc(100vh - 60px); overflow-y: auto;">
      <el-main>
        <h2>我的订单</h2>
        <el-collapse>
          <el-collapse-item
              v-for="order in orders"
              :key="order.id"
              :title="`订单号: ${order.id} - 状态: ${order.status || '待付款'}`"
          >
            <el-table :data="order.orderItems" style="width: 100%" size="small" border>
              <el-table-column label="书名">
                <template #default="{ row }">
                  {{ row.book.name }}
                </template>
              </el-table-column>
              <el-table-column label="数量">
                <template #default="{ row }">
                  {{ row.quantity }}
                </template>
              </el-table-column>
              <el-table-column label="单价(元)">
                <template #default="{ row }">
                  {{ row.price.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column label="小计(元)">
                <template #default="{ row }">
                  {{ (row.price * row.quantity).toFixed(2) }}
                </template>
              </el-table-column>
            </el-table>

            <div
                style="margin-top: 10px; text-align: right; font-weight: bold; font-size: 16px;"
            >
              总金额：{{ order.totalAmount.toFixed(2) }} 元
            </div>

            <!-- 地址输入 + 付款 + 删除按钮 -->
            <div
                style="margin-top: 10px; text-align: right; display: flex; justify-content: flex-end; align-items: center; gap: 10px;"
            >
              <el-input
                  v-model="orderAddresses[order.id]"
                  placeholder="请输入收货地址"
                  :disabled="order.status !== 'pending' && order.status !== undefined && order.status !== null && order.status !== ''"
                  style="width: 300px;"
                  clearable
              />
              <el-button
                  type="primary"
                  size="small"
                  :disabled="order.status !== 'pending' && order.status !== undefined && order.status !== null && order.status !== ''"
                  @click="payOrder(order.id)"
              >
                {{
                  (order.status !== 'pending' && order.status !== undefined && order.status !== null && order.status !== '') ? '已付款' : '付款'
                }}
              </el-button>

              <el-button
                  type="danger"
                  size="small"
                  :disabled="order.status !== 'pending'"
                  @click="deleteOrder(order.id)"
              >
                删除
              </el-button>
            </div>

          </el-collapse-item>
        </el-collapse>
        <div v-if="!orders.length && !loading" style="text-align:center; margin-top: 40px; color: #888;">
          您还没有订单哦~
        </div>
      </el-main>
    </div>
  </el-container>
</template>

<style scoped>
.el-collapse-item__header {
  font-weight: 600;
  font-size: 16px;
}
</style>
