<template>
  <div v-if="content" class="page-container page-shell">
    <a-page-header
      :title="content.courseName"
      sub-title="课程内容管理"
      @back="$router.push('/teacher/courses')"
    >
      <template #extra>
        <a-space>
          <a-tag :color="statusColor(content.status)">{{ statusText(content.status) }}</a-tag>
          <a-button v-if="[0, 2, 4].includes(content.status)" type="primary" @click="submitReview">
            提交审核
          </a-button>
          <a-tag v-else-if="content.status === 3" color="blue" style="margin: 0">审核中</a-tag>
          <a-button v-else @click="unpublish">下架课程</a-button>
          <a-button type="primary" ghost @click="openChapter()">新增章节</a-button>
        </a-space>
      </template>
    </a-page-header>

    <a-empty v-if="!content.chapters || content.chapters.length === 0" description="还没有章节，先新增一个章节">
      <a-button type="primary" @click="openChapter()">新增章节</a-button>
    </a-empty>

    <a-card v-for="chapter in content.chapters" :key="chapter.id" style="margin-bottom: 16px">
      <template #title>
        <span>{{ chapter.title }}</span>
        <a-tag v-if="chapter.isFree" color="green" style="margin-left: 8px">免费章节</a-tag>
        <span style="color: #999; font-size: 12px; margin-left: 8px">排序 {{ chapter.sortOrder }}</span>
      </template>
      <template #extra>
        <a-space>
          <a-button size="small" type="link" @click="openLesson(chapter)">新增课时</a-button>
          <a-button size="small" type="link" @click="openChapter(chapter)">编辑</a-button>
          <a-popconfirm title="删除章节会同时删除其下所有课时，确定吗？" @confirm="removeChapter(chapter)">
            <a-button size="small" type="link" danger>删除</a-button>
          </a-popconfirm>
        </a-space>
      </template>

      <a-empty v-if="!chapter.lessons || chapter.lessons.length === 0" description="暂无课时" />
      <div v-for="lesson in chapter.lessons" :key="lesson.id" class="lesson-row">
        <div style="display: flex; align-items: center">
          <VideoCameraOutlined v-if="lesson.type === 1" style="color: #1890ff" />
          <FileTextOutlined v-else-if="lesson.type === 2" style="color: #52c41a" />
          <PlayCircleOutlined v-else style="color: #fa8c16" />
          <span style="margin-left: 8px">{{ lesson.title }}</span>
          <a-tag v-if="lesson.isFree" color="green" style="margin-left: 8px">试看</a-tag>
        </div>
        <div style="display: flex; align-items: center; gap: 16px">
          <span class="muted">{{ typeText(lesson.type) }}</span>
          <span class="muted">{{ formatDuration(lesson.duration) }}</span>
          <a-button size="small" type="link" @click="openLesson(chapter, lesson)">编辑</a-button>
          <a-popconfirm title="确定删除该课时吗？" @confirm="removeLesson(lesson)">
            <a-button size="small" type="link" danger>删除</a-button>
          </a-popconfirm>
        </div>
      </div>
    </a-card>

    <a-modal
      v-model:open="chapterModal.open"
      :title="chapterModal.id ? '编辑章节' : '新增章节'"
      :confirm-loading="saving"
      @ok="submitChapter"
    >
      <a-form layout="vertical">
        <a-form-item label="章节标题" required>
          <a-input v-model:value="chapterForm.title" placeholder="如：第一章 环境搭建" />
        </a-form-item>
        <a-form-item label="排序">
          <a-input-number v-model:value="chapterForm.sortOrder" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="免费章节">
          <a-switch v-model:checked="chapterForm.isFree" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="lessonModal.open"
      :title="lessonModal.id ? '编辑课时' : '新增课时'"
      :confirm-loading="saving"
      width="640px"
      @ok="submitLesson"
    >
      <a-form layout="vertical">
        <a-form-item label="课时标题" required>
          <a-input v-model:value="lessonForm.title" placeholder="如：安装 JDK 与 IDEA" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="类型">
              <a-select v-model:value="lessonForm.type" :options="typeOptions" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="时长（秒）">
              <a-input-number v-model:value="lessonForm.duration" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="视频地址">
          <a-input v-model:value="lessonForm.videoUrl" placeholder="https://..." />
        </a-form-item>
        <a-form-item label="文档地址">
          <a-input v-model:value="lessonForm.documentUrl" placeholder="https://..." />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="排序">
              <a-input-number v-model:value="lessonForm.sortOrder" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="免费试看">
              <a-switch v-model:checked="lessonForm.isFree" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>

  <div v-else style="text-align: center; padding: 60px">
    <a-spin size="large" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { VideoCameraOutlined, FileTextOutlined, PlayCircleOutlined } from '@ant-design/icons-vue'
