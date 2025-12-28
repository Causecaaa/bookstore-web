<template>
  <el-menu
      class="el-menu-demo"
      mode="horizontal"
      background-color="#545c64"
      text-color="#fff"
      active-text-color="#ffd04b"
      style="width: 100%;"
      :default-active="activeIndex"
      @select="handleSelect"
  >
    <el-menu-item v-for="item in menuItems" :key="item.index" :index="item.index">
      {{ item.label }}
    </el-menu-item>

    <el-sub-menu v-if="subMenuItems.length" index="5">
      <template #title>更多</template>
      <el-menu-item
          v-for="subItem in subMenuItems"
          :key="subItem.index"
          :index="subItem.index"
      >
        {{ subItem.label }}
      </el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useUserStore } from '@/store/UserStore';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const activeIndex = ref('1'); // 默认

const menuItems = [
  { index: '1', label: '书籍', path: '/book' },
  { index: '2', label: '购物车', path: '/cart' },
  { index: '3', label: '订单', path: '/orders' },
  { index: '4', label: '个人', path: '/profile' },
];

const subMenuItems = [
  { index: '5-1', label: '联系', path: '/contact' },
  { index: '5-3', label: '退出登录', action: 'logout' },
];

// 根据当前路由路径，找对应菜单项的 index
function updateActiveIndexByRoute(path) {
  let found = menuItems.find(item => item.path === path);
  if (found) {
    activeIndex.value = found.index;
    return;
  }
  found = subMenuItems.find(item => item.path === path);
  if (found) {
    activeIndex.value = found.index;
  }
}

// 初始化时同步一次
onMounted(() => {
  updateActiveIndexByRoute(route.path);
});

// 监听路由变化，自动更新 activeIndex
watch(() => route.path, (newPath) => {
  updateActiveIndexByRoute(newPath);
});

function handleSelect(index) {
  // 查找是否为菜单项
  const menuItem = menuItems.find(item => item.index === index);
  if (menuItem) {
    router.push(menuItem.path);
    activeIndex.value = index;
    return;
  }

  // 查找子菜单项
  const subItem = subMenuItems.find(item => item.index === index);
  if (subItem) {
    if (subItem.action === 'logout') {
      logout();
    } else if (subItem.path) {
      router.push(subItem.path);
      activeIndex.value = index;
    }
  }
}

function logout() {
  userStore.clearUser();
  router.push('/login');
}
</script>
