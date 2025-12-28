<script setup>
import {ref, onMounted} from "vue";
import axios from "axios";
import {ElMessage, ElMessageBox} from "element-plus";
import TopNav from "@/components/Admin_TOP.vue";
import {useUserStore} from "@/store/UserStore";

const API_ORDERS = "http://localhost:8181/orders";
const userStore = useUserStore();

const orders = ref([]);
const loading = ref(false);
const orderAddresses = ref({});

async function fetchOrders() {
  try {
    loading.value = true;
    const token = userStore.token;
    const res = await axios.get('http://localhost:8181/orders/all', {
      headers: {Authorization: `Bearer ${token}`},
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
    await ElMessageBox.confirm("确认标记为已付款？", "操作提示", {type: "warning"});

    const updatedOrder = {
      status: "paid",
      address: orderAddresses.value[orderId]
    };

    const token = userStore.token;
    const res = await axios.put(
        `http://localhost:8181/orders/${orderId}`,
        updatedOrder,
        {headers: {Authorization: `Bearer ${token}`}}
    );

    const updated = res.data;
    const index = orders.value.findIndex(o => o.id === orderId);
    if (index !== -1) {
      orders.value[index] = updated;
      orderAddresses.value[orderId] = updated.address || "";
    }

    ElMessage.success("已标记为付款");

  } catch (err) {
    if (err !== "cancel") {
      let msg = "操作失败";
      if (err.response?.data?.message) {
        msg += `：${err.response.data.message}`;
      }
      ElMessage.error(msg);
    }
  }
}
async function shipOrder(orderId) {
  try {
    await ElMessageBox.confirm("确认标记为已发货？", "操作提示", { type: "warning" });

    const updatedOrder = {
      status: "shipped"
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
    }

    ElMessage.success("已发货");

  } catch (err) {
    if (err !== "cancel") {
      let msg = "发货失败";
      if (err.response?.data?.message) {
        msg += `：${err.response.data.message}`;
      }
      ElMessage.error(msg);
    }
  }
}
async function updateAddress(orderId) {
  try {
    await ElMessageBox.confirm("确认修改收货地址？", "操作提示", { type: "warning" });

    const updatedOrder = {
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
      orders.value[index].address = updated.address || "";
      orderAddresses.value[orderId] = updated.address || "";
    }

    ElMessage.success("地址修改成功");

  } catch (err) {
    if (err !== "cancel") {
      let msg = "地址修改失败";
      if (err.response?.data?.message) {
        msg += `：${err.response.data.message}`;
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
        <h2>订单管理</h2>
        <el-collapse>
          <el-collapse-item
              v-for="order in orders"
              :key="order.id"
              :title="`订单号: ${order.id} - 状态: ${order.status || '待付款'}`"
          >
            <!-- 下单人信息 -->
            <div style="margin: 8px 0; color: #666;">
              下单用户：{{ order.user?.name || '未知用户' }}（ID: {{ order.user?.id || '无' }}）
            </div>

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

            <div style="margin-top: 10px; text-align: right; font-weight: bold; font-size: 16px;">
              总金额：{{ order.totalAmount.toFixed(2) }} 元
            </div>

            <!-- 管理员操作按钮 -->
            <!-- 管理员操作按钮 -->
            <div
                style="margin-top: 10px; text-align: right; display: flex; justify-content: flex-end; align-items: center; gap: 10px;"
            >
              <el-input
                  v-model="orderAddresses[order.id]"
                  placeholder="请输入收货地址"
                  :disabled="order.status === 'shipped'"
                  style="width: 300px;"
                  clearable
              />

              <el-button
                  v-if="order.status !== 'shipped'"
                  type="warning"
                  size="small"
                  @click="updateAddress(order.id)"
              >
                修改地址
              </el-button>


              <!-- 条件渲染按钮 -->
              <el-button
                  v-if="order.status === 'pending'"
                  type="primary"
                  size="small"
                  @click="payOrder(order.id)"
              >
                标记为付款
              </el-button>

              <el-button
                  v-else-if="order.status === 'paid'"
                  type="success"
                  size="small"
                  @click="shipOrder(order.id)"
              >
                发货
              </el-button>

              <el-button
                  v-else
                  type="info"
                  size="small"
                  disabled
              >
                已发货
              </el-button>

              <!-- 删除始终可用 -->
              <el-button
                  type="danger"
                  size="small"
                  @click="deleteOrder(order.id)"
              >
                删除
              </el-button>
            </div>


          </el-collapse-item>
        </el-collapse>

        <div v-if="!orders.length && !loading" style="text-align: center; margin-top: 40px; color: #888;">
          暂无订单数据~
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
