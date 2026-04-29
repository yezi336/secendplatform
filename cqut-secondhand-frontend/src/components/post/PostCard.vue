<!-- 帖子列表/首页用的卡片组件 -->
<template>
  <div class="post-card" @click="goDetail">
    <div class="cover-wrap">
      <div
        class="cover"
        :style="{ backgroundImage: post.coverImage ? `url(${post.coverImage})` : 'linear-gradient(145deg, #e8e8e8 0%, #d0d0d0 100%)' }"
      />
      <span class="type-badge" :class="post.type === 1 ? 'sell' : 'want'">
        {{ post.type === 1 ? '出售' : '求购' }}
      </span>
      <button
        v-if="showCollect"
        class="btn-fav"
        :class="{ active: collected }"
        type="button"
        aria-label="收藏"
        @click.stop="toggleCollect"
      >
        <span class="icon">{{ collected ? '♥' : '♡' }}</span>
      </button>
    </div>
    <div class="body">
      <h3 class="title">{{ post.title }}</h3>
      <div v-if="post.userId" class="seller-row" @click.stop="goSellerChat">
        <el-avatar :size="26" :src="resolveMediaUrl(post.sellerAvatarUrl)">
          {{ sellerLetter }}
        </el-avatar>
        <span class="seller-nick">{{ post.sellerUsername || '用户' }}</span>
        <span class="chat-hint">私信</span>
      </div>
      <div class="price-row">
        <span v-if="post.price != null" class="price">¥ {{ post.price }}</span>
        <span v-else class="price muted">面议</span>
        <span class="views">{{ post.viewCount || 0 }} 浏览</span>
      </div>
      <div class="actions">
        <button type="button" class="btn-action" @click.stop="goDetail">
          {{ post.type === 1 ? '咨询' : '我有意向' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { resolveMediaUrl } from '@/utils/media'

const props = defineProps({
  post: { type: Object, required: true },
  collected: { type: Boolean, default: false },
  showCollect: { type: Boolean, default: true }
})

const emit = defineEmits(['collect', 'consult'])

const router = useRouter()
const userStore = useUserStore()

const sellerLetter = computed(() =>
  (props.post.sellerUsername || 'U').toString().slice(0, 1)
)

function goDetail() {
  router.push(`/product/detail/${props.post.id}`)
}

function goSellerChat() {
  if (!props.post.userId) return
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (userStore.userInfo?.id === props.post.userId) {
    ElMessage.info('这是您发布的帖子')
    return
  }
  router.push(`/user/chat/${props.post.userId}`)
}

function toggleCollect() {
  emit('collect', props.post.id)
}
</script>

<style scoped lang="scss">
.post-card {
  break-inside: avoid;
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.cover-wrap {
  position: relative;
  width: 100%;
  padding-top: 100%; /* 1:1 大图 */
  background: #f0f0f0;
  overflow: hidden;
}

.cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-size: cover;
  background-position: center;
}

.type-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  color: #fff;
  &.sell { background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%); }
  &.want { background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%); }
}

.btn-fav {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s, background 0.2s;

  &:hover { transform: scale(1.1); }
  .icon { font-size: 18px; color: #999; }
  &.active .icon { color: #f56c6c; }
}

.body {
  padding: 14px;
}

.title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.seller-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  &:hover .chat-hint {
    color: var(--el-color-primary);
  }
}
.seller-nick {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.chat-hint {
  font-size: 12px;
  color: #909399;
}

.price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  .price {
    font-size: 18px;
    font-weight: 700;
    color: #ff4757;
  }
  .price.muted { color: #999; font-weight: 500; }
  .views { font-size: 12px; color: #999; }
}

.actions {
  .btn-action {
    width: 100%;
    padding: 10px;
    border: 1px solid #ff4757;
    border-radius: 8px;
    background: #fff;
    color: #ff4757;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: background 0.2s, color 0.2s;
  }
  .btn-action:hover {
    background: #ff4757;
    color: #fff;
  }
}
</style>
