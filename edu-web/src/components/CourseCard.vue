<template>
  <article
    class="course-card hover-lift"
    role="button"
    tabindex="0"
    @click="goDetail"
    @keyup.enter="goDetail"
  >
    <div class="card-cover" :style="coverStyle">
      <img
        v-if="course.coverImage"
        :src="course.coverImage"
        :alt="course.name"
        loading="lazy"
        decoding="async"
        class="cover-image"
      />
      <template v-else>
        <div class="cover-grid"></div>
        <div class="cover-glow"></div>
        <component :is="coverIcon" class="cover-icon" />
      </template>
      <span class="cover-chip">{{ categoryLabel }}</span>
      <span class="cover-price" :class="{ free: isFree }">{{ priceText }}</span>
    </div>

    <div class="card-body">
      <h3 class="card-title">{{ course.name }}</h3>
      <p class="card-desc">{{ course.subtitle || '系统化课程，带你从入门到实战' }}</p>

      <div class="card-meta">
        <span><TeamOutlined /> {{ course.studentCount || 0 }}</span>
        <span><StarFilled class="star" /> {{ ratingText }}</span>
        <span v-if="course.ratingCount"><MessageOutlined /> {{ course.ratingCount }} 评价</span>
        <span><ClockCircleOutlined /> {{ course.lessonCount || 0 }} 课时</span>
      </div>

      <div class="card-foot">
        <span class="price" :class="{ free: isFree }">{{ priceText }}</span>
        <span class="detail-link">查看详情 <ArrowRightOutlined /></span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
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
  MessageOutlined,
  ReadOutlined,
  RobotOutlined,
  StarFilled,
  TeamOutlined
} from '@ant-design/icons-vue'

const props = defineProps({
  course: { type: Object, required: true },
  categoryName: { type: String, default: '' }
})

const router = useRouter()

const palettes = [
  ['#6366f1', '#a855f7'],
  ['#0ea5e9', '#22d3ee'],
  ['#f97316', '#f43f5e'],
  ['#10b981', '#14b8a6'],
  ['#8b5cf6', '#ec4899']
]

const palette = computed(() => palettes[Number(props.course.id || 0) % palettes.length])

const coverStyle = computed(() => ({
  background: `linear-gradient(135deg, ${palette.value[0]}, ${palette.value[1]})`,
  '--glow': palette.value[1]
}))

const isFree = computed(() => Number(props.course.price) === 0)
const priceText = computed(() => (isFree.value ? '免费' : `¥${props.course.price}`))
const ratingText = computed(() => {
  const value = Number(props.course.rating)
  return value > 0 ? value.toFixed(1) : '—'
})

const coverIcon = computed(() => {
  const text = `${props.course.name || ''} ${props.course.tags || ''}`.toLowerCase()
  if (text.includes('大模型') || text.includes('ai') || text.includes('机器学习')) return RobotOutlined
  if (text.includes('sql') || text.includes('数据')) return BarChartOutlined
  if (text.includes('产品') || text.includes('增长') || text.includes('运营')) return AppstoreOutlined
  if (text.includes('沟通') || text.includes('面试') || text.includes('求职') || text.includes('职场')) return TeamOutlined
  if (text.includes('英语')) return GlobalOutlined
  if (text.includes('java')) return CodeOutlined
  if (text.includes('python')) return ExperimentOutlined
  if (text.includes('vue') || text.includes('前端')) return DesktopOutlined
  if (text.includes('ui') || text.includes('设计') || text.includes('figma')) return BgColorsOutlined
  return ReadOutlined
})

const categoryLabel = computed(() => {
  if (props.categoryName) return props.categoryName
  if (!props.course.tags) return '精品课程'
  return String(props.course.tags).split(',')[0]
})

function goDetail() {
  router.push(`/course/${props.course.id}`)
}
</script>

<style scoped>
.course-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  outline: none;
  min-width: 0;
}

.course-card:focus-visible {
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.28);
}

.card-cover {
  position: relative;
  height: 168px;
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
  background-size: 26px 26px;
  mask-image: radial-gradient(circle at 70% 20%, #000 0%, transparent 75%);
}

.cover-glow {
  position: absolute;
  width: 180px;
  height: 180px;
  right: -60px;
  bottom: -90px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.55), transparent 68%);
}

.cover-chip {
  position: absolute;
  z-index: 2;
  top: 14px;
  left: 14px;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  backdrop-filter: blur(8px);
  max-width: 60%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cover-price {
  position: absolute;
  z-index: 2;
  top: 14px;
  right: 14px;
  padding: 5px 11px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.28);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.cover-price.free {
  background: rgba(255, 255, 255, 0.92);
  color: #047857;
}

.cover-icon {
  position: relative;
  z-index: 1;
  font-size: 54px;
  color: rgba(255, 255, 255, 0.9);
  filter: drop-shadow(0 10px 22px rgba(15, 23, 42, 0.25));
  transition: transform 0.35s ease;
}

.cover-image {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.course-card:hover .cover-image {
  transform: scale(1.06);
}

.course-card:hover .cover-icon {
  transform: translateY(-4px) scale(1.08);
}

.card-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 18px 18px 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--text-1);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 46px;
}

.card-desc {
  margin-top: 6px;
  color: var(--text-2);
  font-size: 13px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 42px;
}

.card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 14px;
  color: var(--text-3);
  font-size: 12px;
}

.card-meta .anticon {
  margin-right: 4px;
}

.card-meta .star {
  color: #f59e0b;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed rgba(15, 23, 42, 0.08);
}

.price {
  font-size: 18px;
  font-weight: 800;
  color: #e11d48;
  letter-spacing: -0.02em;
}

.price.free {
  color: #059669;
}

.detail-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--brand-600);
  font-size: 13px;
  font-weight: 600;
  transition: gap 0.25s ease;
}

.course-card:hover .detail-link {
  gap: 8px;
}
</style>