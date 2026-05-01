<!-- 我的订单：卡片化展示交易信息（头像/封面/状态/快捷操作） -->
<template>
  <div class="orders-page">
    <div class="head">
      <h2>我的订单</h2>
    </div>

    <div class="filter-row">
      <el-radio-group v-model="role" size="small" class="role-tabs" @change="load">
        <el-radio-button :value="0">全部</el-radio-button>
        <el-radio-button :value="1">我买的</el-radio-button>
        <el-radio-button :value="2">我卖的</el-radio-button>
      </el-radio-group>
      <el-radio-group v-model="status" size="small" class="status-tabs" @change="load">
        <el-radio-button :value="null">全部状态</el-radio-button>
        <el-radio-button :value="0">进行中</el-radio-button>
        <el-radio-button :value="2">已完成</el-radio-button>
        <el-radio-button :value="3">已关闭</el-radio-button>
      </el-radio-group>
    </div>

    <el-empty v-if="!loading && rows.length === 0" description="暂无订单记录" />
    <div v-else class="order-list" v-loading="loading">
      <article v-for="row in rows" :key="row.id" class="order-card">
        <div class="cover" :style="{ backgroundImage: row.coverImage ? `url(${row.coverImage})` : '' }" @click="$router.push(`/product/detail/${row.productId}`)">
          <div v-if="!row.coverImage" class="cover-placeholder">暂无封面</div>
        </div>
        <div class="content">
          <div class="title-row">
            <router-link :to="`/product/detail/${row.productId}`" class="title">
              {{ row.productTitle || `帖子#${row.productId}` }}
            </router-link>
            <el-tag :type="statusTagType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag>
          </div>

          <div class="trade-meta">
            <div class="price">¥ {{ row.price ?? '面议' }}</div>
            <div class="order-no">订单号：{{ row.orderNo }}</div>
          </div>

          <div class="user-row">
            <el-avatar :size="34" :src="row.partnerAvatar">{{ partnerName(row).slice(0, 1) }}</el-avatar>
            <div class="user-info">
              <div class="name">{{ partnerName(row) }}</div>
              <div class="sub">{{ row.buyerId === myId ? '发帖人（卖家）' : '购买方（买家）' }}</div>
            </div>
            <el-button size="small" @click="contactPartner(row)">
              {{ row.buyerId === myId ? '联系卖家' : '联系买家' }}
            </el-button>
          </div>

          <div class="actions">
            <template v-if="row.status === 0">
              <template v-if="row.sellerId === myId">
                <el-button type="primary" size="small" @click="sellerHandle(row, 'sold')">确认已售</el-button>
                <el-button type="warning" size="small" plain @click="sellerHandle(row, 'delist')">下架帖子</el-button>
                <el-button size="small" @click="sellerHandle(row, 'cancel')">关闭意向</el-button>
              </template>
              <template v-else-if="row.buyerId === myId">
                <router-link :to="`/order/pay/${row.id}`"><el-button type="primary" size="small">去支付</el-button></router-link>
                <el-button type="danger" size="small" plain @click="buyerCancel(row)">取消意向</el-button>
              </template>
            </template>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import productApi from '@/api/product'
import userApi from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { resolveMediaUrl } from '@/utils/media'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const rows = ref([])
const role = ref(0)
const status = ref(null)
const userCache = new Map()

const myId = computed(() => userStore.userInfo?.id)

function statusText(s) {
  const m = { 0: '待处理', 1: '已确认', 2: '已完成', 3: '已关闭' }
  return m[s] ?? s
}

async function load() {
  loading.value = true
  try {
    const page = await productApi.getMyOrders({ pageNum: 1, pageSize: 50, role: role.value, status: status.value ?? undefined })
    const records = page?.records || []
    rows.value = await Promise.all(records.map(enrichRow))
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function enrichRow(row) {
  const next = { ...row, coverImage: '', partnerAvatar: '', partnerName: '' }
  try {
    const detail = await productApi.getDetail(row.productId)
    const product = detail?.product || detail
    next.coverImage = resolveMediaUrl(product?.coverImage || '')
    next.productTitle = next.productTitle || product?.title || ''
  } catch (_) {}

  const pid = row.buyerId === myId.value ? row.sellerId : row.buyerId
  if (pid) {
    if (!userCache.has(pid)) {
      userCache.set(pid, userApi.getUserInfoById(pid).catch(() => null))
    }
    const partner = await userCache.get(pid)
    next.partnerAvatar = resolveMediaUrl(partner?.avatarUrl || '')
    next.partnerName = partner?.username || `用户#${pid}`
  }
  return next
}

function statusTagType(s) {
  if (s === 2) return 'success'
  if (s === 3) return 'info'
  return 'warning'
}

function partnerName(row) {
  return row.partnerName || '交易用户'
}

function contactPartner(row) {
  const targetId = row.buyerId === myId.value ? row.sellerId : row.buyerId
  if (!targetId) return
  router.push(`/user/chat/${targetId}`)
}

async function sellerHandle(row, outcome) {
  const tips = {
    sold: '确认买家已购买？帖子将标记为已售。',
    delist: '将下架该帖子并关闭此意向（未标记已售）。',
    cancel: '仅关闭此购买意向，帖子仍保持上架在售。'
  }
  try {
    await ElMessageBox.confirm(tips[outcome] || '确认？', '卖家操作', { type: 'warning' })
    await productApi.sellerHandleOrder(row.id, outcome)
    ElMessage.success('已更新')
    await load()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function buyerCancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该购买意向？', '提示', { type: 'warning' })
    await productApi.updateOrderStatus(row.id, 3)
    ElMessage.success('已取消')
    await load()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => load())
</script>

<style scoped lang="scss">
.orders-page {
  padding: 0 8px 20px;
  max-width: 1100px;
  margin: 0 auto;
}
.head { margin-bottom: 10px; }
.tip {
  color: #666;
  font-size: 14px;
  margin: 8px 0 0;
  line-height: 1.5;
}
.filter-row {
  margin: 14px 0 18px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.order-list {
  display: grid;
  gap: 14px;
}
.order-card {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 14px;
  background: #fff;
  border-radius: 14px;
  border: 1px solid #edf0f3;
  padding: 12px;
  box-shadow: 0 6px 18px rgba(28, 42, 66, 0.06);
}
.cover {
  border-radius: 10px;
  background: #f3f5f8;
  background-size: cover;
  background-position: center;
  min-height: 132px;
  cursor: pointer;
}
.cover-placeholder {
  color: #a0a6b0;
  font-size: 12px;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.title {
  color: #303133;
  font-weight: 600;
  text-decoration: none;
  font-size: 16px;
}
.title:hover {
  text-decoration: underline;
}
.trade-meta {
  margin-top: 8px;
  display: flex;
  align-items: baseline;
  gap: 14px;
}
.price {
  color: #ff5a2f;
  font-size: 22px;
  font-weight: 700;
}
.order-no {
  color: #909399;
  font-size: 13px;
}
.user-row {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-info .name { font-size: 14px; color: #303133; }
.user-info .sub { font-size: 12px; color: #909399; }
.actions {
  margin-top: 12px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
