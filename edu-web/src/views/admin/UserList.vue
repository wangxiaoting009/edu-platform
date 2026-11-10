<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">ADMIN CONSOLE</span>
        <h2 class="section-title">用户管理</h2>
        <p class="section-sub">调整角色、启用禁用账号、重置密码</p>
      </div>
    </div>

    <a-card size="small" style="margin-bottom: 16px">
      <a-space wrap>
        <a-input-search
          v-model:value="filters.keyword"
          placeholder="搜索用户名/昵称"
          style="width: 240px"
          allow-clear
          @search="search"
        />
        <a-select
          v-model:value="filters.role"
          :options="roleFilterOptions"
          placeholder="全部角色"
          style="width: 130px"
          allow-clear
        />
        <a-select
          v-model:value="filters.status"
          :options="statusFilterOptions"
          placeholder="全部状态"
          style="width: 130px"
          allow-clear
        />
        <a-button type="primary" @click="search">查询</a-button>
        <a-button @click="resetFilters">重置</a-button>
      </a-space>
    </a-card>

    <a-table :columns="columns" :data-source="users" :loading="loading" :pagination="false" row-key="id">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'user'">
          <div style="font-weight: 500">
            {{ record.username }}
            <a-tag v-if="isSelf(record)" color="blue" style="margin-left: 6px">我</a-tag>
          </div>
          <div style="color: #999; font-size: 12px">{{ record.nickname || '未设置昵称' }}</div>
        </template>
        <template v-else-if="column.key === 'contact'">
          <div>{{ record.email || '-' }}</div>
          <div style="color: #999; font-size: 12px">{{ record.phone || '-' }}</div>
        </template>
        <template v-else-if="column.key === 'role'">
          <a-tag v-if="isSelf(record)" :color="roleColor(record.role)">{{ roleText(record.role) }}</a-tag>
          <a-select
            v-else
            :value="record.role"
            :options="roleOptions"
            size="small"
            style="width: 110px"
            @change="value => changeRole(record, value)"
          />
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag v-if="isSelf(record)" :color="record.status === 1 ? 'green' : 'red'">
            {{ record.status === 1 ? '启用' : '禁用' }}
          </a-tag>
          <a-switch
            v-else
            :checked="record.status === 1"
            checked-children="启用"
            un-checked-children="禁用"
            @change="checked => changeStatus(record, checked)"
          />
        </template>
        <template v-else-if="column.key === 'lastLoginTime'">
          {{ formatTime(record.lastLoginTime) }}
        </template>
        <template v-else-if="column.key === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'actions'">
          <a-button size="small" type="link" @click="openReset(record)">重置密码</a-button>
        </template>
      </template>
    </a-table>

    <div v-if="total > 0" style="text-align: center; margin-top: 16px">
      <a-pagination
        v-model:current="page"
        v-model:page-size="pageSize"
        :total="total"
        show-size-changer
        @change="fetchUsers"
      />
    </div>

    <a-modal
      v-model:open="resetModal.open"
      title="重置密码"
      :confirm-loading="saving"
      @ok="submitReset"
    >
      <p style="margin-bottom: 12px">
        用户：<strong>{{ resetModal.username }}</strong>
      </p>
      <a-input-password v-model:value="resetModal.password" placeholder="新密码（6-20位）" />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { listUsers, updateUserRole, updateUserStatus, resetUserPassword } from '../../api/admin'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const users = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const saving = ref(false)

const filters = reactive({ keyword: '', role: null, status: null })

const roleOptions = [
  { value: 'STUDENT', label: '学生' },
  { value: 'TEACHER', label: '教师' },
  { value: 'ADMIN', label: '管理员' }
]
const roleFilterOptions = roleOptions
const statusFilterOptions = [
  { value: 1, label: '启用' },
  { value: 0, label: '禁用' }
]

const columns = [
  { title: '用户', key: 'user', width: 200 },
  { title: '联系方式', key: 'contact', width: 220 },
  { title: '角色', key: 'role', width: 140 },
  { title: '状态', key: 'status', width: 120 },
  { title: '最后登录', key: 'lastLoginTime', width: 160 },
  { title: '注册时间', key: 'createTime', width: 160 },
  { title: '操作', key: 'actions', width: 120 }
]

const resetModal = reactive({ open: false, id: null, username: '', password: '' })

function isSelf(record) {
  return userStore.user?.id === record.id
}

function roleText(role) {
  return { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }[role] || role
}

function roleColor(role) {
  return { STUDENT: 'blue', TEACHER: 'green', ADMIN: 'red' }[role] || 'default'
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchUsers() {
  loading.value = true
  try {
    const res = await listUsers({
      page: page.value,
      size: pageSize.value,
      keyword: filters.keyword || undefined,
      role: filters.role || undefined,
      status: filters.status ?? undefined
    })
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  fetchUsers()
}

function resetFilters() {
  filters.keyword = ''
  filters.role = null
  filters.status = null
  page.value = 1
  fetchUsers()
}

async function changeRole(record, role) {
  if (role === record.role) return
  try {
    await updateUserRole(record.id, role)
    message.success('角色已更新，该用户重新登录后生效')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    fetchUsers()
  }
}

async function changeStatus(record, checked) {
  try {
    await updateUserStatus(record.id, checked ? 1 : 0)
    message.success(checked ? '账号已启用' : '账号已禁用')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    fetchUsers()
  }
}

function openReset(record) {
  resetModal.id = record.id
  resetModal.username = record.username
  resetModal.password = ''
  resetModal.open = true
}

async function submitReset() {
  if (!resetModal.password || resetModal.password.length < 6 || resetModal.password.length > 20) {
    message.warning('密码长度需为 6-20 位')
    return
  }
  saving.value = true
  try {
    await resetUserPassword(resetModal.id, resetModal.password)
    message.success('密码已重置')
    resetModal.open = false
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    saving.value = false
  }
}

onMounted(fetchUsers)
</script>