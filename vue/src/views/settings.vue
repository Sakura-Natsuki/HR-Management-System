<template>
  <div class="settings-page">
    <section class="profile-card">
      <div class="profile-avatar">{{ userInitial }}</div>
      <div class="profile-copy">
        <span>当前登录账号</span>
        <h1>{{ currentUser?.realName || currentUser?.account || '系统用户' }}</h1>
        <p>{{ currentUser?.enterpriseName || '人事管理系统' }} · {{ roleName }}</p>
      </div>
      <div class="profile-meta">
        <div>
          <span>账号</span>
          <strong>{{ currentUser?.account || '-' }}</strong>
        </div>
        <div>
          <span>登录状态</span>
          <strong class="online"><i></i> 在线</strong>
        </div>
      </div>
    </section>

    <div class="settings-grid">
      <section class="settings-card theme-section">
        <div class="settings-heading">
          <div>
            <span>界面外观</span>
            <h2>选择界面主题</h2>
            <p>主题会保存在当前浏览器中，下次登录自动恢复。</p>
          </div>
          <el-tag effect="plain">{{ theme === 'light' ? '浅色模式' : '深色模式' }}</el-tag>
        </div>

        <div class="theme-options">
          <button
            class="theme-option light-option"
            :class="{ selected: theme === 'light' }"
            @click="changeTheme('light')"
          >
            <div class="theme-preview">
              <div class="preview-sidebar"></div>
              <div class="preview-content">
                <i></i>
                <div><span></span><span></span><span></span></div>
              </div>
            </div>
            <div>
              <strong>浅色主题</strong>
              <span>浅蓝与白色，清晰明亮</span>
            </div>
            <em v-if="theme === 'light'">已启用</em>
          </button>

          <button
            class="theme-option dark-option"
            :class="{ selected: theme === 'dark' }"
            @click="changeTheme('dark')"
          >
            <div class="theme-preview">
              <div class="preview-sidebar"></div>
              <div class="preview-content">
                <i></i>
                <div><span></span><span></span><span></span></div>
              </div>
            </div>
            <div>
              <strong>深色主题</strong>
              <span>黑灰层次，适合夜间使用</span>
            </div>
            <em v-if="theme === 'dark'">已启用</em>
          </button>
        </div>
      </section>

      <section class="settings-card">
        <div class="settings-heading compact">
          <div>
            <span>登录偏好</span>
            <h2>常用选项</h2>
          </div>
        </div>
        <div class="settings-list">
          <div class="setting-row">
            <div>
              <strong>记住登录用户名</strong>
              <p>下次打开登录页时自动填写账号。</p>
            </div>
            <el-switch v-model="rememberAccount" @change="savePreferences" />
          </div>
          <div class="setting-row">
            <div>
              <strong>登录后的默认页面</strong>
              <p>成功登录后优先进入的工作区。</p>
            </div>
            <el-select
              v-model="defaultPage"
              style="width: 145px"
              @change="savePreferences"
            >
              <el-option label="员工管理" value="/home/employees" />
              <el-option label="AI 智能总结" value="/home/ai" />
              <el-option label="考勤管理" value="/home/attendance" />
            </el-select>
          </div>
          <div class="setting-row">
            <div>
              <strong>数据表格密度</strong>
              <p>控制列表中可见信息的紧凑程度。</p>
            </div>
            <el-radio-group v-model="tableDensity" size="small" @change="savePreferences">
              <el-radio-button value="default">标准</el-radio-button>
              <el-radio-button value="compact">紧凑</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </section>

      <section class="settings-card account-section">
        <div class="settings-heading compact">
          <div>
            <span>账户与安全</span>
            <h2>会话管理</h2>
          </div>
        </div>
        <div class="account-info">
          <div>
            <span>权限角色</span>
            <strong>{{ roleName }}</strong>
          </div>
          <div>
            <span>数据范围</span>
            <strong>全量人事数据</strong>
          </div>
          <div>
            <span>当前环境</span>
            <strong>本地演示环境</strong>
          </div>
        </div>
        <el-button type="danger" plain class="logout-button" @click="logout">
          退出当前账号
        </el-button>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { logoutUser } from '../api'
import { getCurrentUser, clearCurrentUser } from '../utils/auth'
import { getStoredTheme, setStoredTheme, type ThemeMode } from '../utils/theme'

const router = useRouter()
const currentUser = getCurrentUser()
const theme = ref<ThemeMode>(getStoredTheme())
const rememberAccount = ref(localStorage.getItem('hrm-remember-account') !== 'false')
const defaultPage = ref(localStorage.getItem('hrm-default-page') || '/home/employees')
const tableDensity = ref(localStorage.getItem('hrm-table-density') || 'default')

const userInitial = computed(() => {
  const name = currentUser?.realName || currentUser?.account || '用'
  return name.slice(0, 1)
})
const roleName = computed(() => (currentUser?.role === 1 ? '系统管理员' : '普通用户'))

const changeTheme = (nextTheme: ThemeMode) => {
  theme.value = nextTheme
  setStoredTheme(nextTheme)
  ElMessage.success(`已切换为${nextTheme === 'light' ? '浅色' : '深色'}主题`)
}

const savePreferences = () => {
  localStorage.setItem('hrm-remember-account', String(rememberAccount.value))
  localStorage.setItem('hrm-default-page', defaultPage.value)
  localStorage.setItem('hrm-table-density', tableDensity.value)
  document.documentElement.dataset.density = tableDensity.value
  ElMessage.success('偏好设置已保存')
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '退出登录', {
      type: 'warning',
      confirmButtonText: '退出',
    })
    try {
      await logoutUser()
    } finally {
      clearCurrentUser()
      await router.replace('/')
    }
  } catch {
    // 用户取消退出时保持当前页面。
  }
}
</script>

