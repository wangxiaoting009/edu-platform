<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">MY ORDERS</span>
        <h2 class="section-title">我的订单</h2>
        <p class="section-sub">查看课程订单与支付状态，待支付订单可以继续完成支付</p>
      </div>
      <a-button @click="$router.push('/my/courses')">我的课程</a-button>
    </div>

    <a-card size="small" class="filter-card">
      <a-segmented v-model:value="status" :options="statusOptions" @change="search" />
    </a-card>

    <a-spin :spinning="loading">
      <a-empty v-if="!orders.length && !loading" description="暂无订单，去课程中心挑一门好课吧">
        <a-button type="primary" @click="$router.push('/courses')">浏览课程</a-button>
      </a-empty>

      <div v-else class="order-list">
        <article v-for="order in orders" :key="order.id" class="order-item">
          <router-link :to="`/course/${order.courseId}`" class="order-cover">
            <img v-if="order.coverImage" :src="order.coverImage" :alt="order.courseName" loading="lazy" decoding="async" />
            <span v-else class="cover-fallback">{{ order.courseName.charAt(0) }}</span>
          </router-link>

          <div class="order-main">
            <div class="order-title">
              <router-link :to="`/course/${order.courseId}`">{{ order.courseName }}</router-link>
              <a-tag :color="statusColor(order.status)">{{ statusText(order.status) }}</a-tag>
            </div>
            <p class="order-meta">
              订单号 {{ order.orderNo }} · {{ formatTime(order.createTime) }}
            </p>
            <p v-if="order.payTime" class="order-meta">支付时间 {{ formatTime(order.payTime) }}</p>
          </div>

          <div class="order-side">
            <strong class="order-amount">¥{{ order.amount }}</strong>
            <a-space v-if="order.status === 0">
              <a-button type="primary" size="small" :loading="payingId === order.id" @click="pay(order)">
                继续支付
              </a-button>
              <a-popconfirm title="确定取消这个订单吗？" @confirm="cancel(order)">
                <a-button size="small">取消</a-button>
              </a-popconfirm>
            </a-space>
            <a-button v-else-if="order.status === 1" type="primary" ghost size="small" @click="$router.push(`/learn/${order.courseId}`)">
              去学习
            </a-button>
            <a-button v-else size="small" @click="$router.push(`/course/${order.courseId}`)">
              重新购买
            </a-button>
          </div>
        </article>
      </div>
    </a-spin>

    <div v-if="total > 0" class="pager">
      <a-pagination
        v-model:current="page"
        :page-size="pageSize"
        :total="total"
        @change="fetchOrders"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { cancelOrder, listMyOrders, payOrder } from '../../api/order'

const loading = ref(false)
const payingId = ref(null)
const orders = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref('all')

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已取消', value: 2 }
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
    const res = await listMyOrders(params)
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

async function pay(order) {
  payingId.value = order.id
  try {
    await payOrder(order.id)
    message.success('支付成功，已加入我的课程')
    fetchOrders()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    payingId.value = null
  }
}

async function cancel(order) {
  try {
    await cancelOrder(order.id)
    message.success('订单已取消')
    fetchOrders()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

onMounted(fetchOrders)
</script>

<style scoped>
.filter-card {
  margin-bottom: 16px;
  border-radius: 14px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 18px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 16px;
  box-shadow: var(--shadow-sm);
  transition: border-color 0.2s ease;
}

.order-item:hover {
  border-color: var(--brand-200);
}

.order-cover {
  width: 108px;
  height: 64px;
  flex-shrink: 0;
  border-radius: 10px;
  overflow: hidden;
  background: linear-gradient(135deg, #6366f1, #a855f7);
}

.order-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #fff;
  font-size: 22px;
  font-weight: 800;
}

.order-main {
  flex: 1;
  min-width: 0;
}

.order-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.order-title a {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-1);
}

.order-title a:hover {
  color: var(--brand-600);
}

.order-meta {
  margin-top: 6px;
  font-size: 12px;
  color: var(--text-3);
}

.order-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}

.order-amount {
  font-size: 18px;
  font-weight: 800;
  color: #ef4444;
}

.pager {
  margin-top: 18px;
  text-align: center;
}

@media (max-width: 640px) {
  .order-item {
    flex-wrap: wrap;
  }

  .order-side {
    width: 100%;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
}
</style>