<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">ADMIN CONSOLE</span>
        <h2 class="section-title">订单管理</h2>
        <p class="section-sub">查看平台课程订单、支付状态与收入明细</p>
      </div>
      <a-button @click="$router.push('/admin')">返回概览</a-button>
    </div>

    <a-card size="small" class="filter-card">
      <a-space wrap>
        <a-segmented v-model:value="status" :options="statusOptions" @change="search" />
        <a-input-search
          v-model:value="keyword"
          placeholder="搜索订单号 / 课程名"
          style="width: 240px"
          allow-clear
          @search="search"
        />
        <a-button @click="fetchOrders">刷新</a-button>
      </a-space>
    </a-card>

    <a-table
      :columns="columns"
      :data-source="orders"
      :loading="loading"
      :pagination="false"
      row-key="id"
      :scroll="{ x: 1120 }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'course'">
          <div class="course-cell">
            <img v-if="record.coverImage" :src="record.coverImage" :alt="record.courseName" loading="lazy" decoding="async" class="thumb" />
            <div>
              <strong>{{ record.courseName }}</strong>
              <p>课程 #{{ record.courseId }}</p>
            </div>
          </div>
        </template>
        <template v-else-if="column.key === 'user'">
          {{ record.userNickname || `用户 #${record.userId}` }}
        </template>
        <template v-else-if="column.key === 'amount'">
          <strong class="amount">¥{{ record.amount }}</strong>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag>
        </template>
        <template v-else-if="column.key === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'payTime'">
          {{ formatTime(record.payTime) }}
        </template>
      </template>
    </a-table>

    <div v-if="total > 0" class="pager">
      <a-pagination
        v-model:current="page"
        v-model:page-size="pageSize"
        :total="total"
        show-size-changer
        @change="fetchOrders"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { listAdminOrders } from '../../api/order'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref('all')
const keyword = ref('')

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已取消', value: 2 }
]

const columns = [
  { title: '订单', dataIndex: 'orderNo', key: 'orderNo', width: 200 },
  { title: '用户', key: 'user', width: 130 },
  { title: '课程', key: 'course', width: 280 },
  { title: '金额', key: 'amount', width: 110 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', key: 'createTime', width: 160 },
  { title: '支付时间', key: 'payTime', width: 160 }
]

function statusText(value) {
  return { 0: '待支付', 1: '已支付', 2: '已取消' }[value] || '未知'
}

function statusColor(value) {
  return { 0: 'orange', 1: 'green', 2: 'default' }[value] || 'default'
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize.value }
    if (status.value !== 'all') params.status = status.value
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await listAdminOrders(params)
    orders.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  fetchOrders()
}

onMounted(fetchOrders)
</script>

<style scoped>
.filter-card {
  margin-bottom: 16px;
  border-radius: 14px;
}

.course-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.course-cell strong {
  white-space: nowrap;
}

.thumb {
  width: 64px;
  height: 36px;
  object-fit: cover;
  border-radius: 8px;
}

.course-cell p {
  margin-top: 2px;
  font-size: 12px;
  color: var(--text-3);
}

.amount {
  color: #ef4444;
}

.pager {
  margin-top: 16px;
  text-align: center;
}
</style>