<!-- 与指定用户的私信会话页 -->
<template>
  <div class="room-page" v-loading="loading">
    <header class="room-head">
      <el-avatar :size="44" :src="resolveMediaUrl(partner.avatarUrl)">
        {{ nameFallback(partner.username) }}
      </el-avatar>
      <div class="head-meta">
        <div class="name">{{ partner.username || `用户#${partnerId}` }}</div>
        <div class="sub">在线私信 · 消息仅双方可见</div>
      </div>
    </header>

    <div class="chat-area" ref="chatAreaRef">
      <div v-if="!messages.length" class="empty-hint">还没有消息，打个招呼吧</div>
      <div
        v-for="m in messages"
        :key="m.id + '-' + m.createTime"
        class="msg-row"
        :class="{ mine: m.senderId === myId }"
      >
        <el-avatar
          v-if="m.senderId !== myId"
          class="side-av"
          :size="36"
          :src="resolveMediaUrl(partner.avatarUrl)"
        >
          {{ nameFallback(partner.username) }}
        </el-avatar>
        <div class="bubble-wrap">
          <div class="bubble">
            <div class="content">
              <template v-if="payLinkInfo(m.content)">
                <div class="pay-msg">
                  <div class="txt">购买链接：{{ payLinkInfo(m.content).title }}</div>
                  <router-link :to="payLinkInfo(m.content).path">
                    <el-button size="small" type="primary">确认购买并支付</el-button>
                  </router-link>
                </div>
              </template>
              <template v-else-if="mediaInfo(m.content)?.type === 'image'">
                <el-image :src="mediaInfo(m.content).url" fit="cover" class="msg-image" :preview-src-list="[mediaInfo(m.content).url]" />
              </template>
              <template v-else-if="mediaInfo(m.content)?.type === 'video'">
                <video class="msg-video" controls :src="mediaInfo(m.content).url"></video>
              </template>
              <template v-else>
                {{ m.content }}
              </template>
            </div>
          </div>
          <div class="msg-meta">{{ formatTime(m.createTime) }}</div>
        </div>
        <el-avatar
          v-if="m.senderId === myId"
          class="side-av"
          :size="36"
          :src="resolveMediaUrl(myAvatar)"
        >
          {{ nameFallback(myName) }}
        </el-avatar>
      </div>
    </div>

    <footer class="composer">
      <el-input
        v-model="draft"
        type="textarea"
        :rows="3"
        maxlength="500"
        show-word-limit
        placeholder="输入消息，Enter 发送（Shift+Enter 换行）"
        @keydown.enter.exact.prevent="send"
      />
      <el-dropdown trigger="click" @command="handlePlusCommand">
        <el-button>+</el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="image">发送图片</el-dropdown-item>
            <el-dropdown-item command="video">发送视频</el-dropdown-item>
            <el-dropdown-item command="payLink">发送购买链接</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <el-button type="primary" :loading="sending" :disabled="!draft.trim()" @click="send">发送</el-button>
      <input ref="imageInputRef" type="file" accept="image/*" class="hidden-input" @change="onImagePicked" />
      <input ref="videoInputRef" type="file" accept="video/mp4,video/webm,video/quicktime" class="hidden-input" @change="onVideoPicked" />
    </footer>

    <el-dialog v-model="payLinkDialogVisible" title="发送购买链接" width="520px" destroy-on-close>
      <div class="dlg-tip">仅帖主可选择自己发布的在售帖子生成购买链接。</div>
      <el-form label-width="90px">
        <el-form-item label="选择帖子">
          <el-select v-model="selectedProductId" placeholder="请选择在售帖子" style="width: 100%">
            <el-option v-for="p in myActiveProducts" :key="p.id" :label="p.title" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注（可选）">
          <el-input v-model="payLinkRemark" placeholder="例如：确认后请尽快支付" maxlength="80" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payLinkDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creatingPayLink" @click="sendPayLink">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, inject, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import chatApi from '@/api/chat'
import userApi from '@/api/user'
import productApi from '@/api/product'
import { uploadMedia } from '@/api/upload'
import { resolveMediaUrl } from '@/utils/media'
import { useInboxBadge } from '@/composables/useInboxBadge'
import { ElMessage } from 'element-plus'

const route = useRoute()
const { refresh: refreshInboxBadge } = useInboxBadge()
const userStore = useUserStore()
const reloadChatThreads = inject('reloadChatThreads', () => {})
const markThreadRead = inject('markThreadRead', () => {})

const loading = ref(false)
const sending = ref(false)
const messages = ref([])
const draft = ref('')
const chatAreaRef = ref(null)
const imageInputRef = ref(null)
const videoInputRef = ref(null)

const partnerId = computed(() => Number(route.params.userId))
const myId = computed(() => userStore.userInfo?.id)
const myName = computed(() => userStore.userInfo?.username || '我')
const myAvatar = computed(() => userStore.userInfo?.avatarUrl || '')

const partner = reactive({
  username: '',
  phone: '',
  avatarUrl: ''
})

const payLinkDialogVisible = ref(false)
const creatingPayLink = ref(false)
const myActiveProducts = ref([])
const selectedProductId = ref(null)
const payLinkRemark = ref('')

