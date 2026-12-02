<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">HR</div>
        <div class="brand-text">
          <strong>人事管理系统</strong>
          <span>People Workspace</span>
        </div>
      </div>

      <nav class="nav-list">
        <RouterLink
          v-for="item in navigation"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          <span class="nav-mark">{{ item.mark }}</span>
          <span class="nav-label">{{ item.label }}</span>
          <i class="active-line"></i>
        </RouterLink>
      </nav>

      <div class="sidebar-foot">
        <div class="sidebar-user">
          <div class="mini-avatar">{{ userInitial }}</div>
          <div class="sidebar-user-text">
            <strong>{{ currentUser?.realName || currentUser?.account || '用户' }}</strong>
            <span>{{ currentUser?.role === 1 ? '系统管理员' : '普通用户' }}</span>
          </div>
        </div>
        <p>数据驱动 · 高效协作</p>
      </div>
    </aside>

    <section class="workspace">
      <header class="topbar">
        <div>
          <div class="breadcrumb">
            <span>人事工作台</span>
            <i>/</i>
            <strong>{{ pageTitle }}</strong>
          </div>
          <h2>{{ pageTitle }}</h2>
          <p>{{ pageSubtitle }}</p>
        </div>
        <div class="topbar-meta">
          <div class="today">
            <span>{{ dateLabel }}</span>
            <strong>{{ weekLabel }}</strong>
          </div>
          <div class="topbar-avatar">{{ userInitial }}</div>
        </div>
      </header>

      <main class="content-area">
        <RouterView />
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { getCurrentUser } from '../utils/auth'

const route = useRoute()
const currentUser = getCurrentUser()

const navigation = [
  { path: '/home/employees', label: '员工管理', mark: '员' },
  { path: '/home/departments', label: '部门管理', mark: '部' },
  { path: '/home/salaries', label: '薪资管理', mark: '薪' },
  { path: '/home/attendance', label: '考勤管理', mark: '勤' },
  { path: '/home/ai', label: 'AI 智能总结', mark: 'AI' },
  { path: '/home/settings', label: '系统设置', mark: '设' },
]

const pageTitle = computed(() => String(route.meta.title || '人事管理系统'))
const pageSubtitle = computed(() => String(route.meta.subtitle || '高效管理组织与团队'))
const userInitial = computed(() => {
  const name = currentUser?.realName || currentUser?.account || '用'
  return name.slice(0, 1)
})
const now = new Date()
const dateLabel = now.toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})
const weekLabel = now.toLocaleDateString('zh-CN', { weekday: 'long' })
</script>

<style scoped>
.app-shell {
  display: flex;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: var(--page-bg);
}

.sidebar {
  position: relative;
  display: flex;
  flex: 0 0 224px;
  flex-direction: column;
  width: 224px;
  padding: 20px 14px 16px;
  border-right: 1px solid var(--border);
  background: var(--surface);
  transition:
    width 0.2s ease,
    background-color 0.25s ease;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 5px 10px 27px;
}

.brand-mark {
  display: grid;
  flex: 0 0 42px;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 13px;
  background: linear-gradient(145deg, #2563eb, #1b73d8);
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.25);
  color: white;
  font-size: 14px;
  font-weight: 800;
}

.brand-text {
  min-width: 0;
}

.brand-text strong {
  display: block;
  color: var(--text-main);
  font-size: 15px;
  white-space: nowrap;
}

.brand-text span {
  display: block;
  margin-top: 4px;
  color: var(--text-muted);
  font-size: 9px;
  letter-spacing: 0.08em;
  white-space: nowrap;
}

.nav-list {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 6px;
}

.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  min-height: 46px;
  padding: 0 12px;
  overflow: hidden;
  border-radius: 12px;
  color: var(--text-secondary);
  text-decoration: none;
  transition:
    color 0.18s ease,
    background-color 0.18s ease;
}

.nav-item:hover {
  color: var(--primary);
  background: var(--surface-soft);
}

.nav-item.active {
  color: var(--primary);
  background: var(--primary-soft);
  font-weight: 650;
}

.nav-mark {
  display: grid;
  flex: 0 0 27px;
  width: 27px;
  height: 27px;
  place-items: center;
  border-radius: 8px;
  background: var(--surface-soft);
  color: var(--text-muted);
  font-size: 10px;
  font-weight: 760;
}

.nav-item.active .nav-mark {
  background: var(--primary);
  color: white;
}

.nav-label {
  font-size: 13px;
  white-space: nowrap;
}

