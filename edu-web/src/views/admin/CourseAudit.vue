<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">ADMIN CONSOLE</span>
        <h2 class="section-title">课程审核</h2>
        <p class="section-sub">审核讲师提交的课程，通过后自动上架并通知讲师</p>
      </div>
      <a-button @click="$router.push('/admin')">返回概览</a-button>
    </div>

    <a-card size="small" class="filter-card">
      <a-space wrap>
        <a-segmented v-model:value="status" :options="statusOptions" @change="search" />
        <a-button @click="fetchCourses">刷新</a-button>
      </a-space>
    </a-card>

    <a-table
      :columns="columns"
      :data-source="courses"
      :loading="loading"
      :pagination="false"
      row-key="id"
      :scroll="{ x: 960 }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'course'">
          <div class="course-cell">
            <img v-if="record.coverImage" :src="record.coverImage" :alt="record.name" loading="lazy" decoding="async" class="thumb" />
            <div>
              <strong>{{ record.name }}</strong>
              <p>{{ record.subtitle || '暂无副标题' }}</p>
              <a-tag v-if="record.status === 4 && record.reviewNote" color="red" class="note-tag">
                驳回原因：{{ record.reviewNote }}
              </a-tag>
            </div>
          </div>
        </template>
        <template v-else-if="column.key === 'teacherName'">
          {{ record.teacherName || `讲师 #${record.teacherId}` }}
        </template>
        <template v-else-if="column.key === 'price'">
          {{ Number(record.price) === 0 ? '免费' : `¥${record.price}` }}
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag>
        </template>
        <template v-else-if="column.key === 'submitTime'">
          {{ formatTime(record.submitTime) }}
        </template>
        <template v-else-if="column.key === 'actions'">
          <a-space v-if="record.status === 3">
            <a-popconfirm title="确认通过这门课程？通过后会立即上架。" @confirm="approve(record)">
              <a-button type="primary" size="small">通过</a-button>
            </a-popconfirm>
            <a-button size="small" danger @click="openReject(record)">驳回</a-button>
          </a-space>
          <span v-else class="muted">-</span>
        </template>
      </template>
    </a-table>

    <div v-if="total > 0" class="pager">
      <a-pagination
        v-model:current="page"
        v-model:page-size="pageSize"
        :total="total"
        show-size-changer
        @change="fetchCourses"
      />
    </div>

    <a-modal
      v-model:open="rejectOpen"
      title="驳回课程"
      :confirm-loading="rejecting"
      ok-text="确认驳回"
      @ok="submitReject"
    >
      <p class="reject-tip">《{{ rejectTarget?.name }}》将退回给讲师，讲师会收到驳回原因通知。</p>
      <a-textarea
        v-model:value="rejectNote"
        :rows="4"
        :maxlength="500"
        show-count
        placeholder="请填写驳回原因，例如：课程介绍不完整 / 视频地址无效"
      />
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { approveCourse, listAuditCourses, rejectCourse } from '../../api/admin'

const loading = ref(false)
const rejecting = ref(false)
const courses = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref(3)
const rejectOpen = ref(false)
const rejectNote = ref('')
const rejectTarget = ref(null)

const statusOptions = [
  { label: '待审核', value: 3 },
  { label: '已驳回', value: 4 },
  { label: '全部', value: 'all' }
]

const columns = [
  { title: '课程', key: 'course' },
  { title: '讲师', key: 'teacherName', width: 130 },
  { title: '价格', key: 'price', width: 100 },
  { title: '课时', dataIndex: 'lessonCount', key: 'lessonCount', width: 80 },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'submitTime', width: 160 },
  { title: '操作', key: 'actions', width: 150 }
]

function statusText(value) {
  return { 0: '草稿', 1: '已发布', 2: '已下架', 3: '待审核', 4: '已驳回' }[value] || '未知'
}

function statusColor(value) {
  return { 0: 'orange', 1: 'green', 2: 'default', 3: 'blue', 4: 'red' }[value] || 'default'
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchCourses() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize.value }
    if (status.value !== 'all') params.status = status.value
    const res = await listAuditCourses(params)
    courses.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  fetchCourses()
}

async function approve(record) {
  try {
    await approveCourse(record.id)
    message.success('已通过审核并上架')
    fetchCourses()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

function openReject(record) {
  rejectTarget.value = record
  rejectNote.value = ''
  rejectOpen.value = true
}

async function submitReject() {
  if (!rejectNote.value.trim()) {
    message.warning('请填写驳回原因')
    return
  }
  rejecting.value = true
  try {
    await rejectCourse(rejectTarget.value.id, rejectNote.value.trim())
    message.success('已驳回并通知讲师')
    rejectOpen.value = false
    fetchCourses()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    rejecting.value = false
  }
}

onMounted(fetchCourses)
</script>

<style scoped>
.filter-card {
  margin-bottom: 16px;
  border-radius: 14px;
}

.course-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.thumb {
  width: 72px;
  height: 40px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.course-cell p {
  margin-top: 2px;
  font-size: 12px;
  color: var(--text-3);
}

.note-tag {
  margin-top: 6px;
  white-space: normal;
  height: auto;
  padding: 3px 8px;
  line-height: 1.6;
}

.muted {
  color: var(--text-3);
}

.pager {
  margin-top: 16px;
  text-align: center;
}

.reject-tip {
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--text-2);
}
</style>