function nameFallback(name) {
  return (name || 'U').toString().slice(0, 1)
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', {
    month: 'numeric',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function payLinkInfo(content = '') {
  // 格式：PAY_LINK|orderId|productTitle
  if (!content || typeof content !== 'string') return null
  if (!content.startsWith('PAY_LINK|')) return null
  const parts = content.split('|')
  const orderId = Number(parts[1])
  const title = parts.slice(2).join('|') || `订单#${orderId}`
  if (!orderId) return null
  return { orderId, title, path: `/order/pay/${orderId}` }
}

function mediaInfo(content = '') {
  // 格式：MEDIA|image|url|filename  或 MEDIA|video|url|filename
  if (!content || typeof content !== 'string') return null
  if (!content.startsWith('MEDIA|')) return null
  const parts = content.split('|')
  if (parts.length < 4) return null
  const type = parts[1]
  const url = parts[2]
  if (!['image', 'video'].includes(type) || !url) return null
  return { type, url: resolveMediaUrl(url), name: parts.slice(3).join('|') }
}

async function ensurePartner() {
  if (!partnerId.value) return
  try {
    const info = await userApi.getUserInfoById(partnerId.value)
    partner.username = info?.username || ''
    partner.phone = info?.phone || ''
    partner.avatarUrl = info?.avatarUrl || ''
  } catch (_) {}
}

async function load() {
  if (!partnerId.value) return
  loading.value = true
  try {
    messages.value = (await chatApi.getMessages(partnerId.value)) || []
    try {
      await chatApi.markConversationRead(partnerId.value)
      markThreadRead(partnerId.value)
      await refreshInboxBadge()
    } catch (_) {}
    await nextTick()
    chatAreaRef.value?.scrollTo?.({ top: chatAreaRef.value.scrollHeight, behavior: 'smooth' })
  } finally {
    loading.value = false
  }
}

async function send() {
  const text = draft.value.trim()
  if (!text) return
  sending.value = true
  try {
    await chatApi.sendMessage(partnerId.value, text)
    draft.value = ''
    await load()
    reloadChatThreads()
  } finally {
    sending.value = false
  }
}

function handlePlusCommand(command) {
  if (command === 'image') imageInputRef.value?.click()
  if (command === 'video') videoInputRef.value?.click()
  if (command === 'payLink') openPayLinkDialog()
}

async function sendMediaByFile(file, type) {
  if (!file) return
  try {
    const data = await uploadMedia(file)
    const url = data?.url
    if (!url) throw new Error('上传失败')
    await chatApi.sendMessage(partnerId.value, `MEDIA|${type}|${url}|${file.name || type}`)
    await load()
    reloadChatThreads()
    ElMessage.success(type === 'image' ? '图片发送成功' : '视频发送成功')
  } catch (e) {
    console.error(e)
  }
}

async function onImagePicked(e) {
  const file = e.target?.files?.[0]
  e.target.value = ''
  await sendMediaByFile(file, 'image')
}

async function onVideoPicked(e) {
  const file = e.target?.files?.[0]
  e.target.value = ''
  await sendMediaByFile(file, 'video')
}

async function openPayLinkDialog() {
  payLinkDialogVisible.value = true
  selectedProductId.value = null
  payLinkRemark.value = ''
  try {
    const page = await productApi.getMyProducts({ pageNum: 1, pageSize: 50, status: 1 })
    myActiveProducts.value = page?.records || []
  } catch (_) {
    myActiveProducts.value = []
  }
}

async function sendPayLink() {
  if (!selectedProductId.value) return
  creatingPayLink.value = true
  try {
    const res = await productApi.createOrderBySeller(selectedProductId.value, partnerId.value, payLinkRemark.value)
    const orderId = res?.orderId
    const title = res?.productTitle || `帖子#${selectedProductId.value}`
    await chatApi.sendMessage(partnerId.value, `PAY_LINK|${orderId}|${title}`)
    payLinkDialogVisible.value = false
    await load()
    reloadChatThreads()
  } catch (e) {
    console.error(e)
  } finally {
    creatingPayLink.value = false
  }
}

onMounted(async () => {
  await ensurePartner()
  await load()
})

watch(() => route.params.userId, async () => {
  await ensurePartner()
  await load()
})
</script>

<style scoped lang="scss">
.room-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 400px;
}

.room-head {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 14px 18px;
  border-bottom: 1px solid #ebeef5;
  background: linear-gradient(180deg, #fff 0%, #fafbfc 100%);
}
.head-meta {
  flex: 1;
  min-width: 0;
}
.name {
  font-size: 17px;
  font-weight: 700;
  color: #303133;
}
.sub {
  margin-top: 2px;
  font-size: 12px;
  color: #909399;
}

.chat-area {
  flex: 1;
  overflow: auto;
  padding: 16px 18px 12px;
  background: #f0f2f5;
}

.empty-hint {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding: 48px 16px;
}

.msg-row {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  margin-bottom: 14px;
  max-width: 100%;

  &.mine {
    flex-direction: row;
    justify-content: flex-end;
    .bubble-wrap {
      align-items: flex-end;
    }
    .msg-meta {
      text-align: right;
    }
    .bubble {
      background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
      color: #fff;
      border: none;
    }
  }
}

.side-av {
  flex-shrink: 0;
}

.bubble-wrap {
  display: flex;
  flex-direction: column;
  gap: 4px;
  max-width: min(72%, 420px);
}

.msg-meta {
  font-size: 11px;
  color: #909399;
  line-height: 1.2;
  padding: 0 4px;
}

.bubble {
  padding: 10px 14px;
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}
.pay-msg { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.pay-msg .txt { font-size: 14px; }
.msg-image {
  width: 220px;
  max-width: 100%;
  border-radius: 10px;
  display: block;
}
.msg-video {
  width: 260px;
  max-width: 100%;
  border-radius: 10px;
  display: block;
}

.content {
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 15px;
  line-height: 1.5;
  color: #303133;
}
.msg-row.mine .content {
  color: #fff;
}

.composer {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  padding: 12px 16px 16px;
  border-top: 1px solid #ebeef5;
  background: #fff;
}
.hidden-input { display: none; }
</style>
