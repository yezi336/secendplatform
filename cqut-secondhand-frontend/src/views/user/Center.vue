<!-- 个人中心入口：快捷入口卡片 -->
<template>
  <div class="user-center">
    <div class="hero">
      <div>
        <h2 class="page-title">个人中心</h2>
        <p class="sub">管理账号、浏览记录与交易</p>
      </div>
      <el-button type="primary" plain @click="$router.push('/user/profile')">编辑资料</el-button>
    </div>

    <div class="grid">
      <router-link to="/user/posts" class="tile">
        <span class="icon">📋</span>
        <span class="label">我的发布</span>
        <span class="desc">查看、编辑已发布的帖子</span>
      </router-link>
      <router-link to="/user/collection" class="tile">
        <span class="icon">⭐</span>
        <span class="label">我的收藏</span>
        <span class="desc">收藏的二手商品</span>
      </router-link>
      <router-link to="/user/orders" class="tile">
        <span class="icon">🧾</span>
        <span class="label">我的订单</span>
        <span class="desc">购买意向与卖家确认成交</span>
      </router-link>
      <div class="tile tile-split">
        <router-link to="/user/messages" class="split-item">
          <span class="icon">💬</span>
          <span class="label">留言消息</span>
          <span class="desc">帖主收到的商品留言</span>
        </router-link>
        <router-link to="/user/chat" class="split-item">
          <span class="icon">✉️</span>
          <span class="label">私信</span>
          <span class="desc">与用户私信聊天</span>
        </router-link>
      </div>
    </div>

    <el-card class="profile-card" shadow="never">
      <template #header>
        <div class="card-head">
          <span>基本信息</span>
          <el-button type="primary" link @click="refresh">刷新</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ profile.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ profile.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学号/工号">{{ profile.studentId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ profile.userType === 2 ? '教师' : '学生' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ profile.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ profile.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ profile.college || '-' }}</el-descriptions-item>
        <el-descriptions-item label="年级">{{ profile.grade || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div class="footer-actions">
        <el-button type="primary" @click="$router.push('/user/profile')">编辑资料与头像</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import userApi from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const profile = reactive({
  username: '',
  realName: '',
  studentId: '',
  userType: 1,
  phone: '',
  email: '',
  college: '',
  grade: ''
})

onMounted(() => {
  refresh()
})

async function refresh() {
  try {
    const data = await userApi.getCurrentUserInfo()
    Object.assign(profile, data || {})
    userStore.updateUserInfo(data || {})
  } catch (error) {
    ElMessage.error('加载个人信息失败')
  }
}
</script>

<style scoped lang="scss">
.user-center {
  padding: 0 8px;
  max-width: 1080px;
  margin: 0 auto;
}
.hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.page-title {
  margin: 0 0 8px;
  font-size: 22px;
}
.sub {
  margin: 0 0 20px;
  color: #909399;
  font-size: 14px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 14px;
  margin-bottom: 24px;
}

.tile {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding: 16px 18px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 6px 16px rgba(25, 36, 58, 0.05);
  text-decoration: none;
  color: inherit;
  transition: box-shadow 0.2s, border-color 0.2s;
  &:hover {
    border-color: var(--el-color-primary-light-5);
    box-shadow: 0 4px 14px rgba(0, 0, 0, 0.06);
  }
}
.tile .icon {
  font-size: 24px;
  margin-bottom: 8px;
}
.tile .label {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
  margin-bottom: 6px;
}
.tile .desc {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

.tile-split {
  display: flex;
  flex-direction: row;
  padding: 0;
  overflow: hidden;
}
.split-item {
  flex: 1;
  padding: 16px 14px;
  text-decoration: none;
  color: inherit;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  border-right: 1px solid #ebeef5;
  &:last-child {
    border-right: none;
  }
  &:hover {
    background: #fafafa;
  }
}

.profile-card {
  margin-top: 8px;
}
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.footer-actions {
  margin-top: 16px;
}
</style>
