<template>
  <div class="favorites-page page-shell">
    <div class="page-container">
      <div class="fav-head">
        <div>
          <span class="eyebrow">MY FAVORITES</span>
          <h1>我的收藏</h1>
          <p>共 {{ total }} 门收藏课程，随时回来继续看。</p>
        </div>
        <a-button size="large" class="browse-btn" @click="$router.push('/courses')">
          去发现更多 <ArrowRightOutlined />
        </a-button>
      </div>

      <div v-if="loading" class="fav-grid">
        <div v-for="index in 6" :key="index" class="fav-card fav-skeleton">
          <div class="fav-sk-cover shimmer"></div>
          <div class="fav-sk-body">
            <div class="sk-line w-70 shimmer"></div>
            <div class="sk-line w-45 shimmer"></div>
          </div>
        </div>
      </div>

      <div v-else-if="list.length" class="fav-grid">
        <article
          v-for="item in list"
          :key="item.courseId"
          class="fav-card hover-lift"
          @click="openCourse(item)"
        >
          <div class="fav-cover" :style="coverStyle(item)">
            <img
              v-if="item.coverImage"
              :src="item.coverImage"
              :alt="item.courseName"
              loading="lazy"
              decoding="async"
              class="fav-cover-img"
            />
            <template v-else>
              <span class="fav-grid-bg"></span>
              <component :is="iconFor(item)" class="fav-cover-icon" />
            </template>
            <span class="fav-badge">{{ priceText(item) }}</span>
          </div>

          <div class="fav-body">
            <h3>{{ item.courseName }}</h3>
            <p>{{ item.subtitle || '暂无课程描述' }}</p>
            <div class="fav-meta">
              <span><StarFilled class="star" /> {{ ratingText(item) }}</span>
              <span><ClockCircleOutlined /> {{ item.lessonCount || 0 }} 课时</span>
              <span>{{ item.studentCount || 0 }} 人在学</span>
            </div>
            <div class="fav-foot">
              <span class="fav-date">收藏于 {{ formatDate(item.favoritedAt) }}</span>
              <a-button size="small" type="link" danger @click.stop="unfavorite(item)">
                <HeartFilled /> 取消收藏
              </a-button>
            </div>
          </div>
        </article>
      </div>

      <div v-else class="fav-empty">
        <a-empty description="还没有收藏课程">
          <a-button type="primary" size="large" @click="$router.push('/courses')">
            去课程中心逛逛
          </a-button>
        </a-empty>
      </div>

      <div v-if="total > pageSize" class="pagination-wrap">
        <a-pagination
          v-model:current="page"
          v-model:page-size="pageSize"
          :total="total"
          show-size-changer
          @change="fetch"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  AppstoreOutlined,
  ArrowRightOutlined,
  BarChartOutlined,
  BgColorsOutlined,
  ClockCircleOutlined,
  CodeOutlined,
  DesktopOutlined,
  ExperimentOutlined,
  GlobalOutlined,
  HeartFilled,
  ReadOutlined,
  RobotOutlined,
  StarFilled,
  TeamOutlined
} from '@ant-design/icons-vue'
import { listMyFavorites, removeFavorite } from '../../api/favorite'

const router = useRouter()
const list = ref([])
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const loading = ref(false)

const palettes = [
  ['#6366f1', '#a855f7'],
  ['#0ea5e9', '#22d3ee'],
  ['#f97316', '#f43f5e'],
  ['#10b981', '#14b8a6']
]

function coverStyle(item) {
  const palette = palettes[Number(item.courseId || 0) % palettes.length]
  return { background: `linear-gradient(135deg, ${palette[0]}, ${palette[1]})` }
}

function iconFor(item) {
  const text = `${item.courseName || ''}`.toLowerCase()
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
}

function priceText(item) {
  return Number(item.price) === 0 ? '免费' : `¥${item.price}`
}

function ratingText(item) {
  const value = Number(item.rating)
  return value > 0 ? value.toFixed(1) : '—'
}

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '-'
}

async function fetch() {
  loading.value = true
  try {
    const res = await listMyFavorites({ page: page.value, size: pageSize.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function openCourse(item) {
  router.push(`/course/${item.courseId}`)
}

async function unfavorite(item) {
  try {
    await removeFavorite(item.courseId)
    message.success('已取消收藏')
    fetch()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

onMounted(fetch)
</script>

<style scoped>
.fav-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 32px;
}

.fav-head h1 {
  margin-top: 10px;
  font-size: 38px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.fav-head p {
  margin-top: 8px;
  color: var(--text-2);
  font-size: 14px;
}

.browse-btn {
  background: #fff;
  border-color: var(--border);
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.fav-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
  cursor: pointer;
}

.fav-cover {
  position: relative;
  height: 120px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.fav-grid-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.12) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.12) 1px, transparent 1px);
  background-size: 24px 24px;
  mask-image: radial-gradient(circle at 70% 20%, #000, transparent 75%);
}

.fav-cover-icon {
  position: relative;
  z-index: 1;
  font-size: 42px;
  color: rgba(255, 255, 255, 0.9);
  filter: drop-shadow(0 10px 20px rgba(15, 23, 42, 0.25));
  transition: transform 0.3s ease;
}

.fav-cover-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.fav-card:hover .fav-cover-img {
  transform: scale(1.06);
}

.fav-card:hover .fav-cover-icon {
  transform: translateY(-4px) scale(1.08);
}

.fav-badge {
  position: absolute;
  z-index: 2;
  top: 14px;
  right: 14px;
  padding: 5px 11px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--text-1);
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.fav-body {
  padding: 18px;
}

.fav-body h3 {
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-body p {
  margin: 6px 0 12px;
  color: var(--text-3);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: var(--text-3);
  font-size: 12px;
}

.fav-meta .anticon {
  margin-right: 4px;
}

.fav-meta .star {
  color: #f59e0b;
}

.fav-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px dashed rgba(15, 23, 42, 0.08);
}

.fav-date {
  color: var(--text-3);
  font-size: 11px;
}

.fav-empty {
  padding: 72px 0;
  background: #fff;
  border: 1px dashed rgba(15, 23, 42, 0.12);
  border-radius: 24px;
}

.fav-skeleton {
  cursor: default;
}

.fav-sk-cover {
  height: 120px;
}

.fav-sk-body {
  padding: 18px;
}

.sk-line {
  height: 12px;
  border-radius: 6px;
  margin-bottom: 12px;
}

.w-70 {
  width: 70%;
}

.w-45 {
  width: 45%;
}

.shimmer {
  background: linear-gradient(90deg, #eef1f6 25%, #f7f9fc 37%, #eef1f6 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

@keyframes shimmer {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

@media (max-width: 720px) {
  .fav-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .fav-head h1 {
    font-size: 30px;
  }
}
</style>