<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">
        <span class="dot">管</span>
        <span>管理员后台</span>
      </div>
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
.admin-layout { display: flex; height: calc(100vh - 40px); min-height: 640px; border-radius: 14px; overflow: hidden; }
.sidebar {
  width: 218px;
  background: linear-gradient(180deg, #fff5eb 0%, #fff 100%);
  color: #334155;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px 12px;
  border-right: 1px solid #f0e5db;
}
.brand {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.dot {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  color: #fff;
  background: linear-gradient(135deg, #ff7a18, #ff9e56);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.sidebar a {
  color: #475569; text-decoration: none; padding: 10px 12px; border-radius: 10px;
}
.sidebar a.router-link-active, .sidebar a:hover { background: #fff0e2; color: #ff7a18; }
.main { flex: 1; display: flex; flex-direction: column; }
.topbar {
  height: 56px; border-bottom: 1px solid #f0e5db; display: flex; justify-content: space-between; align-items: center; padding: 0 16px; background: #fff;
}
.content { flex: 1; overflow: auto; padding: 16px; background: #f7f8fa; }
</style>

