<template>
  <el-card>
    <template #header><strong>用户管理</strong></template>
    <div class="filters">
      <el-input v-model="keyword" placeholder="用户名/学号/手机号" style="max-width: 260px" />
      <el-button type="primary" @click="loadUsers">查询</el-button>
    </div>
    <el-table :data="users.records || []" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column prop="studentId" label="学号" width="140" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="userType" label="类型" width="100">
        <template #default="{ row }">{{ Number(row.userType) === 9 ? '管理员' : '普通用户' }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small" @click="toggleUserStatus(row)" :disabled="Number(row.userType) === 9">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import adminApi from '@/api/admin'

const loading = ref(false)
const users = ref({})
const keyword = ref('')

async function loadUsers() {
  loading.value = true
  try {
    users.value = await adminApi.userList({ pageNum: 1, pageSize: 50, keyword: keyword.value || undefined })
  } finally {
    loading.value = false
  }
}

async function toggleUserStatus(row) {
  const to = row.status === 1 ? 0 : 1
  await adminApi.updateUserStatus(row.id, to)
  ElMessage.success(to === 1 ? '已启用' : '已禁用')
  await loadUsers()
}

loadUsers()
</script>

<style scoped>
.filters { display: flex; gap: 8px; align-items: center; margin-bottom: 12px; }
</style>