.active-line {
  position: absolute;
  right: 0;
  width: 3px;
  height: 20px;
  border-radius: 3px 0 0 3px;
  background: var(--primary);
  opacity: 0;
}

.nav-item.active .active-line {
  opacity: 1;
}

.sidebar-foot {
  padding: 14px 9px 4px;
  border-top: 1px solid var(--border);
}

.sidebar-user {
  display: flex;
  align-items: center;
  gap: 9px;
}

.mini-avatar {
  display: grid;
  flex: 0 0 34px;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 13px;
  font-weight: 750;
}

.sidebar-user-text {
  min-width: 0;
}

.sidebar-user-text strong,
.sidebar-user-text span {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sidebar-user-text strong {
  color: var(--text-main);
  font-size: 12px;
}

.sidebar-user-text span {
  margin-top: 3px;
  color: var(--text-muted);
  font-size: 10px;
}

.sidebar-foot > p {
  margin: 14px 0 0;
  color: var(--text-muted);
  font-size: 9px;
  letter-spacing: 0.06em;
}

.workspace {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  height: 100%;
}

.topbar {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  min-height: 102px;
  padding: 18px 28px 16px;
  border-bottom: 1px solid var(--border);
  background: color-mix(in srgb, var(--surface) 88%, transparent);
  backdrop-filter: blur(12px);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: 7px;
  color: var(--text-muted);
  font-size: 10px;
  letter-spacing: 0.02em;
}

.breadcrumb i {
  color: var(--border-strong);
  font-style: normal;
}

.breadcrumb strong {
  color: var(--primary);
}

.topbar h2 {
  margin: 0;
  color: var(--text-main);
  font-size: 20px;
  letter-spacing: -0.025em;
}

.topbar p {
  margin: 5px 0 0;
  color: var(--text-secondary);
  font-size: 12px;
}

.topbar-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

.today {
  padding-right: 16px;
  border-right: 1px solid var(--border);
  text-align: right;
}

.today span,
.today strong {
  display: block;
}

.today span {
  color: var(--text-main);
  font-size: 12px;
  font-weight: 600;
}

.today strong {
  margin-top: 3px;
  color: var(--text-muted);
  font-size: 10px;
  font-weight: 500;
}

.topbar-avatar {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  border: 4px solid var(--primary-soft);
  border-radius: 13px;
  background: var(--primary);
  color: white;
  font-size: 13px;
  font-weight: 750;
}

.content-area {
  flex: 1;
  min-height: 0;
  padding: 22px 26px 24px;
  overflow: auto;
}

.content-area > :deep(*) {
  animation: page-in 0.24s ease both;
}

@keyframes page-in {
  from {
    opacity: 0;
    transform: translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 1050px) {
  .sidebar {
    flex-basis: 78px;
    width: 78px;
    padding-inline: 10px;
  }

  .brand {
    justify-content: center;
    padding-inline: 0;
  }

  .brand-text,
  .nav-label,
  .sidebar-user-text,
  .sidebar-foot > p {
    display: none;
  }

  .nav-item {
    justify-content: center;
    padding: 0;
  }

  .sidebar-user {
    justify-content: center;
  }
}

@media (max-width: 680px) {
  .sidebar {
    position: fixed;
    z-index: 20;
    right: 0;
    bottom: 0;
    left: 0;
    display: flex;
    flex: none;
    width: 100%;
    height: 72px;
    padding: 6px 8px;
    border-top: 1px solid var(--border);
    border-right: 0;
    background: color-mix(in srgb, var(--surface) 94%, transparent);
    backdrop-filter: blur(16px);
  }

  .brand,
  .sidebar-foot {
    display: none;
  }

  .nav-list {
    flex-direction: row;
    overflow-x: auto;
    scrollbar-width: none;
  }

  .nav-list::-webkit-scrollbar {
    display: none;
  }

  .nav-item {
    flex: 0 0 72px;
    flex-direction: column;
    justify-content: center;
    gap: 3px;
    min-height: 58px;
    padding: 4px;
    border-radius: 10px;
  }

  .nav-label {
    display: block;
    font-size: 9px;
  }

  .nav-mark {
    flex: 0 0 24px;
    width: 24px;
    height: 24px;
    font-size: 8px;
  }

  .active-line {
    top: 4px;
    right: auto;
    width: 18px;
    height: 2px;
    border-radius: 2px;
  }

  .topbar {
    min-height: 88px;
    padding: 16px 18px;
  }

  .topbar p,
  .today {
    display: none;
  }

  .content-area {
    padding: 16px 16px 92px;
  }
}
</style>
