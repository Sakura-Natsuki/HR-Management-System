<template>
  <main class="login-page">
    <div class="login-wrap">
      <section class="login-card">
        <div class="system-icon" aria-hidden="true">
          <svg viewBox="0 0 48 48" fill="none">
            <path d="M24 5 39 11v11c0 9.7-6.2 17-15 21-8.8-4-15-11.3-15-21V11L24 5Z"
              fill="currentColor" opacity=".12" />
            <path d="M24 5 39 11v11c0 9.7-6.2 17-15 21-8.8-4-15-11.3-15-21V11L24 5Z"
              stroke="currentColor" stroke-width="2" />
            <path d="m18 24 4 4 8-9" stroke="currentColor" stroke-width="2.4" />
          </svg>
        </div>

        <h1>人事管理系统</h1>
        <p class="login-subtitle">员工 · 部门 · 薪资 · 考勤</p>

        <el-form class="login-form" @submit.prevent="handleLogin">
          <el-form-item>
            <el-input v-model="user.account" size="large" placeholder="用户名" autocomplete="username">
              <template #prefix>
                <span class="input-icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24">
                    <circle cx="12" cy="8" r="3.2" />
                    <path d="M5.8 19c.5-3.2 2.7-5 6.2-5s5.7 1.8 6.2 5" />
                  </svg>
                </span>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="user.password" type="password" size="large" placeholder="密码"
              show-password autocomplete="current-password">
              <template #prefix>
                <span class="input-icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24">
                    <rect x="5" y="10" width="14" height="10" rx="2" />
                    <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                  </svg>
                </span>
              </template>
            </el-input>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberAccount">记住用户名</el-checkbox>
            <span>失败 10 次锁定 30 秒</span>
          </div>

          <el-button class="login-button" type="primary" size="large" :loading="loading"
            native-type="submit">
            登录系统
          </el-button>

          <button class="register-link" type="button" @click="openRegister">
            没有账号？创建普通用户
          </button>
        </el-form>

        <div class="permission-hint">
          <div>
            <span class="role-badge admin">管理员</span>
            <code>test / test123</code>
            <small>完整管理权限</small>
          </div>
          <div>
            <span class="role-badge staff">普通用户</span>
            <code>staff / staff123</code>
            <small>只读查看权限</small>
          </div>
        </div>
      </section>

      <aside class="login-log-card">
        <div class="log-heading">
          <span><i></i> 最近登录</span>
          <small>本地日志</small>
        </div>
        <div v-if="loginLogs.length" class="log-list">
          <div v-for="entry in loginLogs" :key="`${entry.time}-${entry.event}`" class="log-row">
            <span class="log-level" :class="entry.level.toLowerCase()"></span>
            <div>
              <strong>{{ entry.message }}</strong>
              <small>{{ shortTime(entry.time) }}</small>
            </div>
          </div>
        </div>
        <p v-else class="log-empty">暂无登录记录</p>
      </aside>
    </div>

    <el-dialog v-model="registerVisible" title="创建账号" width="420px"
      :close-on-click-modal="false">
      <p class="section-caption">新注册账号默认为普通用户，仅可查看数据。</p>
      <el-form label-position="top">
        <el-form-item label="用户名" required>
          <el-input v-model="registerForm.account" placeholder="3 至 64 位" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="registerForm.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="registerForm.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码" required>
          <el-input v-model="registerForm.confirmPassword" type="password" show-password
            placeholder="请再次输入密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="registering" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getLoginLogs, loginUser, registerAccount, type LoginLogEntry } from '../api'
import { saveAuthSession } from '../utils/auth'

const router = useRouter()
const loading = ref(false)
const registering = ref(false)
const registerVisible = ref(false)
const rememberAccount = ref(localStorage.getItem('hrm-remember-account') !== 'false')
const savedAccount = rememberAccount.value ? localStorage.getItem('hrm-account') || 'test' : 'test'
const loginLogs = ref<LoginLogEntry[]>([])

const user = reactive({
  account: savedAccount,
  password: savedAccount === 'test' ? 'test123' : '',
})

const registerForm = reactive({
  account: '',
  realName: '',
  password: '',
  confirmPassword: '',
})

const refreshLogs = async () => {
  try {
    loginLogs.value = await getLoginLogs(3)
  } catch {
    loginLogs.value = []
  }
}

const shortTime = (value: string) => value.slice(5, 16)

const handleLogin = async () => {
  if (!user.account.trim() || !user.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const result = await loginUser(user.account.trim(), user.password)
    saveAuthSession(result.token, result.user)
    if (rememberAccount.value) {
      localStorage.setItem('hrm-account', user.account.trim())
    } else {
      localStorage.removeItem('hrm-account')
    }
    localStorage.setItem('hrm-remember-account', String(rememberAccount.value))
    ElMessage.success(`登录成功 · ${result.roleName}`)
    const defaultPage = localStorage.getItem('hrm-default-page')
    await router.replace(defaultPage?.startsWith('/home/') ? defaultPage : '/home/employees')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败')
    await refreshLogs()
  } finally {
    loading.value = false
  }
}

const openRegister = () => {
  Object.assign(registerForm, { account: '', realName: '', password: '', confirmPassword: '' })
  registerVisible.value = true
}

