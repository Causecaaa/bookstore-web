<template>
  <el-container>
    <!-- 顶部导航 -->
    <el-header class="header">
      <el-menu
          class="el-menu-demo"
          mode="horizontal"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
      >
        <el-menu-item index="1">首页</el-menu-item>
        <el-menu-item index="2">关于我们</el-menu-item>
        <el-menu-item index="3">服务</el-menu-item>
        <el-menu-item index="4">联系</el-menu-item>
        <el-sub-menu index="5">
          <template #title>更多</template>
          <el-menu-item index="5-1">团队</el-menu-item>
          <el-menu-item index="5-2">案例</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-header>

    <!-- 主体内容 -->
    <el-main>
      <div class="content">
        <table>
          <thead>
          <tr>
            <th>编号</th>
            <th>图书名称</th>
            <th>出版社</th>
            <th>作者</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="item in books" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.name }}</td>
            <td>{{ item.press }}</td>
            <td>{{ item.author }}</td>
          </tr>
          </tbody>
        </table>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import axios from 'axios';

export default {
  name: "Book",
  components: { Sidebar },
  data() {
    return {
      books: [],
    };
  },
  created() {
    axios
        .get("http://localhost:8181/book/findAll", {
          headers: {
            Authorization: `Bearer ${localStorage.getItem("token")}`,
          },
          withCredentials: true,
        })
        .then((resp) => {
          this.books = resp.data;
        })
        .catch((error) => {
          console.error("There was an error fetching the books!", error);
        });
  },
};
</script>

<style scoped>/* 表格样式 */
table {
  width: 100%;
  border-collapse: collapse;
  margin: 20px 0;
  font-size: 1em;
  text-align: left;
}

thead th {
  background-color: #f2f2f2;
  padding: 12px;
  border-bottom: 2px solid #ddd;
}

tbody td {
  padding: 12px;
  border-bottom: 1px solid #ddd;
}

tbody tr:nth-of-type(even) {
  background-color: #f9f9f9;
}

tbody tr:hover {
  background-color: #f1f1f1;
}</style>/