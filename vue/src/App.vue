<script setup lang="ts">
import { watch } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import { applyTheme, getStoredTheme } from './utils/theme'

const route = useRoute()

watch(
  () => route.path,
  path => {
    applyTheme(path === '/' ? 'light' : getStoredTheme())
    document.documentElement.dataset.density =
      localStorage.getItem('hrm-table-density') || 'default'
  },
  { immediate: true },
)
</script>

<template>
  <RouterView />
</template>

<style>
:root {
  --primary: #2563eb;
  --primary-strong: #1d4ed8;
  --primary-soft: #eaf2ff;
  --page-bg: #f4f8ff;
  --surface: #ffffff;
  --surface-soft: #f8fbff;
  --surface-raised: #ffffff;
  --text-main: #172033;
  --text-secondary: #60708a;
  --text-muted: #8b99ad;
  --border: #dce7f5;
  --border-strong: #c9d8ed;
  --shadow: 0 14px 40px rgba(37, 99, 235, 0.08);
  --success: #0f9f7a;
  --warning: #d58b12;
  --danger: #e5484d;
  --nav-bg: #0d1930;
  --nav-text: #c8d7ee;
  --el-color-primary: #2563eb;
  --el-color-primary-light-3: #5b8def;
  --el-color-primary-light-5: #8cafec;
  --el-color-primary-light-7: #bfd2f4;
  --el-color-primary-light-8: #d3e0f7;
  --el-color-primary-light-9: #eaf2ff;
  --el-color-primary-dark-2: #1d4ed8;
  --el-border-radius-base: 10px;
  --el-fill-color-blank: var(--surface);
  --el-bg-color: var(--surface);
  --el-text-color-primary: var(--text-main);
  --el-text-color-regular: var(--text-secondary);
  --el-border-color: var(--border);
  --el-border-color-light: var(--border);
  font-family:
    'Microsoft YaHei UI', 'PingFang SC', 'Segoe UI', system-ui, -apple-system, sans-serif;
  color: var(--text-main);
  background: var(--page-bg);
  font-synthesis: none;
  text-rendering: optimizeLegibility;
}

html.dark {
  --primary: #4f8cff;
  --primary-strong: #73a5ff;
  --primary-soft: #17253d;
  --page-bg: #090d14;
  --surface: #121822;
  --surface-soft: #171f2b;
  --surface-raised: #1a2330;
  --text-main: #edf2fa;
  --text-secondary: #a7b3c6;
  --text-muted: #78869b;
  --border: #293548;
  --border-strong: #3a4960;
  --shadow: 0 18px 48px rgba(0, 0, 0, 0.28);
  --nav-bg: #0d121b;
  --nav-text: #aebbd0;
  --el-color-primary: #4f8cff;
  --el-color-primary-light-3: #72a3ff;
  --el-color-primary-light-5: #96baff;
  --el-color-primary-light-7: #bacfff;
  --el-color-primary-light-8: #cddbff;
  --el-color-primary-light-9: #17253d;
  --el-color-primary-dark-2: #3274e8;
  --el-fill-color-blank: var(--surface);
  --el-bg-color: var(--surface);
  --el-bg-color-overlay: var(--surface-raised);
  --el-text-color-primary: var(--text-main);
  --el-text-color-regular: var(--text-secondary);
  --el-border-color: var(--border);
  --el-border-color-light: var(--border);
  --el-fill-color-light: var(--surface-soft);
}

html,
body,
#app {
  width: 100%;
  height: 100%;
  margin: 0;
}

* {
  box-sizing: border-box;
}

body {
  min-width: 320px;
  overflow: hidden;
  background: var(--page-bg);
  color: var(--text-main);
  transition:
    background-color 0.25s ease,
    color 0.25s ease;
}

button,
input,
textarea {
  font: inherit;
}

.page-shell {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}

.page-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.page-heading h1 {
  margin: 0 0 6px;
  font-size: 24px;
  line-height: 1.25;
  letter-spacing: -0.02em;
}

.page-heading p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  position: relative;
  min-height: 116px;
  padding: 18px;
  overflow: hidden;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface);
  box-shadow: var(--shadow);
}

.stat-card::after {
  content: '';
  position: absolute;
  right: -22px;
  bottom: -34px;
  width: 94px;
  height: 94px;
  border-radius: 50%;
  background: var(--primary-soft);
  opacity: 0.8;
}

.stat-card .stat-label {
  position: relative;
  z-index: 1;
  margin-bottom: 11px;
  color: var(--text-secondary);
  font-size: 13px;
}

.stat-card .stat-value {
  position: relative;
  z-index: 1;
  color: var(--text-main);
  font-size: 28px;
  font-weight: 760;
  line-height: 1;
  letter-spacing: -0.035em;
}

.stat-card .stat-hint {
  position: relative;
  z-index: 1;
  margin-top: 9px;
  color: var(--text-muted);
  font-size: 12px;
}

.content-card {
  min-height: 0;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface);
  box-shadow: var(--shadow);
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 15px 16px;
  border-bottom: 1px solid var(--border);
}

.filter-row,
.button-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.table-shell {
  flex: 1;
  min-height: 0;
  padding: 0 16px 12px;
}

.table-shell .el-table {
  --el-table-bg-color: var(--surface);
  --el-table-tr-bg-color: var(--surface);
  --el-table-header-bg-color: var(--surface-soft);
  --el-table-row-hover-bg-color: var(--primary-soft);
  --el-table-border-color: var(--border);
  --el-table-text-color: var(--text-main);
  --el-table-header-text-color: var(--text-secondary);
  background: transparent;
}

.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  min-height: 58px;
  padding: 12px 16px;
  border-top: 1px solid var(--border);
  color: var(--text-secondary);
  font-size: 13px;
}

.muted {
  color: var(--text-muted);
}

.employee-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.employee-avatar {
  display: grid;
  flex: 0 0 34px;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 13px;
  font-weight: 760;
}

.employee-cell strong {
  display: block;
  color: var(--text-main);
  font-size: 14px;
  font-weight: 650;
}

.employee-cell small {
  color: var(--text-muted);
  font-size: 12px;
}

.amount {
  font-variant-numeric: tabular-nums;
  font-weight: 650;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 16px;
}

.form-grid .span-2 {
  grid-column: span 2;
}

.form-grid .el-form-item {
  margin-bottom: 18px;
}

.section-caption {
  margin: 2px 0 14px;
  color: var(--text-muted);
  font-size: 13px;
}

.el-button {
  font-weight: 600;
}

.el-dialog {
  border-radius: 18px;
}

.el-dialog,
.el-drawer {
  background: var(--surface);
}

.el-card {
  --el-card-bg-color: var(--surface);
  --el-card-border-color: var(--border);
}

.el-overlay {
  backdrop-filter: blur(2px);
}

html[data-density='compact'] .el-table .el-table__cell {
  padding-top: 5px;
  padding-bottom: 5px;
}

@media (max-width: 1100px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .page-heading,
  .toolbar,
  .pagination-bar {
    align-items: stretch;
    flex-direction: column;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-grid .span-2 {
    grid-column: span 1;
  }

  .pagination-bar .el-pagination {
    overflow-x: auto;
  }
}
</style>
