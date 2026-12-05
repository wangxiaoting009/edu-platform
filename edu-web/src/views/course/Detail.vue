<template>
  <div v-if="course" class="detail-page page-shell">
    <div class="page-container">
      <nav class="crumbs">
        <router-link to="/">首页</router-link>
        <span>/</span>
        <router-link to="/courses">课程中心</router-link>
        <span>/</span>
        <span class="current">{{ course.name }}</span>
      </nav>

      <section class="detail-hero">
        <div class="hero-cover" :style="coverStyle">
          <img
            v-if="course.coverImage"
            :src="course.coverImage"
            :alt="course.name"
            class="hero-cover-img"
          />
          <template v-else>
            <span class="cover-grid"></span>
            <span class="cover-glow"></span>
            <component :is="coverIcon" class="hero-icon" />
          </template>
          <span class="cover-category">{{ course.categoryName || '精品课程' }}</span>
          <div class="cover-rating"><StarFilled /> {{ ratingText }}</div>
        </div>

        <div class="hero-info">
          <span class="eyebrow">COURSE DETAIL</span>
          <h1>{{ course.name }}</h1>
          <p class="hero-sub">{{ course.subtitle || '系统化课程，带你从入门到实战' }}</p>

          <div v-if="tagList.length" class="hero-tags">
            <a-tag v-for="tag in tagList" :key="tag">{{ tag }}</a-tag>
          </div>

          <div class="hero-meta">
            <span><UserOutlined /> {{ course.studentCount || 0 }} 人学习</span>
            <span><ClockCircleOutlined /> {{ course.lessonCount || 0 }} 课时</span>
            <span><BarChartOutlined /> {{ difficultyText }}</span>
            <span><StarFilled class="star" /> {{ ratingText }}</span>
          </div>
        </div>
      </section>

      <div class="detail-body">
        <main class="detail-main">
          <section class="panel">
            <h2>课程介绍</h2>
            <div class="rich-text" v-html="safeDescription"></div>
          </section>

          <section class="panel">
            <h2>课程大纲</h2>
            <a-collapse v-if="course.chapters && course.chapters.length" v-model:activeKey="activeChapters" ghost>
              <a-collapse-panel v-for="chapter in course.chapters" :key="chapter.id">
                <template #header>
                  <div class="chapter-head">
                    <span>{{ chapter.title }}</span>
                    <span class="chapter-count">{{ (chapter.lessons || []).length }} 课时</span>
                  </div>
                </template>
                <div v-for="lesson in chapter.lessons" :key="lesson.id" class="lesson-row">
                  <PlayCircleOutlined class="lesson-icon" />
                  <span class="lesson-title">{{ lesson.title }}</span>
                  <a-tag v-if="lesson.isFree" color="green">试看</a-tag>
                  <span class="lesson-dur">{{ formatDuration(lesson.duration) }}</span>
                </div>
              </a-collapse-panel>
            </a-collapse>
            <a-empty v-else description="暂无课程大纲" />
          </section>

          <section class="panel review-panel">
            <div class="review-head">
              <div>
                <h2>学员评价</h2>
                <p class="review-count">{{ review.count }} 条评价</p>
              </div>
              <div class="review-score">
                <strong>{{ Number(review.average || 0).toFixed(1) }}</strong>
                <a-rate disabled :value="Number(review.average)" allow-half />
              </div>
              <a-button v-if="course.enrolled" type="primary" ghost @click="openReview">
                {{ review.myReview ? '编辑评价' : '写评价' }}
              </a-button>
            </div>

            <div v-if="review.records && review.records.length" class="review-list">
              <article v-for="item in review.records" :key="item.id" class="review-item">
                <a-avatar :size="40" :src="item.avatar || undefined">
                  {{ initialOf(item) }}
                </a-avatar>
                <div class="review-body">
                  <div class="review-meta">
                    <strong>{{ item.nickname || item.username }}</strong>
                    <span>{{ formatDate(item.createTime) }}</span>
                    <a-tag v-if="item.mine" color="blue">我的评价</a-tag>
                  </div>
                  <a-rate disabled :value="item.rating" class="review-stars" />
                  <p>{{ item.content || '这位学员没有填写文字评价' }}</p>
                  <div v-if="item.mine" class="review-actions">
                    <a-button type="link" size="small" @click="openReview">编辑</a-button>
                    <a-popconfirm title="确定删除这条评价吗？" @confirm="removeReview">
                      <a-button type="link" size="small" danger>删除</a-button>
                    </a-popconfirm>
                  </div>
                </div>
              </article>
            </div>
            <a-empty v-else description="还没有评价，报名后来说说你的感受吧" />
          </section>
        </main>

        <aside class="detail-aside">
          <div class="buy-card">
            <div class="price-row">
              <span class="price">{{ priceText }}</span>
              <span v-if="course.originalPrice" class="original">¥{{ course.originalPrice }}</span>
            </div>
            <p class="price-hint">
              {{ priceHint }}
              <span v-if="course.ratingCount"> · {{ course.ratingCount }} 条评价</span>
            </p>

            <a-progress v-if="course.enrolled" :percent="course.progress || 0" />

            <a-button
              type="primary"
              size="large"
              block
              :loading="submitting"
              class="buy-btn"
              @click="handleEnroll"
            >
              {{ actionText }}
            </a-button>

            <a-button
              block
              class="favorite-btn"
              :class="{ active: course.favorited }"
              @click="toggleFavorite"
            >
              <HeartFilled v-if="course.favorited" />
              <HeartOutlined v-else />
              {{ course.favorited ? '已收藏' : '收藏课程' }}
            </a-button>

            <ul class="perks">
              <li><CheckCircleFilled /> 永久回看</li>
              <li><CheckCircleFilled /> 学习进度自动保存</li>
              <li><CheckCircleFilled /> 支持随时继续学习</li>
            </ul>
          </div>

          <router-link
            v-if="course.teacherId"
            :to="`/instructor/${course.teacherId}`"
            class="teacher-card"
          >
            <a-avatar :size="48" :src="course.teacherAvatar || undefined" class="teacher-avatar">
              {{ (course.teacherName || 'T').charAt(0) }}
            </a-avatar>
            <div class="teacher-copy">
              <span>授课讲师</span>
              <strong>{{ course.teacherName || '云课堂讲师' }}</strong>
              <p>查看讲师主页 <ArrowRightOutlined /></p>
            </div>
          </router-link>
        </aside>
      </div>

      <a-modal
        v-model:open="reviewModal"
        title="课程评价"
        :confirm-loading="savingReview"
        @ok="saveReview"
      >
        <div class="review-form">
          <div class="review-form-row">
            <span>评分</span>
            <a-rate v-model:value="reviewForm.rating" />
          </div>
          <a-textarea
            v-model:value="reviewForm.content"
            :rows="4"
            :maxlength="1000"
            show-count
            placeholder="课程内容、讲解方式、学习收获……说说你的感受"
          />
        </div>
      </a-modal>

      <a-modal
        v-model:open="orderOpen"
        title="确认订单"
        ok-text="模拟支付"
        :confirm-loading="paying"
        @ok="confirmPay"
      >
        <div v-if="course" class="order-box">
          <div class="order-course">
            <img v-if="course.coverImage" :src="course.coverImage" :alt="course.name" loading="lazy" decoding="async" />
            <div>
              <strong>{{ course.name }}</strong>
              <p>{{ course.subtitle || '系统化课程，带你从入门到实战' }}</p>
            </div>
          </div>
          <div class="order-line">
            <span>课程金额</span>
            <strong class="order-amount">¥{{ course.price }}</strong>
          </div>
          <div class="order-line">
            <span>订单号</span>
            <span>{{ pendingOrder?.orderNo }}</span>
          </div>
          <div class="order-line">
            <span>支付方式</span>
            <span>模拟支付（演示环境）</span>
          </div>
          <a-alert
            type="info"
            show-icon
            message="当前为演示支付：点击「模拟支付」即视为支付成功，不会产生真实扣款。"
          />
        </div>
      </a-modal>
    </div>
  </div>

  <div v-else class="page-container page-shell">
    <a-skeleton active :paragraph="{ rows: 10 }" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import DOMPurify from 'dompurify'
