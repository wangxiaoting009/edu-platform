<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg">
        <span class="orb orb-a"></span>
        <span class="orb orb-b"></span>
        <span class="orb orb-c"></span>
        <span class="hero-grid"></span>
      </div>

      <div class="page-container hero-inner">
        <div class="hero-copy">
          <span class="eyebrow fade-up">LEARN · BUILD · GROW</span>
          <h1 class="hero-title fade-up">
            把热爱变成<span class="gradient-text">能力</span><br />
            从一门好课开始
          </h1>
          <p class="hero-sub fade-up">
            精选实战课程、清晰的学习路径、可追踪的进度。跟着行业老师，系统掌握一项真正能用的技能。
          </p>

          <div class="hero-search fade-up">
            <a-input-search
              v-model:value="keyword"
              size="large"
              placeholder="搜索课程、技术栈或关键词..."
              enter-button="搜索"
              @search="goSearch"
            />
            <div class="hot-tags">
              <span>热门：</span>
              <button v-for="tag in hotTags" :key="tag" @click="goSearch(tag)">{{ tag }}</button>
            </div>
          </div>

          <div class="hero-actions fade-up">
            <a-button type="primary" size="large" @click="router.push('/courses')">
              浏览全部课程 <ArrowRightOutlined />
            </a-button>
            <a-button size="large" class="ghost-btn" @click="goTeacher">
              <ReadOutlined /> 我要当讲师
            </a-button>
          </div>

          <div class="hero-stats fade-up">
            <div>
              <strong>{{ stats.courses }}<em>+</em></strong>
              <span>精品课程</span>
            </div>
            <div>
              <strong>{{ stats.students }}<em>+</em></strong>
              <span>学习人次</span>
            </div>
            <div>
              <strong>{{ stats.lessons }}<em>+</em></strong>
              <span>实战课时</span>
            </div>
          </div>
        </div>

        <div class="hero-visual fade-up">
          <div class="visual-card">
            <div class="visual-top">
              <span class="live-dot"></span> LIVE COURSE
            </div>
            <h3>Java 全栈实战</h3>
            <p>从基础语法到项目部署</p>
            <div class="visual-progress"><span></span></div>
            <div class="visual-meta">
              <span>72% 完成</span>
              <span>12 课时</span>
            </div>
            <div class="visual-avatars">
              <i>J</i><i>P</i><i>V</i><i>+</i>
            </div>
          </div>
          <div class="float-pill pill-1"><StarFilled /> 4.8 学员评分</div>
          <div class="float-pill pill-2"><TeamOutlined /> {{ stats.students }}+ 学员</div>
          <div class="float-pill pill-3"><PlayCircleFilled /> 随时回看</div>
        </div>
      </div>
    </section>

    <!-- Continue learning -->
    <section v-if="continueList.length" class="section page-container">
      <div class="section-head">
        <div>
          <span class="eyebrow">KEEP GOING</span>
          <h2 class="section-title">继续学习</h2>
          <p class="section-sub">你报名的课程，接着上次的进度继续</p>
        </div>
        <router-link to="/my/courses" class="link-more">全部课程 <ArrowRightOutlined /></router-link>
      </div>

      <div class="continue-grid">
        <article
          v-for="item in continueList"
          :key="item.courseId"
          class="continue-card hover-lift"
          @click="goLearn(item)"
        >
          <div class="continue-cover">
            <img
              v-if="item.coverImage"
              :src="item.coverImage"
              :alt="item.courseName"
              loading="lazy"
              decoding="async"
              class="continue-img"
            />
            <component v-else :is="continueIcon(item)" />
          </div>
          <div class="continue-body">
            <h3>{{ item.courseName }}</h3>
            <p>{{ item.subtitle || '继续完成你的学习计划' }}</p>
            <a-progress :percent="item.progress || 0" size="small" />
            <div class="continue-foot">
              <span>{{ item.progress || 0 }}% · {{ item.lessonCount || 0 }} 课时</span>
              <a-button type="primary" size="small">
                {{ (item.progress || 0) >= 100 ? '再次学习' : '继续学习' }}
              </a-button>
            </div>
          </div>
        </article>
      </div>
    </section>

    <!-- Categories -->
    <section class="section page-container">
      <div class="section-head">
        <div>
          <span class="eyebrow">EXPLORE</span>
          <h2 class="section-title">按方向探索</h2>
          <p class="section-sub">从你感兴趣的方向开始，找到适合自己的学习路径</p>
        </div>
        <router-link to="/courses" class="link-more">全部分类 <ArrowRightOutlined /></router-link>
      </div>

      <div class="category-grid">
        <button
          v-for="(cat, index) in parents"
          :key="cat.id"
          class="category-card hover-lift"
          :style="{ '--cat-color': categoryColors[index % categoryColors.length] }"
          @click="goCategory(cat.id)"
        >
          <span class="category-icon"><component :is="categoryIcon(cat)" /></span>
          <span class="category-name">{{ cat.name }}</span>
          <span class="category-children">{{ childNames(cat.id) }}</span>
          <ArrowRightOutlined class="category-arrow" />
        </button>
      </div>
    </section>

    <!-- Featured -->
    <section class="section page-container">
      <div class="section-head">
        <div>
          <span class="eyebrow">CURATED FOR YOU</span>
          <h2 class="section-title">精选课程</h2>
          <p class="section-sub">从实战出发，学完就能用</p>
        </div>
        <router-link to="/courses" class="link-more">查看全部 <ArrowRightOutlined /></router-link>
      </div>

      <div v-if="loading" class="course-grid">
        <CourseCardSkeleton v-for="index in 8" :key="index" />
      </div>
      <div v-else-if="featured.length" class="course-grid">
        <CourseCard
          v-for="course in featured"
          :key="course.id"
          :course="course"
          :category-name="categoryName(course.categoryId)"
        />
      </div>
      <a-empty v-else description="暂无课程" />
    </section>

    <!-- Value props -->
    <section class="section page-container">
      <div class="section-head center">
        <div>
          <span class="eyebrow">WHY US</span>
          <h2 class="section-title">为什么选择云课堂</h2>
          <p class="section-sub">不只是看视频，而是完整的学习体验</p>
        </div>
      </div>

      <div class="value-grid">
        <div v-for="item in values" :key="item.title" class="value-card">
          <span class="value-icon"><component :is="item.icon" /></span>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>
    </section>

    <!-- FAQ -->
    <section id="faq" class="section page-container">
      <div class="section-head center">
        <div>
          <span class="eyebrow">FAQ</span>
          <h2 class="section-title">常见问题</h2>
          <p class="section-sub">关于报名、学习和讲师入驻</p>
        </div>
      </div>

      <div class="faq-card">
        <a-collapse v-model:activeKey="activeFaq" ghost expand-icon-position="end">
          <a-collapse-panel v-for="(item, index) in faqs" :key="String(index)" :header="item.q">
            <p>{{ item.a }}</p>
          </a-collapse-panel>
        </a-collapse>
      </div>
    </section>

    <!-- About -->
    <section id="about" class="section page-container">
      <div class="about-card">
        <div class="about-copy">
          <span class="eyebrow">ABOUT YUNCLASS</span>
          <h2>让优质教育<br /><span class="gradient-text">触手可及</span></h2>
          <p>
            云课堂希望把复杂的知识拆成可以上手的路径：清晰的大纲、可追踪的进度、真实的项目练习，
            让每一次学习都能积累成看得见的能力。
          </p>

          <ul class="about-points">
            <li><CheckCircleFilled /> 课程结构清晰，按章节循序渐进</li>
            <li><CheckCircleFilled /> 学习进度可视化，随时接着学</li>
            <li><CheckCircleFilled /> 教师与管理员工具链完整</li>
          </ul>

          <div class="about-actions">
            <a-button type="primary" size="large" @click="router.push('/courses')">
              开始探索 <ArrowRightOutlined />
            </a-button>
            <a-button size="large" class="about-ghost" @click="goTeacher">成为讲师</a-button>
          </div>
        </div>

        <div class="about-visual">
          <div class="about-stat">
            <strong>{{ parents.length }}</strong>
            <span>学习方向</span>
          </div>
          <div class="about-stat">
            <strong>{{ stats.courses }}+</strong>
            <span>精品课程</span>
          </div>
          <div class="about-stat">
            <strong>{{ stats.students }}+</strong>
            <span>学习人次</span>
          </div>
          <div class="about-stat">
            <strong>{{ stats.lessons }}+</strong>
            <span>实战课时</span>
          </div>
          <p class="about-quote">“把复杂的知识，讲成可以上手的技能。”</p>
        </div>
      </div>
    </section>

    <!-- CTA -->
    <section class="page-container">
      <div class="cta-banner">
        <div class="cta-copy">
          <span class="eyebrow light">BECOME A MENTOR</span>
          <h2>把你的经验，变成别人的路径</h2>
          <p>创建课程、上传章节与课时，用一套顺手的工具分享你的专长。</p>
        </div>
        <a-button size="large" class="cta-btn" @click="goTeacher">
          开始创作 <ArrowRightOutlined />
        </a-button>
        <span class="cta-ring ring-1"></span>
        <span class="cta-ring ring-2"></span>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  AppstoreOutlined,
  ArrowRightOutlined,
  BarChartOutlined,
  BgColorsOutlined,
  CheckCircleFilled,
  CodeOutlined,
  CompassOutlined,
  GlobalOutlined,
  LineChartOutlined,
  PlayCircleFilled,
  ReadOutlined,
  RobotOutlined,
  StarFilled,
  TeamOutlined,
  ThunderboltOutlined,
  TrophyOutlined
} from '@ant-design/icons-vue'
import CourseCard from '../../components/CourseCard.vue'
import CourseCardSkeleton from '../../components/CourseCardSkeleton.vue'
import { getCategoryTree, listCourses } from '../../api/course'
import { listMyCourses } from '../../api/enrollment'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const keyword = ref('')
const loading = ref(false)
const allCourses = ref([])
const categories = ref([])
const continueList = ref([])

