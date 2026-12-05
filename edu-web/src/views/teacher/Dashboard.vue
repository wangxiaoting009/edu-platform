<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">TEACHER STUDIO</span>
        <h2 class="section-title">数据看板</h2>
        <p class="section-sub">课程表现、学员增长与最新评价，一目了然</p>
      </div>
      <a-space>
        <a-button @click="openProfile">编辑讲师资料</a-button>
        <a-button type="primary" @click="$router.push('/teacher/courses')">课程管理</a-button>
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
            <h3>近 7 天新增学员</h3>
            <span class="soft">{{ data.newStudents7d }} 人</span>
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
            <h3>待办事项</h3>
          </header>
          <div class="todo-list">
            <router-link to="/teacher/courses" class="todo-item">
              <span class="todo-dot pending"></span>
              <div>
                <strong>{{ data.pendingCount }} 门课程审核中</strong>
                <p>等待管理员审核</p>
              </div>
            </router-link>
            <router-link to="/teacher/courses" class="todo-item">
              <span class="todo-dot rejected"></span>
              <div>
                <strong>{{ data.rejectedCount }} 门课程被驳回</strong>
                <p>查看审核意见，修改后重新提交</p>
              </div>
            </router-link>
            <router-link to="/teacher/courses" class="todo-item">
              <span class="todo-dot draft"></span>
              <div>
                <strong>{{ data.draftCount }} 门草稿课程</strong>
                <p>完善章节与课时后提交审核</p>
              </div>
            </router-link>
          </div>
        </section>
      </div>

      <section class="panel">
        <header class="panel-head">
          <h3>热门课程</h3>
          <router-link to="/teacher/courses">全部课程</router-link>
        </header>
        <a-table
          :columns="courseColumns"
          :data-source="data.topCourses"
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
            <template v-else-if="column.key === 'status'">
              <a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag>
            </template>
            <template v-else-if="column.key === 'actions'">
              <a-button type="link" size="small" @click="$router.push(`/teacher/course/${record.id}/content`)">
                内容
              </a-button>
            </template>
          </template>
        </a-table>
      </section>

      <section class="panel">
        <header class="panel-head">
          <h3>最新评价</h3>
          <span class="soft">共 {{ data.reviewCount }} 条</span>
        </header>
        <a-empty v-if="!data.recentReviews || !data.recentReviews.length" description="还没有学员评价" />
        <div v-else class="review-list">
          <div v-for="review in data.recentReviews" :key="review.id" class="review-item">
            <div class="review-top">
              <strong>{{ review.courseName }}</strong>
              <a-rate :value="review.rating" disabled allow-half style="font-size: 12px" />
            </div>
            <p>{{ review.content || '该学员未填写评价内容' }}</p>
            <span class="review-meta">{{ review.userNickname || '匿名学员' }} · {{ formatTime(review.createTime) }}</span>
          </div>
        </div>
      </section>
    </a-spin>

    <a-modal
      v-model:open="profileOpen"
      title="编辑讲师资料"
      :confirm-loading="saving"
      width="640px"
      @ok="saveProfile"
    >
      <a-form layout="vertical">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="展示昵称">
              <a-input v-model:value="profileForm.nickname" placeholder="讲师昵称" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="真实姓名">
              <a-input v-model:value="profileForm.realName" placeholder="真实姓名" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="头衔">
          <a-input v-model:value="profileForm.title" placeholder="如：资深全栈工程师 / 前大厂技术专家" />
        </a-form-item>
        <a-form-item label="个人简介">
          <a-textarea v-model:value="profileForm.introduction" :rows="4" placeholder="介绍你的经历与教学风格" />
        </a-form-item>
        <a-form-item label="主要成就">
          <a-textarea v-model:value="profileForm.achievements" :rows="3" placeholder="项目经历、著作、获奖等" />
        </a-form-item>
        <a-form-item label="头像地址">
          <a-input v-model:value="profileForm.avatar" placeholder="https://..." />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { getTeacherDashboard, getTeacherProfile, updateTeacherProfile } from '../../api/teacher'

