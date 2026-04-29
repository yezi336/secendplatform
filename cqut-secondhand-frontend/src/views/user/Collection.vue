<!-- 我的收藏帖子列表 -->
<template>
  <div class="collection-page">
    <h2>我的收藏</h2>
    <el-empty v-if="!loading && list.length === 0" description="暂无收藏" />
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="item">
        <div
          class="cover"
          :style="{ backgroundImage: item.product?.coverImage ? `url(${item.product.coverImage})` : 'linear-gradient(#f0f0f0,#e0e0e0)' }"
          @click="$router.push(`/product/detail/${item.productId}`)"
        />
        <div class="info">
          <div class="title" @click="$router.push(`/product/detail/${item.productId}`)">{{ item.product?.title }}</div>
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

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

onMounted(() => load())

async function load() {
  loading.value = true
  try {
    const res = await productApi.getMyCollections({
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    list.value = res?.records ?? []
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
</script>

<style scoped lang="scss">
.collection-page { padding: 0 8px; }
.list { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; }
.item {
  border: 1px solid #eee; border-radius: 8px; overflow: hidden;
  .cover { height: 140px; background-size: cover; background-position: center; cursor: pointer; }
  .info { padding: 12px; .title { cursor: pointer; margin-bottom: 8px; } .meta { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; } .price { color: #f56c6c; font-weight: bold; } }
}
.pagination { margin-top: 24px; justify-content: flex-end; }
</style>
