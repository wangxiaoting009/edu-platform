<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">TEACHER STUDIO</span>
        <h2 class="section-title">教师工作台</h2>
        <p class="section-sub">管理你的课程、章节与课时，提交审核通过后即可被学员看到</p>
      </div>
      <a-space>
        <a-button @click="$router.push('/teacher')">数据看板</a-button>
        <a-button type="primary" size="large" @click="openCreate">新建课程</a-button>
      </a-space>
    </div>

    <a-table
      :columns="columns"
      :data-source="courses"
      :loading="loading"
      :pagination="false"
      row-key="id"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'name'">
          <div style="font-weight: 500">{{ record.name }}</div>
          <div style="color: #999; font-size: 12px">{{ record.subtitle || '暂无副标题' }}</div>
          <a-tag
            v-if="record.status === 4 && record.reviewNote"
            color="red"
            style="margin-top: 6px; white-space: normal; height: auto; line-height: 1.6"
          >
            驳回原因：{{ record.reviewNote }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag>
        </template>
        <template v-else-if="column.key === 'price'">
          {{ Number(record.price) === 0 ? '免费' : `¥${record.price}` }}
        </template>
        <template v-else-if="column.key === 'updateTime'">
          {{ formatTime(record.updateTime) }}
        </template>
        <template v-else-if="column.key === 'actions'">
          <a-space>
            <a-button size="small" type="link" @click="manageContent(record)">内容</a-button>
            <a-button size="small" type="link" @click="openEdit(record)">编辑</a-button>
            <a-button
              v-if="[0, 2, 4].includes(record.status)"
              size="small"
              type="link"
              @click="submitReview(record)"
            >
              提交审核
            </a-button>
            <a-tag v-else-if="record.status === 3" color="blue" style="margin: 0">审核中</a-tag>
            <a-button v-else-if="record.status === 1" size="small" type="link" @click="unpublish(record)">
              下架
            </a-button>
            <a-popconfirm title="删除后章节和课时也会被删除，确定吗？" @confirm="remove(record)">
              <a-button size="small" type="link" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <div v-if="total > 0" style="text-align: center; margin-top: 16px">
      <a-pagination
        v-model:current="page"
        v-model:page-size="pageSize"
        :total="total"
        show-size-changer
        @change="fetchCourses"
      />
    </div>

    <a-modal
      v-model:open="modalOpen"
      :title="editingId ? '编辑课程' : '新建课程'"
      :confirm-loading="saving"
      width="640px"
      @ok="submitCourse"
    >
      <a-form layout="vertical">
        <a-form-item label="课程名称" required>
          <a-input v-model:value="form.name" placeholder="请输入课程名称" />
        </a-form-item>
        <a-form-item label="副标题">
          <a-input v-model:value="form.subtitle" placeholder="一句话介绍课程" />
        </a-form-item>
        <a-form-item label="分类" required>
          <a-select v-model:value="form.categoryId" :options="categoryOptions" placeholder="请选择分类" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="价格">
              <a-input-number v-model:value="form.price" :min="0" :precision="2" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="原价">
              <a-input-number v-model:value="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="难度">
              <a-select v-model:value="form.difficulty" :options="difficultyOptions" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="标签">
              <a-input v-model:value="form.tags" placeholder="逗号分隔，如 Java,后端" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="封面地址">
          <a-input v-model:value="form.coverImage" placeholder="https://..." />
        </a-form-item>
        <a-form-item label="课程介绍">
          <a-textarea v-model:value="form.description" :rows="4" placeholder="课程介绍" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listTeacherCourses, getTeacherCourse, submitCourseReview } from '../../api/teacher'
import {
  createCourse,
  updateCourse,
  unpublishCourse,
  deleteCourse,
  getCategoryTree
} from '../../api/course'

const router = useRouter()
const courses = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(8)
const loading = ref(false)
const saving = ref(false)
const categoryOptions = ref([])
const modalOpen = ref(false)
const editingId = ref(null)

const columns = [
  { title: '课程', key: 'name' },
  { title: '状态', key: 'status', width: 100 },
  { title: '价格', key: 'price', width: 110 },
  { title: '课时', dataIndex: 'lessonCount', key: 'lessonCount', width: 80 },
  { title: '学生', dataIndex: 'studentCount', key: 'studentCount', width: 80 },
  { title: '更新时间', key: 'updateTime', width: 160 },
  { title: '操作', key: 'actions', width: 260 }
]

const difficultyOptions = [
  { value: 1, label: '入门' },
  { value: 2, label: '中级' },
  { value: 3, label: '高级' }
]

const form = reactive({
  name: '',
  subtitle: '',
  categoryId: null,
  price: 0,
  originalPrice: null,
  difficulty: 1,
  tags: '',
  coverImage: '',
  description: ''
})

function statusText(status) {
  return { 0: '草稿', 1: '已发布', 2: '已下架', 3: '待审核', 4: '已驳回' }[status] || '未知'
}

function statusColor(status) {
  return { 0: 'orange', 1: 'green', 2: 'default', 3: 'blue', 4: 'red' }[status] || 'default'
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchCourses() {
  loading.value = true
  try {
    const res = await listTeacherCourses({ page: page.value, size: pageSize.value })
    courses.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategoryTree()
    const all = res.data || []
    const options = []
    all.filter(item => item.parentId === 0).forEach(parent => {
      options.push({ value: parent.id, label: parent.name })
      all.filter(item => item.parentId === parent.id).forEach(child => {
        options.push({ value: child.id, label: `　${child.name}` })
      })
    })
    categoryOptions.value = options
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    subtitle: '',
    categoryId: null,
    price: 0,
    originalPrice: null,
    difficulty: 1,
    tags: '',
    coverImage: '',
    description: ''
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  modalOpen.value = true
}

async function openEdit(record) {
  try {
    const res = await getTeacherCourse(record.id)
    const course = res.data
    editingId.value = course.id
    Object.assign(form, {
      name: course.name,
      subtitle: course.subtitle,
      categoryId: course.categoryId,
      price: course.price != null ? Number(course.price) : 0,
      originalPrice: course.originalPrice != null ? Number(course.originalPrice) : null,
      difficulty: course.difficulty || 1,
      tags: course.tags || '',
      coverImage: course.coverImage || '',
      description: course.description || ''
    })
    modalOpen.value = true
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function submitCourse() {
  if (!form.name || !form.name.trim()) {
    message.warning('请输入课程名称')
    return
  }
  if (!form.categoryId) {
    message.warning('请选择分类')
    return
  }
  saving.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updateCourse(editingId.value, payload)
      message.success('课程已更新')
      modalOpen.value = false
      fetchCourses()
    } else {
      const res = await createCourse(payload)
      message.success('课程已创建，请添加章节和课时')
      modalOpen.value = false
      router.push(`/teacher/course/${res.data}/content`)
    }
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    saving.value = false
  }
}

async function submitReview(record) {
  try {
    await submitCourseReview(record.id)
    message.success('已提交审核，请等待管理员处理')
    fetchCourses()
  } catch (e) {
    // 错误提示已由拦截器处理（例如未添加章节/课时）
  }
}

async function unpublish(record) {
  try {
    await unpublishCourse(record.id)
    message.success('课程已下架')
    fetchCourses()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function remove(record) {
  try {
    await deleteCourse(record.id)
    message.success('课程已删除')
    fetchCourses()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function manageContent(record) {
  router.push(`/teacher/course/${record.id}/content`)
}

onMounted(() => {
  fetchCourses()
  fetchCategories()
})
</script>