<style scoped>
.settings-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  max-width: 1180px;
  min-height: 100%;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 26px 30px;
  overflow: hidden;
  border: 1px solid var(--border);
  border-radius: 20px;
  background:
    radial-gradient(circle at 94% 0%, var(--primary-soft), transparent 28%),
    var(--surface);
  box-shadow: var(--shadow);
}

.profile-avatar {
  display: grid;
  flex: 0 0 76px;
  width: 76px;
  height: 76px;
  place-items: center;
  border: 8px solid var(--primary-soft);
  border-radius: 24px;
  background: var(--primary);
  color: white;
  font-size: 24px;
  font-weight: 780;
}

.profile-copy {
  flex: 1;
}

.profile-copy span,
.profile-meta span {
  color: var(--text-muted);
  font-size: 10px;
}

.profile-copy h1 {
  margin: 5px 0 4px;
  color: var(--text-main);
  font-size: 24px;
}

.profile-copy p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 12px;
}

.profile-meta {
  display: flex;
  gap: 32px;
  padding-left: 32px;
  border-left: 1px solid var(--border);
}

.profile-meta span,
.profile-meta strong {
  display: block;
}

.profile-meta strong {
  margin-top: 7px;
  color: var(--text-main);
  font-size: 13px;
}

.profile-meta strong.online {
  color: var(--success);
}

.profile-meta strong.online i {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 4px;
  border-radius: 50%;
  background: var(--success);
}

.settings-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(360px, 0.8fr);
  gap: 18px;
}

.settings-card {
  padding: 24px;
  border: 1px solid var(--border);
  border-radius: 18px;
  background: var(--surface);
  box-shadow: var(--shadow);
}

.theme-section {
  grid-row: span 2;
}

.settings-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.settings-heading.compact {
  margin-bottom: 18px;
}

.settings-heading span {
  color: var(--primary);
  font-size: 10px;
  font-weight: 750;
  letter-spacing: 0.06em;
}

.settings-heading h2 {
  margin: 5px 0 0;
  color: var(--text-main);
  font-size: 18px;
}

.settings-heading p {
  margin: 7px 0 0;
  color: var(--text-muted);
  font-size: 11px;
}

.theme-options {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.theme-option {
  position: relative;
  padding: 12px;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface-soft);
  color: var(--text-main);
  cursor: pointer;
  text-align: left;
  transition:
    border-color 0.18s ease,
    transform 0.18s ease;
}

.theme-option:hover {
  transform: translateY(-2px);
}

.theme-option.selected {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px var(--primary-soft);
}

.theme-preview {
  display: flex;
  height: 154px;
  margin-bottom: 14px;
  overflow: hidden;
  border-radius: 12px;
}

.light-option .theme-preview {
  background: #f4f8ff;
}

.dark-option .theme-preview {
  background: #090d14;
}

.preview-sidebar {
  width: 24%;
  margin: 9px;
  border-radius: 8px;
}

.light-option .preview-sidebar {
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.08);
}

.dark-option .preview-sidebar {
  background: #121822;
}

.preview-content {
  flex: 1;
  padding: 18px 12px;
}

.preview-content > i {
  display: block;
  width: 42%;
  height: 8px;
  margin-bottom: 18px;
  border-radius: 4px;
  background: #2563eb;
}

.preview-content > div {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.preview-content span {
  display: block;
  height: 25px;
  border-radius: 7px;
}

.light-option .preview-content span {
  background: white;
  box-shadow: 0 2px 7px rgba(37, 99, 235, 0.07);
}

.dark-option .preview-content span {
  background: #1a2330;
}

.theme-option > div:nth-child(2) strong,
.theme-option > div:nth-child(2) span {
  display: block;
}

.theme-option > div:nth-child(2) strong {
  font-size: 13px;
}

.theme-option > div:nth-child(2) span {
  margin-top: 5px;
  color: var(--text-muted);
  font-size: 10px;
}

.theme-option em {
  position: absolute;
  right: 20px;
  bottom: 20px;
  color: var(--primary);
  font-size: 9px;
  font-style: normal;
  font-weight: 700;
}

.settings-list {
  display: flex;
  flex-direction: column;
}

.setting-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  min-height: 66px;
  border-bottom: 1px solid var(--border);
}

.setting-row:last-child {
  border-bottom: 0;
}

.setting-row strong {
  display: block;
  color: var(--text-main);
  font-size: 12px;
}

.setting-row p {
  margin: 4px 0 0;
  color: var(--text-muted);
  font-size: 10px;
}

.account-info {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.account-info div {
  padding: 12px;
  border-radius: 10px;
  background: var(--surface-soft);
}

.account-info span,
.account-info strong {
  display: block;
}

.account-info span {
  color: var(--text-muted);
  font-size: 9px;
}

.account-info strong {
  margin-top: 6px;
  color: var(--text-secondary);
  font-size: 11px;
}

.logout-button {
  width: 100%;
  height: 40px;
  margin-top: 18px;
}

@media (max-width: 980px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }

  .theme-section {
    grid-row: auto;
  }
}

@media (max-width: 720px) {
  .profile-meta {
    display: none;
  }

  .theme-options {
    grid-template-columns: 1fr;
  }

  .account-info {
    grid-template-columns: 1fr;
  }
}
</style>