import {
  AppstoreOutlined,
  ArrowRightOutlined,
  BarChartOutlined,
  BgColorsOutlined,
  CheckCircleFilled,
  ClockCircleOutlined,
  CodeOutlined,
  DesktopOutlined,
  ExperimentOutlined,
  GlobalOutlined,
  HeartFilled,
  HeartOutlined,
  PlayCircleOutlined,
  ReadOutlined,
  RobotOutlined,
  StarFilled,
  TeamOutlined,
  UserOutlined
} from '@ant-design/icons-vue'
import { getCourseDetail } from '../../api/course'
import { enrollCourse } from '../../api/enrollment'
import { createOrder, payOrder } from '../../api/order'
import { addFavorite, removeFavorite } from '../../api/favorite'
import { deleteReview, getCourseReviews, submitReview } from '../../api/review'

const route = useRoute()
const router = useRouter()
const course = ref(null)
const activeChapters = ref([])
const submitting = ref(false)
const review = ref({ average: 0, count: 0, myReview: null, records: [] })
const reviewModal = ref(false)
const reviewForm = reactive({ rating: 5, content: '' })
const savingReview = ref(false)
const orderOpen = ref(false)
const paying = ref(false)
const pendingOrder = ref(null)

const palettes = [
  ['#6366f1', '#a855f7'],
  ['#0ea5e9', '#22d3ee'],
  ['#f97316', '#f43f5e'],
  ['#10b981', '#14b8a6']
]

