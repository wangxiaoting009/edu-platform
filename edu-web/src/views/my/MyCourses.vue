<template>
  <div class="my-page page-shell">
    <div class="page-container">
      <div class="my-head">
        <div>
          <span class="eyebrow">MY LEARNING</span>
          <h1>我的课程</h1>
          <p>共 {{ total }} 门课程，保持节奏，每天进步一点点。</p>
        </div>
        <a-button size="large" class="browse-btn" @click="$router.push('/courses')">
          去选课 <ArrowRightOutlined />
        </a-button>
      </div>

      <div v-if="loading" class="my-grid">
        <div v-for="index in 6" :key="index" class="my-card my-skeleton">
          <div class="my-sk-cover shimmer"></div>
          <div class="my-sk-body">
            <div class="sk-line w-70 shimmer"></div>
            <div class="sk-line w-45 shimmer"></div>
            <div class="sk-line w-90 shimmer"></div>
          </div>
        </div>
      </div>

      <div v-else-if="list.length" class="my-grid">
          <article
            v-for="item in list"
            :key="item.courseId"
            class="my-card hover-lift"
            @click="continueLearning(item)"
          >
            <div class="my-cover" :style="coverStyle(item)">
              <img
                v-if="item.coverImage"
                :src="item.coverImage"
                :alt="item.courseName"
                loading="lazy"
                decoding="async"
                class="my-cover-img"
              />
              <template v-else>
                <span class="my-grid-bg"></span>
                <component :is="iconFor(item)" class="my-cover-icon" />
              </template>
              <span class="my-badge" :class="{ done: (item.progress || 0) >= 100 }">
                {{ progressText(item) }}
              </span>
            </div>

            <div class="my-body">
              <h3>{{ item.courseName }}</h3>
              <p>{{ item.subtitle || '继续完成你的学习计划' }}</p>
              <a-progress :percent="item.progress || 0" size="small" />
              <div class="my-foot">
                <span>{{ item.lessonCount || 0 }} 课时</span>
                <a-button type="primary" size="small">
                  {{ (item.progress || 0) >= 100 ? '再次学习' : '继续学习' }}
                </a-button>
              </div>
            </div>
          </article>
        </div>

      <div v-else class="my-empty">
          <a-empty description="还没有报名课程">
            <a-button type="primary" size="large" @click="$router.push('/courses')">
              去逛逛课程中心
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
import {
  AppstoreOutlined,
  ArrowRightOutlined,
  BarChartOutlined,
  BgColorsOutlined,
  CodeOutlined,
  CompassOutlined,
  DesktopOutlined,
  ExperimentOutlined,
  GlobalOutlined,
  ReadOutlined,
  RobotOutlined,
  TeamOutlined
} from '@ant-design/icons-vue'
import { listMyCourses } from '../../api/enrollment'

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
  if (text.includes('ui') || text.includes('设计')) return BgColorsOutlined
  if (text.includes('语言')) return CompassOutlined
  return ReadOutlined
}

function progressText(item) {
  const progress = item.progress || 0
  if (progress >= 100) return '已完成'
  if (progress > 0) return `学习中 ${progress}%`
  return '未开始'
}

async function fetch() {
  loading.value = true
  try {
    const res = await listMyCourses({ page: page.value, size: pageSize.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function continueLearning(item) {
  router.push(`/learn/${item.courseId}`)
}

onMounted(fetch)
</script>

<style scoped>
.my-page {
  padding-top: 44px;
}

.my-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 32px;
}

.my-head h1 {
  margin-top: 10px;
  font-size: 38px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.my-head p {
  margin-top: 8px;
  color: var(--text-2);
  font-size: 14px;
}

.browse-btn {
  background: #fff;
  border-color: var(--border);
}

.my-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.my-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
  cursor: pointer;
}

.my-cover {
  position: relative;
  height: 120px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.my-grid-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.12) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.12) 1px, transparent 1px);
  background-size: 24px 24px;
  mask-image: radial-gradient(circle at 70% 20%, #000, transparent 75%);
}

.my-cover-icon {
  position: relative;
  z-index: 1;
  font-size: 42px;
  color: rgba(255, 255, 255, 0.9);
  filter: drop-shadow(0 10px 20px rgba(15, 23, 42, 0.25));
  transition: transform 0.3s ease;
}

.my-cover-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.my-card:hover .my-cover-img {
  transform: scale(1.06);
}

.my-card:hover .my-cover-icon {
  transform: translateY(-4px) scale(1.08);
}

.my-badge {
  position: absolute;
  z-index: 2;
  top: 14px;
  right: 14px;
  padding: 5px 11px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.26);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.my-badge.done {
  background: rgba(255, 255, 255, 0.92);
  color: #047857;
}

.my-body {
  padding: 18px;
}

.my-body h3 {
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.my-body p {
  margin: 6px 0 14px;
  color: var(--text-3);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.my-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  color: var(--text-3);
  font-size: 12px;
}

.my-empty {
  padding: 72px 0;
  background: #fff;
  border: 1px dashed rgba(15, 23, 42, 0.12);
  border-radius: 24px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

.my-skeleton {
  cursor: default;
}

.my-sk-cover {
  height: 120px;
}

.my-sk-body {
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

.w-90 {
  width: 90%;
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

@media (max-width: 720px) {
  .my-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .my-head h1 {
    font-size: 30px;
  }
}
</style>