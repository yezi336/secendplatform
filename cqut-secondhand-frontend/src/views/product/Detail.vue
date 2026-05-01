<!-- 帖子详情：图片、卖家、收藏、下单、公开留言树 -->
<template>
  <div class="detail" v-loading="loading">
    <template v-if="product">
      <el-row :gutter="24">
        <el-col :span="10">
          <el-carousel
            v-if="imageUrls.length"
            class="image-carousel"
            indicator-position="outside"
            :height="320"
          >
            <el-carousel-item v-for="(src, idx) in imageUrls" :key="src + idx">
              <el-image :src="src" fit="cover" style="width: 100%; height: 320px" />
            </el-carousel-item>
          </el-carousel>
          <div
            v-else
            class="cover"
            :style="{ backgroundImage: product.coverImage ? `url(${product.coverImage})` : 'linear-gradient(#f0f0f0,#e0e0e0)' }"
          />
        </el-col>
        <el-col :span="14">
          <el-tag :type="product.type === 1 ? 'success' : 'warning'" class="type-tag">
            {{ product.type === 1 ? '出售' : '求购' }}
          </el-tag>
          <h1>{{ product.title }}</h1>
          <div v-if="!isOwner && product.userId" class="seller-bar">
            <el-avatar
              :size="44"
              :src="resolveMediaUrl(seller?.avatarUrl)"
              class="seller-av"
              @click="openAuthor(product.userId)"
            >
              {{ sellerNameFallback }}
            </el-avatar>
            <div class="seller-info">
              <div class="seller-label">发帖人</div>
              <div class="seller-name">{{ seller?.username || '用户' }}</div>
            </div>
            <el-button type="primary" size="small" round @click="goChatSeller">私信</el-button>
          </div>
          <div class="meta">
            <template v-if="product.type === 1">
              <span class="price">¥ {{ product.price }}</span>
              <span v-if="product.originalPrice" class="original">原价 ¥{{ product.originalPrice }}</span>
            </template>
            <template v-else>
              <span v-if="product.price != null" class="price">期望 ¥{{ product.price }}</span>
              <span v-else class="price text-muted">面议</span>
            </template>
            <el-tag :type="productStatusTagType(product)" size="small">
              {{ productStatusLabel(product) }}
            </el-tag>
            <span>浏览 {{ product.viewCount || 0 }}</span>
          </div>
          <div v-if="product.itemLocation" class="location-line">
            交易位置：{{ product.itemLocation }}
          </div>
          <p class="desc">{{ product.description || '暂无描述' }}</p>
          <div class="actions">
            <template v-if="product.status === 1 && !isOwner">
              <el-button v-if="product.type === 1" type="primary" @click="handleBuy">联系卖家</el-button>
              <el-button v-else type="primary" @click="scrollToMessage">我有意向</el-button>
            </template>
            <template v-if="product.status === 1 && isOwner">
              <el-button type="primary" @click="$router.push(`/product/edit/${product.id}`)">编辑帖子</el-button>
            </template>
            <el-button :type="collected ? 'warning' : 'default'" @click="toggleCollect">
              {{ collected ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="danger" plain @click="openReportDialog">举报</el-button>
          </div>
        </el-col>
      </el-row>
      <el-divider />
      <div class="message-section" ref="messageSectionRef">
        <div class="msg-head">
          <h3>留言互动</h3>
          <span>公开交流，帮助双方快速达成交易</span>
        </div>
        <div class="root-reply-box">
          <el-input v-model="messageContent" type="textarea" :rows="2" placeholder="写下你的留言..." />
          <div class="root-actions">
            <el-button type="primary" @click="submitMessage">发表留言</el-button>
          </div>
        </div>

        <div class="thread-list">
          <div v-for="node in messageTree" :key="node.id" class="thread">
            <MessageThreadNode :node="node" :depth="0" />
          </div>
        </div>
      </div>
    </template>

    <el-dialog v-model="authorDialogVisible" width="400px" class="author-dialog" destroy-on-close>
      <template #header>
        <span class="dlg-title">用户资料</span>
      </template>
      <div class="author-card">
        <el-avatar :size="72" :src="resolveMediaUrl(authorDialogData.avatarUrl)">
          {{ authorNameLetter }}
        </el-avatar>
        <div class="author-name-lg">{{ authorDialogData.username || '-' }}</div>
        <div class="author-phone">
          <span class="ph-label">手机</span>
          <span class="ph-val">{{ maskPhone(authorDialogData.phone) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="authorDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="goChatFromDialog">发私信</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportDialogVisible" title="举报帖子" width="460px" destroy-on-close>
      <el-form label-width="86px">
        <el-form-item label="举报理由">
          <el-select v-model="reportReason" placeholder="请选择举报理由" style="width: 100%">
            <el-option label="虚假信息" value="虚假信息" />
            <el-option label="违禁/违法内容" value="违禁/违法内容" />
            <el-option label="辱骂/骚扰" value="辱骂/骚扰" />
            <el-option label="重复灌水" value="重复灌水" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="reportDetail"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="可选，填写更详细的举报说明..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="reportSubmitting" @click="submitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, watch, provide } from 'vue'
import MessageThreadNode from './MessageThreadNode.vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import productApi from '@/api/product'
import reportApi from '@/api/report'
import { useUserStore } from '@/stores/user'
import userApi from '@/api/user'
import { resolveMediaUrl } from '@/utils/media'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const product = ref(null)
/** 详情接口返回的卖家摘要 */
const seller = ref(null)
const messages = ref([])
const collected = ref(false)
const messageContent = ref('')
const messageSectionRef = ref(null)

const replySubmitting = ref(false)
const replyingMessageId = ref(null)
const replyDraft = ref('')
const reportDialogVisible = ref(false)
const reportSubmitting = ref(false)
const reportReason = ref('')
const reportDetail = ref('')

// author cache: { [userId]: { avatarUrl, username, phone, nameFallback } }
const authorCache = reactive({})

const isOwner = computed(() => {
  return userStore.userInfo?.id && product.value?.userId === userStore.userInfo.id
})

const sellerNameFallback = computed(() =>
  (seller.value?.username || 'U').toString().slice(0, 1)
)

const authorNameLetter = computed(() =>
  (authorDialogData.username || 'U').toString().slice(0, 1)
)

function maskPhone(phone) {
  if (!phone || String(phone).length < 7) return phone || '-'
  const s = String(phone)
  return `${s.slice(0, 3)}****${s.slice(-4)}`
}

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  return d.toLocaleString('zh-CN')
}

/** status: 0 下架 1 在售/有效 2 已售/已解决 */
function productStatusLabel(p) {
  if (!p) return ''
  const s = p.status
  if (s === 0) return '已下架'
  if (s === 1) return p.type === 1 ? '在售' : '有效'
  return p.type === 1 ? '已售' : '已解决'
}

function productStatusTagType(p) {
  if (!p) return 'info'
  if (p.status === 1) return 'success'
  if (p.status === 0) return 'info'
  return 'warning'
}

const imageUrls = computed(() => {
  if (!product.value) return []
  const urls = []
  if (product.value.coverImage) urls.push(product.value.coverImage)
  if (product.value.images) {
    product.value.images
      .split(',')
      .map(s => s.trim())
      .filter(Boolean)
      .forEach(u => urls.push(u))
  }
  // 去重（按字符串）
  return Array.from(new Set(urls))
})

const messageById = computed(() => {
  const map = {}
  for (const m of messages.value || []) map[m.id] = m
  return map
})

/** 按 parentMessageId 组装的树，支持无限层级回复 */
const messageTree = computed(() => {
  const list = messages.value || []
  const byParent = new Map()
  for (const m of list) {
    const pid = m.parentMessageId ?? null
    if (!byParent.has(pid)) byParent.set(pid, [])
    byParent.get(pid).push(m)
  }
  for (const arr of byParent.values()) {
    arr.sort((a, b) => new Date(b.createTime).getTime() - new Date(a.createTime).getTime())
  }
  function walk(pid) {
    return (byParent.get(pid) || []).map(m => ({
      ...m,
      children: walk(m.id)
    }))
  }
  return walk(null)
})

function getReplyTargetLabel(msg) {
  if (!msg?.parentMessageId) return ''
  const p = messageById.value[msg.parentMessageId]
  if (!p) return '某用户'
  return getAuthor(p.userId).username
}

const myUserId = computed(() => userStore.userInfo?.id)

async function deleteOwnMessage(messageId) {
  try {
    await productApi.deleteMessage(messageId)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    console.error(e)
  }
}

provide('threadCtx', {
  replyDraft,
  replyingMessageId,
  replySubmitting,
  openReply,
  cancelReply,
  submitReply,
  getAuthor,
  formatTime,
  openAuthor,
  getReplyTargetLabel,
  myUserId,
  deleteOwnMessage
})

function getAuthor(userId) {
  const cached = authorCache[userId]
  if (cached) return cached
  return { username: `用户#${userId}`, avatarUrl: '', phone: '', nameFallback: 'U' }
}

async function ensureAuthor(userId) {
  if (!userId) return
  if (authorCache[userId]) return
  try {
    const info = await userApi.getUserInfoById(userId)
    authorCache[userId] = {
      username: info?.username || `用户#${userId}`,
      avatarUrl: info?.avatarUrl || '',
      phone: info?.phone || '',
      nameFallback: (info?.username || 'U').toString().slice(0, 1)
    }
  } catch (_) {
    authorCache[userId] = { username: `用户#${userId}`, avatarUrl: '', phone: '', nameFallback: 'U' }
  }
}

const authorDialogVisible = ref(false)
const authorDialogUserId = ref(null)
const authorDialogData = reactive({ username: '', phone: '', avatarUrl: '' })

async function openAuthor(userId) {
  authorDialogUserId.value = userId
  authorDialogVisible.value = true
  await ensureAuthor(userId)
  const cached = authorCache[userId]
  authorDialogData.username = cached?.username || ''
  authorDialogData.phone = cached?.phone || ''
  authorDialogData.avatarUrl = cached?.avatarUrl || ''
}

function goChatSeller() {
  if (!product.value?.userId) return
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push(`/user/chat/${product.value.userId}`)
}

function goChatFromDialog() {
  if (!authorDialogUserId.value) return
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  authorDialogVisible.value = false
  router.push(`/user/chat/${authorDialogUserId.value}`)
}

function cancelReply() {
  replyingMessageId.value = null
  replyDraft.value = ''
}

function openReply(messageId) {
  if (!messageId) return
  if (replyingMessageId.value === messageId) {
    cancelReply()
    return
  }
  replyingMessageId.value = messageId
  replyDraft.value = ''
}

async function load() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const detail = await productApi.getDetail(id)
    product.value = detail.product
    seller.value = detail.seller || null

    if (product.value?.userId && seller.value) {
      authorCache[product.value.userId] = {
        username: seller.value.username,
        avatarUrl: seller.value.avatarUrl || '',
        phone: '',
        nameFallback: (seller.value.username || 'U').toString().slice(0, 1)
      }
    }

    messages.value = await productApi.getMessages(id) || []

    const uids = Array.from(new Set((messages.value || []).map(m => m.userId).filter(Boolean)))
    if (product.value?.userId) uids.push(product.value.userId)
    await Promise.all(uids.map(uid => ensureAuthor(uid)))
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function checkCollected() {
  if (!userStore.isLogin || !product.value?.id) {
    collected.value = false
    return
  }
  try {
    collected.value = await productApi.checkCollect(product.value.id)
  } catch (_) {
    collected.value = false
  }
}

onMounted(async () => {
  await load()
  await checkCollected()
})
watch(
  () => route.params.id,
  async () => {
    await load()
    await checkCollected()
  }
)

async function toggleCollect() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (collected.value) {
      await productApi.uncollect(product.value.id)
      ElMessage.success('已取消收藏')
      collected.value = false
    } else {
      await productApi.collect(product.value.id)
      ElMessage.success('收藏成功')
      collected.value = true
    }
  } catch (e) {
    console.error(e)
  }
}

