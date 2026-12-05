<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">ADMIN CONSOLE</span>
        <h2 class="section-title">平台概览</h2>
        <p class="section-sub">用户、课程、报名与审核状态，掌握平台整体运行情况</p>
      </div>
      <a-space>
        <a-button @click="$router.push('/admin/users')">用户管理</a-button>
        <a-button @click="$router.push('/admin/orders')">订单管理</a-button>
        <a-button type="primary" @click="$router.push('/admin/courses')">课程审核</a-button>
      </a-space>
    </div>

    <a-spin :spinning="loading">
      <div class="stat-grid">
        <div class="stat-card" v-for="card in statCards" :key="card.label">
          <span class="stat-label">{{ card.label }}</span>
          <strong class="stat-value">{{ card.value }}</strong>
          <span class="stat-hint">{{ card.hint }}</span>
        </div>
      </div>

      <div class="dash-grid">
        <section class="panel">
          <header class="panel-head">
            <h3>近 7 天平台新增报名</h3>
            <span class="soft">共 {{ trendTotal }} 次</span>
          </header>
          <div class="bars">
            <div v-for="item in data.trend" :key="item.date" class="bar-item">
              <span class="bar-value">{{ item.count }}</span>
              <div class="bar-wrap">
                <div class="bar" :style="{ height: barHeight(item.count) }"></div>
              </div>
              <span class="bar-label">{{ item.date.slice(5) }}</span>
            </div>
          </div>
        </section>

        <section class="panel">
          <header class="panel-head">
            <h3>平台收入</h3>
          </header>
          <div class="revenue">
            <strong>¥{{ formatMoney(data.revenue) }}</strong>
            <p>统计所有已支付订单金额，取消/待支付订单不计入</p>
          </div>
          <div class="mini-stats">
            <div><span>已上架</span><strong>{{ data.publishedCount }}</strong></div>
            <div><span>待审核</span><strong class="warn">{{ data.pendingCount }}</strong></div>
            <div><span>草稿</span><strong>{{ data.draftCount }}</strong></div>
          </div>
        </section>
      </div>

      <section class="panel">
        <header class="panel-head">
          <h3>待审核课程</h3>
          <router-link to="/admin/courses">进入审核中心</router-link>
        </header>
        <a-empty v-if="!data.pendingCourses || !data.pendingCourses.length" description="暂无待审核课程" />
        <a-table
          v-else
          :columns="columns"
          :data-source="data.pendingCourses"
          :pagination="false"
          row-key="id"
          size="middle"
          :scroll="{ x: 720 }"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'course'">
              <div class="course-cell">
                <img v-if="record.coverImage" :src="record.coverImage" :alt="record.name" loading="lazy" decoding="async" class="thumb" />
                <div>
                  <strong>{{ record.name }}</strong>
                  <p>{{ record.subtitle || '暂无副标题' }}</p>
                </div>
              </div>
            </template>
            <template v-else-if="column.key === 'price'">
              {{ Number(record.price) === 0 ? '免费' : `¥${record.price}` }}
            </template>
            <template v-else-if="column.key === 'submitTime'">
              {{ formatTime(record.submitTime) }}
            </template>
            <template v-else-if="column.key === 'actions'">
              <a-button type="link" size="small" @click="$router.push('/admin/courses')">去审核</a-button>
            </template>
          </template>
        </a-table>
      </section>
    </a-spin>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAdminDashboard } from '../../api/admin'

const loading = ref(false)
const data = ref({
  userCount: 0,
  studentCount: 0,
  teacherCount: 0,
  courseCount: 0,
  publishedCount: 0,
  pendingCount: 0,
  draftCount: 0,
  enrollmentCount: 0,
  reviewCount: 0,
  revenue: 0,
  trend: [],
  pendingCourses: []
})

const columns = [
  { title: '课程', key: 'course' },
  { title: '讲师', dataIndex: 'teacherName', key: 'teacherName', width: 130 },
  { title: '价格', key: 'price', width: 100 },
  { title: '课时', dataIndex: 'lessonCount', key: 'lessonCount', width: 80 },
  { title: '提交时间', key: 'submitTime', width: 160 },
  { title: '操作', key: 'actions', width: 90 }
]

const statCards = computed(() => [
  { label: '用户总数', value: data.value.userCount, hint: `学员 ${data.value.studentCount} · 讲师 ${data.value.teacherCount}` },
  { label: '课程总数', value: data.value.courseCount, hint: `已上架 ${data.value.publishedCount} · 待审核 ${data.value.pendingCount}` },
  { label: '报名次数', value: data.value.enrollmentCount, hint: `累计评价 ${data.value.reviewCount} 条` },
  { label: '平台收入', value: `¥${formatMoney(data.value.revenue)}`, hint: '已支付订单金额合计' }
])

const maxCount = computed(() => Math.max(1, ...(data.value.trend || []).map(item => item.count)))
const trendTotal = computed(() => (data.value.trend || []).reduce((sum, item) => sum + item.count, 0))

function barHeight(count) {
  const min = count > 0 ? 10 : 2
  return `${Math.max(min, (count / maxCount.value) * 100)}%`
}

function formatMoney(value) {
  return Number(value || 0).toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchDashboard() {
  loading.value = true
  try {
    const res = await getAdminDashboard()
    data.value = res.data
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

onMounted(fetchDashboard)
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 18px;
  box-shadow: var(--shadow-sm);
}

.stat-label {
  font-size: 12px;
  font-weight: 650;
  letter-spacing: 0.08em;
  color: var(--text-3);
  text-transform: uppercase;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--text-1);
}

.stat-hint {
  font-size: 12px;
  color: var(--text-3);
}

.dash-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.panel {
  padding: 22px;
  margin-bottom: 20px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 18px;
  box-shadow: var(--shadow-sm);
}

.dash-grid .panel {
  margin-bottom: 0;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.panel-head h3 {
  font-size: 15px;
  font-weight: 750;
}

.panel-head a {
  font-size: 12px;
  color: var(--brand-600);
}

.soft {
  font-size: 12px;
  color: var(--text-3);
}

.bars {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  height: 180px;
  padding-top: 8px;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  height: 100%;
}

.bar-wrap {
  flex: 1;
  width: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.bar {
  width: 60%;
  min-height: 3px;
  border-radius: 8px 8px 4px 4px;
  background: linear-gradient(180deg, #38bdf8, #6366f1);
  transition: height 0.35s ease;
}

.bar-value {
  font-size: 11px;
  font-weight: 700;
  color: var(--brand-600);
}

.bar-label {
  font-size: 11px;
  color: var(--text-3);
}

.revenue strong {
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.revenue p {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--text-3);
}

.mini-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 18px;
}

.mini-stats div {
  padding: 12px;
  border-radius: 12px;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.mini-stats span {
  font-size: 11px;
  color: var(--text-3);
}

.mini-stats strong {
  font-size: 18px;
  font-weight: 750;
}

.mini-stats .warn {
  color: #f59e0b;
}

.course-cell {
  display: flex;
  align-items: center;
  gap: 12px;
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

@media (max-width: 980px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dash-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>