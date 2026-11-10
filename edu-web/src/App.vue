<template>
  <a-config-provider :locale="zhCN" :theme="theme">
    <router-view />
  </a-config-provider>
</template>

<script setup>
import zhCN from 'ant-design-vue/es/locale/zh_CN'

const theme = {
  token: {
    colorPrimary: '#4f46e5',
    colorInfo: '#4f46e5',
    colorLink: '#4f46e5',
    colorSuccess: '#16a34a',
    colorWarning: '#f59e0b',
    colorBgLayout: '#f6f7fb',
    colorText: '#0f172a',
    colorTextSecondary: '#475569',
    colorBorder: 'rgba(15, 23, 42, 0.10)',
    borderRadius: 12,
    borderRadiusLG: 18,
    controlHeight: 40,
    fontFamily: "'Inter', 'PingFang SC', 'Microsoft YaHei', system-ui, -apple-system, sans-serif",
    boxShadowSecondary: '0 24px 60px -28px rgba(15, 23, 42, 0.35)'
  },
  components: {
    Button: {
      fontWeight: 600,
      primaryShadow: '0 10px 24px -10px rgba(79, 70, 229, 0.55)'
    },
    Card: {
      borderRadiusLG: 18
    },
    Modal: {
      borderRadiusLG: 20
    },
    Table: {
      headerBg: '#f8fafc',
      headerColor: '#475569'
    }
  }
}
</script>

<style>
#app {
  min-height: 100vh;
}
</style>