<template>
  <div class="pay-page" v-loading="loading">
    <el-card>
      <template #header>
        <div class="head">
          <strong>确认购买与支付（模拟）</strong>
          <el-tag v-if="order" :type="order.status === 2 ? 'success' : 'warning'">
            {{ statusText(order.status) }}
          </el-tag>
        </div>
      </template>

      <div v-if="order">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="金额">¥ {{ order.price }}</el-descriptions-item>
          <el-descriptions-item label="帖子">{{ order.productTitle || `帖子#${order.productId}` }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ order.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="actions">
          <router-link :to="`/product/detail/${order.productId}`">查看帖子详情</router-link>
          <el-button
            type="primary"
            :loading="paying"
            :disabled="order.status === 2 || order.status === 3"
            @click="pay"
          >
            {{ order.status === 2 ? '已支付' : order.status === 3 ? '订单已关闭' : '立即支付（模拟）' }}
          </el-button>
        </div>
      </div>

      <el-empty v-else description="订单不存在或无权限查看" />
    </el-card>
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
.pay-page { max-width: 860px; margin: 0 auto; padding: 0 8px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.actions { margin-top: 16px; display: flex; justify-content: space-between; align-items: center; }
</style>