const hotTags = ['Java', 'Python', 'Vue3', 'UI 设计']
const categoryColors = ['#6366f1', '#ec4899', '#0ea5e9', '#f59e0b', '#8b5cf6', '#10b981', '#f97316', '#14b8a6']

const activeFaq = ref(['0'])

const faqs = [
  {
    q: '课程可以永久回看吗？',
    a: '报名后即可在“我的课程”中随时回看，学习进度会自动保存，下次打开可以接着上次的位置继续。'
  },
  {
    q: '学习进度是怎么记录的？',
    a: '每节课的完成状态和最近学习位置都会保存。视频播放时会自动上报进度，也可以手动标记为已学完。'
  },
  {
    q: '如何成为讲师？',
    a: '注册账号后联系管理员将角色升级为教师，重新登录即可进入教师工作台，创建课程、章节和课时。'
  },
  {
    q: '付费课程支持退款吗？',
    a: '当前项目为演示环境，付费流程为模拟支付；正式接入支付后会在购买页补充完整的退款规则。'
  }
]

const values = [
  {
    icon: CompassOutlined,
    title: '体系化路径',
    desc: '从入门到进阶，章节与课时层层递进，不再零散地拼知识。'
  },
  {
    icon: ThunderboltOutlined,
    title: '实战驱动',
    desc: '围绕真实项目组织内容，学到的每个知识点都能落到代码里。'
  },
  {
    icon: LineChartOutlined,
    title: '进度可追踪',
    desc: '学习进度自动记录，打开就能接着上次的位置继续。'
  }
]

