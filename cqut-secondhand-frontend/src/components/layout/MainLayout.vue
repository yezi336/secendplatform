<!-- 主布局：顶栏导航、未读角标、用户下拉、主内容区 router-view -->
<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">闲</span>
          <div class="logo-text">
            <strong>重理工闲置</strong>
            <small>校园二手好物</small>
          </div>
        </router-link>

        <div class="search-wrap">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索你想要的闲置好物，如：考研书、耳机、单车"
            size="large"
            class="search-input"
            clearable
            @keyup.enter="goSearch"
          >
            <template #append>
              <el-button class="search-btn" @click="goSearch">搜索</el-button>
            </template>
          </el-input>
        </div>

        <nav class="quick-nav">
          <router-link to="/">首页</router-link>
          <router-link to="/product/list">分类</router-link>
          <router-link to="/product/publish">发闲置</router-link>
          <el-badge :value="productMessageUnread > 99 ? '99+' : productMessageUnread" :hidden="productMessageUnread === 0">
            <router-link to="/user/messages" class="nav-with-badge">留言</router-link>
          </el-badge>
          <el-badge :value="privateUnread > 99 ? '99+' : privateUnread" :hidden="privateUnread === 0">
            <router-link to="/user/chat" class="nav-with-badge">私信</router-link>
          </el-badge>
        </nav>

        <div class="user-info" v-if="userStore.isLogin">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="avatar-trigger">
              <el-badge :is-dot="totalUnread > 0" :hidden="totalUnread === 0" class="avatar-badge">
                <el-avatar class="avatar-btn" :size="36" :src="avatarSrcResolved">
                  {{ avatarText }}
                </el-avatar>
              </el-badge>
            </span>
            <template #dropdown>
              <el-dropdown-menu class="user-dd-menu">
                <el-dropdown-item disabled class="dd-profile-item">
                  <div class="mini-profile">
                    <el-avatar :size="48" :src="avatarSrcResolved">{{ avatarText }}</el-avatar>
                    <div class="mini-text">
                      <div class="name">{{ displayName }}</div>
                      <div class="sub">{{ displaySub }}</div>
                    </div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item command="/user/posts">我的发布</el-dropdown-item>
                <el-dropdown-item command="/user/collection">我的收藏</el-dropdown-item>
                <el-dropdown-item command="/user/orders">我的订单</el-dropdown-item>
                <el-dropdown-item v-if="Number(userStore.userInfo?.userType) === 9" command="/admin/dashboard">管理员后台</el-dropdown-item>
                <el-dropdown-item command="/user/profile" divided>编辑资料与头像</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <aside class="floating-tools" v-if="userStore.isLogin">
      <router-link to="/product/publish" class="tool-item tool-primary">发闲置</router-link>
      <el-badge
        :value="privateUnread > 99 ? '99+' : privateUnread"
        :hidden="privateUnread === 0"
        class="floating-badge"
      >
        <router-link to="/user/chat" class="tool-item">消息</router-link>
      </el-badge>
      <button class="tool-item" @click="openFeedback">反馈</button>
    </aside>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRoute, useRouter } from 'vue-router'
import { resolveMediaUrl } from '@/utils/media'
import { useInboxBadge } from '@/composables/useInboxBadge'
import { ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()
const { privateUnread, productMessageUnread, refresh } = useInboxBadge()
const searchKeyword = ref('')

const totalUnread = computed(() => privateUnread.value + productMessageUnread.value)

const avatarSrcResolved = computed(() => resolveMediaUrl(userStore.userInfo?.avatarUrl))

const avatarText = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || 'U'
  return String(name).slice(0, 1)
})

const displayName = computed(() => userStore.userInfo?.username || '用户')

const displaySub = computed(() => {
  const sid = userStore.userInfo?.studentId
  const phone = userStore.userInfo?.phone
  if (sid) return `学号 ${sid}`
  if (phone) return String(phone).replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
  return '已登录'
})

let pollTimer = null

onMounted(() => {
  refresh()
  pollTimer = setInterval(refresh, 50000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

watch(
  () => userStore.isLogin,
  () => refresh()
)

watch(
  () => route.query.keyword,
  v => {
    searchKeyword.value = typeof v === 'string' ? v : ''
  },
  { immediate: true }
)

const logout = async () => {
  await userStore.logout()
  await refresh()
  router.push('/login')
}

const handleCommand = async command => {
  if (command === 'logout') {
    await logout()
    return
  }
  router.push(command)
}

function goSearch() {
  const kw = searchKeyword.value.trim()
  router.push({ path: '/product/list', query: { keyword: kw || undefined } })
}

async function openFeedback() {
  await ElMessageBox.alert('如需反馈问题，请在私信中联系管理员账号，或在管理员后台登记问题。', '功能反馈', {
    confirmButtonText: '知道了'
  })
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

.header {
  position: sticky;
  top: 0;
  z-index: 40;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 6px 20px rgba(26, 39, 68, 0.06);
}
.header-inner {
  max-width: 1320px;
  margin: 0 auto;
  padding: 0 18px;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 16px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}
.logo-icon {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(135deg, #ff7a18, #ffb347);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo-text strong {
  display: block;
  color: #222;
  font-size: 15px;
  line-height: 1.2;
}
.logo-text small {
  color: #909399;
  font-size: 12px;
}
.search-wrap {
  flex: 1;
  min-width: 280px;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 999px 0 0 999px;
  box-shadow: 0 0 0 1px #ffd3ba inset;
}
.search-btn {
  border-radius: 0 999px 999px 0;
  color: #fff;
  background: linear-gradient(135deg, #ff7a18, #ff8f3f);
  border: none;
}
.quick-nav {
  display: flex;
  align-items: center;
  gap: 14px;
}
.quick-nav a {
  color: #515a6e;
  text-decoration: none;
  font-size: 14px;
}
.quick-nav a.router-link-active,
.quick-nav a:hover {
  color: #ff7a18;
}
.nav-with-badge { padding: 0 2px; }
.user-info {
  display: flex;
  align-items: center;
}
.avatar-trigger {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
}
.avatar-badge :deep(.el-badge__content.is-dot) {
  border: 2px solid #fff;
}
.avatar-btn {
  border: 2px solid #ffe2cf;
  background: #fff;
  color: #ff7a18;
  font-weight: 600;
}

.main {
  flex: 1;
  padding: 18px;
  overflow: auto;
}
.main :deep(> *) {
  max-width: 1320px;
  margin-left: auto;
  margin-right: auto;
}

.floating-tools {
  position: fixed;
  right: 22px;
  top: 45%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 10px;
  z-index: 35;
}
.tool-item {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  border: 1px solid #f1d8c8;
  background: #fff;
  color: #666;
  text-decoration: none;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 18px rgba(17, 26, 44, 0.08);
  cursor: pointer;
}
.floating-badge :deep(.el-badge__content) {
  top: 8px;
  right: 10px;
}
.tool-primary {
  color: #fff;
  border-color: transparent;
  background: linear-gradient(135deg, #ff7a18, #ff9b55);
}

@media (max-width: 1150px) {
  .quick-nav { display: none; }
}
@media (max-width: 860px) {
  .floating-tools { display: none; }
  .header-inner { height: auto; padding: 10px 12px; flex-wrap: wrap; }
}
</style>

<style>
/* 下拉内联信息块 */
.user-dd-menu .dd-profile-item {
  opacity: 1 !important;
  cursor: default !important;
  background: transparent !important;
}
.user-dd-menu .mini-profile {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 4px 0;
  min-width: 220px;
}
.user-dd-menu .mini-text .name {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}
.user-dd-menu .mini-text .sub {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
