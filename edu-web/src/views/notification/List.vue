<template>
  <div class="page-container page-shell">
    <div class="section-head">
      <div>
        <span class="eyebrow">MESSAGES</span>
        <h2 class="section-title">消息通知</h2>
        <p class="section-sub">课程审核结果与平台消息都会出现在这里</p>
      </div>
      <a-button :disabled="!unread" @click="readAll">全部标为已读</a-button>
    </div>

    <a-spin :spinning="loading">
      <a-empty v-if="!items.length && !loading" description="暂无消息" />
      <div v-else class="notice-list">
        <article
          v-for="item in items"
          :key="item.id"
          class="notice-item"
          :class="{ unread: !item.read }"
          @click="open(item)"
        >
          <span class="dot" :class="{ active: !item.read }"></span>
          <div class="notice-main">
            <div class="notice-top">
              <strong>{{ item.title }}</strong>
              <span class="notice-time">{{ formatTime(item.createTime) }}</span>
            </div>
            <p>{{ item.content }}</p>
          </div>
          <ArrowRightOutlined v-if="item.link" class="notice-arrow" />
        </article>
      </div>
    </a-spin>

    <div v-if="total > 0" class="pager">
      <a-pagination
        v-model:current="page"
        :page-size="pageSize"
        :total="total"
        @change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRightOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import {
  listNotifications,
  markAllNotificationsRead,
  markNotificationRead
} from '../../api/notification'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const unread = ref(0)

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await listNotifications({ page: page.value, size: pageSize.value })
    items.value = res.data.records || []
    total.value = res.data.total || 0
    unread.value = items.value.filter(item => !item.read).length
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

async function open(item) {
  if (!item.read) {
    try {
      await markNotificationRead(item.id)
      item.read = true
      unread.value = Math.max(0, unread.value - 1)
    } catch (e) {
      // 错误提示已由拦截器处理
    }
  }
  if (item.link) {
    router.push(item.link)
  }
}

async function readAll() {
  try {
    await markAllNotificationsRead()
    items.value.forEach(item => {
      item.read = true
    })
    unread.value = 0
    message.success('已全部标为已读')
    userStore.fetchProfile()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

onMounted(fetchList)
</script>

<style scoped>
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 18px 20px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 16px;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.notice-item:hover {
  border-color: var(--brand-200);
  transform: translateY(-1px);
}

.notice-item.unread {
  background: linear-gradient(120deg, #ffffff, #f7f5ff);
  border-color: rgba(99, 102, 241, 0.28);
}

.dot {
  width: 8px;
  height: 8px;
  margin-top: 8px;
  border-radius: 50%;
  background: #e2e8f0;
  flex-shrink: 0;
}

.dot.active {
  background: var(--brand-500);
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.14);
}

.notice-main {
  flex: 1;
  min-width: 0;
}

.notice-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.notice-top strong {
  font-size: 14px;
}

.notice-time {
  font-size: 12px;
  color: var(--text-3);
  flex-shrink: 0;
}

.notice-main p {
  margin-top: 6px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-2);
}

.notice-arrow {
  margin-top: 6px;
  color: var(--text-3);
}

.pager {
  margin-top: 18px;
  text-align: center;
}
</style>