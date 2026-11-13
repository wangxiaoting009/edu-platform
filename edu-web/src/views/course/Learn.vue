<template>
  <div v-if="course" class="learn-page page-shell">
    <div class="page-container">
      <header class="learn-top">
        <button class="back-btn" @click="$router.back()"><ArrowLeftOutlined /></button>
        <div class="learn-title">
          <span class="eyebrow">NOW LEARNING</span>
          <h1>{{ course.name }}</h1>
          <p>{{ course.subtitle || '保持节奏，继续完成这门课' }}</p>
        </div>
        <div class="learn-progress">
          <span>学习进度</span>
          <a-progress
            type="circle"
            :percent="course.progress || 0"
            :size="58"
            :stroke-color="{ '0%': '#6366f1', '100%': '#a855f7' }"
          />
        </div>
      </header>

      <div class="learn-body">
        <aside class="learn-side">
          <div class="side-head">
            <h3>课程目录</h3>
            <span>{{ lessonsCount }} 课时</span>
          </div>
          <a-collapse v-if="course.chapters && course.chapters.length" v-model:activeKey="activeChapters" ghost>
            <a-collapse-panel v-for="chapter in course.chapters" :key="chapter.id" :header="chapter.title">
              <div
                v-for="lesson in chapter.lessons"
                :key="lesson.id"
                class="lesson-item"
                :class="{ active: current && current.id === lesson.id, locked: !lesson.unlocked }"
                @click="selectLesson(lesson)"
              >
                <CheckCircleFilled v-if="lesson.finished" class="ico done" />
                <LockOutlined v-else-if="!lesson.unlocked" class="ico lock" />
                <PlayCircleOutlined v-else class="ico play" />
                <span class="lesson-name">{{ lesson.title }}</span>
                <span class="lesson-time">{{ formatDuration(lesson.duration) }}</span>
              </div>
            </a-collapse-panel>
          </a-collapse>
          <a-empty v-else description="暂无课程目录" />
        </aside>

        <main class="learn-main">
          <div class="player-card">
            <div class="player-head">
              <div class="player-title">
                <h2>{{ current ? current.title : '课程学习' }}</h2>
                <div class="player-badges">
                  <a-tag v-if="current" :color="current.finished ? 'green' : 'default'">
                    {{ current.finished ? '已完成' : '未完成' }}
                  </a-tag>
                  <a-tag v-if="resumeHint" color="blue">{{ resumeHint }}</a-tag>
                </div>
              </div>
              <div class="player-tools">
                <a-select
                  v-model:value="playbackRate"
                  :options="rateOptions"
                  size="small"
                  style="width: 88px"
                  @change="changeRate"
                />
                <a-button v-if="nextLesson" size="small" @click="goNext">
                  下一节 <ArrowRightOutlined />
                </a-button>
              </div>
            </div>

            <div v-if="!current" class="player-empty">请选择课时开始学习</div>
            <template v-else>
              <video
                v-if="current.videoUrl"
                :key="current.id"
                ref="videoRef"
                :src="current.videoUrl"
                controls
                preload="metadata"
                class="video"
                @loadedmetadata="onLoadedMetadata"
                @timeupdate="onTimeUpdate"
                @seeked="onTimeUpdate"
                @pause="onPause"
                @ended="onEnded"
              />
              <div v-else class="video-placeholder">
                <PlayCircleFilled class="ph-icon" />
                <p>{{ current.unlocked ? '该课时暂未上传视频' : '报名后可学习该课时' }}</p>
                <span v-if="current.unlocked">可以先点击下方按钮标记学习完成</span>
              </div>

              <div class="player-foot">
                <span class="foot-note">
                  <ClockCircleOutlined /> {{ formatDuration(current.duration) }}
                  <template v-if="videoDuration">
                    · 演示视频 {{ formatClock(videoDuration) }}
                  </template>
                </span>
                <a-button
                  v-if="current.unlocked && course.enrolled && !current.finished"
                  type="primary"
                  :loading="reporting"
                  @click="markFinished"
                >
                  标记为已学完
                </a-button>
              </div>
            </template>
          </div>

          <div v-if="!course.enrolled" class="enroll-bar">
            <div>
              <strong>报名后解锁全部课时</strong>
              <p>课程进度会自动保存，随时可以继续学习。</p>
            </div>
            <a-button type="primary" size="large" :loading="enrolling" @click="handleEnroll">
              报名学习
            </a-button>
          </div>
        </main>
      </div>
    </div>
  </div>

  <div v-else class="loading-wrap">
    <a-spin size="large" />
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  ArrowLeftOutlined,
  ArrowRightOutlined,
  CheckCircleFilled,
  ClockCircleOutlined,
  LockOutlined,
  PlayCircleFilled,
  PlayCircleOutlined
} from '@ant-design/icons-vue'
import { getLearningCourse, reportLearningProgress } from '../../api/learning'
import { enrollCourse } from '../../api/enrollment'