const parents = computed(() => categories.value.filter(item => item.parentId === 0))

const featured = computed(() =>
  [...allCourses.value]
    .sort((a, b) => {
      const ratingDiff = (Number(b.rating) || 0) - (Number(a.rating) || 0)
      if (ratingDiff !== 0) return ratingDiff
      return (Number(b.studentCount) || 0) - (Number(a.studentCount) || 0)
    })
    .slice(0, 8)
)

const stats = computed(() => {
  const courses = allCourses.value.length
  const students = allCourses.value.reduce((sum, item) => sum + (Number(item.studentCount) || 0), 0)
  const lessons = allCourses.value.reduce((sum, item) => sum + (Number(item.lessonCount) || 0), 0)
  return { courses, students, lessons }
})

function categoryName(id) {
  return categories.value.find(item => item.id === id)?.name || ''
}

function childNames(parentId) {
  const names = categories.value
    .filter(item => item.parentId === parentId)
    .map(item => item.name)
    .slice(0, 3)
  return names.length ? names.join(' · ') : '探索更多'
}

function categoryIcon(cat) {
  const name = cat.name || ''
  if (name.includes('人工智能')) return RobotOutlined
  if (name.includes('数据')) return BarChartOutlined
  if (name.includes('产品')) return AppstoreOutlined
  if (name.includes('职场')) return TeamOutlined
  if (name.includes('编程')) return CodeOutlined
  if (name.includes('设计')) return BgColorsOutlined
  if (name.includes('语言')) return GlobalOutlined
  if (name.includes('考试')) return TrophyOutlined
  return ReadOutlined
}

