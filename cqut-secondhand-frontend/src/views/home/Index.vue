<!-- 首页：推荐/最新帖子流 -->
<template>
  <div class="feed-page">
    <section class="hero">
      <div class="left-panel">
        <h1>校园闲置，轻松淘到好物</h1>
        <p>图书数码、代步工具、宿舍家电，一站式浏览与沟通交易。</p>
        <div class="hero-actions">
          <router-link to="/product/list">
            <el-button type="primary" round>立即逛逛</el-button>
          </router-link>
          <router-link to="/product/publish">
            <el-button round>发布闲置</el-button>
          </router-link>
        </div>
      </div>
      <div class="hero-carousel">
        <el-carousel height="220px" indicator-position="outside">
          <el-carousel-item v-for="item in bannerItems" :key="item.title">
            <div class="banner-card" :style="{ background: item.bg }">
              <h3>{{ item.title }}</h3>
              <p>{{ item.desc }}</p>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </section>

    <section class="categories">
      <div class="sec-head">
        <h2>热门分类</h2>
        <router-link to="/product/list" class="more-link">查看全部分类</router-link>
      </div>
      <div class="category-grid">
        <router-link
          v-for="c in categories.slice(0, 10)"
          :key="c.id"
          :to="{ path: '/product/list', query: { categoryId: c.id } }"
          class="cate-item"
        >
          <span class="emoji">{{ categoryEmoji(c.name) }}</span>
          <span>{{ c.name }}</span>
        </router-link>
      </div>
    </section>

    <section class="recommend">
      <div class="sec-head">
        <h2>精选推荐</h2>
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
      </div>
      <div class="quick-cards">
        <router-link
          v-for="entry in quickEntries"
          :key="entry.title"
          :to="entry.to"
          class="quick-card"
        >
          <h3>{{ entry.title }}</h3>
          <p>{{ entry.desc }}</p>
        </router-link>
      </div>
    </section>

    <section class="feed-wrap">
      <div class="waterfall" v-loading="loading && posts.length === 0">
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
    </section>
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

const bannerItems = [
  { title: '开学季好物专场', desc: '教材、学习工具、宿舍用品快速交易', bg: 'linear-gradient(135deg,#ff8a65,#ffb74d)' },
  { title: '数码优选', desc: '耳机、键盘、平板等热门数码好价转让', bg: 'linear-gradient(135deg,#36cfc9,#40a9ff)' },
  { title: '骑行代步专区', desc: '自行车、电动车相关装备一键直达', bg: 'linear-gradient(135deg,#73d13d,#95de64)' }
]

const quickEntries = [
  { title: '学生教材', desc: '考研/专业课教材专区', to: { path: '/product/list', query: { keyword: '教材' } } },
  { title: '宿舍家电', desc: '小风扇、台灯、电煮锅', to: { path: '/product/list', query: { keyword: '家电' } } },
  { title: '电脑数码', desc: '键鼠、显示器、耳机', to: { path: '/product/list', query: { keyword: '数码' } } },
  { title: '运动户外', desc: '球拍、跑鞋、骑行装备', to: { path: '/product/list', query: { keyword: '运动' } } }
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

function categoryEmoji(name = '') {
  if (name.includes('数码') || name.includes('电脑')) return '💻'
  if (name.includes('书') || name.includes('教材')) return '📚'
  if (name.includes('电器') || name.includes('家电')) return '🔌'
  if (name.includes('运动')) return '🏀'
  if (name.includes('服饰')) return '👕'
  if (name.includes('出行') || name.includes('单车')) return '🚲'
  return '🛍️'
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
.feed-page { max-width: 1320px; margin: 0 auto; padding-bottom: 36px; }
.hero {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 14px;
  margin-bottom: 18px;
}
.left-panel {
  border-radius: 16px;
  padding: 28px;
  background: linear-gradient(135deg, #fff4ea, #ffe7d1);
  border: 1px solid #ffe0c8;
  h1 { margin: 0; font-size: 30px; color: #2c2f36; }
  p { margin: 10px 0 18px; color: #6b7280; }
}
.hero-actions { display: flex; gap: 10px; }
.hero-carousel { border-radius: 16px; overflow: hidden; }
.banner-card {
  height: 220px;
  color: #fff;
  padding: 28px;
  h3 { font-size: 26px; margin: 0 0 10px; }
  p { margin: 0; opacity: 0.92; }
}
.categories, .recommend {
  border-radius: 16px;
  background: #fff;
  border: 1px solid #eef1f5;
  padding: 18px;
  margin-bottom: 14px;
}
.sec-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  h2 { margin: 0; font-size: 20px; color: #2c2f36; }
}
.more-link { color: #ff7a18; text-decoration: none; font-size: 13px; }
.category-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}
.cate-item {
  border-radius: 12px;
  border: 1px solid #f0f2f6;
  background: #fafbfc;
  color: #4a5568;
  text-decoration: none;
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.cate-item:hover { border-color: #ffd5b8; background: #fff8f2; color: #ff7a18; }
.emoji { font-size: 18px; }
.quick-cards {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 8px;
}
.quick-card {
  border: 1px solid #f0f2f6;
  border-radius: 12px;
  padding: 14px;
  text-decoration: none;
  background: #fafbfc;
  h3 { margin: 0 0 6px; color: #2f3542; font-size: 15px; }
  p { margin: 0; color: #8a8f99; font-size: 13px; }
}
.quick-card:hover { border-color: #ffd9c2; background: #fff7f1; }
.filter-tabs {
  display: flex;
  gap: 8px;
  .tab {
    padding: 7px 14px;
    border: none;
    border-radius: 18px;
    background: #f6f7fb;
    color: #666;
    cursor: pointer;
  }
  .tab.active { background: #ff7a18; color: #fff; }
}
.feed-wrap { min-height: 300px; }
.waterfall {
  column-count: 4;
  column-gap: 14px;
  @media (max-width: 1200px) { column-count: 3; }
  @media (max-width: 900px) { column-count: 2; }
  @media (max-width: 600px) { column-count: 1; }
}
.sentinel { height: 1px; margin-top: 20px; pointer-events: none; }
.load-more-tip { text-align: center; padding: 24px; color: #999; font-size: 14px; }
@media (max-width: 980px) {
  .hero { grid-template-columns: 1fr; }
  .category-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .quick-cards { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
</style>