async function submitMessage() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!messageContent.value?.trim()) {
    ElMessage.warning('请输入留言内容')
    return
  }
  try {
    await productApi.addMessage(product.value.id, messageContent.value.trim())
    ElMessage.success('留言成功')
    messageContent.value = ''
    messages.value = await productApi.getMessages(product.value.id) || []
  } catch (e) {
    console.error(e)
  }
}

async function submitReply(messageId) {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!replyDraft.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replySubmitting.value = true
  try {
    await productApi.addMessage(product.value.id, replyDraft.value.trim(), messageId)
    ElMessage.success('回复成功')
    cancelReply()
    await load()
  } catch (e) {
    console.error(e)
  } finally {
    replySubmitting.value = false
  }
}

async function handleBuy() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!product.value?.userId) return
  try {
    await productApi.createOrder(product.value.id, '私信沟通交易')
    ElMessage.success('已发起购买意向，请与卖家私信沟通；卖家可在「我的订单」中确认成交或下架帖子')
    router.push(`/user/chat/${product.value.userId}`)
  } catch (e) {
    const msg = e?.message || ''
    if (String(msg).includes('发起过') || String(msg).includes('意向')) {
      ElMessage.info('您已有进行中的购买意向，已为您打开私信')
      router.push(`/user/chat/${product.value.userId}`)
    }
  }
}