const handleRegister = async () => {
  if (!registerForm.account.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (registerForm.password.length < 6) {
    ElMessage.warning('密码至少需要 6 位')
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  registering.value = true
  try {
    await registerAccount({
      account: registerForm.account.trim(),
      password: registerForm.password,
      realName: registerForm.realName.trim() || '普通用户',
    })
    user.account = registerForm.account.trim()
    user.password = ''
    registerVisible.value = false
    ElMessage.success('注册成功，请登录')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '注册失败')
  } finally {
    registering.value = false
  }
}

onMounted(refreshLogs)
</script>

<style scoped>
.login-page {
  position: relative;
  width: 100%;
  min-height: 100%;
  overflow: auto;
  background:
    radial-gradient(circle at 15% 15%, rgba(59, 130, 246, 0.12), transparent 26%),
    radial-gradient(circle at 88% 88%, rgba(14, 165, 233, 0.09), transparent 28%),
    #f3f7fd;
}

.login-page::before {
  content: '';
  position: fixed;
  inset: 0;
  pointer-events: none;
  opacity: 0.45;
  background-image:
    linear-gradient(rgba(37, 99, 235, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(37, 99, 235, 0.035) 1px, transparent 1px);
  background-size: 34px 34px;
  mask-image: radial-gradient(circle at center, black, transparent 68%);
}

.login-wrap {
  position: relative;
  z-index: 1;
  display: grid;
  min-height: 100vh;
  padding: 40px 20px;
  place-items: center;
}

.login-card {
  width: min(420px, 100%);
  padding: 36px 38px 30px;
  border: 1px solid rgba(255, 255, 255, 0.92);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 26px 70px rgba(40, 76, 135, 0.14);
  text-align: center;
  backdrop-filter: blur(16px);
}

.system-icon {
  display: grid;
  width: 62px;
  height: 62px;
  margin: 0 auto 16px;
  place-items: center;
  border-radius: 18px;
  background: linear-gradient(145deg, #e9f2ff, #f7fbff);
  color: #2563eb;
}

.system-icon svg { width: 40px; height: 40px; }
.login-card h1 { margin: 0; color: #172033; font-size: 26px; letter-spacing: -0.035em; }
.login-subtitle { margin: 8px 0 25px; color: #8492a7; font-size: 12px; letter-spacing: 0.08em; }
.login-form :deep(.el-form-item) { margin-bottom: 14px; }

.login-form :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 12px;
  background: #f9fbff;
  box-shadow: 0 0 0 1px #dce7f4 inset;
}

.login-form :deep(.el-input__wrapper.is-focus) { box-shadow: 0 0 0 1px #2563eb inset; }
.input-icon { display: inline-flex; width: 17px; height: 17px; color: #8ba0ba; }
.input-icon svg { width: 100%; height: 100%; fill: none; stroke: currentColor; stroke-linecap: round; stroke-width: 1.7; }

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -2px 0 18px;
  color: #9aa7b8;
  font-size: 10px;
}

.login-button {
  width: 100%;
  height: 46px;
  border-radius: 12px;
  box-shadow: 0 10px 22px rgba(37, 99, 235, 0.22);
}

.register-link {
  margin-top: 14px;
  border: 0;
  background: transparent;
  color: #4f74a6;
  cursor: pointer;
  font-size: 11px;
}

.permission-hint {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid #edf2f8;
}

.permission-hint > div {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  padding: 10px 6px;
  border-radius: 10px;
  background: #f7faff;
}

.role-badge { padding: 2px 7px; border-radius: 999px; font-size: 9px; font-weight: 700; }
.role-badge.admin { background: #dbeafe; color: #1d4ed8; }
.role-badge.staff { background: #e8eef5; color: #5f7087; }
.permission-hint code { color: #44566f; font-size: 10px; }
.permission-hint small { color: #98a5b6; font-size: 9px; }

.login-log-card {
  position: fixed;
  right: 24px;
  bottom: 24px;
  width: 260px;
  padding: 14px 16px;
  border: 1px solid rgba(211, 224, 240, 0.9);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 12px 34px rgba(45, 73, 112, 0.09);
  backdrop-filter: blur(12px);
}

.log-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.log-heading span { display: flex; align-items: center; gap: 6px; color: #344862; font-size: 11px; font-weight: 700; }
.log-heading i { width: 6px; height: 6px; border-radius: 50%; background: #22a06b; box-shadow: 0 0 0 3px rgba(34, 160, 107, 0.12); }
.log-heading small { color: #9aa8b9; font-size: 9px; }
.log-list { display: flex; flex-direction: column; gap: 8px; }
.log-row { display: flex; gap: 8px; }
.log-level { flex: 0 0 5px; width: 5px; height: 5px; margin-top: 5px; border-radius: 50%; background: #8fa0b5; }
.log-level.info { background: #22a06b; }
.log-level.warn { background: #d58b12; }
.log-level.error { background: #e5484d; }
.log-row strong, .log-row small { display: block; }
.log-row strong { max-width: 210px; overflow: hidden; color: #5b6b80; font-size: 10px; font-weight: 500; text-overflow: ellipsis; white-space: nowrap; }
.log-row small { margin-top: 2px; color: #a5b0bf; font-size: 8px; }
.log-empty { margin: 4px 0; color: #a2adbb; font-size: 10px; }

@media (max-width: 760px) {
  .login-wrap { align-content: center; gap: 14px; }
  .login-log-card { position: static; width: min(420px, 100%); }
}

@media (max-width: 480px) {
  .login-wrap { padding: 20px 14px; }
  .login-card { padding: 30px 22px 24px; }
  .form-options { align-items: flex-start; flex-direction: column; gap: 7px; }
}
</style>
