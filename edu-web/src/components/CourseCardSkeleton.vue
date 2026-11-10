<template>
  <div class="sk-card">
    <div class="sk-cover shimmer"></div>
    <div class="sk-body">
      <div class="sk-line w-80 shimmer"></div>
      <div class="sk-line w-55 shimmer"></div>
      <div class="sk-meta">
        <div class="sk-pill shimmer"></div>
        <div class="sk-pill shimmer"></div>
        <div class="sk-pill shimmer"></div>
      </div>
      <div class="sk-footer">
        <div class="sk-price shimmer"></div>
        <div class="sk-cta shimmer"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sk-card {
  overflow: hidden;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 20px;
}

.sk-cover {
  height: 168px;
}

.sk-body {
  padding: 18px;
}

.sk-line {
  height: 12px;
  border-radius: 6px;
  margin-bottom: 10px;
}

.w-80 {
  width: 80%;
}

.w-55 {
  width: 55%;
}

.sk-meta {
  display: flex;
  gap: 10px;
  margin-top: 18px;
}

.sk-pill {
  width: 54px;
  height: 10px;
  border-radius: 999px;
}

.sk-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 22px;
  padding-top: 14px;
  border-top: 1px dashed rgba(15, 23, 42, 0.08);
}

.sk-price {
  width: 56px;
  height: 18px;
  border-radius: 6px;
}

.sk-cta {
  width: 70px;
  height: 12px;
  border-radius: 6px;
}

.shimmer {
  background: linear-gradient(90deg, #eef1f6 25%, #f7f9fc 37%, #eef1f6 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

@keyframes shimmer {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}
</style>