<!-- 主布局：顶栏导航、未读角标、用户下拉、主内容区 router-view -->
<template>
  <div class="main-layout">
    <header class="header">
      <router-link to="/" class="logo">重庆理工大学二手交易平台</router-link>
      <nav class="nav">
        <router-link to="/">首页</router-link>
        <router-link to="/product/list">帖子列表</router-link>
        <router-link to="/product/publish">发帖</router-link>
        <router-link to="/user/messages" class="nav-with-badge">
          留言消息
          <span v-if="productMessageUnread > 0" class="dot" aria-label="有未读留言" />
        </router-link>
        <router-link to="/user/chat" class="nav-with-badge">
          私信
          <span v-if="privateUnread > 0" class="dot" aria-label="有未读私信" />
        </router-link>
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
    </header>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { resolveMediaUrl } from '@/utils/media'
import { useInboxBadge } from '@/composables/useInboxBadge'

const userStore = useUserStore()
const router = useRouter()
const { privateUnread, productMessageUnread, refresh } = useInboxBadge()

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
</script>

<style scoped>
.main-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #1e3c72;
  color: white;
  padding: 0 24px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;

  .logo {
    font-size: 18px;
    font-weight: bold;
    color: #fff;
    text-decoration: none;
  }

  .nav {
    display: flex;
    gap: 20px;
    flex-wrap: wrap;
    align-items: center;
    a {
      color: rgba(255, 255, 255, 0.9);
      text-decoration: none;
      font-size: 14px;
    }
    a:hover,
    a.router-link-active {
      color: #fff;
    }
  }

  .nav-with-badge {
    position: relative;
    padding-right: 10px;
  }
  .nav-with-badge .dot {
    position: absolute;
    top: -2px;
    right: 0;
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #f56c6c;
    border: 1px solid #1e3c72;
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .avatar-trigger {
    cursor: pointer;
    display: inline-flex;
    align-items: center;
  }

  .avatar-badge :deep(.el-badge__content.is-dot) {
    border: 2px solid #1e3c72;
  }

  .avatar-btn {
    border: 2px solid rgba(255, 255, 255, 0.85);
    background: #fff;
    color: #1e3c72;
    font-weight: 600;
  }
}

.main {
  flex: 1;
  padding: 20px;
  overflow: auto;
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
