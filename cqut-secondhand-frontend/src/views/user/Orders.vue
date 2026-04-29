<!-- 我的订单：买家/卖家视角与状态操作 -->
<template>
  <div class="orders-page">
    <h2>我的订单 / 购买意向</h2>
    <p class="tip">支持查看“购买成功/已售出”订单；买家也可通过私信收到的购买链接进入支付页（模拟）。</p>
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

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%; margin-top: 16px">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column label="帖子" min-width="200">
        <template #default="{ row }">
          <router-link v-if="row.productId" :to="`/product/detail/${row.productId}`" class="link">
            {{ row.productTitle || `帖子#${row.productId}` }}
          </router-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="100">
        <template #default="{ row }">¥ {{ row.price }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column label="身份" width="90">
        <template #default="{ row }">
          {{ row.buyerId === myId ? '买家' : row.sellerId === myId ? '卖家' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <template v-if="row.sellerId === myId">
              <el-button type="primary" link size="small" @click="sellerHandle(row, 'sold')">确认已售</el-button>
              <el-button type="warning" link size="small" @click="sellerHandle(row, 'delist')">下架帖子</el-button>
              <el-button link size="small" @click="sellerHandle(row, 'cancel')">关闭意向</el-button>
            </template>
            <template v-else-if="row.buyerId === myId">
              <router-link :to="`/order/pay/${row.id}`">
                <el-button type="primary" link size="small">去支付</el-button>
              </router-link>
              <el-button type="danger" link size="small" @click="buyerCancel(row)">取消意向</el-button>
            </template>
          </template>
          <span v-else class="muted">—</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import productApi from '@/api/product'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const rows = ref([])
const role = ref(0)
const status = ref(null)

const myId = computed(() => userStore.userInfo?.id)

function statusText(s) {
  const m = { 0: '待处理', 1: '已确认', 2: '已完成', 3: '已关闭' }
  return m[s] ?? s
}

async function load() {
  loading.value = true
  try {
    const page = await productApi.getMyOrders({ pageNum: 1, pageSize: 50, role: role.value, status: status.value ?? undefined })
    rows.value = page?.records || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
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
  padding: 0 8px;
  max-width: 1000px;
  margin: 0 auto;
}
.tip {
  color: #666;
  font-size: 14px;
  margin: 12px 0;
  line-height: 1.5;
}
.role-tabs {
  margin-top: 8px;
}
.status-tabs {
  margin-top: 10px;
}
.link {
  color: var(--el-color-primary);
  text-decoration: none;
}
.link:hover {
  text-decoration: underline;
}
.muted {
  color: #bbb;
}
</style>
