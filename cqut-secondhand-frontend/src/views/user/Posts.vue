<!-- 当前用户发布的帖子列表 -->
<template>
  <div class="posts-page">
    <h2>我发布的帖子</h2>
    <el-empty v-if="!loading && list.length === 0" description="暂无已发布帖子" />
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="item">
        <div class="top-row">
          <div class="title" @click="$router.push(`/product/detail/${item.id}`)">{{ item.title }}</div>
          <el-button size="small" type="primary" link @click.stop="edit(item.id)">编辑</el-button>
        </div>
        <div class="meta">
          <el-tag :type="item.type === 1 ? 'success' : 'warning'" size="small">
            {{ item.type === 1 ? '出售' : '求购' }}
          </el-tag>
          <el-select
            :model-value="item.status"
            size="small"
            class="status-select"
            :loading="statusBusyId === item.id"
            :disabled="statusBusyId === item.id"
            placeholder="状态"
            @change="val => onStatusChange(item, val)"
          >
            <el-option
              v-for="opt in statusOptions(item.type)"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
          <span class="time">{{ formatTime(item.createTime) }}</span>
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
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const statusBusyId = ref(null)
const router = useRouter()
const userStore = useUserStore()

/** @param {number} type 1 出售 2 求购 */
function statusOptions(type) {
  const sell = type === 1
  return [
    { value: 1, label: sell ? '在售' : '有效' },
    { value: 2, label: sell ? '已售' : '已解决' },
    { value: 0, label: '下架' }
  ]
}

onMounted(() => load())

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN')
}

async function load() {
  loading.value = true
  try {
    const res = await productApi.getMyProducts(query)
    list.value = res?.records ?? []
    total.value = res?.total ?? 0
  } finally {
    loading.value = false
  }
}

function edit(id) {
  if (!userStore.isLogin) return
  router.push(`/product/edit/${id}`)
}

async function onStatusChange(item, newStatus) {
  const prev = item.status
  if (newStatus === prev) return
  statusBusyId.value = item.id
  try {
    await productApi.updateStatus(item.id, newStatus)
    item.status = newStatus
    ElMessage.success('状态已更新')
  } catch (e) {
    item.status = prev
    await load()
  } finally {
    statusBusyId.value = null
  }
}
</script>

<style scoped lang="scss">
.posts-page { padding: 0 8px; }
.list { display: grid; gap: 12px; margin-top: 12px; }
.item { border: 1px solid #eee; border-radius: 8px; padding: 12px; }
.top-row { display: flex; justify-content: space-between; gap: 12px; align-items: center; margin-bottom: 8px; }
.title { font-weight: 600; cursor: pointer; }
.meta { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }
.status-select { width: 118px; }
.time { color: #999; font-size: 12px; }
.pagination { margin-top: 20px; justify-content: flex-end; }
</style>
