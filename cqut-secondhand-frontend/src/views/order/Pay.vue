<template>
  <div class="pay-page" v-loading="loading">
    <div class="pay-panel" v-if="order">
      <div class="left">
        <h2>确认订单并支付</h2>
        <p class="sub">模拟支付场景：确认后将自动更新订单状态，并将帖子标记为已售。</p>
        <el-card class="order-card" shadow="never">
          <div class="line"><span>订单号</span><strong>{{ order.orderNo }}</strong></div>
          <div class="line"><span>帖子名称</span><strong>{{ order.productTitle || `帖子#${order.productId}` }}</strong></div>
          <div class="line"><span>创建时间</span><strong>{{ order.createTime || '-' }}</strong></div>
          <div class="line"><span>交易状态</span><el-tag :type="order.status === 2 ? 'success' : order.status === 3 ? 'info' : 'warning'">{{ statusText(order.status) }}</el-tag></div>
        </el-card>
      </div>
      <div class="right">
        <el-card class="pay-card">
          <div class="price-line">应付金额</div>
          <div class="amount">¥ {{ order.price ?? '0.00' }}</div>
          <div class="pay-method">支付方式：校园钱包（模拟）</div>
          <el-button
            type="primary"
            size="large"
            :loading="paying"
            :disabled="order.status === 2 || order.status === 3"
            @click="pay"
          >
            {{ order.status === 2 ? '已支付完成' : order.status === 3 ? '订单已关闭' : '确认支付' }}
          </el-button>
          <router-link :to="`/product/detail/${order.productId}`" class="go-detail">查看帖子详情</router-link>
        </el-card>
      </div>
    </div>
    <el-empty v-else description="订单不存在或无权限查看" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import productApi from '@/api/product'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const paying = ref(false)
const order = ref(null)

function statusText(s) {
  const m = { 0: '待支付', 1: '已确认', 2: '已完成', 3: '已关闭' }
  return m[s] ?? s
}

async function load() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    order.value = await productApi.getOrderDetail(id)
  } catch (e) {
    order.value = null
  } finally {
    loading.value = false
  }
}

async function pay() {
  if (!order.value?.id) return
  paying.value = true
  try {
    await productApi.payOrder(order.value.id)
    ElMessage.success('支付成功（模拟），帖子已标记为已售')
    await load()
    // 支付后跳转到订单页更符合用户习惯
    router.push('/user/orders')
  } catch (e) {
    console.error(e)
  } finally {
    paying.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pay-page { max-width: 1080px; margin: 0 auto; padding: 0 8px; }
.pay-panel {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 18px;
  background: #fff;
  border-radius: 16px;
  border: 1px solid #edf0f3;
  padding: 18px;
}
.sub { color: #909399; margin-top: 6px; margin-bottom: 14px; }
.order-card { border: 1px solid #f0f2f5; }
.line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f2f5;
}
.line:last-child { border-bottom: none; }
.line span { color: #909399; }
.line strong { color: #303133; font-weight: 600; }
.pay-card {
  border-radius: 12px;
  background: linear-gradient(180deg, #fff 0%, #fff9f2 100%);
  border: 1px solid #ffe0c2;
  text-align: center;
}
.price-line { color: #909399; margin-top: 6px; }
.amount { font-size: 36px; color: #ff5a2f; font-weight: 700; margin: 8px 0 12px; }
.pay-method { color: #606266; margin-bottom: 14px; }
.go-detail {
  display: block;
  margin-top: 12px;
  color: #ff7a18;
  text-decoration: none;
}
@media (max-width: 900px) {
  .pay-panel { grid-template-columns: 1fr; }
}
</style>

