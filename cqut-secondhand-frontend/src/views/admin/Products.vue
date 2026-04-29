<template>
  <el-card>
    <template #header><strong>帖子管理</strong></template>
    <div class="filters">
      <el-select v-model="status" clearable placeholder="帖子状态">
        <el-option :value="0" label="已下架" />
        <el-option :value="1" label="在售/有效" />
        <el-option :value="2" label="已售/已解决" />
      </el-select>
      <el-input v-model="keyword" placeholder="帖子标题/描述" style="max-width: 260px" />
      <el-button type="primary" @click="loadProducts">查询</el-button>
    </div>
    <el-table :data="products.records || []" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="240" />
      <el-table-column prop="userId" label="发布者ID" width="100" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="danger" link @click="offShelf(row)" :disabled="row.status === 0">下架</el-button>
          <router-link :to="`/product/detail/${row.id}`">详情</router-link>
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
const products = ref({})
const status = ref(null)
const keyword = ref('')

async function loadProducts() {
  loading.value = true
  try {
    products.value = await adminApi.productList({
      pageNum: 1,
      pageSize: 50,
      status: status.value,
      keyword: keyword.value || undefined
    })
  } finally {
    loading.value = false
  }
}

async function offShelf(row) {
  await adminApi.offShelfProduct(row.id)
  ElMessage.success('已下架')
  await loadProducts()
}

loadProducts()
</script>

<style scoped>
.filters { display: flex; gap: 8px; align-items: center; margin-bottom: 12px; flex-wrap: wrap; }
</style>