const coverStyle = computed(() => {
  const palette = palettes[Number(course.value?.id || 0) % palettes.length]
  return { background: `linear-gradient(135deg, ${palette[0]}, ${palette[1]})` }
})

const safeDescription = computed(() =>
  DOMPurify.sanitize(course.value?.description || '暂无课程介绍')
)

const coverIcon = computed(() => {
  const text = `${course.value?.name || ''} ${course.value?.tags || ''}`.toLowerCase()
  if (text.includes('大模型') || text.includes('机器学习') || text.includes('ai')) return RobotOutlined
  if (text.includes('sql') || text.includes('数据') || text.includes('bi')) return BarChartOutlined
  if (text.includes('产品') || text.includes('增长') || text.includes('运营')) return AppstoreOutlined
  if (text.includes('沟通') || text.includes('面试') || text.includes('求职')) return TeamOutlined
  if (text.includes('英语')) return GlobalOutlined
  if (text.includes('java')) return CodeOutlined
  if (text.includes('python')) return ExperimentOutlined
  if (text.includes('vue') || text.includes('前端')) return DesktopOutlined
  if (text.includes('ui') || text.includes('设计') || text.includes('figma')) return BgColorsOutlined
  return ReadOutlined
})

const ratingText = computed(() => {
  const value = Number(course.value?.rating)
  return value > 0 ? value.toFixed(1) : '—'
})

const difficultyText = computed(() => ['', '入门', '中级', '高级'][course.value?.difficulty] || '入门')

const tagList = computed(() => {
  if (!course.value?.tags) return []
  return String(course.value.tags).split(',').filter(Boolean)
})

const priceText = computed(() => (Number(course.value?.price) === 0 ? '免费' : `¥${course.value?.price}`))

const priceHint = computed(() => {
  if (course.value?.enrolled) return '你已报名，继续完成课程吧'
  return Number(course.value?.price) === 0 ? '免费课程，报名后立即学习' : '报名后解锁全部课时与视频'
})

const actionText = computed(() => {
  if (!course.value) return ''
  if (course.value.enrolled) {
    const progress = course.value.progress || 0
    if (progress >= 100) return '再次学习'
    return progress > 0 ? '继续学习' : '开始学习'
  }
  return Number(course.value.price) === 0 ? '免费学习' : `立即购买 ${priceText.value}`
})

function formatDuration(seconds) {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  if (h > 0) return `${h}小时${m}分钟`
  return `${m}分钟`
}

