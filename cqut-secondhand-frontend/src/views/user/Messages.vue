<!-- 帖主收到的商品留言收件箱（与详情页留言联动） -->
<template>
  <div class="messages-page">
    <div class="page-head">
      <h2>留言消息</h2>
      <p>以卡片会话形式查看买家咨询，并可直接回复跳转到帖子。</p>
    </div>
    <el-empty v-if="!loading && list.length === 0" description="暂无留言消息" />
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="item">
        <div class="head">
          <div>
            <div class="title" @click="$router.push(`/product/detail/${item.productId}`)">
              {{ item.productTitle || `帖子#${item.productId}` }}
            </div>
            <span class="time">{{ formatTime(item.createTime) }}</span>
          </div>
          <el-button size="small" @click="$router.push(`/product/detail/${item.productId}`)">查看帖子</el-button>
        </div>
        <div class="content">“{{ item.content }}”</div>
        <div class="reply">
          <el-input v-model="replyMap[item.id]" placeholder="输入回复内容" maxlength="500" />
          <el-button type="primary" @click="submitReply(item)">回复</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import productApi from '@/api/product'
import { useInboxBadge } from '@/composables/useInboxBadge'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const replyMap = reactive({})
const { refresh: refreshInboxBadge } = useInboxBadge()

onMounted(async () => {
  try {
    await productApi.markProductMessagesRead()
    await refreshInboxBadge()
  } catch (_) {}
  await load()
})

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN')
}

async function load() {
  loading.value = true
  try {
    list.value = await productApi.getMyMessages() || []
  } finally {
    loading.value = false
  }
}

function isProductOwner(item) {
  const uid = userStore.userInfo?.id
  const oid = item.productOwnerId
  if (uid == null || oid == null) return false
  return Number(uid) === Number(oid)
}

async function submitReply(item) {
  const messageId = item.id
  const content = (replyMap[messageId] || '').trim()
  if (!content) {
    ElMessage.warning('请输入回复内容')
    return
  }
  // 帖主回复留言：走帖主接口；普通用户回复某条留言：走发表留言并带 parentMessageId
  if (isProductOwner(item)) {
    await productApi.replyMessage(messageId, content)
  } else {
    await productApi.addMessage(item.productId, content, messageId)
  }
  ElMessage.success('回复成功')
  replyMap[messageId] = ''
  await load()
  await refreshInboxBadge()
}
</script>

<style scoped lang="scss">
.messages-page { padding: 0 8px; max-width: 1000px; margin: 0 auto; }
.page-head p { color: #909399; margin: 6px 0 0; font-size: 13px; }
.list { display: grid; gap: 12px; margin-top: 12px; }
.item {
  border: 1px solid #edf0f4;
  border-radius: 12px;
  padding: 14px;
  background: #fff;
  box-shadow: 0 6px 20px rgba(26, 40, 66, 0.05);
}
.head { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.title { font-weight: 600; cursor: pointer; }
.time { color: #999; font-size: 12px; }
.content { margin: 10px 0 12px; color: #333; background: #f8fafc; border-radius: 8px; padding: 10px 12px; }
.reply { display: flex; gap: 8px; }
</style>