function continueIcon(item) {
  const text = `${item.courseName || ''}`.toLowerCase()
  if (text.includes('java')) return CodeOutlined
  if (text.includes('python')) return ThunderboltOutlined
  if (text.includes('vue') || text.includes('前端')) return CompassOutlined
  return ReadOutlined
}

async function fetchData() {
  loading.value = true
  try {
    const [courseRes, categoryRes] = await Promise.all([
      listCourses({ page: 1, size: 100, sort: 'newest' }),
      getCategoryTree()
    ])
    allCourses.value = courseRes.data.records || []
    categories.value = categoryRes.data || []
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

async function fetchContinue() {
  if (!userStore.isLoggedIn) return
  try {
    const res = await listMyCourses({ page: 1, size: 3 })
    continueList.value = res.data.records || []
  } catch (e) {
    continueList.value = []
  }
}

function goSearch(value) {
  const text = (typeof value === 'string' ? value : keyword.value).trim()
  router.push({ path: '/courses', query: text ? { keyword: text } : {} })
}

function goCategory(id) {
  router.push({ path: '/courses', query: { categoryId: id } })
}

function goLearn(item) {
  router.push(`/learn/${item.courseId}`)
}

function goTeacher() {
  router.push(userStore.isTeacher ? '/teacher/courses' : '/register')
}

async function scrollToHash() {
  if (!route.hash) return
  await nextTick()
  const target = document.querySelector(route.hash)
  if (target) {
    window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 88, behavior: 'auto' })
  }
}

onMounted(async () => {
  await fetchData()
  await fetchContinue()
  scrollToHash()
})
</script>

<style scoped>
.home {
  overflow: hidden;
}

/* ---------- Hero ---------- */
.hero {
  position: relative;
  padding: 72px 0 88px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.55;
}

.orb-a {
  width: 520px;
  height: 520px;
  top: -220px;
  right: -120px;
  background: radial-gradient(circle at 30% 30%, rgba(99, 102, 241, 0.45), transparent 65%);
  animation: float 9s ease-in-out infinite;
}

.orb-b {
  width: 420px;
  height: 420px;
  bottom: -220px;
  left: -120px;
  background: radial-gradient(circle at 60% 40%, rgba(236, 72, 153, 0.35), transparent 65%);
  animation: float 11s ease-in-out infinite reverse;
}

.orb-c {
  width: 260px;
  height: 260px;
  top: 30%;
  left: 42%;
  background: radial-gradient(circle, rgba(14, 165, 233, 0.22), transparent 65%);
  animation: float 13s ease-in-out infinite;
}

