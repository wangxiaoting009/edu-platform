<template>
  <div class="notfound page-shell">
    <div class="page-container nf-inner">
      <span class="eyebrow">LOST IN LEARNING</span>
      <div class="nf-code">404</div>
      <h1>页面走丢了</h1>
      <p>你访问的页面不存在，或者已经被移动。</p>
      <div class="nf-actions">
        <a-button type="primary" size="large" @click="$router.push('/')">回到首页</a-button>
        <a-button size="large" class="nf-ghost" @click="$router.push('/courses')">浏览课程</a-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.notfound {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 62vh;
  text-align: center;
}

.nf-code {
  margin: 16px 0 4px;
  font-size: clamp(88px, 18vw, 160px);
  font-weight: 900;
  line-height: 1;
  letter-spacing: -0.06em;
  background: linear-gradient(120deg, #4f46e5, #a855f7 55%, #ec4899);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.nf-inner h1 {
  font-size: 30px;
  font-weight: 820;
  letter-spacing: -0.03em;
}

.nf-inner p {
  margin-top: 10px;
  color: var(--text-2);
  font-size: 14px;
}

.nf-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 28px;
}

.nf-ghost {
  background: #fff;
  border-color: var(--border);
}
</style>