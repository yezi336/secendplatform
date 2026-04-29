<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">管理员后台</div>
      <router-link to="/admin/dashboard">管理看板</router-link>
      <router-link to="/admin/reports">举报管理</router-link>
      <router-link to="/admin/users">用户管理</router-link>
      <router-link to="/admin/products">帖子管理</router-link>
      <router-link to="/">返回前台</router-link>
    </aside>
    <section class="main">
      <header class="topbar">
        <span>管理员：{{ userStore.userInfo?.username || 'admin' }}</span>
        <el-button size="small" @click="goHome">前台首页</el-button>
      </header>
      <div class="content">
        <router-view />
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

function goHome() {
  router.push('/')
}
</script>

<style scoped>
.admin-layout { display: flex; height: calc(100vh - 40px); min-height: 640px; }
.sidebar {
  width: 210px; background: #1f2d3d; color: #fff; display: flex; flex-direction: column; gap: 8px; padding: 16px 12px;
}
.brand { font-size: 18px; font-weight: 700; margin-bottom: 8px; }
.sidebar a {
  color: #d8e3ee; text-decoration: none; padding: 10px 12px; border-radius: 6px;
}
.sidebar a.router-link-active, .sidebar a:hover { background: #34495e; color: #fff; }
.main { flex: 1; display: flex; flex-direction: column; }
.topbar {
  height: 52px; border-bottom: 1px solid #e5e7eb; display: flex; justify-content: space-between; align-items: center; padding: 0 16px; background: #fff;
}
.content { flex: 1; overflow: auto; padding: 16px; background: #f7f8fa; }
</style>

