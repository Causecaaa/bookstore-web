<template>
  <div class="sidebar">
    <form @submit.prevent="submitUserInfo" style="margin: 10px 0;">
      <input
          type="image"
          src="./img/Luigi.png"
          class="head"
          alt="Mario"
          style="width: 180px; cursor: pointer;"
      />
    </form>
    <form @submit.prevent="navigateToBooks" style="margin: 10px 0;">
      <button type="submit">书籍列表</button>
    </form>
    <form @submit.prevent="searchBooks">
      <label for="searchInput">查找书籍:</label>
      <input
          type="text"
          id="searchInput"
          v-model="searchQuery"
          aria-label="请输入相关信息"
          placeholder="请输入相关信息"
      />
      <button type="submit">查找书籍</button>
    </form>
    <form @submit.prevent="viewCart">
      <button type="submit">查看购物车</button>
    </form>
    <form @submit.prevent="viewOrders">
      <button type="submit">查看订单</button>
    </form>
  </div>
</template>

<script>
export default {
  name: "Sidebar",
  data() {
    return {
      searchQuery: "", // 用户输入的查找内容
    };
  },
  methods: {
    submitUserInfo() {
      // 提交用户信息操作
      this.$router.push({ path: "/userinfo" });
    },
    navigateToBooks() {
      // 导航到书籍列表页面
      this.$router.push({ path: "/books" });
    },
    searchBooks() {
      // 执行书籍查找操作
      this.$router.push({ path: "/books", query: { searchInput: this.searchQuery } });
    },
    viewCart() {
      // 查看购物车操作
      this.$router.push({ path: "/cart" });
    },
    viewOrders() {
      // 查看订单操作
      this.$router.push({ path: "/orders" });
    },
  },
};
</script>

<style scoped>
.sidebar {
  width: 200px;
  background-color: #f0f0f0;
  padding: 20px;
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.1);
  flex: 0 0 auto;
  overflow-y: auto;
  height: 100vh;
}
.sidebar button,
.sidebar input[type="image"] {
  width: calc(100% - 20px);
  margin: 10px 0;
  cursor: pointer;
  display: block;
}
</style>