const loading = ref(false)
const saving = ref(false)
const profileOpen = ref(false)
const data = ref({
  courseCount: 0,
  publishedCount: 0,
  pendingCount: 0,
  draftCount: 0,
  rejectedCount: 0,
  studentCount: 0,
  newStudents7d: 0,
  revenue: 0,
  avgRating: 0,
  reviewCount: 0,
  trend: [],
  topCourses: [],
  recentReviews: []
})

const profileForm = reactive({
  nickname: '',
  realName: '',
  title: '',
  introduction: '',
  achievements: '',
  avatar: ''
})

const courseColumns = [
  { title: '课程', key: 'course' },
  { title: '状态', key: 'status', width: 110 },
  { title: '价格', key: 'price', width: 100 },
  { title: '学员', dataIndex: 'studentCount', key: 'studentCount', width: 90 },
  { title: '评分', dataIndex: 'rating', key: 'rating', width: 80 },
  { title: '操作', key: 'actions', width: 90 }
]

const statCards = computed(() => [
  {
    label: '课程总数',
    value: data.value.courseCount,
    hint: `已发布 ${data.value.publishedCount} · 审核中 ${data.value.pendingCount}`
  },
  {
    label: '累计学员',
    value: data.value.studentCount,
    hint: `近 7 天新增 ${data.value.newStudents7d}`
  },
  {
    label: '累计收入',
    value: `¥${formatMoney(data.value.revenue)}`,
    hint: '来自已支付订单'
  },
  {
    label: '平均评分',
    value: Number(data.value.avgRating || 0).toFixed(1),
    hint: `${data.value.reviewCount} 条学员评价`
  }
])

const maxCount = computed(() => Math.max(1, ...(data.value.trend || []).map(item => item.count)))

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

function statusText(status) {
  return { 0: '草稿', 1: '已发布', 2: '已下架', 3: '待审核', 4: '已驳回' }[status] || '未知'
}

function statusColor(status) {
  return { 0: 'orange', 1: 'green', 2: 'default', 3: 'blue', 4: 'red' }[status] || 'default'
}

async function fetchDashboard() {
  loading.value = true
  try {
    const res = await getTeacherDashboard()
    data.value = res.data
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

async function openProfile() {
  try {
    const res = await getTeacherProfile()
    const profile = res.data || {}
    Object.assign(profileForm, {
      nickname: profile.nickname || '',
      realName: profile.realName || '',
      title: profile.title || '',
      introduction: profile.introduction || '',
      achievements: profile.achievements || '',
      avatar: profile.avatar || ''
    })
    profileOpen.value = true
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function saveProfile() {
  saving.value = true
  try {
    await updateTeacherProfile({ ...profileForm })
    message.success('讲师资料已更新')
    profileOpen.value = false
    fetchDashboard()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    saving.value = false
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
  background: linear-gradient(180deg, #a855f7, #6366f1);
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

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid var(--border);
  border-radius: 14px;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.todo-item:hover {
  border-color: var(--brand-200);
  background: var(--brand-50);
}

.todo-item strong {
  font-size: 13px;
}

.todo-item p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3);
}

.todo-dot {
  width: 8px;
  height: 8px;
  margin-top: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

.todo-dot.pending {
  background: #3b82f6;
}

.todo-dot.rejected {
  background: #ef4444;
}

.todo-dot.draft {
  background: #f59e0b;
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

.review-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.review-item {
  padding: 14px 16px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: #fbfcff;
}

.review-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.review-top strong {
  font-size: 13px;
}

.review-item p {
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-2);
}

.review-meta {
  display: block;
  margin-top: 8px;
  font-size: 11px;
  color: var(--text-3);
}

@media (max-width: 980px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dash-grid {
    grid-template-columns: 1fr;
  }

  .review-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>