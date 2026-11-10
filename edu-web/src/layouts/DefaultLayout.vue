<template>
  <div class="site">
    <header class="site-header">
      <div class="header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark"><ReadOutlined /></span>
          <span class="brand-text">
            <strong>云课堂</strong>
            <small>ONLINE LEARNING</small>
          </span>
        </router-link>

        <nav class="nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: isActive(item) }"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <a-dropdown placement="bottomRight">
              <button class="user-trigger">
                <a-avatar :size="34" :src="userStore.user?.avatar || undefined" class="user-avatar">
                  {{ initial }}
                </a-avatar>
                <span class="user-name">{{ userStore.user?.nickname || userStore.user?.username }}</span>
                <DownOutlined class="chev" />
              </button>
              <template #overlay>
                <a-menu class="user-menu">
                  <a-menu-item key="profile" @click="router.push('/profile')">
                    <UserOutlined /> 个人中心
                  </a-menu-item>
                  <a-menu-item key="my" @click="router.push('/my/courses')">
                    <BookOutlined /> 我的课程
                  </a-menu-item>
                  <a-menu-item key="favorites" @click="router.push('/my/favorites')">
                    <HeartOutlined /> 我的收藏
                  </a-menu-item>
                  <a-menu-item v-if="userStore.isTeacher" key="teacher" @click="router.push('/teacher/courses')">
                    <SolutionOutlined /> 教师工作台
                  </a-menu-item>
                  <a-menu-item v-if="userStore.isAdmin" key="admin" @click="router.push('/admin/users')">
                    <SettingOutlined /> 管理后台
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout" @click="handleLogout">
                    <LogoutOutlined /> 退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <a-button type="text" @click="router.push('/login')">登录</a-button>
            <a-button type="primary" @click="router.push('/register')">免费注册</a-button>
          </template>

          <div class="mobile-menu">
            <a-dropdown placement="bottomRight">
              <button class="mobile-trigger"><MenuOutlined /></button>
              <template #overlay>
                <a-menu>
                  <a-menu-item v-for="item in navItems" :key="item.path" @click="router.push(item.path)">
                    {{ item.label }}
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="page-container footer-inner">
        <div class="footer-brand">
          <div class="brand footer-brand-row">
            <span class="brand-mark"><ReadOutlined /></span>
            <span class="brand-text">
              <strong>云课堂</strong>
              <small>ONLINE LEARNING</small>
            </span>
          </div>
          <p>把热爱变成能力，从一门好课开始。</p>
        </div>

        <div class="footer-links">
          <div>
            <h4>学习</h4>
            <router-link to="/courses">课程中心</router-link>
            <router-link to="/my/courses">我的课程</router-link>
            <router-link to="/#faq">常见问题</router-link>
          </div>
          <div>
            <h4>创作</h4>
            <router-link to="/teacher/courses">教师工作台</router-link>
            <router-link to="/register">成为讲师</router-link>
          </div>
          <div>
            <h4>关于</h4>
            <router-link to="/#about">关于我们</router-link>
            <a href="mailto:hello@yunclass.dev">联系我们</a>
            <router-link to="/courses">平台介绍</router-link>
          </div>
          <div>
            <h4>关注</h4>
            <a href="mailto:hello@yunclass.dev">hello@yunclass.dev</a>
            <div class="footer-social">
              <a href="mailto:hello@yunclass.dev" title="邮箱"><MailOutlined /></a>
              <a href="https://github.com" target="_blank" rel="noopener noreferrer" title="GitHub"><GithubOutlined /></a>
              <span title="微信（演示）"><WechatOutlined /></span>
            </div>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <span>© 2026 云课堂 · 用技术连接好教育</span>
        <button class="to-top" @click="backToTop"><ArrowUpOutlined /> 回到顶部</button>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowUpOutlined,
  BookOutlined,
  DownOutlined,
  GithubOutlined,
  HeartOutlined,
  LogoutOutlined,
  MailOutlined,
  MenuOutlined,
  ReadOutlined,
  SettingOutlined,
  SolutionOutlined,
  UserOutlined,
  WechatOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = computed(() => {
  const items = [
    { label: '首页', path: '/' },
    { label: '课程中心', path: '/courses' }
  ]
  if (userStore.isLoggedIn) items.push({ label: '我的课程', path: '/my/courses' })
  if (userStore.isTeacher) items.push({ label: '教师工作台', path: '/teacher/courses' })
  if (userStore.isAdmin) items.push({ label: '管理后台', path: '/admin/users' })
  return items
})