async function fetchDetail() {
  try {
    const res = await getCourseDetail(route.params.id)
    course.value = res.data
    activeChapters.value = res.data.chapters?.map(chapter => chapter.id) || []
    await fetchReviews()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function fetchReviews() {
  try {
    const res = await getCourseReviews(route.params.id)
    review.value = res.data || { average: 0, count: 0, myReview: null, records: [] }
  } catch (e) {
    review.value = { average: 0, count: 0, myReview: null, records: [] }
  }
}

function initialOf(item) {
  const name = item.nickname || item.username || '学'
  return String(name).charAt(0).toUpperCase()
}

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : ''
}

async function toggleFavorite() {
  if (!course.value) return
  try {
    if (course.value.favorited) {
      await removeFavorite(course.value.id)
      course.value.favorited = false
      message.success('已取消收藏')
    } else {
      await addFavorite(course.value.id)
      course.value.favorited = true
      message.success('已收藏课程')
    }
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function openReview() {
  if (!course.value?.enrolled) {
    message.warning('报名后即可评价该课程')
    return
  }
  const mine = review.value.myReview
  reviewForm.rating = mine?.rating || 5
  reviewForm.content = mine?.content || ''
  reviewModal.value = true
}

async function saveReview() {
  if (!reviewForm.rating) {
    message.warning('请选择评分')
    return
  }
  savingReview.value = true
  try {
    await submitReview(route.params.id, {
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    message.success('评价已保存')
    reviewModal.value = false
    await fetchDetail()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    savingReview.value = false
  }
}

async function removeReview() {
  try {
    await deleteReview(route.params.id)
    message.success('评价已删除')
    await fetchDetail()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function handleEnroll() {
  if (!course.value) return
  if (course.value.enrolled) {
    router.push(`/learn/${course.value.id}`)
    return
  }
  if (Number(course.value.price) > 0) {
    await openOrder()
    return
  }
  submitting.value = true
  try {
    await enrollCourse(course.value.id)
    message.success('报名成功，开始学习吧')
    course.value.enrolled = true
    router.push(`/learn/${course.value.id}`)
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    submitting.value = false
  }
}

async function openOrder() {
  submitting.value = true
  try {
    const res = await createOrder(course.value.id)
    pendingOrder.value = res.data
    orderOpen.value = true
  } catch (e) {
    // 错误提示已由拦截器处理（例如免费课程、已报名）
  } finally {
    submitting.value = false
  }
}

async function confirmPay() {
  if (!pendingOrder.value) return
  paying.value = true
  try {
    await payOrder(pendingOrder.value.id)
    message.success('支付成功，课程已加入「我的课程」')
    orderOpen.value = false
    await fetchDetail()
    router.push(`/learn/${course.value.id}`)
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    paying.value = false
  }
}

onMounted(fetchDetail)
</script>

<style scoped>
.detail-page {
  padding-top: 28px;
}

.crumbs {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  font-size: 13px;
  color: var(--text-3);
}

.crumbs a:hover {
  color: var(--brand-600);
}

.crumbs .current {
  color: var(--text-2);
  max-width: 320px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-hero {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 32px;
  align-items: stretch;
  padding: 28px;
  border-radius: 26px;
  background: #fff;
  border: 1px solid var(--border);
  box-shadow: var(--shadow-sm);
}

.hero-cover {
  position: relative;
  min-height: 230px;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.12) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.12) 1px, transparent 1px);
  background-size: 28px 28px;
  mask-image: radial-gradient(circle at 70% 20%, #000, transparent 75%);
}

.cover-glow {
  position: absolute;
  width: 220px;
  height: 220px;
  right: -70px;
  bottom: -100px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.5), transparent 68%);
}

.cover-category {
  position: absolute;
  z-index: 2;
  top: 16px;
  left: 16px;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  backdrop-filter: blur(8px);
}

.hero-icon {
  position: relative;
  z-index: 1;
  font-size: 72px;
  color: rgba(255, 255, 255, 0.92);
  filter: drop-shadow(0 16px 30px rgba(15, 23, 42, 0.28));
}

.hero-cover-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-rating {
  position: absolute;
  z-index: 2;
  bottom: 16px;
  right: 16px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.28);
  color: #fbbf24;
  font-size: 12px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.hero-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.hero-info h1 {
  margin-top: 12px;
  font-size: 34px;
  line-height: 1.25;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.hero-sub {
  margin-top: 12px;
  color: var(--text-2);
  font-size: 15px;
  line-height: 1.8;
}

.hero-tags {
  margin-top: 18px;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 22px;
  margin-top: 24px;
  color: var(--text-2);
  font-size: 13px;
}

.hero-meta .anticon {
  margin-right: 5px;
  color: var(--brand-500);
}

.hero-meta .star {
  color: #f59e0b;
}

.detail-body {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 28px;
  margin-top: 28px;
  align-items: start;
}

.panel {
  padding: 26px 28px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: var(--shadow-sm);
}

.panel + .panel {
  margin-top: 22px;
}

.panel h2 {
  margin-bottom: 18px;
  font-size: 20px;
  font-weight: 780;
  letter-spacing: -0.02em;
}

.chapter-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  font-weight: 650;
}

.chapter-count {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-3);
}

.lesson-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 10px;
  border-radius: 10px;
  color: var(--text-2);
  font-size: 14px;
}

.lesson-row:hover {
  background: #f8fafc;
}

.lesson-icon {
  color: var(--brand-500);
}

.lesson-title {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.lesson-dur {
  font-size: 12px;
  color: var(--text-3);
}

.detail-aside {
  position: sticky;
  top: 96px;
}

.buy-card {
  padding: 24px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: 0 24px 50px -32px rgba(15, 23, 42, 0.35);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.price {
  font-size: 34px;
  font-weight: 850;
  letter-spacing: -0.03em;
  color: #e11d48;
}

.original {
  color: var(--text-3);
  font-size: 13px;
  text-decoration: line-through;
}

.price-hint {
  margin: 8px 0 18px;
  color: var(--text-3);
  font-size: 12px;
  line-height: 1.6;
}

.buy-btn {
  height: 48px;
  border-radius: 12px;
  font-size: 15px;
  margin-top: 6px;
}

.favorite-btn {
  height: 44px;
  margin-top: 10px;
  border-radius: 12px;
}

.favorite-btn.active {
  color: #e11d48;
  border-color: #fecdd3;
  background: #fff1f2;
}

.favorite-btn.active:hover {
  color: #e11d48 !important;
  border-color: #fda4af !important;
  background: #ffe4e6 !important;
}

.review-count {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3);
}

.review-head {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.review-head h2 {
  margin-bottom: 0;
}

.review-score {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-score strong {
  font-size: 30px;
  font-weight: 850;
  letter-spacing: -0.03em;
  color: var(--text-1);
}

.review-score :deep(.ant-rate) {
  font-size: 15px;
}

.review-list {
  display: grid;
  gap: 18px;
}

.review-item {
  display: flex;
  gap: 14px;
  padding-top: 18px;
  border-top: 1px solid var(--border);
}

.review-item:first-child {
  border-top: 0;
  padding-top: 0;
}

.review-body {
  flex: 1;
  min-width: 0;
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.review-meta strong {
  font-size: 14px;
}

.review-meta span {
  font-size: 12px;
  color: var(--text-3);
}

.review-stars {
  font-size: 12px;
  margin: 4px 0;
}

.review-body p {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-2);
}

.review-actions {
  margin-top: 4px;
}

.review-form {
  display: grid;
  gap: 16px;
  padding-top: 8px;
}

.review-form-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.review-form-row span {
  font-size: 13px;
  color: var(--text-2);
}

.perks {
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed rgba(15, 23, 42, 0.1);
  list-style: none;
  display: grid;
  gap: 11px;
}

.perks li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-2);
}

.perks .anticon {
  color: #10b981;
}

.teacher-card {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 18px;
  padding: 16px 18px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 18px;
  box-shadow: var(--shadow-sm);
  transition: border-color 0.2s ease, transform 0.2s ease;
}

.teacher-card:hover {
  border-color: var(--brand-200);
  transform: translateY(-1px);
}

.teacher-avatar {
  flex-shrink: 0;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  color: #fff;
  font-weight: 700;
}

.teacher-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.teacher-copy span {
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--text-3);
  text-transform: uppercase;
}

.teacher-copy strong {
  font-size: 15px;
  font-weight: 750;
  color: var(--text-1);
}

.teacher-copy p {
  font-size: 12px;
  color: var(--brand-600);
}

.order-box {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-course {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border-radius: 12px;
  background: #f8fafc;
}

.order-course img {
  width: 88px;
  height: 52px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.order-course strong {
  font-size: 14px;
}

.order-course p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3);
}

.order-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 13px;
  color: var(--text-2);
}

.order-amount {
  font-size: 18px;
  color: #ef4444;
}

.loading-wrap {
  padding: 100px 0;
  text-align: center;
}

@media (max-width: 960px) {
  .detail-hero {
    grid-template-columns: 1fr;
  }

  .hero-cover {
    min-height: 200px;
  }

  .detail-body {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
  }

  .hero-info h1 {
    font-size: 27px;
  }
}
</style>