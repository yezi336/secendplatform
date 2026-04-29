<!-- 首页：推荐/最新帖子流 -->
<template>
  <div class="feed-page">
    <div class="banner">
      <h1>重庆理工大学二手交易平台</h1>
      <p>发帖出售闲置、发帖求购心仪好物</p>
    </div>

    
    <!-- 弱化筛选：一行轻量标签 -->
    <div class="filter-bar">
      <div class="filter-tabs">
        <button
          v-for="opt in typeOptions"
          :key="opt.value === null ? 'all' : opt.value"
          class="tab"
          :class="{ active: postType === opt.value }"
          @click="switchType(opt.value)"
        >
          {{ opt.label }}
        </button>
      </div>
      <el-select
        v-model="categoryId"
        placeholder="分类"
        clearable
        class="category-select"
        @change="resetAndLoad"
      >
        <el-option label="全部分类" :value="null" />
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <!-- 瀑布流信息流 -->
    <div class="feed-wrap">
      <div v-loading="loading && posts.length === 0" class="waterfall">
        <PostCard
          v-for="p in posts"
          :key="p.id"
          :post="p"
          :collected="collectedIds.has(p.id)"
          :show-collect="!!userStore.userInfo?.id"
          @collect="onCollect"
        />
      </div>
      <div ref="sentinelRef" class="sentinel" />
      <div v-if="loading && posts.length > 0" class="load-more-tip">加载中...</div>
      <div v-else-if="!hasMore && posts.length > 0" class="load-more-tip">没有更多了</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import PostCard from '@/components/post/PostCard.vue'
import productApi from '@/api/product'
import { useUserStore } from '@/stores/user'
import { useInfiniteScroll } from '@/composables/useInfiniteScroll'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const categories = ref([])
const posts = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = 20
const postType = ref(null)
const categoryId = ref(null)
const hasMore = ref(true)
const sentinelRef = ref(null)
const collectedIds = ref(new Set())

const typeOptions = [
  { label: '全部', value: null },
  { label: '出售', value: 1 },
  { label: '求购', value: 2 }
]

onMounted(async () => {
  try {
    categories.value = await productApi.getCategories() || []
  } catch (e) {
    console.error(e)
  }
  if (userStore.isLogin) fetchCollectedIds()
  loadMore(true)
})

async function fetchCollectedIds() {
  try {
    const res = await productApi.getMyCollections({ pageNum: 1, pageSize: 500 })
    const list = res?.records || []
    collectedIds.value = new Set(list.map((i) => i.productId).filter(Boolean))
  } catch (_) {
    collectedIds.value = new Set()
  }
}

function switchType(v) {
  postType.value = v
  resetAndLoad()
}

function resetAndLoad() {
  pageNum.value = 1
  posts.value = []
  hasMore.value = true
  loadMore(true)
}

async function loadMore(reset = false) {
  if (loading.value) return
  if (!reset && !hasMore.value) return
  if (reset) {
    pageNum.value = 1
    posts.value = []
    hasMore.value = true
  }
  loading.value = true
  try {
    const res = await productApi.getList({
      pageNum: pageNum.value,
      pageSize,
      type: postType.value ?? undefined,
      categoryId: categoryId.value ?? undefined,
      status: 1
    })
    const list = res?.records || []
    total.value = res?.total ?? 0
    if (reset) posts.value = list
    else posts.value = [...posts.value, ...list]
    hasMore.value = posts.value.length < total.value
    pageNum.value += 1
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function onCollect(postId) {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  const set = new Set(collectedIds.value)
  if (set.has(postId)) {
    productApi.uncollect(postId).then(() => {
      set.delete(postId)
      collectedIds.value = set
      ElMessage.success('已取消收藏')
    }).catch(() => {})
  } else {
    productApi.collect(postId).then(() => {
      set.add(postId)
      collectedIds.value = set
      ElMessage.success('已收藏')
    }).catch(() => {})
  }
}

useInfiniteScroll(sentinelRef, () => loadMore(), loading, hasMore)
</script>

<style scoped lang="scss">
.feed-page { max-width: 1200px; margin: 0 auto; padding-bottom: 40px; }

.banner {
  text-align: center;
  padding: 32px 24px 24px;
  h1 { font-size: 24px; color: #1a1a1a; margin-bottom: 6px; font-weight: 700; }
  p { color: #666; font-size: 14px; margin-bottom: 20px; }
  .banner-actions { display: flex; justify-content: center; gap: 12px; flex-wrap: wrap; }
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0 20px;
  flex-wrap: wrap;
}

.quick-entry {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin: 4px 0 22px;
  @media (max-width: 900px) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  @media (max-width: 520px) {
    grid-template-columns: 1fr;
  }
}

.entry-card {
  border: 1px solid #e8ecf3;
  background: #fff;
  border-radius: 10px;
  padding: 14px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  h3 { margin: 0 0 6px; font-size: 16px; color: #1e3c72; }
  p { margin: 0; font-size: 13px; color: #666; }
}

.entry-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(30, 60, 114, 0.1);
  border-color: #cfd8e8;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  .tab {
    padding: 8px 16px;
    border: none;
    border-radius: 20px;
    background: #f5f5f5;
    color: #666;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
  }
  .tab:hover { background: #eee; color: #333; }
  .tab.active { background: #1e3c72; color: #fff; }
}

.category-select { width: 140px; }

.feed-wrap { min-height: 300px; }

.waterfall {
  column-count: 3;
  column-gap: 16px;
  @media (max-width: 900px) { column-count: 2; }
  @media (max-width: 520px) { column-count: 1; }
}

.sentinel { height: 1px; margin-top: 20px; pointer-events: none; }

.load-more-tip {
  text-align: center;
  padding: 24px;
  color: #999;
  font-size: 14px;
}
</style>
