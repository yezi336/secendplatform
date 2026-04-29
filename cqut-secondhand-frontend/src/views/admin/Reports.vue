<template>
  <div>
    <el-card>
      <template #header><strong>举报管理（按帖子聚合）</strong></template>
      <div class="filters">
        <el-select v-model="reportStatus" clearable placeholder="举报状态">
          <el-option :value="0" label="待审核" />
          <el-option :value="1" label="违规" />
          <el-option :value="2" label="不违规" />
        </el-select>
        <el-input v-model="keyword" placeholder="帖子标题/ID" style="max-width: 220px" />
        <el-button type="primary" @click="loadReportGroups">查询</el-button>
      </div>
      <el-table :data="reportGroups" v-loading="loading.groups">
        <el-table-column prop="productId" label="帖子ID" width="90" />
        <el-table-column label="帖子标题" min-width="260">
          <template #default="{ row }">
            <router-link class="title-link" :to="`/product/detail/${row.productId}`" target="_blank">
              {{ row.productTitle || `帖子#${row.productId}` }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="reportCount" label="举报总数" width="100" />
        <el-table-column prop="pendingCount" label="待审核" width="90" />
        <el-table-column prop="violatedCount" label="违规" width="80" />
        <el-table-column prop="rejectedCount" label="不违规" width="90" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <router-link class="op-link" :to="`/product/detail/${row.productId}`" target="_blank">查看帖子</router-link>
            <el-button type="primary" link @click="openReportDetails(row)">查看明细</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailsVisible" width="1000px" title="举报明细与批量处理">
      <div class="batch-bar">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="batchReview(1, 'off_shelf')">批量判定违规并下架</el-button>
        <el-button :disabled="selectedIds.length === 0" @click="batchReview(2, 'none')">批量判定不违规</el-button>
        <span class="tip">已选择 {{ selectedIds.length }} 条举报</span>
      </div>
      <el-table :data="reportDetails" v-loading="loading.details" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="举报ID" width="90" />
        <el-table-column prop="reporterName" label="举报人" width="110" />
        <el-table-column prop="reason" label="理由" width="120" />
        <el-table-column prop="detail" label="补充说明" min-width="180" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">{{ statusText(row.status) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="举报时间" width="170" />
        <el-table-column label="处理" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="review(row, 1, 'off_shelf')">违规并下架</el-button>
            <el-button link @click="review(row, 2, 'none')">判定不违规</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-divider>处理历史日志</el-divider>
      <el-table :data="logs" v-loading="loading.logs" size="small">
        <el-table-column prop="id" label="日志ID" width="90" />
        <el-table-column prop="reportId" label="举报ID" width="90" />
        <el-table-column prop="adminName" label="管理员" width="120" />
        <el-table-column label="状态变更" width="130">
          <template #default="{ row }">{{ statusText(row.oldStatus) }} -> {{ statusText(row.newStatus) }}</template>
        </el-table-column>
        <el-table-column prop="action" label="动作" width="100" />
        <el-table-column prop="note" label="备注" min-width="180" />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import adminApi from '@/api/admin'

const reportGroups = ref([])
const reportDetails = ref([])
const logs = ref([])
const reportStatus = ref(null)
const keyword = ref('')
const detailsVisible = ref(false)
const currentProductId = ref(null)
const selectedIds = ref([])
const loading = reactive({ groups: false, details: false, logs: false })

function statusText(v) {
  if (v === null || v === undefined) return '-'
  return v === 0 ? '待审核' : v === 1 ? '违规' : '不违规'
}

async function loadReportGroups() {
  loading.groups = true
  try {
    reportGroups.value = await adminApi.reportGroups({ status: reportStatus.value, keyword: keyword.value || undefined }) || []
  } finally {
    loading.groups = false
  }
}

async function openReportDetails(row) {
  detailsVisible.value = true
  currentProductId.value = row.productId
  selectedIds.value = []
  loading.details = true
  loading.logs = true
  try {
    // 明细是核心数据，优先保证可用
    reportDetails.value = (await adminApi.reportDetails(row.productId)) || []
  } finally {
    loading.details = false
  }
  try {
    // 日志异常时降级为空，不影响管理员处理举报
    logs.value = (await adminApi.reportLogs(row.productId)) || []
  } catch (_) {
    logs.value = []
  } finally {
    loading.logs = false
  }
}

function onSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

async function review(row, status, action) {
  try {
    const note = await ElMessageBox.prompt('审核备注（可选）', '举报审核', { inputValue: '' })
    await adminApi.reviewReport(row.id, { status, action, reviewNote: note.value || '' })
    ElMessage.success('已处理')
    if (currentProductId.value) await openReportDetails({ productId: currentProductId.value })
    await loadReportGroups()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function batchReview(status, action) {
  try {
    const note = await ElMessageBox.prompt('批量审核备注（可选）', '批量审核', { inputValue: '' })
    await adminApi.batchReview({ reportIds: selectedIds.value, status, action, reviewNote: note.value || '' })
    ElMessage.success('批量处理成功')
    if (currentProductId.value) await openReportDetails({ productId: currentProductId.value })
    await loadReportGroups()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

loadReportGroups()
</script>

<style scoped>
.filters { display: flex; gap: 8px; align-items: center; margin-bottom: 12px; flex-wrap: wrap; }
.batch-bar { display: flex; gap: 8px; align-items: center; margin-bottom: 10px; }
.tip { color: #909399; font-size: 13px; }
.title-link { color: #409eff; text-decoration: none; }
.title-link:hover { text-decoration: underline; }
.op-link { color: #606266; text-decoration: none; margin-right: 8px; font-size: 13px; }
.op-link:hover { color: #409eff; }
</style>

