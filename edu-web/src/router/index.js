import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { requiresAuth: false, title: '注册' }
  },
  {
    path: '/',
    component: () => import('../layouts/DefaultLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('../views/home/Index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'courses',
        name: 'CourseList',
        component: () => import('../views/course/CourseList.vue'),
        meta: { title: '课程中心' }
      },
      {
        path: 'course/:id',
        name: 'CourseDetail',
        component: () => import('../views/course/Detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'my/courses',
        name: 'MyCourses',
        component: () => import('../views/my/MyCourses.vue'),
        meta: { title: '我的课程' }
      },
      {
        path: 'my/favorites',
        name: 'MyFavorites',
        component: () => import('../views/my/Favorites.vue'),
        meta: { title: '我的收藏' }
      },
      {
        path: 'my/orders',
        name: 'MyOrders',
        component: () => import('../views/my/Orders.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'learn/:id',
        name: 'Learn',
        component: () => import('../views/course/Learn.vue'),
        meta: { title: '课程学习' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/user/Profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'teacher',
        name: 'TeacherDashboard',
        component: () => import('../views/teacher/Dashboard.vue'),
        meta: { requiresTeacher: true, title: '教师工作台' }
      },
      {
        path: 'teacher/courses',
        name: 'TeacherCourses',
        component: () => import('../views/teacher/CourseList.vue'),
        meta: { requiresTeacher: true, title: '课程管理' }
      },
      {
        path: 'teacher/course/:id/content',
        name: 'TeacherCourseContent',
        component: () => import('../views/teacher/CourseContent.vue'),
        meta: { requiresTeacher: true, title: '内容管理' }
      },
      {
        path: 'admin',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { requiresAdmin: true, title: '平台概览' }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/UserList.vue'),
        meta: { requiresAdmin: true, title: '用户管理' }
      },
      {
        path: 'admin/courses',
        name: 'AdminCourses',
        component: () => import('../views/admin/CourseAudit.vue'),
        meta: { requiresAdmin: true, title: '课程审核' }
      },
      {
        path: 'admin/orders',
        name: 'AdminOrders',
        component: () => import('../views/admin/Orders.vue'),
        meta: { requiresAdmin: true, title: '订单管理' }
      },
      {
        path: 'instructor/:id',
        name: 'Instructor',
        component: () => import('../views/instructor/Detail.vue'),
        meta: { title: '讲师主页' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('../views/notification/List.vue'),
        meta: { title: '消息通知' }
      },
      {
        path: ':pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('../views/NotFound.vue'),
        meta: { title: '页面不存在' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, top: 88 }
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }
  if (to.meta.requiresTeacher) {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (!user || !['TEACHER', 'ADMIN'].includes(user.role)) {
      next('/')
      return
    }
  }
  if (to.meta.requiresAdmin) {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (!user || user.role !== 'ADMIN') {
      next('/')
      return
    }
  }
  next()
})

router.afterEach(to => {
  document.title = to.meta?.title ? `${to.meta.title} · 云课堂` : '云课堂 · 在线教育平台'
})

export default router