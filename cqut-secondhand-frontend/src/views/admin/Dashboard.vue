<template>
  <div class="admin-page">
    <el-row :gutter="12" class="cards">
      <el-col :span="6">
        <el-card class="clickable" @click="goUsers">
          <div class="k">总用户</div>
          <div class="v">{{ stats.totalUsers ?? '-' }}</div>
          <div class="hint">点击进入用户管理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="clickable" @click="goUsers">
          <div class="k">活跃用户</div>
          <div class="v">{{ stats.activeUsers ?? '-' }}</div>
          <div class="hint">点击进入用户管理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="clickable" @click="goProducts">
          <div class="k">帖子总量</div>
          <div class="v">{{ stats.totalProducts ?? '-' }}</div>
          <div class="hint">点击进入帖子管理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="clickable" @click="goReports">
          <div class="k">被举报帖子</div>
          <div class="v">{{ stats.reportedProducts ?? '-' }}</div>
          <div class="hint">点击进入举报管理</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import adminApi from '@/api/admin'

const stats = reactive({})
const router = useRouter()
onMounted(async () => {
  Object.assign(stats, await adminApi.dashboard())
})

function goReports() {
  router.push('/admin/reports')
}
function goUsers() {
  router.push('/admin/users')
}
function goProducts() {
  router.push('/admin/products')
}
</script>

<style scoped>
.cards { margin-bottom: 16px; }
.k { font-size: 12px; color: #909399; }
.v { font-size: 24px; font-weight: 700; margin-top: 4px; }
.hint { margin-top: 8px; color: #909399; font-size: 12px; }
.clickable { cursor: pointer; }
.clickable { border: 1px solid #f0e5db; border-radius: 12px; }
.clickable:hover { border-color: #ffb683; box-shadow: 0 8px 20px rgba(255, 122, 24, 0.14); }
.quick { display: flex; gap: 12px; }
.q { text-decoration: none; border: 1px solid #d9e0ea; border-radius: 8px; padding: 10px 14px; color: #1f2d3d; }
.q:hover { border-color: #409eff; color: #409eff; }
</style>

