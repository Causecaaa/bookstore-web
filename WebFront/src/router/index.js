import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import BookDetail from "@/views/BookDetail.vue";
import Manage_User from "@/views/Manage_User.vue";
import Manage_Order from "@/views/Manage_Order.vue";
import Manage_Category from "@/views/Manage_Category.vue";
import CreateBook from "@/views/CreateBook.vue";

const routes = [
  {
    path: '/',
    name: 'Login1',
    component: Login
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'register',
    component: () => import( '../views/Register.vue'),
  },
  {
    path:'/book',
    name:'book',
    component: () => import( '../views/BookView.vue'),
  },
  {
    path: '/cart',
    name:'cart',
    component: () => import( '../views/Cart.vue'),
  },
  {
    path:'/profile',
    name:'profile',
    component: () => import( '../views/Profile.vue'),
  },
  {
    path: '/test',
    name: 'test',
    component: () => import( '../views/test.vue'),
  },
  {
    path: '/orders',
    name: 'orders',
    component: () => import( '../views/Orders.vue'),
  },
  {
    path: '/BookDetail/:id',
    name: 'BookDetail',
    component: BookDetail,
    props: true,
  },
  {
    path: '/admin/users',
    name: 'UserManagement',
    component: Manage_User,
  },
  {
    path: '/admin/orders',
    name: 'OrderManagement',
    component: Manage_Order,
  },
  {
    path: '/admin/categories',
    name: 'CategoryManagement',
    component: Manage_Category,
  },
  {
    path: '/admin/book/create',
    name: 'CreateBook',
    component: CreateBook,
  },
  {
    path: "/update/:id",
    name: "BookEdit",
    component: () => import("@/views/UpdateBook.vue"),
    meta: { requiresAuth: true, requiresAdmin: true }, // 如果需要权限控制
  },

]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

export default router