function scrollToMessage() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  messageSectionRef.value?.scrollIntoView?.({ behavior: 'smooth' })
  ElMessage.info('可在下方留言说明您有的物品或联系方式')
}

function openReportDialog() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (isOwner.value) {
    ElMessage.warning('不能举报自己的帖子')
    return
  }
  reportReason.value = ''
  reportDetail.value = ''
  reportDialogVisible.value = true
}

async function submitReport() {
  if (!reportReason.value) {
    ElMessage.warning('请选择举报理由')
    return
  }
  reportSubmitting.value = true
  try {
    await reportApi.submit(product.value.id, reportReason.value, reportDetail.value)
    ElMessage.success('举报已提交')
    reportDialogVisible.value = false
  } catch (e) {
    console.error(e)
  } finally {
    reportSubmitting.value = false
  }
}
</script>

<style scoped lang="scss">
.detail { max-width: 900px; margin: 0 auto; padding: 16px 0; }
.type-tag { margin-bottom: 8px; }
.cover { height: 320px; border-radius: 8px; background-size: cover; background-position: center; }
.image-carousel { border-radius: 8px; overflow: hidden; }
.meta { display: flex; align-items: center; gap: 16px; margin: 16px 0; flex-wrap: wrap; }
.location-line { color: #606266; font-size: 14px; margin: -6px 0 10px; }
.price { font-size: 24px; color: #f56c6c; font-weight: bold; }
.text-muted { color: #999; }
.original { color: #999; text-decoration: line-through; }
.desc { color: #666; line-height: 1.6; margin: 16px 0; }
.actions { margin-top: 24px; }
.message-section {
  margin-top: 24px;
  border: 1px solid #edf0f4;
  border-radius: 14px;
  padding: 14px;
  background: #fff;
}
.msg-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.msg-head span { color: #909399; font-size: 12px; }
.root-reply-box {
  margin-bottom: 14px;
  background: #f8fafc;
  border-radius: 10px;
  padding: 10px;
}
.root-actions { margin-top: 8px; text-align: right; }
.thread-list { display: grid; gap: 12px; }
.thread { border: 1px solid #eceff3; border-radius: 10px; padding: 12px; background: #fff; }

.seller-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 12px 0 16px;
  padding: 12px 14px;
  background: linear-gradient(135deg, #f8fafc 0%, #f0f4f8 100%);
  border-radius: 12px;
  border: 1px solid #e8ecf0;
}
.seller-av { cursor: pointer; flex-shrink: 0; }
.seller-info { flex: 1; min-width: 0; }
.seller-label { font-size: 12px; color: #909399; margin-bottom: 2px; }
.seller-name { font-size: 15px; font-weight: 600; color: #303133; }

.author-dialog :deep(.el-dialog__body) {
  padding-top: 8px;
}
.author-card {
  text-align: center;
  padding: 8px 0 16px;
}
.author-name-lg {
  margin-top: 12px;
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}
.author-phone {
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}
.ph-label { color: #909399; margin-right: 8px; }
.dlg-title { font-weight: 600; font-size: 16px; }
</style>
