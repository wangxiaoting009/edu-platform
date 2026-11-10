<template>
  <div class="catalog">
    <section class="catalog-head">
      <span class="head-orb"></span>
      <div class="page-container">
        <span class="eyebrow">COURSE CATALOG</span>
        <h1>课程中心</h1>
        <p>按方向筛选、用关键词搜索，找到适合你的下一门课。</p>
        <div class="catalog-search">
          <a-input-search
            v-model:value="keywordInput"
            size="large"
            placeholder="搜索课程名称或关键词..."
            enter-button="搜索"
            allow-clear
            @search="applySearch"
          />
        </div>
      </div>
    </section>

    <div class="page-container catalog-body">
      <aside class="filter-panel">
        <div class="filter-group">
          <h3>课程分类</h3>
          <button class="filter-item" :class="{ active: !categoryId }" @click="setCategory(null)">
            全部课程
            <span class="filter-count">{{ total }}</span>
          </button>
          <button
            v-for="parent in parents"
            :key="parent.id"
            class="filter-item"
            :class="{ active: categoryId === parent.id }"
            @click="setCategory(parent.id)"
          >
            {{ parent.name }}
          </button>

          <div v-if="siblings.length" class="sub-list">
            <button
              v-for="child in siblings"
              :key="child.id"
              class="sub-item"
              :class="{ active: categoryId === child.id }"
              @click="setCategory(child.id)"
            >
              {{ child.name }}
            </button>
          </div>
        </div>

        <div class="filter-group">
          <h3>价格</h3>
          <button class="filter-item" :class="{ active: !priceType }" @click="setPriceType(null)">全部</button>
          <button class="filter-item" :class="{ active: priceType === 'free' }" @click="setPriceType('free')">免费</button>
          <button class="filter-item" :class="{ active: priceType === 'paid' }" @click="setPriceType('paid')">付费</button>
        </div>

        <div class="filter-group">
          <h3>难度</h3>
          <button class="filter-item" :class="{ active: !difficulty }" @click="setDifficulty(null)">全部</button>
          <button
            v-for="item in difficulties"
            :key="item.value"
            class="filter-item"
            :class="{ active: difficulty === item.value }"
            @click="setDifficulty(item.value)"
          >
            {{ item.label }}
          </button>
        </div>

        <div class="filter-group">
          <h3>排序方式</h3>
          <button class="filter-item" :class="{ active: sort === 'newest' }" @click="setSort('newest')">
            最新上架
          </button>
          <button class="filter-item" :class="{ active: sort === 'popular' }" @click="setSort('popular')">
            最受欢迎
          </button>
          <button class="filter-item" :class="{ active: sort === 'rating' }" @click="setSort('rating')">
            评分最高
          </button>
        </div>
      </aside>

      <main class="catalog-main">
        <div class="catalog-toolbar">
          <div class="result-text">
            共 <strong>{{ total }}</strong> 门课程
            <span v-if="keyword">· 关键词 “{{ keyword }}”</span>
          </div>
          <a-button v-if="hasFilters" type="link" @click="resetFilters">清除筛选</a-button>
        </div>

        <div v-if="loading" class="course-grid">
          <CourseCardSkeleton v-for="index in pageSize" :key="index" />
        </div>
        <div v-else-if="courses.length" class="course-grid">
          <CourseCard
            v-for="course in courses"
            :key="course.id"
            :course="course"
            :category-name="categoryName(course.categoryId)"
          />
        </div>
        <div v-else class="empty-wrap">
          <a-empty description="没有找到匹配的课程">
            <a-button type="primary" @click="resetFilters">查看全部课程</a-button>
          </a-empty>
        </div>

        <div v-if="total > pageSize" class="pagination-wrap">
          <a-pagination
            :current="page"
            :page-size="pageSize"
            :total="total"
            :show-size-changer="false"
            show-less-items
            @change="onPageChange"
          />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CourseCard from '../../components/CourseCard.vue'
import CourseCardSkeleton from '../../components/CourseCardSkeleton.vue'
import { getCategoryTree, listCourses } from '../../api/course'

const route = useRoute()
const router = useRouter()

const pageSize = 9
const categories = ref([])
const courses = ref([])
const total = ref(0)
const loading = ref(false)
const keywordInput = ref('')

const difficulties = [
  { value: 1, label: '入门' },
  { value: 2, label: '中级' },
  { value: 3, label: '高级' }
]

const keyword = computed(() => String(route.query.keyword || ''))
const sort = computed(() => String(route.query.sort || 'newest'))
const priceType = computed(() => String(route.query.priceType || ''))
const difficulty = computed(() => {
  const value = Number(route.query.difficulty)
  return Number.isFinite(value) && value > 0 ? value : null
})
const page = computed(() => Math.max(Number(route.query.page) || 1, 1))
const categoryId = computed(() => {
  const value = Number(route.query.categoryId)
  return Number.isFinite(value) && value > 0 ? value : null
})

const parents = computed(() => categories.value.filter(item => item.parentId === 0))

const selectedParent = computed(() => {
  if (!categoryId.value) return null
  const selected = categories.value.find(item => item.id === categoryId.value)
  if (!selected) return null
  return selected.parentId === 0
    ? selected
    : categories.value.find(item => item.id === selected.parentId) || null
})

const siblings = computed(() => {
  if (!selectedParent.value) return []
  return categories.value.filter(item => item.parentId === selectedParent.value.id)
})

