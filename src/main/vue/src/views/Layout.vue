<template>
  <div>
    <!-- 顶部导航栏 -->
    <nav class="navbar">
      <div class="nav-container">
        <router-link to="/home" class="nav-brand">
          <span class="brand-icon">&#127807;</span> 健康打卡
        </router-link>
        <div class="nav-links">
          <router-link to="/home" :class="{ active: route.path === '/home' }">&#127968; 首页</router-link>
          <router-link to="/checkin" :class="{ active: route.path === '/checkin' }">&#9989; 打卡</router-link>
          <router-link to="/weight" :class="{ active: route.path === '/weight' }">&#9878; 体重</router-link>
          <router-link to="/routine" :class="{ active: route.path === '/routine' }">&#127769; 作息</router-link>
          <router-link to="/goals" :class="{ active: route.path === '/goals' }">&#127919; 目标</router-link>
          <router-link to="/achievements" :class="{ active: route.path === '/achievements' }">&#127942; 成就</router-link>
          <router-link to="/report" :class="{ active: route.path === '/report' }">&#128200; 周报</router-link>
          <router-link to="/profile" :class="{ active: route.path === '/profile' }">&#128100; 我的</router-link>
          <router-link v-if="isAdmin" to="/admin/stats" :class="{ active: route.path.startsWith('/admin') }">&#9881; 管理</router-link>
          <span class="nav-user">&#128100; {{ userInfo?.nickname || userInfo?.username || '用户' }}</span>
          <a href="#" @click.prevent="handleLogout" style="color:#c62828;">&#128682; 退出</a>
        </div>
      </div>
    </nav>

    <!-- 主内容区 -->
    <div class="container">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserInfo, logout } from '@/api'

const route = useRoute()
const router = useRouter()

const userInfo = ref(null)
const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
  } catch { /* ignore */ }
}

const handleLogout = async () => {
  try {
    await logout()
  } catch { /* ignore */ }
  router.push('/login')
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
/* 导航栏样式继承全局 */
</style>