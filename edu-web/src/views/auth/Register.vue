<template>
  <div class="auth-page">
    <aside class="auth-panel">
      <span class="panel-orb orb-1"></span>
      <span class="panel-orb orb-2"></span>

      <router-link to="/" class="auth-brand">
        <span class="brand-mark"><ReadOutlined /></span>
        <span class="brand-text">
          <strong>云课堂</strong>
          <small>ONLINE LEARNING</small>
        </span>
      </router-link>

      <div class="panel-copy">
        <span class="eyebrow light">START TODAY</span>
        <h1>开启你的<br />第一门好课</h1>
        <p>注册后即可报名课程、记录学习进度，也可以申请成为讲师，分享你的专长。</p>

        <ul class="panel-list">
          <li><CheckCircleFilled /> 免费注册，立即开始学习</li>
          <li><CheckCircleFilled /> 学习进度自动保存</li>
          <li><CheckCircleFilled /> 教师工作台完整创作工具</li>
        </ul>
      </div>

      <div class="panel-foot">© 2026 云课堂 · 用技术连接好教育</div>
    </aside>

    <main class="auth-main">
      <div class="auth-card fade-up">
        <h2>创建账号</h2>
        <p class="auth-sub">只需几秒，开始你的学习之旅</p>

        <a-form :model="form" layout="vertical" @finish="handleRegister">
          <a-form-item
            name="username"
            :rules="[
              { required: true, message: '请输入用户名' },
              { min: 3, max: 20, message: '用户名长度3-20位' }
            ]"
          >
            <a-input v-model:value="form.username" placeholder="用户名" size="large">
              <template #prefix><UserOutlined /></template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="password"
            :rules="[
              { required: true, message: '请输入密码' },
              { min: 6, max: 20, message: '密码长度6-20位' }
            ]"
          >
            <a-input-password v-model:value="form.password" placeholder="密码（6-20位）" size="large">
              <template #prefix><LockOutlined /></template>
            </a-input-password>
          </a-form-item>

          <a-form-item name="nickname">
            <a-input v-model:value="form.nickname" placeholder="昵称（选填）" size="large">
              <template #prefix><SmileOutlined /></template>
            </a-input>
          </a-form-item>

          <a-form-item name="email" :rules="[{ type: 'email', message: '请输入有效邮箱' }]">
            <a-input v-model:value="form.email" placeholder="邮箱（选填）" size="large">
              <template #prefix><MailOutlined /></template>
            </a-input>
          </a-form-item>

          <a-button type="primary" html-type="submit" block size="large" class="auth-submit" :loading="loading">
            注册
          </a-button>
        </a-form>

        <div class="auth-switch">
          已有账号？
          <router-link to="/login">立即登录</router-link>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  CheckCircleFilled,
  LockOutlined,
  MailOutlined,
  ReadOutlined,
  SmileOutlined,
  UserOutlined
} from '@ant-design/icons-vue'
import { register } from '../../api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', nickname: '', email: '' })

async function handleRegister() {
  loading.value = true
  try {
    await register(form)
    message.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  background: #fff;
}

.auth-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 44px 56px;
  overflow: hidden;
  color: #fff;
  background:
    radial-gradient(700px 420px at 90% 10%, rgba(14, 165, 233, 0.42), transparent 60%),
    radial-gradient(600px 400px at 0% 100%, rgba(236, 72, 153, 0.35), transparent 55%),
    linear-gradient(145deg, #0f172a 0%, #1e1b4b 45%, #4338ca 100%);
}

.panel-orb {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.orb-1 {
  width: 360px;
  height: 360px;
  right: -120px;
  top: 12%;
}

.orb-2 {
  width: 540px;
  height: 540px;
  right: -220px;
  top: 4%;
}

.auth-brand {
  position: relative;
  z-index: 1;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  width: fit-content;
}

.brand-mark {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(10px);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.05;
}

.brand-text strong {
  font-size: 19px;
  font-weight: 800;
}

.brand-text small {
  margin-top: 4px;
  font-size: 9px;
  letter-spacing: 0.18em;
  color: rgba(255, 255, 255, 0.55);
}

.panel-copy {
  position: relative;
  z-index: 1;
  margin: auto 0;
  max-width: 480px;
  padding: 40px 0;
}

.eyebrow.light {
  color: rgba(255, 255, 255, 0.6);
}

.panel-copy h1 {
  margin-top: 14px;
  font-size: 52px;
  line-height: 1.12;
  font-weight: 850;
  letter-spacing: -0.035em;
}

.panel-copy p {
  margin-top: 20px;
  font-size: 15px;
  line-height: 1.85;
  color: rgba(255, 255, 255, 0.72);
}

.panel-list {
  margin-top: 30px;
  list-style: none;
  display: grid;
  gap: 14px;
}

.panel-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.panel-list .anticon {
  color: #34d399;
}

.panel-foot {
  position: relative;
  z-index: 1;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.auth-main {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  background:
    radial-gradient(600px 300px at 100% 0%, rgba(99, 102, 241, 0.07), transparent 60%),
    #fff;
}

.auth-card {
  width: 100%;
  max-width: 390px;
}

.auth-card h2 {
  font-size: 30px;
  font-weight: 820;
  letter-spacing: -0.03em;
}

.auth-sub {
  margin: 8px 0 28px;
  font-size: 14px;
  color: var(--text-3);
}

.auth-card :deep(.ant-input-affix-wrapper) {
  padding: 9px 14px;
  border-radius: 12px;
}

.auth-submit {
  height: 48px;
  margin-top: 6px;
  border-radius: 12px;
  font-size: 15px;
}

.auth-switch {
  margin-top: 22px;
  text-align: center;
  font-size: 13px;
  color: var(--text-3);
}

.auth-switch a {
  color: var(--brand-600);
  font-weight: 650;
  margin-left: 4px;
}

@media (max-width: 900px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .auth-panel {
    display: none;
  }

  .auth-main {
    min-height: 100vh;
  }
}
</style>