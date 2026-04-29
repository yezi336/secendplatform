<!-- 私信布局：左侧线程列表 + 右侧子路由（空或会话） -->
<template>
  <div class="chat-layout">
    <aside class="aside">
      <div class="aside-header">
        <span class="title">私信</span>
      </div>
      <div v-loading="loading" class="thread-scroll">
        <el-empty v-if="!loading && threads.length === 0" description="暂无私信记录" :image-size="80" />
        <div
          v-for="t in threads"
          :key="t.partnerId"
          class="thread-item"
          :class="{ active: activePartnerId === Number(t.partnerId) }"
          @click="openRoom(t.partnerId)"
        >
          <el-avatar :size="48" :src="resolveMediaUrl(t.avatarUrl)">
            {{ nameFallback(t.username) }}
          </el-avatar>
          <div class="info">
            <div class="top">
              <span class="username">{{ t.username || `用户#${t.partnerId}` }}</span>
              <span class="time">{{ formatChatTime(t.lastTime) }}</span>
            </div>
            <div class="preview">{{ lastPreview(t) }}</div>
          </div>
        </div>
      </div>
    </aside>
    <section class="main">
      <router-view />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, provide, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import chatApi from '@/api/chat'
import { resolveMediaUrl } from '@/utils/media'
import { useInboxBadge } from '@/composables/useInboxBadge'

const route = useRoute()
const router = useRouter()
const { refresh: refreshInboxBadge } = useInboxBadge()
const loading = ref(false)
const threads = ref([])

const activePartnerId = computed(() => {
  const id = route.params.userId
  return id != null && id !== '' ? Number(id) : null
})

function nameFallback(name) {
  return (name || 'U').toString().slice(0, 1)
}

function formatChatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const sameDay =
    d.getFullYear() === now.getFullYear() &&
    d.getMonth() === now.getMonth() &&
    d.getDate() === now.getDate()
  if (sameDay) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return d.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric' })
}

function lastPreview(t) {
  const s = t.lastMessage || ''
  if (!s) return '暂无消息'
  return s.length > 36 ? `${s.slice(0, 36)}…` : s
}

async function load() {
  loading.value = true
  try {
    threads.value = (await chatApi.getThreads()) || []
    await refreshInboxBadge()
  } finally {
    loading.value = false
  }
}

function openRoom(partnerId) {
  router.push(`/user/chat/${partnerId}`)
}

onMounted(() => load())

provide('reloadChatThreads', load)
</script>

<style scoped lang="scss">
.chat-layout {
  display: flex;
  height: calc(100vh - 72px);
  max-width: 1100px;
  margin: 0 auto;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.06);
}

.aside {
  width: 320px;
  flex-shrink: 0;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  background: #fafbfc;
}

.aside-header {
  padding: 16px 18px;
  border-bottom: 1px solid #ebeef5;
  background: #fff;
  .title {
    font-size: 18px;
    font-weight: 700;
    color: #303133;
  }
}

.thread-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.thread-item {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.15s;
  &:hover {
    background: rgba(64, 158, 255, 0.06);
  }
  &.active {
    background: rgba(64, 158, 255, 0.12);
    border-right: 3px solid var(--el-color-primary);
  }
}

.info {
  flex: 1;
  min-width: 0;
}
.top {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}
.username {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}
.preview {
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: #fff;
}
</style>
