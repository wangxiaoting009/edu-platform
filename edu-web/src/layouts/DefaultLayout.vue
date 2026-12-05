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
            <a-dropdown placement="bottomRight" trigger="click" @openChange="onNoticeOpen">
              <button class="bell-trigger" title="消息通知">
                <a-badge :count="unreadCount" :offset="[4, -4]" size="small">
                  <BellOutlined class="bell-icon" />
                </a-badge>
              </button>
              <template #overlay>
                <div class="notice-pop">
                  <header class="notice-pop-head">
                    <strong>消息通知</strong>
                    <a @click="goNotifications">查看全部</a>
                  </header>
                  <a-empty
                    v-if="!latestNotices.length"
                    description="暂无消息"
                    class="notice-empty"
                  />
                  <div v-else class="notice-pop-list">
                    <div
                      v-for="notice in latestNotices"
                      :key="notice.id"
                      class="notice-pop-item"
                      :class="{ unread: !notice.read }"
                      @click="openNotice(notice)"
                    >
                      <span class="notice-dot" :class="{ active: !notice.read }"></span>
                      <div class="notice-copy">
                        <strong>{{ notice.title }}</strong>
                        <p>{{ notice.content }}</p>
                        <span class="notice-time">{{ formatNoticeTime(notice.createTime) }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </template>
            </a-dropdown>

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
                  <a-menu-item key="orders" @click="router.push('/my/orders')">
                    <ShoppingCartOutlined /> 我的订单
                  </a-menu-item>
                  <a-menu-item key="notifications" @click="router.push('/notifications')">
                    <BellOutlined /> 消息通知
                  </a-menu-item>
                  <a-menu-item v-if="userStore.isTeacher" key="teacher" @click="router.push('/teacher')">
                    <SolutionOutlined /> 教师工作台
                  </a-menu-item>
                  <a-menu-item v-if="userStore.isAdmin" key="admin" @click="router.push('/admin')">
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
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowUpOutlined,
  BellOutlined,
  BookOutlined,
  DownOutlined,
  GithubOutlined,
  HeartOutlined,
  LogoutOutlined,
  MailOutlined,
  MenuOutlined,
  ReadOutlined,
  SettingOutlined,
  ShoppingCartOutlined,
  SolutionOutlined,
  UserOutlined,
  WechatOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '../store/user'
import {
  getUnreadCount,
  listNotifications,
  markNotificationRead
} from '../api/notification'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const unreadCount = ref(0)
const latestNotices = ref([])

const navItems = computed(() => {
  const items = [
    { label: '首页', path: '/' },
    { label: '课程中心', path: '/courses' }
  ]
  if (userStore.isLoggedIn) items.push({ label: '我的课程', path: '/my/courses' })
  if (userStore.isTeacher) items.push({ label: '教师工作台', path: '/teacher' })
  if (userStore.isAdmin) items.push({ label: '管理后台', path: '/admin' })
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
  if (item.path === '/teacher') {
    return route.path === '/teacher' || route.path.startsWith('/teacher/')
  }
  if (item.path === '/admin') {
    return route.path === '/admin' || route.path.startsWith('/admin/')
  }
  return route.path.startsWith(item.path)
}

async function fetchUnread() {
  if (!userStore.isLoggedIn) return
  try {
    const res = await getUnreadCount()
    unreadCount.value = Number(res.data) || 0
  } catch (e) {
    // 忽略未读数失败，不影响页面
  }
}

async function fetchLatestNotices() {
  if (!userStore.isLoggedIn) return
  try {
    const res = await listNotifications({ page: 1, size: 5 })
    latestNotices.value = res.data.records || []
    unreadCount.value = latestNotices.value.filter(item => !item.read).length || unreadCount.value
  } catch (e) {
    // 忽略通知加载失败
  }
}

function onNoticeOpen(open) {
  if (open) {
    fetchLatestNotices()
    fetchUnread()
  }
}

async function openNotice(notice) {
  if (!notice.read) {
    try {
      await markNotificationRead(notice.id)
      notice.read = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (e) {
      // 忽略标记失败
    }
  }
  if (notice.link) router.push(notice.link)
}

function goNotifications() {
  router.push('/notifications')
}

function formatNoticeTime(value) {
  return value ? String(value).replace('T', ' ').slice(5, 16) : ''
}

watch(
  () => route.path,
  () => {
    if (userStore.isLoggedIn) fetchUnread()
  }
)

onMounted(() => {
  if (userStore.isLoggedIn) fetchUnread()
})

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

.bell-trigger {
  width: 40px;
  height: 40px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: #fff;
  color: var(--text-2);
  cursor: pointer;
  transition: all 0.2s ease;
}

.bell-trigger:hover {
  color: var(--brand-600);
  border-color: var(--brand-200);
  background: var(--brand-50);
}

.bell-icon {
  font-size: 16px;
}

.notice-pop {
  width: 340px;
  padding: 6px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 16px;
  box-shadow: 0 24px 60px -30px rgba(15, 23, 42, 0.4);
}

.notice-pop-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-bottom: 1px solid var(--border);
}

.notice-pop-head strong {
  font-size: 13px;
}

.notice-pop-head a {
  font-size: 12px;
  color: var(--brand-600);
}

.notice-empty {
  padding: 24px 0;
  margin: 0;
}

.notice-pop-list {
  max-height: 340px;
  overflow: auto;
}

.notice-pop-item {
  display: flex;
  gap: 10px;
  padding: 11px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.notice-pop-item:hover {
  background: #f8fafc;
}

.notice-pop-item.unread {
  background: #f7f5ff;
}

.notice-dot {
  width: 7px;
  height: 7px;
  margin-top: 6px;
  border-radius: 50%;
  background: #e2e8f0;
  flex-shrink: 0;
}

.notice-dot.active {
  background: var(--brand-500);
}

.notice-copy {
  min-width: 0;
}

.notice-copy strong {
  font-size: 13px;
  font-weight: 650;
}

.notice-copy p {
  margin-top: 3px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--text-3);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-time {
  display: block;
  margin-top: 4px;
  font-size: 11px;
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