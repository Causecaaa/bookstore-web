<template>
  <el-menu
      class="el-menu-demo"
      mode="horizontal"
      background-color="#333"
      text-color="#fff"
      active-text-color="#ffd04b"
      style="width: 100%"
      :default-active="activeIndex"
      @select="handleSelect"
  >
    <el-menu-item v-for="item in menuItems" :key="item.index" :index="item.index">
      {{ item.label }}
    </el-menu-item>

    <el-sub-menu index="5">
      <template #title>更多</template>
      <el-menu-item
          v-for="sub in subMenuItems"
          :key="sub.index"
          :index="sub.index"
      >
        {{ sub.label }}
      </el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useUserStore } from '@/store/UserStore';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const activeIndex = ref('1');

// 管理员菜单项
const menuItems = [
  { index: '1', label: '书籍', path: '/book' },
  { index: '2', label: '类别管理', path: '/admin/categories' },
  { index: '4', label: '用户管理', path: '/admin/users' },
  { index: '3', label: '订单管理', path: '/admin/orders' },
];

const subMenuItems = [
  { index: '5-1', label: '新增书籍', path: '/admin/book/create' },
  { index: '5-2', label: '退出登录', action: 'logout' },
];

// 设置高亮
function updateActiveIndexByRoute(path) {
  let found = menuItems.find(i => i.path === path) || subMenuItems.find(i => i.path === path);
  if (found) activeIndex.value = found.index;
}

onMounted(() => {
  updateActiveIndexByRoute(route.path);
});

watch(() => route.path, (newPath) => {
  updateActiveIndexByRoute(newPath);
});

// 菜单点击处理
function handleSelect(index) {
  const main = menuItems.find(i => i.index === index);
  if (main) {
    router.push(main.path);
    return;
  }

  const sub = subMenuItems.find(i => i.index === index);
  if (sub) {
    if (sub.action === 'logout') {
      userStore.clearUser();
      router.push('/login');
    } else {
      router.push(sub.path);
    }
  }
}
</script>

<style scoped>
.el-menu-demo {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>