import {
  getCourseContent,
  createChapter,
  updateChapter,
  deleteChapter,
  createLesson,
  updateLesson,
  deleteLesson,
  submitCourseReview
} from '../../api/teacher'
import { unpublishCourse } from '../../api/course'

const route = useRoute()
const content = ref(null)
const saving = ref(false)

const chapterModal = reactive({ open: false, id: null })
const chapterForm = reactive({ title: '', sortOrder: 0, isFree: false })

const lessonModal = reactive({ open: false, id: null, chapterId: null })
const lessonForm = reactive({
  title: '',
  type: 1,
  videoUrl: '',
  documentUrl: '',
  duration: 0,
  sortOrder: 0,
  isFree: false
})

const typeOptions = [
  { value: 1, label: '视频' },
  { value: 2, label: '文档' },
  { value: 3, label: '直播回放' }
]

function statusText(status) {
  return { 0: '草稿', 1: '已发布', 2: '已下架', 3: '待审核', 4: '已驳回' }[status] || '未知'
}

function statusColor(status) {
  return { 0: 'orange', 1: 'green', 2: 'default', 3: 'blue', 4: 'red' }[status] || 'default'
}

function typeText(type) {
  return { 1: '视频', 2: '文档', 3: '直播回放' }[type] || '未知'
}

function formatDuration(seconds) {
  if (!seconds) return '0 分钟'
  if (seconds < 60) return `${seconds} 秒`
  return `${Math.floor(seconds / 60)} 分钟`
}

async function fetchContent() {
  try {
    const res = await getCourseContent(route.params.id)
    content.value = res.data
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function openChapter(chapter) {
  chapterModal.id = chapter ? chapter.id : null
  Object.assign(chapterForm, {
    title: chapter ? chapter.title : '',
    sortOrder: chapter ? chapter.sortOrder : 0,
    isFree: chapter ? chapter.isFree === 1 : false
  })
  chapterModal.open = true
}

async function submitChapter() {
  if (!chapterForm.title || !chapterForm.title.trim()) {
    message.warning('请输入章节标题')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: chapterForm.title,
      sortOrder: chapterForm.sortOrder || 0,
      isFree: chapterForm.isFree ? 1 : 0
    }
    if (chapterModal.id) {
      await updateChapter(chapterModal.id, payload)
      message.success('章节已更新')
    } else {
      await createChapter(route.params.id, payload)
      message.success('章节已创建')
    }
    chapterModal.open = false
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    saving.value = false
  }
}

async function removeChapter(chapter) {
  try {
    await deleteChapter(chapter.id)
    message.success('章节已删除')
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function openLesson(chapter, lesson) {
  lessonModal.id = lesson ? lesson.id : null
  lessonModal.chapterId = chapter.id
  Object.assign(lessonForm, {
    title: lesson ? lesson.title : '',
    type: lesson ? lesson.type : 1,
    videoUrl: lesson ? lesson.videoUrl || '' : '',
    documentUrl: lesson ? lesson.documentUrl || '' : '',
    duration: lesson ? lesson.duration || 0 : 0,
    sortOrder: lesson ? lesson.sortOrder : 0,
    isFree: lesson ? lesson.isFree === 1 : false
  })
  lessonModal.open = true
}

async function submitLesson() {
  if (!lessonForm.title || !lessonForm.title.trim()) {
    message.warning('请输入课时标题')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: lessonForm.title,
      type: lessonForm.type,
      videoUrl: lessonForm.videoUrl || null,
      documentUrl: lessonForm.documentUrl || null,
      duration: lessonForm.duration || 0,
      sortOrder: lessonForm.sortOrder || 0,
      isFree: lessonForm.isFree ? 1 : 0
    }
    if (lessonModal.id) {
      await updateLesson(lessonModal.id, payload)
      message.success('课时已更新')
    } else {
      await createLesson(lessonModal.chapterId, payload)
      message.success('课时已创建')
    }
    lessonModal.open = false
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    saving.value = false
  }
}

async function removeLesson(lesson) {
  try {
    await deleteLesson(lesson.id)
    message.success('课时已删除')
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function submitReview() {
  try {
    await submitCourseReview(route.params.id)
    message.success('已提交审核，请等待管理员处理')
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function unpublish() {
  try {
    await unpublishCourse(route.params.id)
    message.success('课程已下架')
    fetchContent()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

onMounted(fetchContent)
</script>

<style scoped>
.lesson-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 8px;
  border-top: 1px solid #f0f0f0;
}
.lesson-row:hover {
  background: #fafafa;
}
.muted {
  color: #999;
  font-size: 12px;
}
</style>