const hasFilters = computed(() =>
  Boolean(keyword.value) ||
  Boolean(categoryId.value) ||
  Boolean(priceType.value) ||
  Boolean(difficulty.value) ||
  sort.value !== 'newest'
)

function categoryName(id) {
  return categories.value.find(item => item.id === id)?.name || ''
}

async function fetchCategories() {
  try {
    const res = await getCategoryTree()
    categories.value = res.data || []
  } catch (e) {
    // 错误提示已由拦截器处理
  }
}

async function fetchCourses() {
  loading.value = true
  try {
    const res = await listCourses({
      page: page.value,
      size: pageSize,
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      sort: sort.value,
      priceType: priceType.value || undefined,
      difficulty: difficulty.value || undefined
    })
    courses.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function pushQuery(patch) {
  const query = { ...route.query, ...patch }
  Object.keys(query).forEach(key => {
    if (query[key] === undefined || query[key] === null || query[key] === '') delete query[key]
  })
  router.push({ path: '/courses', query })
}

function applySearch(value) {
  pushQuery({ keyword: String(value || '').trim() || undefined, page: undefined })
}

function setCategory(id) {
  pushQuery({ categoryId: id || undefined, page: undefined })
}

function setSort(value) {
  pushQuery({ sort: value, page: undefined })
}

function setPriceType(value) {
  pushQuery({ priceType: value || undefined, page: undefined })
}

function setDifficulty(value) {
  pushQuery({ difficulty: value || undefined, page: undefined })
}

function onPageChange(nextPage) {
  pushQuery({ page: nextPage > 1 ? nextPage : undefined })
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function resetFilters() {
  keywordInput.value = ''
  router.push({ path: '/courses' })
}

watch(
  () => route.query,
  query => {
    keywordInput.value = String(query.keyword || '')
    fetchCourses()
  },
  { immediate: true }
)

onMounted(fetchCategories)
</script>

<style scoped>
.catalog {
  padding-bottom: 72px;
}

.catalog-head {
  position: relative;
  padding: 56px 0 48px;
  overflow: hidden;
  background:
    radial-gradient(700px 320px at 85% 0%, rgba(168, 85, 247, 0.14), transparent 60%),
    radial-gradient(600px 300px at 5% 20%, rgba(99, 102, 241, 0.12), transparent 55%),
    #fbfcff;
  border-bottom: 1px solid var(--border);
}

.head-orb {
  position: absolute;
  width: 320px;
  height: 320px;
  right: 6%;
  top: -160px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.25), transparent 65%);
  filter: blur(8px);
}

.catalog-head h1 {
  position: relative;
  margin-top: 12px;
  font-size: 42px;
  font-weight: 850;
  letter-spacing: -0.035em;
}

.catalog-head p {
  position: relative;
  margin-top: 10px;
  color: var(--text-2);
  font-size: 15px;
}

.catalog-search {
  position: relative;
  max-width: 560px;
  margin-top: 24px;
}

.catalog-search :deep(.ant-input-affix-wrapper) {
  padding: 8px 14px;
  background: #fff;
  box-shadow: 0 18px 40px -28px rgba(15, 23, 42, 0.35);
}

.catalog-search :deep(.ant-input-search-button) {
  height: 44px;
  padding: 0 22px;
  font-weight: 700;
}

.catalog-body {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 32px;
  padding-top: 36px;
}

.filter-panel {
  align-self: start;
  position: sticky;
  top: 96px;
  padding: 22px;
  border-radius: 20px;
  background: #fff;
  border: 1px solid var(--border);
  box-shadow: var(--shadow-sm);
}

.filter-group + .filter-group {
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid var(--border);
}

.filter-group h3 {
  margin-bottom: 12px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--text-3);
}

.filter-item {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 12px;
  margin-bottom: 4px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--text-2);
  font-size: 14px;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;
}

.filter-item:hover {
  background: #f8fafc;
  color: var(--text-1);
}

.filter-item.active {
  background: var(--brand-50);
  color: var(--brand-600);
  font-weight: 650;
}

.filter-count {
  font-size: 12px;
  color: var(--text-3);
}

.sub-list {
  margin: 8px 0 0 10px;
  padding-left: 12px;
  border-left: 1px solid var(--border);
}

.sub-item {
  width: 100%;
  padding: 7px 10px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--text-2);
  font-size: 13px;
  text-align: left;
  cursor: pointer;
}

.sub-item:hover {
  background: #f8fafc;
}

.sub-item.active {
  color: var(--brand-600);
  background: var(--brand-50);
  font-weight: 650;
}

.catalog-main {
  min-width: 0;
}

.catalog-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  min-height: 32px;
}

.result-text {
  font-size: 13px;
  color: var(--text-3);
}

.result-text strong {
  color: var(--text-1);
  font-size: 15px;
}

.empty-wrap {
  padding: 64px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

@media (max-width: 900px) {
  .catalog-body {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .filter-panel {
    position: static;
    padding: 18px;
  }

  .filter-item {
    display: inline-flex;
    width: auto;
    margin-right: 6px;
  }

  .sub-list {
    margin-left: 0;
    padding-left: 0;
    border-left: 0;
  }

  .sub-item {
    display: inline-flex;
    width: auto;
  }

  .catalog-head h1 {
    font-size: 34px;
  }
}
</style>