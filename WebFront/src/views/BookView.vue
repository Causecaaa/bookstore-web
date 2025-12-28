<script>
import "@/assets/styles/header.css";
import axios from "axios";
import { useUserStore } from "@/store/UserStore";
import {ElMessage, ElMessageBox} from "element-plus";
import { logout } from "@/assets/js/header";
import TopNav from "@/components/TopNav.vue";
import AdminTopNav from "@/components/Admin_TOP.vue";

const userStore = useUserStore(); // 取store实例

export default {
  name: "Book",
  components: { TopNav, AdminTopNav },
  data() {
    return {
      books: [],
      searchQuery: "",
      currentPage: 1,
      pageSize: 10,
      selectedCategoryId: null,
      categoryList: [
      ],
    };
  },
  created() {
    this.fetchBooks();
    this.updatePageSize();
    this.fetchCategories();
    window.addEventListener("resize", this.updatePageSize);
  },
  beforeUnmount() {
    window.removeEventListener("resize", this.updatePageSize);
  },
  computed: {
    paginatedBooks() {
      const startIndex = (this.currentPage - 1) * this.pageSize;
      const endIndex = startIndex + this.pageSize;
      return this.books.slice(startIndex, endIndex);
    },
    isAdmin() {
      return userStore.role === "admin";  // 计算属性判断角色
    }
  },
  watch: {
    searchQuery(newQuery) {
      this.selectedCategoryId = null; // 清除分类过滤
      this.fetchBooks(newQuery);
    },
  },
  methods: {
    async fetchCategories() {
      try {
        const res = await axios.get("http://localhost:8181/category/all");
        this.categoryList = res.data;
      } catch (err) {
        ElMessage.error("获取分类失败：" + (err.response?.data || err.message));
      }
    },
    handleDetail(item) {
      this.$router.push(`/BookDetail/${item.id}`);
    },
    logout,
    async fetchBooks(query = "") {
      try {
        let response;
        if (this.selectedCategoryId) {
          response = await axios.get(`http://localhost:8181/book/category/${this.selectedCategoryId}`);
        } else {
          response = await axios.get("http://localhost:8181/book/findAll", {
            params: { query }
          });
        }
        this.books = response.data;
      } catch (error) {
        console.error("获取图书失败", error);
      }
    },

    async handleBuy(item) {
      console.log("触发购买", item);
      if (!userStore?.token) {
        ElMessage.error("请先登录！");
        return;
      }
      if(!userStore?.status){
        ElMessage.error("请先前往个人页面完成信息填写！");
        return;
      }
      const cartItem = {
        book: { id: item.id },
        user: {},
        quantity: 1,
      };
      try {
        const res = await axios.post("http://localhost:8181/cart/add", cartItem, {
          headers: { Authorization: `Bearer ${userStore.token}` },
        });
        ElMessage.success("加入购物车成功");
      } catch (e) {
        console.error(e);
        ElMessage.error("请求失败");
      }
    },

    goToBookList() {
      this.$router.push("/book");
    },
    handlePageChange(page) {
      this.currentPage = page;
    },
    updatePageSize() {
      const width = window.innerWidth;
      this.pageSize = width <= 768 ? 8 : 8;
    },
    handleCategoryClick(id) {
      if (this.selectedCategoryId === id) {
        this.selectedCategoryId = null;
      } else {
        this.selectedCategoryId = id;
      }
      this.searchQuery = "";
      this.currentPage = 1;
      this.fetchBooks();
    },

    handleModify(item) {
      this.$router.push(`/update/${item.id}`);
    }
    ,
    async deleteBook(id) {
      try {
        await ElMessageBox.confirm("确认删除该图书？", "操作提示", { type: "warning" });
        const token = userStore.token;
        await axios.delete(`http://localhost:8181/book/deleteBookById/${id}`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        ElMessage.success("删除成功");
        await this.fetchBooks(); // 刷新图书列表
      } catch (err) {
        if (err !== "cancel") {
          ElMessage.error("删除失败");
        }
      }
    }


  },
};
</script>

<template>
  <el-container>
    <el-header>
      <component :is="isAdmin ? 'AdminTopNav' : 'TopNav'" />
    </el-header>

    <div class="category-buttons">
      <el-button
          v-for="category in categoryList"
          :key="category.id"
          @click="handleCategoryClick(category.id)"
          :type="selectedCategoryId === category.id ? 'primary' : 'default'"
          size="small"
      >
        {{ category.name }}
      </el-button>
    </div>

    <el-main>
      <el-input
          v-model="searchQuery"
          placeholder="请输入书名或作者进行查找"
          suffix-icon="el-icon-search"
          clearable
      ></el-input>

      <div class="content">
        <table>
          <thead>
          <tr>
            <th>编号</th>
            <th>名称</th>
            <th>作者</th>
            <th>价格</th>
            <th>类别</th>
            <!-- 普通用户显示详情和购买 -->
            <th v-if="!isAdmin">详情</th>
            <th v-if="!isAdmin">购买</th>
            <!-- 管理员显示修改和删除 -->
            <th v-if="isAdmin">修改</th>
            <th v-if="isAdmin">删除</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="item in paginatedBooks" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.name }}</td>
            <td>{{ item.author }}</td>
            <td>{{ item.price }}</td>
            <td>{{ item.categoryName || item.category.name }}</td>

            <!-- 普通用户显示详情 -->
            <td v-if="!isAdmin">
              <button @click="handleDetail(item)">详情</button>
            </td>
            <!-- 普通用户显示购买 -->
            <td v-if="!isAdmin">
              <button @click="handleBuy(item)">购买</button>
            </td>

            <!-- 管理员显示修改 -->
            <td v-if="isAdmin">
              <button @click="handleModify(item)">修改</button>
            </td>
            <!-- 管理员显示删除 -->
            <td v-if="isAdmin">
              <button @click="deleteBook(item.id)" style="color: red;">删除</button>
            </td>
          </tr>
          </tbody>
        </table>
      </div>


      <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="books.length"
          layout="prev, pager, next"
          @current-change="handlePageChange"
      />
    </el-main>
  </el-container>
</template>


<style scoped>

/* 表格样式 */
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
}

.category-buttons {
  padding-left: 30px; /* 可以根据需要调整距离 */
  margin-top: 10px;
  margin-bottom: 10px;
}

</style>