const initial = computed(() => {
  const name = userStore.user?.nickname || userStore.user?.username || 'U'
  return String(name).charAt(0).toUpperCase()
})

function isActive(item) {
  if (item.path === '/') return route.path === '/'
  if (item.path === '/courses') {
    return route.path === '/courses' || route.path.startsWith('/course/')
  }
  if (item.path === '/my/courses') {
    return route.path.startsWith('/my/') || route.path.startsWith('/learn/')
  }
  return route.path.startsWith(item.path)
}

async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}

function backToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<style scoped>
.site {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 72px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: saturate(180%) blur(18px);
  border-bottom: 1px solid rgba(15, 23, 42, 0.06);
}

.header-inner {
  max-width: var(--max-width);
  height: 100%;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  flex-shrink: 0;
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 13px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 19px;
  background: linear-gradient(135deg, #6366f1, #a855f7 55%, #ec4899);
  box-shadow: 0 10px 22px -10px rgba(99, 102, 241, 0.7);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.05;
}

.brand-text strong {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--text-1);
}

.brand-text small {
  margin-top: 4px;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--text-3);
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  padding: 9px 14px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-2);
  transition: color 0.2s ease, background 0.2s ease;
  white-space: nowrap;
}

.nav-link:hover {
  color: var(--brand-600);
  background: var(--brand-50);
}

.nav-link.active {
  color: var(--brand-600);
  background: var(--brand-50);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 5px 10px 5px 5px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease;
}

.user-trigger:hover {
  background: #f8fafc;
  border-color: var(--border);
}

.user-avatar {
  background: linear-gradient(135deg, #6366f1, #a855f7);
  color: #fff;
  font-weight: 700;
}

.user-name {
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}

.chev {
  font-size: 10px;
  color: var(--text-3);
}

.mobile-menu {
  display: none;
}

.mobile-trigger {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: #fff;
  color: var(--text-2);
  cursor: pointer;
}

.site-main {
  flex: 1;
}

.site-footer {
  margin-top: 40px;
  background: #0b1020;
  color: rgba(255, 255, 255, 0.72);
}

.footer-inner {
  display: flex;
  justify-content: space-between;
  gap: 48px;
  padding-top: 56px;
  padding-bottom: 40px;
}

.footer-brand {
  max-width: 340px;
}

.footer-brand-row .brand-text strong {
  color: #fff;
}

.footer-brand-row .brand-text small {
  color: rgba(255, 255, 255, 0.4);
}

.footer-brand p {
  margin-top: 18px;
  line-height: 1.8;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.55);
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(4, minmax(110px, 1fr));
  gap: 36px;
}

.footer-links h4 {
  margin-bottom: 14px;
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.footer-links a,
.footer-links span {
  display: block;
  margin-bottom: 10px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.55);
  transition: color 0.2s ease;
}

.footer-links a:hover {
  color: #fff;
}

.footer-social {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.footer-social a,
.footer-social span {
  width: 34px;
  height: 34px;
  margin: 0;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.65);
  cursor: pointer;
  transition: all 0.2s ease;
}

.footer-social a:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.12);
}

.footer-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  max-width: var(--max-width);
  margin: 0 auto;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding: 18px 24px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
}

.to-top {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: transparent;
  color: rgba(255, 255, 255, 0.55);
  padding: 7px 13px;
  border-radius: 999px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.to-top:hover {
  color: #fff;
  border-color: rgba(255, 255, 255, 0.3);
}

@media (max-width: 880px) {
  .nav {
    display: none;
  }

  .mobile-menu {
    display: inline-flex;
  }
}

@media (max-width: 720px) {
  .header-inner {
    padding: 0 18px;
    gap: 12px;
  }

  .brand-text small {
    display: none;
  }

  .user-name,
  .chev {
    display: none;
  }

  .footer-inner {
    flex-direction: column;
    gap: 36px;
    padding-top: 40px;
  }

  .footer-links {
    grid-template-columns: repeat(2, minmax(120px, 1fr));
    gap: 24px;
  }

  .footer-bottom {
    flex-direction: column;
    align-items: flex-start;
    padding: 18px;
  }
}
</style>