const route = useRoute()
const videoRef = ref(null)
const course = ref(null)
const current = ref(null)
const activeChapters = ref([])
const reporting = ref(false)
const enrolling = ref(false)
const videoDuration = ref(0)
const resumeHint = ref('')
const playbackRate = ref(Number(localStorage.getItem('learn_rate') || 1))

const rateOptions = [
  { value: 0.75, label: '0.75x' },
  { value: 1, label: '1.0x' },
  { value: 1.25, label: '1.25x' },
  { value: 1.5, label: '1.5x' },
  { value: 2, label: '2.0x' }
]

let lastReportTime = 0
let finishing = false
let autoNextTimer = null

const lessonsCount = computed(() =>
  (course.value?.chapters || []).reduce((sum, chapter) => sum + (chapter.lessons?.length || 0), 0)
)

const nextLesson = computed(() => {
  const lessons = allLessons()
  const index = lessons.findIndex(lesson => lesson.id === current.value?.id)
  if (index < 0) return null
  return lessons.slice(index + 1).find(lesson => lesson.unlocked) || null
})

function formatDuration(seconds) {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  if (h > 0) return `${h}小时${m}分钟`
  return `${m}分钟`
}

function formatClock(seconds) {
  const value = Math.max(0, Math.floor(Number(seconds) || 0))
  const m = Math.floor(value / 60)
  const s = value % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function allLessons() {
  return (course.value?.chapters || []).flatMap(chapter => chapter.lessons || [])
}

async function fetchCourse() {
  try {
    const res = await getLearningCourse(route.params.id)
    course.value = res.data
    activeChapters.value = (res.data.chapters || []).map(chapter => chapter.id)

    const lessons = allLessons()
    const last = lessons.find(lesson => lesson.id === res.data.lastLessonId && lesson.unlocked)
    current.value = last || lessons.find(lesson => lesson.unlocked) || lessons[0] || null
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function selectLesson(lesson) {
  if (!lesson.unlocked) {
    message.warning('报名后即可学习该课时')
    return
  }
  if (autoNextTimer) {
    clearTimeout(autoNextTimer)
    autoNextTimer = null
  }
  current.value = lesson
  videoDuration.value = 0
  resumeHint.value = ''
}

function onLoadedMetadata() {
  const video = videoRef.value
  if (!video) return
  videoDuration.value = video.duration || 0
  video.playbackRate = playbackRate.value

  const resume = Number(current.value?.lastPosition || 0)
  if (resume >= 1 && resume < (video.duration || 0) - 1) {
    video.currentTime = resume
    resumeHint.value = `已从 ${formatClock(resume)} 继续`
  }
}

function changeRate(value) {
  playbackRate.value = value
  localStorage.setItem('learn_rate', String(value))
  if (videoRef.value) {
    videoRef.value.playbackRate = value
  }
}

async function handleEnroll() {
  enrolling.value = true
  try {
    await enrollCourse(route.params.id)
    message.success('报名成功')
    await fetchCourse()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    enrolling.value = false
  }
}

async function report(position, finished = false) {
  if (!course.value || !current.value || !course.value.enrolled) return null
  const duration = current.value.duration || 0
  const res = await reportLearningProgress({
    courseId: course.value.id,
    lessonId: current.value.id,
    position,
    watchedSeconds: position,
    duration,
    finished
  })
  if (res && typeof res.data === 'number') {
    course.value.progress = res.data
  }
  return res
}

async function markFinished() {
  if (!current.value || !current.value.unlocked || !course.value.enrolled) return
  reporting.value = true
  try {
    const video = videoRef.value
    const position = video ? Math.floor(video.currentTime || 0) : current.value.duration || 0
    await report(position, true)
    current.value.finished = true
    message.success('已标记为学完')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    reporting.value = false
  }
}

async function completeFromVideo() {
  if (!current.value || current.value.finished || finishing || !course.value?.enrolled) return
  finishing = true
  try {
    const position = Math.floor(videoRef.value?.currentTime || 0)
    await report(position, true)
    current.value.finished = true
    message.success('本节已完成')
    if (nextLesson.value) {
      autoNextTimer = setTimeout(() => {
        goNext()
      }, 1500)
    }
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    finishing = false
  }
}

function onTimeUpdate() {
  const video = videoRef.value
  if (!course.value?.enrolled || !video) return

  const position = Math.floor(video.currentTime || 0)
  current.value.lastPosition = position

  if (
    video.duration > 0 &&
    video.currentTime >= video.duration * 0.95 &&
    !current.value.finished
  ) {
    completeFromVideo()
    return
  }

  const now = Date.now()
  if (now - lastReportTime < 10000) return
  lastReportTime = now
  report(position).catch(() => {})
}

function onPause() {
  const video = videoRef.value
  if (!video || !course.value?.enrolled) return
  const position = Math.floor(video.currentTime || 0)
  if (position > 0) {
    report(position).catch(() => {})
  }
}

function onEnded() {
  completeFromVideo()
}

function goNext() {
  if (autoNextTimer) {
    clearTimeout(autoNextTimer)
    autoNextTimer = null
  }
  if (nextLesson.value) {
    current.value = nextLesson.value
    videoDuration.value = 0
    resumeHint.value = ''
    nextTick(() => {
      if (videoRef.value) {
        videoRef.value.playbackRate = playbackRate.value
      }
    })
  }
}

function saveOnUnload() {
  const video = videoRef.value
  if (!video || !course.value?.enrolled || !current.value) return
  const token = localStorage.getItem('token')
  if (!token) return
  const position = Math.floor(video.currentTime || 0)
  if (position <= 0) return
  fetch('/api/v1/learning/progress', {
    method: 'PUT',
    keepalive: true,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify({
      courseId: course.value.id,
      lessonId: current.value.id,
      position,
      watchedSeconds: position,
      duration: current.value.duration || Math.round(videoDuration.value || 0),
      finished: false
    })
  }).catch(() => {})
}

onMounted(() => {
  fetchCourse()
  window.addEventListener('beforeunload', saveOnUnload)
})

onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', saveOnUnload)
  if (autoNextTimer) clearTimeout(autoNextTimer)
  saveOnUnload()
})
</script>

<style scoped>
.learn-page {
  padding-top: 28px;
}

.learn-top {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px 26px;
  margin-bottom: 24px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: var(--shadow-sm);
}

.back-btn {
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: #fff;
  color: var(--text-2);
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  color: var(--brand-600);
  border-color: var(--brand-200);
  background: var(--brand-50);
}

.learn-title {
  flex: 1;
  min-width: 0;
}

.learn-title h1 {
  margin-top: 6px;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: -0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.learn-title p {
  margin-top: 4px;
  font-size: 13px;
  color: var(--text-3);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.learn-progress {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
  font-size: 12px;
  color: var(--text-3);
}

.learn-body {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
  align-items: start;
}

.learn-side {
  position: sticky;
  top: 96px;
  max-height: calc(100vh - 120px);
  overflow: auto;
  padding: 20px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
}

.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.side-head h3 {
  font-size: 15px;
  font-weight: 750;
}

.side-head span {
  font-size: 12px;
  color: var(--text-3);
}

.lesson-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 10px;
  margin-bottom: 3px;
  border-radius: 10px;
  cursor: pointer;
  color: var(--text-2);
  font-size: 13px;
  transition: background 0.2s ease, color 0.2s ease;
}

.lesson-item:hover {
  background: #f8fafc;
}

.lesson-item.active {
  background: var(--brand-50);
  color: var(--brand-700);
  font-weight: 650;
}

.lesson-item.locked {
  color: var(--text-3);
  cursor: not-allowed;
}

.ico {
  flex-shrink: 0;
  font-size: 13px;
}

.ico.done {
  color: #10b981;
}

.ico.play {
  color: var(--brand-500);
}

.ico.lock {
  color: #cbd5e1;
}

.lesson-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.lesson-time {
  font-size: 11px;
  color: var(--text-3);
}

.player-card {
  padding: 20px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
  box-shadow: var(--shadow-sm);
}

.player-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.player-title {
  min-width: 0;
}

.player-title h2 {
  font-size: 18px;
  font-weight: 750;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.player-badges {
  display: flex;
  gap: 6px;
  margin-top: 6px;
}

.player-tools {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.video {
  width: 100%;
  max-height: 520px;
  border-radius: 14px;
  background: #0b1020;
}

.video-placeholder {
  height: 360px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.72);
  background:
    radial-gradient(500px 260px at 80% 10%, rgba(168, 85, 247, 0.35), transparent 60%),
    linear-gradient(145deg, #111827, #1e1b4b 60%, #312e81);
}

.ph-icon {
  font-size: 54px;
  color: rgba(255, 255, 255, 0.85);
}

.video-placeholder p {
  font-size: 14px;
}

.video-placeholder span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
}

.player-empty {
  padding: 80px 0;
  text-align: center;
  color: var(--text-3);
}

.player-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 18px;
}

.foot-note {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-3);
}

.enroll-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-top: 20px;
  padding: 22px 24px;
  border-radius: 18px;
  background: linear-gradient(120deg, #eef2ff, #fdf4ff);
  border: 1px solid rgba(99, 102, 241, 0.18);
}

.enroll-bar strong {
  font-size: 15px;
}

.enroll-bar p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-2);
}

.loading-wrap {
  padding: 100px 0;
  text-align: center;
}

@media (max-width: 900px) {
  .learn-body {
    grid-template-columns: 1fr;
  }

  .learn-side {
    position: static;
    max-height: none;
  }

  .learn-progress span {
    display: none;
  }

  .learn-title h1 {
    font-size: 18px;
  }

  .video-placeholder {
    height: 240px;
  }
}
</style>