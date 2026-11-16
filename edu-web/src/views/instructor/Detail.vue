<template>
  <div class="page-container page-shell">
    <a-spin :spinning="loading">
      <template v-if="profile">
        <section class="profile-hero">
          <div class="hero-glow"></div>
          <a-avatar :size="88" :src="profile.avatar || undefined" class="hero-avatar">
            {{ initial }}
          </a-avatar>
          <div class="hero-main">
            <span class="eyebrow">INSTRUCTOR</span>
            <h1>{{ profile.realName || profile.nickname }}</h1>
            <p class="hero-title">{{ profile.title || '云课堂认证讲师' }}</p>
            <p class="hero-intro">{{ profile.introduction || '这位讲师还没有填写个人简介。' }}</p>
            <div class="hero-stats">
              <div><strong>{{ profile.courseCount || 0 }}</strong><span>门课程</span></div>
              <div><strong>{{ totalStudents }}</strong><span>名学员</span></div>
              <div><strong>{{ Number(profile.rating || 0).toFixed(1) }}</strong><span>平均评分</span></div>
              <div><strong>{{ profile.fanCount || 0 }}</strong><span>关注</span></div>
            </div>
          </div>
        </section>

        <section v-if="profile.achievements" class="achievements">
          <h3>主要成就</h3>
          <p>{{ profile.achievements }}</p>
        </section>

        <section class="courses">
          <header class="section-head compact">
            <div>
              <h2 class="section-title">讲师课程</h2>
              <p class="section-sub">共 {{ profile.courses?.length || 0 }} 门已上架课程</p>
            </div>
          </header>
          <a-empty v-if="!profile.courses || !profile.courses.length" description="暂无已上架课程" />
          <div v-else class="course-grid">
            <CourseCard v-for="course in profile.courses" :key="course.id" :course="course" />
          </div>
        </section>
      </template>
      <a-empty v-else-if="!loading" description="讲师不存在" />
    </a-spin>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import CourseCard from '../../components/CourseCard.vue'
import { getInstructor } from '../../api/instructor'

const route = useRoute()
const loading = ref(false)
const profile = ref(null)

const initial = computed(() => {
  const name = profile.value?.realName || profile.value?.nickname || 'T'
  return String(name).charAt(0).toUpperCase()
})

const totalStudents = computed(() =>
  (profile.value?.courses || []).reduce((sum, course) => sum + (course.studentCount || 0), 0)
)

async function fetchProfile() {
  loading.value = true
  try {
    const res = await getInstructor(route.params.id)
    profile.value = res.data
  } catch (e) {
    profile.value = null
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, fetchProfile)
onMounted(fetchProfile)
</script>

<style scoped>
.profile-hero {
  position: relative;
  display: flex;
  gap: 26px;
  padding: 34px;
  margin-bottom: 22px;
  border-radius: 24px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(135deg, #1e1b4b, #4338ca 55%, #7c3aed);
  box-shadow: 0 24px 60px -30px rgba(67, 56, 202, 0.8);
}

.hero-glow {
  position: absolute;
  inset: -40% -10% auto auto;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.28), transparent 62%);
  pointer-events: none;
}

.hero-avatar {
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.3);
  font-size: 32px;
  font-weight: 800;
}

.hero-main {
  position: relative;
  min-width: 0;
}

.eyebrow {
  color: rgba(255, 255, 255, 0.6);
}

.hero-main h1 {
  margin-top: 8px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.hero-title {
  margin-top: 4px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.78);
}

.hero-intro {
  max-width: 720px;
  margin-top: 12px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.72);
}

.hero-stats {
  display: flex;
  gap: 34px;
  margin-top: 20px;
}

.hero-stats div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.hero-stats strong {
  font-size: 22px;
  font-weight: 800;
}

.hero-stats span {
  font-size: 11px;
  letter-spacing: 0.06em;
  color: rgba(255, 255, 255, 0.55);
  text-transform: uppercase;
}

.achievements {
  padding: 22px 24px;
  margin-bottom: 26px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 18px;
}

.achievements h3 {
  margin-bottom: 10px;
  font-size: 15px;
  font-weight: 750;
}

.achievements p {
  font-size: 14px;
  line-height: 1.9;
  color: var(--text-2);
  white-space: pre-line;
}

.section-head.compact {
  margin-bottom: 16px;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(268px, 1fr));
  gap: 20px;
}

@media (max-width: 720px) {
  .profile-hero {
    flex-direction: column;
    padding: 24px;
  }

  .hero-stats {
    gap: 22px;
    flex-wrap: wrap;
  }
}
</style>