.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.035) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse at 50% 30%, #000 10%, transparent 70%);
}

.hero-inner {
  position: relative;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 56px;
  align-items: center;
}

.hero-copy {
  max-width: 640px;
}

.hero-title {
  margin-top: 18px;
  font-size: 58px;
  line-height: 1.08;
  font-weight: 850;
  letter-spacing: -0.035em;
  color: var(--text-1);
}

.hero-sub {
  margin-top: 22px;
  max-width: 520px;
  font-size: 16px;
  line-height: 1.85;
  color: var(--text-2);
}

.hero-search {
  margin-top: 30px;
  max-width: 540px;
}

.hero-search :deep(.ant-input-search) {
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 18px 40px -24px rgba(15, 23, 42, 0.35);
}

.hero-search :deep(.ant-input-affix-wrapper) {
  padding: 10px 16px;
  background: #fff;
}

.hero-search :deep(.ant-input) {
  font-size: 15px;
}

.hero-search :deep(.ant-input-search-button) {
  height: 48px;
  padding: 0 22px;
  font-weight: 700;
}

.hot-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  font-size: 12px;
  color: var(--text-3);
}

.hot-tags button {
  border: 0;
  background: transparent;
  color: var(--text-2);
  font-size: 12px;
  cursor: pointer;
  padding: 3px 8px;
  border-radius: 999px;
}

.hot-tags button:hover {
  background: var(--brand-50);
  color: var(--brand-600);
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin-top: 28px;
}

.ghost-btn {
  background: rgba(255, 255, 255, 0.75);
  border-color: rgba(15, 23, 42, 0.1);
}

.hero-stats {
  display: flex;
  gap: 44px;
  margin-top: 44px;
}

.hero-stats div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hero-stats strong {
  font-size: 28px;
  font-weight: 850;
  letter-spacing: -0.03em;
  color: var(--text-1);
}

.hero-stats em {
  font-style: normal;
  color: var(--brand-600);
  font-size: 18px;
  margin-left: 2px;
}

.hero-stats span {
  font-size: 12px;
  color: var(--text-3);
}

/* Hero visual */
.hero-visual {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 420px;
}

.visual-card {
  position: relative;
  width: min(360px, 100%);
  padding: 26px;
  border-radius: 26px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.92), rgba(255, 255, 255, 0.72));
  border: 1px solid rgba(255, 255, 255, 0.75);
  box-shadow: 0 34px 70px -34px rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(20px);
  transform: rotate(-3deg);
}

.visual-top {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.18em;
  color: var(--brand-600);
}

.live-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.16);
}

