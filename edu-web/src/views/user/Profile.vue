<template>
  <div class="profile-page page-shell">
    <div class="page-container">
      <div class="profile-head">
        <span class="eyebrow">MY ACCOUNT</span>
        <h1>个人中心</h1>
        <p>管理你的资料与账号安全</p>
      </div>

      <div class="profile-grid">
        <aside class="profile-summary">
          <div class="summary-avatar">
            <a-avatar :size="76" :src="user?.avatar || undefined">
              {{ initial }}
            </a-avatar>
          </div>
          <h2>{{ user?.nickname || user?.username || '-' }}</h2>
          <p class="summary-username">@{{ user?.username }}</p>
          <a-tag :color="roleColor">{{ roleText }}</a-tag>

          <div class="summary-meta">
            <div>
              <span>注册时间</span>
              <strong>{{ formatDate(user?.createTime) }}</strong>
            </div>
            <div>
              <span>最后登录</span>
              <strong>{{ formatDate(user?.lastLoginTime) }}</strong>
            </div>
          </div>

          <a-button block class="summary-btn" @click="$router.push('/my/courses')">
            我的课程 <ArrowRightOutlined />
          </a-button>
        </aside>

        <main class="profile-main">
          <section class="panel">
            <div class="panel-head">
              <div>
                <h2>基本资料</h2>
                <p>这些信息会展示在你的个人主页和课程评价中</p>
              </div>
            </div>

            <a-form layout="vertical" :model="profileForm" @finish="saveProfile">
              <a-row :gutter="16">
                <a-col :xs="24" :md="12">
                  <a-form-item label="昵称">
                    <a-input v-model:value="profileForm.nickname" placeholder="你的昵称" />
                  </a-form-item>
                </a-col>
                <a-col :xs="24" :md="12">
                  <a-form-item label="头像地址">
                    <a-input v-model:value="profileForm.avatar" placeholder="https://..." />
                  </a-form-item>
                </a-col>
              </a-row>

              <a-row :gutter="16">
                <a-col :xs="24" :md="12">
                  <a-form-item label="邮箱">
                    <a-input v-model:value="profileForm.email" placeholder="you@example.com" />
                  </a-form-item>
                </a-col>
                <a-col :xs="24" :md="12">
                  <a-form-item label="手机号">
                    <a-input v-model:value="profileForm.phone" placeholder="手机号" />
                  </a-form-item>
                </a-col>
              </a-row>

              <a-form-item label="性别">
                <a-select v-model:value="profileForm.gender" :options="genderOptions" style="max-width: 200px" />
              </a-form-item>

              <a-button type="primary" html-type="submit" :loading="savingProfile">保存资料</a-button>
            </a-form>
          </section>

          <section class="panel">
            <div class="panel-head">
              <div>
                <h2>修改密码</h2>
                <p>修改后需要重新登录，当前登录状态会失效</p>
              </div>
            </div>

            <a-form layout="vertical" :model="passwordForm" @finish="savePassword">
              <a-form-item label="当前密码" required>
                <a-input-password v-model:value="passwordForm.oldPassword" placeholder="请输入当前密码" />
              </a-form-item>
              <a-row :gutter="16">
                <a-col :xs="24" :md="12">
                  <a-form-item label="新密码" required>
                    <a-input-password v-model:value="passwordForm.newPassword" placeholder="6-20 位" />
                  </a-form-item>
                </a-col>
                <a-col :xs="24" :md="12">
                  <a-form-item label="确认新密码" required>
                    <a-input-password v-model:value="passwordForm.confirmPassword" placeholder="再次输入新密码" />
                  </a-form-item>
                </a-col>
              </a-row>

              <a-button type="primary" html-type="submit" :loading="savingPassword">修改密码</a-button>
            </a-form>
          </section>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { ArrowRightOutlined } from '@ant-design/icons-vue'
import { changePassword, updateProfile } from '../../api/auth'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)

const savingProfile = ref(false)
const savingPassword = ref(false)

const genderOptions = [
  { value: 0, label: '保密' },
  { value: 1, label: '男' },
  { value: 2, label: '女' }
]

const profileForm = reactive({
  nickname: user.value?.nickname || '',
  avatar: user.value?.avatar || '',
  email: user.value?.email || '',
  phone: user.value?.phone || '',
  gender: user.value?.gender ?? 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const initial = computed(() => {
  const name = user.value?.nickname || user.value?.username || 'U'
  return String(name).charAt(0).toUpperCase()
})

const roleText = computed(() => {
  return { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }[user.value?.role] || '用户'
})

const roleColor = computed(() => {
  return { STUDENT: 'blue', TEACHER: 'green', ADMIN: 'red' }[user.value?.role] || 'default'
})

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '-'
}

function syncForm() {
  Object.assign(profileForm, {
    nickname: user.value?.nickname || '',
    avatar: user.value?.avatar || '',
    email: user.value?.email || '',
    phone: user.value?.phone || '',
    gender: user.value?.gender ?? 0
  })
}

onMounted(async () => {
  await userStore.fetchProfile()
  syncForm()
})

async function saveProfile() {
  savingProfile.value = true
  try {
    await updateProfile(profileForm)
    await userStore.fetchProfile()
    message.success('资料已保存')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    message.warning('请填写当前密码和新密码')
    return
  }
  if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
    message.warning('新密码长度需为 6-20 位')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    message.warning('两次输入的新密码不一致')
    return
  }
  savingPassword.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    message.success('密码已修改，请重新登录')
    await userStore.logout()
    router.push('/login')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    savingPassword.value = false
  }
}
</script>

<style scoped>
.profile-head {
  margin-bottom: 28px;
}

.profile-head h1 {
  margin-top: 10px;
  font-size: 36px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.profile-head p {
  margin-top: 8px;
  color: var(--text-2);
  font-size: 14px;
}

.profile-grid {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 24px;
  align-items: start;
}

.profile-summary {
  position: sticky;
  top: 96px;
  padding: 28px 24px;
  text-align: center;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: var(--shadow-sm);
}

.summary-avatar :deep(.ant-avatar) {
  background: linear-gradient(135deg, #6366f1, #a855f7);
  font-size: 28px;
  font-weight: 800;
}

.profile-summary h2 {
  margin-top: 14px;
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.summary-username {
  margin: 4px 0 12px;
  font-size: 12px;
  color: var(--text-3);
}

.summary-meta {
  display: grid;
  gap: 12px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px dashed rgba(15, 23, 42, 0.1);
  text-align: left;
}

.summary-meta div {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  font-size: 12px;
}

.summary-meta span {
  color: var(--text-3);
}

.summary-meta strong {
  font-weight: 600;
  color: var(--text-1);
}

.summary-btn {
  margin-top: 22px;
}

.profile-main {
  display: grid;
  gap: 22px;
}

.panel {
  padding: 28px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 22px;
  box-shadow: var(--shadow-sm);
}

.panel-head {
  margin-bottom: 20px;
}

.panel-head h2 {
  font-size: 19px;
  font-weight: 780;
  letter-spacing: -0.02em;
}

.panel-head p {
  margin-top: 6px;
  color: var(--text-3);
  font-size: 12px;
}

@media (max-width: 900px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }

  .profile-summary {
    position: static;
  }

  .profile-head h1 {
    font-size: 30px;
  }
}
</style>