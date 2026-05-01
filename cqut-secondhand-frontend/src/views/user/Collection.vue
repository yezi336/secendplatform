<!-- 我的收藏帖子列表 -->
<template>
  <div class="collection-page">
    <div class="page-head">
      <h2>我的收藏</h2>
      <p>展示封面、发帖人、价格与快捷联系入口。</p>
    </div>
    <el-empty v-if="!loading && list.length === 0" description="暂无收藏" />
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="item">
        <div
          class="cover"
          :style="{ backgroundImage: item.product?.coverImage ? `url(${resolveMediaUrl(item.product.coverImage)})` : 'linear-gradient(#f0f0f0,#e0e0e0)' }"
          @click="$router.push(`/product/detail/${item.productId}`)"
        />
        <div class="info">
          <div class="title" @click="$router.push(`/product/detail/${item.productId}`)">{{ item.product?.title }}</div>
          <div class="author-row" v-if="item.sellerId">
            <el-avatar :size="26" :src="item.sellerAvatar">{{ (item.sellerName || 'U').slice(0, 1) }}</el-avatar>
            <span class="seller-name">{{ item.sellerName || `用户#${item.sellerId}` }}</span>
            <el-button type="primary" link size="small" @click="$router.push(`/user/chat/${item.sellerId}`)">联系卖家</el-button>
          </div>
          <div class="meta">
            <el-tag v-if="item.product?.type" :type="item.product.type === 1 ? 'success' : 'warning'" size="small">
              {{ item.product.type === 1 ? '出售' : '求购' }}
            </el-tag>
            <span class="price">{{ item.product?.price != null ? `¥ ${item.product.price}` : '面议' }}</span>
          </div>
          <el-button type="danger" link @click="remove(item.productId)">取消收藏</el-button>
        </div>
      </div>
    </div>
    <el-pagination
      v-if="total > query.pageSize"
      v-model:current-page="query.pageNum"
      :page-size="query.pageSize"
      :total="total"
      layout="total, prev, pager, next"
      class="pagination"
      @current-change="load"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import productApi from '@/api/product'
import userApi from '@/api/user'
import { resolveMediaUrl } from '@/utils/media'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const userCache = new Map()

onMounted(() => load())

async function load() {
  loading.value = true
  try {
    const res = await productApi.getMyCollections({
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    const records = res?.records ?? []
    list.value = await Promise.all(records.map(enrichSeller))
    total.value = res?.total ?? 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function remove(productId) {
  try {
    await productApi.uncollect(productId)
    list.value = list.value.filter(i => i.productId !== productId)
    total.value = Math.max(0, total.value - 1)
  } catch (e) {
    console.error(e)
  }
}

async function enrichSeller(item) {
  const next = { ...item, sellerName: '', sellerAvatar: '', sellerId: item.product?.userId }
  if (!next.sellerId) return next
  if (!userCache.has(next.sellerId)) {
    userCache.set(next.sellerId, userApi.getUserInfoById(next.sellerId).catch(() => null))
  }
  const user = await userCache.get(next.sellerId)
  next.sellerName = user?.username || ''
  next.sellerAvatar = resolveMediaUrl(user?.avatarUrl || '')
  return next
}
</script>

<style scoped lang="scss">
.collection-page { padding: 0 8px; max-width: 1060px; margin: 0 auto; }
.page-head p { color: #8b909a; margin: 6px 0 0; font-size: 13px; }
.list { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; }
.item {
  border: 1px solid #edf0f3; border-radius: 10px; overflow: hidden; background: #fff;
  .cover { height: 140px; background-size: cover; background-position: center; cursor: pointer; }
  .info { padding: 12px; .title { cursor: pointer; margin-bottom: 8px; } .meta { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; } .price { color: #f56c6c; font-weight: bold; } }
}
.author-row { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; color: #606266; }
.seller-name { flex: 1; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-size: 13px; }
.pagination { margin-top: 24px; justify-content: flex-end; }
</style>
