<!-- 帖子列表：筛选、分页或无限滚动 -->
<template>
  <div class="feed-list-page">
    <div class="page-header">
      <h2>帖子</h2>
      <div class="filter-bar">
        <div class="filter-tabs">
          <button
            v-for="opt in typeOptions"
            :key="opt.value === null ? 'all' : opt.value"
            class="tab"
            :class="{ active: query.type === opt.value }"
            @click="setType(opt.value)"
          >
            {{ opt.label }}
          </button>
        </div>
        <el-select
          v-model="query.categoryId"
          placeholder="分类"
          clearable
          class="category-select"
          @change="resetAndLoad"
        >
          <el-option label="全部分类" :value="null" />
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-input
          v-model="query.keyword"
          placeholder="搜索"
          clearable
          class="search-input"
          @keyup.enter="resetAndLoad"
        >
          <template #prefix>
            <span class="search-icon">🔍</span>
          </template>
        </el-input>
      </div>
    </div>

    <div class="feed-wrap">
      <div v-loading="loading && list.length === 0" class="waterfall">
        <PostCard
          v-for="p in list"
          :key="p.id"
          :post="p"
          :collected="collectedIds.has(p.id)"
          :show-collect="!!userStore.userInfo?.id"
          @collect="onCollect"
        />
      </div>
      <div ref="sentinelRef" class="sentinel" />
      <div v-if="loading && list.length > 0" class="load-more-tip">加载中...</div>
      <div v-else-if="!hasMore && list.length > 0" class="load-more-tip">没有更多了</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import PostCard from '@/components/post/PostCard.vue'
import productApi from '@/api/product'
import { useUserStore } from '@/stores/user'
import { useInfiniteScroll } from '@/composables/useInfiniteScroll'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const categories = ref([])
const list = ref([])
const loading = ref(false)
const total = ref(0)
const hasMore = ref(true)
const sentinelRef = ref(null)
const collectedIds = ref(new Set())
const ready = ref(false)

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  type: null,
  categoryId: null,
  keyword: '',
  status: 1
})

const typeOptions = [
  { label: '全部', value: null },
  { label: '出售', value: 1 },
  { label: '求购', value: 2 }
]

watch(() => route.query.categoryId, (id) => {
  if (id != null) query.categoryId = Number(id)
}, { immediate: true })
watch(() => route.query.type, (t) => {
  if (t != null) query.type = Number(t)
}, { immediate: true })
watch(() => route.query.keyword, (kw) => {
  query.keyword = typeof kw === 'string' ? kw : ''
  if (ready.value) resetAndLoad()
}, { immediate: true })

onMounted(async () => {
  try {
    categories.value = await productApi.getCategories() || []
  } catch (e) {
    console.error(e)
  }
  if (route.query.categoryId != null) query.categoryId = Number(route.query.categoryId)
  if (route.query.type != null) query.type = Number(route.query.type)
  if (typeof route.query.keyword === 'string') query.keyword = route.query.keyword
  if (userStore.isLogin) fetchCollectedIds()
  ready.value = true
  loadMore(true)
})

async function fetchCollectedIds() {
  try {
    const res = await productApi.getMyCollections({ pageNum: 1, pageSize: 500 })
    const arr = res?.records || []
    collectedIds.value = new Set(arr.map((i) => i.productId).filter(Boolean))
  } catch (_) {
    collectedIds.value = new Set()
  }
}

function setType(v) {
  query.type = v
  resetAndLoad()
}

function resetAndLoad() {
  query.pageNum = 1
  list.value = []
  hasMore.value = true
  loadMore(true)
}

async function loadMore(reset = false) {
  if (loading.value) return
  if (!reset && !hasMore.value) return
  if (reset) {
    query.pageNum = 1
    list.value = []
    hasMore.value = true
  }
  loading.value = true
  try {
    const res = await productApi.getList({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      type: query.type ?? undefined,
      categoryId: query.categoryId ?? undefined,
      keyword: query.keyword || undefined,
      status: query.status
    })
    const records = res?.records || []
    total.value = res?.total ?? 0
    if (reset) list.value = records
    else list.value = [...list.value, ...records]
    hasMore.value = list.value.length < total.value
    query.pageNum += 1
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
.feed-list-page { padding: 0 8px 40px; }

.page-header {
  margin-bottom: 20px;
  h2 { font-size: 20px; color: #1a1a1a; margin-bottom: 14px; font-weight: 600; }
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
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

.category-select { width: 130px; }
.search-input { width: 160px; }
.search-icon { font-size: 14px; opacity: 0.7; }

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