.visual-card h3 {
  margin-top: 18px;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.visual-card p {
  margin-top: 6px;
  font-size: 13px;
  color: var(--text-2);
}

.visual-progress {
  margin-top: 24px;
  height: 8px;
  border-radius: 999px;
  background: #eef2ff;
  overflow: hidden;
}

.visual-progress span {
  display: block;
  height: 100%;
  width: 72%;
  border-radius: inherit;
  background: linear-gradient(90deg, #6366f1, #a855f7);
}

.visual-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
  color: var(--text-3);
}

.visual-avatars {
  display: flex;
  margin-top: 22px;
}

.visual-avatars i {
  width: 30px;
  height: 30px;
  margin-right: -8px;
  border-radius: 50%;
  border: 2px solid #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-style: normal;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #6366f1, #a855f7);
}

.visual-avatars i:nth-child(2) {
  background: linear-gradient(135deg, #0ea5e9, #22d3ee);
}

.visual-avatars i:nth-child(3) {
  background: linear-gradient(135deg, #f97316, #f43f5e);
}

.visual-avatars i:nth-child(4) {
  background: #f1f5f9;
  color: var(--text-2);
}

.float-pill {
  position: absolute;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 9px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 16px 32px -18px rgba(15, 23, 42, 0.35);
  font-size: 12px;
  font-weight: 600;
  color: var(--text-1);
  backdrop-filter: blur(12px);
  animation: float 6s ease-in-out infinite;
}

.pill-1 {
  top: 26px;
  right: 0;
  color: #b45309;
}

.pill-2 {
  bottom: 64px;
  left: -10px;
  animation-delay: 1.2s;
}

.pill-3 {
  bottom: -6px;
  right: 20px;
  animation-delay: 2.1s;
  color: var(--brand-600);
}

/* ---------- Sections ---------- */
.section {
  padding-top: 56px;
}

.section-head.center {
  justify-content: center;
  text-align: center;
}

.link-more {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--brand-600);
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
}

.link-more:hover {
  gap: 10px;
}

.continue-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.continue-card {
  display: flex;
  gap: 16px;
  padding: 18px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 18px;
  cursor: pointer;
}

.continue-cover {
  width: 82px;
  height: 82px;
  flex-shrink: 0;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 30px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  box-shadow: 0 14px 26px -16px rgba(99, 102, 241, 0.8);
}

.continue-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.continue-body {
  flex: 1;
  min-width: 0;
}

.continue-body h3 {
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.continue-body p {
  margin: 5px 0 10px;
  font-size: 12px;
  color: var(--text-3);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.continue-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  font-size: 12px;
  color: var(--text-3);
}

/* Categories */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 18px;
}

.category-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  padding: 24px;
  border-radius: 20px;
  border: 1px solid var(--border);
  background: #fff;
  text-align: left;
  cursor: pointer;
  overflow: hidden;
}

.category-card::after {
  content: '';
  position: absolute;
  width: 120px;
  height: 120px;
  right: -40px;
  top: -40px;
  border-radius: 50%;
  background: color-mix(in srgb, var(--cat-color) 14%, transparent);
}

.category-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
  color: var(--cat-color);
  background: color-mix(in srgb, var(--cat-color) 12%, #fff);
}

.category-name {
  margin-top: 6px;
  font-size: 17px;
  font-weight: 750;
  color: var(--text-1);
}

.category-children {
  font-size: 12px;
  color: var(--text-3);
}

.category-arrow {
  position: absolute;
  right: 22px;
  bottom: 22px;
  color: var(--cat-color);
  opacity: 0.6;
  transition: transform 0.25s ease;
}

.category-card:hover .category-arrow {
  transform: translateX(4px);
}

/* Value props */
.value-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.value-card {
  padding: 30px 26px;
  border-radius: 20px;
  background: linear-gradient(180deg, #fff, #fbfcff);
  border: 1px solid var(--border);
  text-align: center;
}

.value-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 18px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: var(--brand-600);
  background: var(--brand-50);
}

.value-card h3 {
  font-size: 17px;
  font-weight: 750;
}

.value-card p {
  margin-top: 10px;
  font-size: 13px;
  line-height: 1.8;
  color: var(--text-2);
}

/* FAQ */
.faq-card {
  max-width: 860px;
  margin: 0 auto;
  padding: 8px 26px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: var(--shadow-sm);
}

.faq-card :deep(.ant-collapse-header) {
  padding: 18px 4px !important;
  font-size: 15px;
  font-weight: 650;
  color: var(--text-1);
}

.faq-card :deep(.ant-collapse-content-box) {
  padding: 0 4px 18px !important;
  color: var(--text-2);
  font-size: 14px;
  line-height: 1.8;
}

.faq-card :deep(.ant-collapse-item) {
  border-bottom-color: var(--border);
}

.faq-card :deep(.ant-collapse-item:last-child) {
  border-bottom: 0;
}

/* About */
.about-card {
  position: relative;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 48px;
  padding: 48px 52px;
  border-radius: 28px;
  overflow: hidden;
  background: linear-gradient(135deg, #eef2ff 0%, #fdf4ff 55%, #ecfeff 100%);
  border: 1px solid rgba(99, 102, 241, 0.14);
}

.about-card::before {
  content: '';
  position: absolute;
  width: 320px;
  height: 320px;
  right: -100px;
  top: -140px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(168, 85, 247, 0.22), transparent 65%);
}

.about-copy h2 {
  margin-top: 10px;
  font-size: 38px;
  line-height: 1.2;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.about-copy > p {
  margin-top: 16px;
  max-width: 540px;
  color: var(--text-2);
  font-size: 14px;
  line-height: 1.9;
}

.about-points {
  margin-top: 22px;
  list-style: none;
  display: grid;
  gap: 11px;
}

.about-points li {
  display: flex;
  align-items: center;
  gap: 9px;
  color: var(--text-2);
  font-size: 13px;
}

.about-points .anticon {
  color: #10b981;
}

.about-actions {
  display: flex;
  gap: 12px;
  margin-top: 26px;
}

.about-ghost {
  background: #fff;
  border-color: rgba(15, 23, 42, 0.1);
}

.about-visual {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  align-content: center;
}

.about-stat {
  padding: 18px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 16px 34px -26px rgba(15, 23, 42, 0.35);
  backdrop-filter: blur(10px);
}

.about-stat strong {
  display: block;
  font-size: 26px;
  font-weight: 850;
  letter-spacing: -0.03em;
  background: linear-gradient(120deg, #4f46e5, #a855f7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.about-stat span {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3);
}

.about-quote {
  grid-column: 1 / -1;
  margin-top: 4px;
  padding: 16px 18px;
  border-left: 3px solid #a855f7;
  border-radius: 0 12px 12px 0;
  background: rgba(255, 255, 255, 0.55);
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-2);
}

/* CTA */
.cta-banner {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  margin-top: 64px;
  padding: 48px 52px;
  border-radius: 28px;
  overflow: hidden;
  color: #fff;
  background:
    radial-gradient(600px 300px at 85% 20%, rgba(236, 72, 153, 0.5), transparent 60%),
    linear-gradient(120deg, #4338ca 0%, #6d28d9 55%, #7c3aed 100%);
  box-shadow: 0 40px 80px -40px rgba(67, 56, 202, 0.7);
}

.eyebrow.light {
  color: rgba(255, 255, 255, 0.65);
}

.cta-copy h2 {
  margin-top: 10px;
  font-size: 30px;
  font-weight: 820;
  letter-spacing: -0.02em;
}

.cta-copy p {
  margin-top: 10px;
  max-width: 560px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.75);
}

.cta-btn {
  position: relative;
  z-index: 2;
  flex-shrink: 0;
  color: #4338ca;
  background: #fff;
  border-color: #fff;
  font-weight: 700;
}

.cta-btn:hover {
  color: #4338ca !important;
  background: #f8fafc !important;
  border-color: #f8fafc !important;
}

.cta-ring {
  position: absolute;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 50%;
}

.ring-1 {
  width: 280px;
  height: 280px;
  right: -80px;
  top: -120px;
}

.ring-2 {
  width: 420px;
  height: 420px;
  right: -160px;
  top: -200px;
}

@media (max-width: 960px) {
  .hero {
    padding: 52px 0 64px;
  }

  .hero-inner {
    grid-template-columns: 1fr;
    gap: 36px;
  }

  .hero-visual {
    display: none;
  }

  .hero-title {
    font-size: 42px;
  }

  .value-grid {
    grid-template-columns: 1fr;
  }

  .about-card {
    grid-template-columns: 1fr;
    padding: 36px 28px;
  }

  .about-copy h2 {
    font-size: 30px;
  }

  .cta-banner {
    flex-direction: column;
    align-items: flex-start;
    padding: 36px 28px;
  }
}

@media (max-width: 560px) {
  .hero-title {
    font-size: 34px;
  }

  .hero-stats {
    gap: 26px;
  }

  .hero-actions {
    flex-wrap: wrap;
  }

  .hero-actions :deep(.ant-btn) {
    flex: 1;
  }

  .about-visual {
    grid-template-columns: 1fr;
  }

  .about-actions {
    flex-wrap: wrap;
  }
}
</style>