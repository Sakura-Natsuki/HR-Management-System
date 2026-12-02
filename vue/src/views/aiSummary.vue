<template>
  <div class="ai-page">
    <section class="ai-hero">
      <div class="ai-hero-copy">
        <div class="ai-badge">AI · PEOPLE INSIGHT</div>
        <h1>让团队数据变成<br />可执行的管理洞察</h1>
        <p>
          系统会汇总员工绩效、出勤、薪资、性格与爱好等数据，生成积极性分析、正向奖励建议和部门协作方案。
        </p>
        <div class="insight-tags">
          <span>员工积极性</span>
          <span>高贡献识别</span>
          <span>协作交流建议</span>
        </div>
      </div>
      <div class="ai-orbit" aria-hidden="true">
        <div class="orbit-core">AI</div>
        <i class="dot dot-one"></i>
        <i class="dot dot-two"></i>
        <i class="dot dot-three"></i>
      </div>
    </section>

    <section class="analysis-controls content-card">
      <div class="service-row">
        <div class="service-state">
          <span class="service-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24">
              <path d="M7 10V7a5 5 0 0 1 10 0v3" />
              <rect x="4" y="10" width="16" height="11" rx="3" />
              <path d="M12 14v3" />
            </svg>
          </span>
          <div>
            <small>AI 模型服务</small>
            <strong>{{ serviceStatusLabel }}</strong>
          </div>
        </div>
        <div class="service-actions">
          <span v-if="aiConfig.configured" class="configured-key">
            {{ aiConfig.maskedKey }}
          </span>
          <el-button v-if="isAdmin" plain @click="openApiDialog">API 设置</el-button>
        </div>
      </div>
      <div>
        <span class="control-label">本次分析关注点</span>
        <el-input
          v-model="focus"
          placeholder="可选，例如：重点关注研发团队的协作氛围"
          maxlength="200"
          clearable
          @keyup.enter="generate"
        />
      </div>
      <div class="focus-chips">
        <button v-for="item in quickFocus" :key="item" @click="focus = item">
          {{ item }}
        </button>
      </div>
      <el-button type="primary" size="large" :loading="loading" @click="generate">
        {{ summary ? '重新生成分析' : '开始智能分析' }}
      </el-button>
    </section>

    <section class="analysis-layout">
      <aside class="scope-panel content-card">
        <div class="scope-heading">
          <span>分析维度</span>
          <strong>03</strong>
        </div>
        <article v-for="(scope, index) in scopes" :key="scope.title">
          <span class="scope-index">0{{ index + 1 }}</span>
          <div>
            <h3>{{ scope.title }}</h3>
            <p>{{ scope.description }}</p>
          </div>
        </article>
        <div class="scope-note">
          <strong>分析原则</strong>
          <p>所有奖励建议仅包含正向激励，不生成惩罚、降薪或负面点名内容。</p>
        </div>
      </aside>

      <section class="result-panel content-card">
        <div class="result-header">
          <div>
            <span>智能分析报告</span>
            <strong>{{ generatedAt || '等待生成' }}</strong>
          </div>
          <div v-if="summary" class="report-ready">
            <i></i>
            已完成
          </div>
        </div>

        <div v-if="loading" class="analysis-loading">
          <div class="loading-pulse">AI</div>
          <h3>正在汇总人事数据</h3>
          <p>正在综合绩效、考勤、性格与部门信息，请稍候。</p>
          <el-skeleton :rows="7" animated />
        </div>

        <div v-else-if="summary" class="report-content">
          <template v-for="(line, index) in reportLines" :key="`${index}-${line.text}`">
            <h2 v-if="line.kind === 'heading'">{{ line.text }}</h2>
            <div v-else-if="line.kind === 'bullet'" class="report-bullet">
              <i></i>
              <p>{{ line.text }}</p>
            </div>
            <p v-else-if="line.kind === 'text'" class="report-text">{{ line.text }}</p>
            <div v-else class="report-spacer"></div>
          </template>
        </div>

        <div v-else class="empty-analysis">
          <div class="empty-mark">AI</div>
          <h3>准备生成团队洞察</h3>
          <p>点击“开始智能分析”，系统将读取当前人事数据并输出专属分析报告。</p>
          <div class="empty-steps">
            <span>汇总数据</span>
            <i>→</i>
            <span>识别贡献</span>
            <i>→</i>
            <span>生成建议</span>
          </div>
        </div>
      </section>
    </section>

    <el-dialog
      v-model="apiDialogVisible"
      title="API 设置"
      width="460px"
      append-to-body
      :close-on-click-modal="false"
      @closed="apiKeyInput = ''"
    >
      <div class="api-security-note">
        <span class="security-icon">!</span>
        <p>API Key 仅发送到当前后端并在内存中生效，不会写入浏览器、源码或日志。</p>
      </div>

      <div class="current-api">
        <div>
          <span>当前状态</span>
          <strong>{{ aiConfig.configured ? 'DeepSeek 已配置' : '本地分析模式' }}</strong>
        </div>
        <code>{{ aiConfig.configured ? aiConfig.maskedKey : '未配置' }}</code>
      </div>

      <el-form label-position="top" @submit.prevent="saveApiKey">
        <el-form-item label="新的 API Key">
          <div class="masked-api-field">
            <el-input
              v-model="apiKeyInput"
              class="secret-input"
              autocomplete="off"
              maxlength="512"
              aria-label="API Key，内容已隐藏"
              @keyup.enter="saveApiKey"
            />
            <span v-if="apiKeyInput" class="api-stars">{{ maskedInput }}</span>
            <span v-else class="api-placeholder">输入新的 API Key</span>
            <span class="field-lock" aria-hidden="true">
              <svg viewBox="0 0 24 24">
                <rect x="5" y="10" width="14" height="10" rx="2" />
                <path d="M8 10V7a4 4 0 0 1 8 0v3" />
              </svg>
            </span>
          </div>
        </el-form-item>
      </el-form>
      <p class="api-help">保存后立即用于下一次总结。若需要重启后保留，请配置后端环境变量。</p>

      <template #footer>
        <el-button @click="apiDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="apiSaving" @click="saveApiKey">
          保存并应用
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  generateAiSummary,
  getAiConfig,
  updateAiConfig,
  type AiConfigResponse,
} from '../api'
import { getCurrentUser } from '../utils/auth'

const focus = ref('')
const summary = ref('')
const loading = ref(false)
const generatedAt = ref('')
const apiDialogVisible = ref(false)
const apiKeyInput = ref('')
const apiSaving = ref(false)
const currentUser = getCurrentUser()
const isAdmin = computed(() => currentUser?.role === 1)
const aiConfig = ref<AiConfigResponse>({
  configured: false,
  maskedKey: '',
  mode: 'local',
  model: 'deepseek-chat',
})

const quickFocus = ['全员积极性', '高贡献员工奖励', '部门内协作', '跨部门交流']
const scopes = [
  {
    title: '员工积极性分析',
    description: '结合出勤、迟到、加班与绩效表现，观察团队整体工作投入度。',
  },
  {
    title: '高贡献员工识别',
    description: '依据可量化数据识别突出贡献者，并给出一组正向激励建议。',
  },
  {
    title: '团队协作建议',
    description: '从性格与爱好出发，设计部门内部及部门之间更顺畅的交流方式。',
  },
]

const serviceStatusLabel = computed(() => {
  if (aiConfig.value.configured) {
    return `${aiConfig.value.model} · 已配置`
  }
  return '本地分析引擎 · 可直接使用'
})

const maskedInput = computed(() => '*'.repeat(Math.min(Math.max(apiKeyInput.value.length, 8), 32)))

const reportLines = computed(() => {
  return summary.value
    .replace(/\*\*/g, '')
    .split('\n')
    .map(rawLine => {
      const line = rawLine.trim()
      if (!line) return { kind: 'space', text: '' }
      if (/^#{1,6}\s/.test(line)) {
        return { kind: 'heading', text: line.replace(/^#{1,6}\s*/, '') }
      }
      if (/^[-*•]\s+/.test(line)) {
        return { kind: 'bullet', text: line.replace(/^[-*•]\s+/, '') }
      }
      if (line.startsWith('>')) {
        return { kind: 'text', text: line.replace(/^>\s*/, '') }
      }
      if (/^\d+[.、]\s*/.test(line)) {
        return { kind: 'heading', text: line }
      }
      return { kind: 'text', text: line }
    })
})

const generate = async () => {
  if (loading.value) return
  loading.value = true
  try {
    summary.value = await generateAiSummary(focus.value.trim())
    generatedAt.value = new Date().toLocaleString('zh-CN', {
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    })
    ElMessage.success('智能分析已生成')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '智能分析失败')
  } finally {
    loading.value = false
  }
}

const openApiDialog = () => {
  apiKeyInput.value = ''
  apiDialogVisible.value = true
}

const saveApiKey = async () => {
  const key = apiKeyInput.value.trim()
  if (key.length < 8) {
    ElMessage.warning('请输入有效的 API Key')
    return
  }
  apiSaving.value = true
  try {
    aiConfig.value = await updateAiConfig(key)
    apiKeyInput.value = ''
    apiDialogVisible.value = false
    summary.value = ''
    generatedAt.value = ''
    ElMessage.success('API Key 已更新，将在下一次总结时生效')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : 'API Key 保存失败')
  } finally {
    apiSaving.value = false
  }
}

onMounted(async () => {
  try {
    aiConfig.value = await getAiConfig()
  } catch {
    aiConfig.value.mode = 'local'
    aiConfig.value.configured = false
  }
})
</script>

<style scoped>
.ai-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 100%;
}

.ai-hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 230px;
  padding: 32px 40px;
  overflow: hidden;
  border-radius: 22px;
  background:
    radial-gradient(circle at 85% 20%, rgba(96, 165, 250, 0.24), transparent 27%),
    linear-gradient(135deg, #102a5d, #1d4ed8 55%, #2563eb);
  box-shadow: 0 24px 55px rgba(30, 78, 175, 0.22);
  color: white;
}

.ai-hero::before {
  content: '';
  position: absolute;
  inset: 0;
  opacity: 0.18;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.15) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.15) 1px, transparent 1px);
  background-size: 32px 32px;
  mask-image: linear-gradient(90deg, black, transparent 75%);
}

.ai-hero-copy {
  position: relative;
  z-index: 1;
}

.ai-badge {
  display: inline-flex;
  padding: 6px 10px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.09);
  color: rgba(255, 255, 255, 0.76);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.ai-hero h1 {
  margin: 17px 0 12px;
  font-size: clamp(27px, 3vw, 38px);
  line-height: 1.23;
  letter-spacing: -0.035em;
}

.ai-hero p {
  width: min(620px, 100%);
  margin: 0;
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
  line-height: 1.8;
}

.insight-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 20px;
}

.insight-tags span {
  padding: 5px 9px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.82);
  font-size: 10px;
}

.ai-orbit {
  position: relative;
  flex: 0 0 170px;
  width: 170px;
  height: 170px;
  margin-right: 24px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 50%;
  box-shadow:
    0 0 0 24px rgba(255, 255, 255, 0.035),
    0 0 0 50px rgba(255, 255, 255, 0.02);
}

.orbit-core {
  position: absolute;
  inset: 48px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.14);
  color: white;
  font-size: 25px;
  font-weight: 800;
  backdrop-filter: blur(8px);
}

.dot {
  position: absolute;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #bfdbfe;
  box-shadow: 0 0 18px #bfdbfe;
}

.dot-one {
  top: 12px;
  left: 48px;
}

.dot-two {
  right: 2px;
  bottom: 57px;
}

.dot-three {
  bottom: 9px;
  left: 55px;
}

.analysis-controls {
  display: grid;
  grid-template-columns: minmax(280px, 1fr) auto auto;
  align-items: end;
  gap: 18px;
  padding: 18px;
}

.service-row {
  display: flex;
  grid-column: 1 / -1;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--border);
}

.service-state {
  display: flex;
  align-items: center;
  gap: 10px;
}

.service-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary);
}

.service-icon svg,
.field-lock svg {
  width: 17px;
  height: 17px;
  fill: none;
  stroke: currentColor;
  stroke-linecap: round;
  stroke-width: 1.8;
}

.service-state small,
.service-state strong {
  display: block;
}

.service-state small {
  color: var(--text-muted);
  font-size: 9px;
}

.service-state strong {
  margin-top: 3px;
  color: var(--text-main);
  font-size: 12px;
}

.service-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.configured-key {
  color: var(--text-muted);
  font-family: monospace;
  font-size: 11px;
  letter-spacing: 2px;
}

.control-label {
  display: block;
  margin-bottom: 8px;
  color: var(--text-secondary);
  font-size: 11px;
  font-weight: 650;
}

.focus-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.focus-chips button {
  padding: 7px 10px;
  border: 1px solid var(--border);
  border-radius: 8px;
  background: var(--surface-soft);
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 10px;
}

.focus-chips button:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.analysis-layout {
  display: grid;
  flex: 1;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 18px;
  min-height: 500px;
}

.scope-panel {
  padding: 20px;
}

.scope-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--border);
}

.scope-heading span {
  color: var(--text-main);
  font-size: 13px;
  font-weight: 650;
}

.scope-heading strong {
  color: var(--border-strong);
  font-size: 22px;
}

.scope-panel article {
  display: flex;
  gap: 11px;
  margin-bottom: 21px;
}

.scope-index {
  color: var(--primary);
  font-size: 9px;
  font-weight: 750;
}

.scope-panel h3 {
  margin: 0 0 7px;
  color: var(--text-main);
  font-size: 13px;
}

.scope-panel article p,
.scope-note p {
  margin: 0;
  color: var(--text-muted);
  font-size: 11px;
  line-height: 1.7;
}

.scope-note {
  margin-top: 28px;
  padding: 13px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: var(--surface-soft);
}

.scope-note strong {
  display: block;
  margin-bottom: 6px;
  color: var(--text-secondary);
  font-size: 11px;
}

.result-panel {
  min-width: 0;
  overflow: hidden;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 65px;
  padding: 15px 20px;
  border-bottom: 1px solid var(--border);
}

.result-header span,
.result-header strong {
  display: block;
}

.result-header span {
  color: var(--text-main);
  font-size: 13px;
  font-weight: 650;
}

.result-header strong {
  margin-top: 4px;
  color: var(--text-muted);
  font-size: 10px;
  font-weight: 500;
}

.report-ready {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--success);
  font-size: 10px;
}

.report-ready i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--success);
}

.report-content {
  height: calc(100% - 65px);
  max-height: 650px;
  padding: 26px 30px 36px;
  overflow: auto;
}

.report-content h2 {
  margin: 22px 0 11px;
  color: var(--text-main);
  font-size: 17px;
  line-height: 1.5;
}

.report-content h2:first-child {
  margin-top: 0;
}

.report-text {
  margin: 8px 0;
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.85;
}

.report-bullet {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin: 7px 0;
}

.report-bullet i {
  flex: 0 0 5px;
  width: 5px;
  height: 5px;
  margin-top: 8px;
  border-radius: 50%;
  background: var(--primary);
}

.report-bullet p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.8;
}

.report-spacer {
  height: 5px;
}

.empty-analysis,
.analysis-loading {
  display: flex;
  min-height: 430px;
  padding: 36px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  text-align: center;
}

.empty-mark,
.loading-pulse {
  display: grid;
  width: 78px;
  height: 78px;
  margin-bottom: 20px;
  place-items: center;
  border: 12px solid var(--primary-soft);
  border-radius: 24px;
  background: var(--primary);
  box-shadow: 0 14px 30px rgba(37, 99, 235, 0.2);
  color: white;
  font-size: 19px;
  font-weight: 800;
}

.loading-pulse {
  animation: pulse 1.5s ease-in-out infinite;
}

.empty-analysis h3,
.analysis-loading h3 {
  margin: 0;
  color: var(--text-main);
  font-size: 17px;
}

.empty-analysis p,
.analysis-loading p {
  max-width: 390px;
  margin: 9px 0 0;
  color: var(--text-muted);
  font-size: 12px;
  line-height: 1.7;
}

.empty-steps {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 24px;
  color: var(--text-secondary);
  font-size: 10px;
}

.empty-steps span {
  padding: 6px 9px;
  border-radius: 8px;
  background: var(--surface-soft);
}

.empty-steps i {
  color: var(--text-muted);
  font-style: normal;
}

.analysis-loading :deep(.el-skeleton) {
  width: min(520px, 100%);
  margin-top: 28px;
  text-align: left;
}

.api-security-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 14px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: var(--surface-soft);
}

.security-icon {
  display: grid;
  flex: 0 0 20px;
  width: 20px;
  height: 20px;
  place-items: center;
  border-radius: 50%;
  background: var(--primary);
  color: white;
  font-size: 11px;
  font-weight: 800;
}

.api-security-note p {
  margin: 1px 0 0;
  color: var(--text-secondary);
  font-size: 11px;
  line-height: 1.65;
}

.current-api {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin: 16px 0;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--primary-soft);
}

.current-api span,
.current-api strong {
  display: block;
}

.current-api span {
  color: var(--text-muted);
  font-size: 9px;
}

.current-api strong {
  margin-top: 4px;
  color: var(--text-main);
  font-size: 12px;
}

.current-api code {
  color: var(--primary);
  font-family: monospace;
  font-size: 13px;
  letter-spacing: 2px;
}

.masked-api-field {
  position: relative;
  width: 100%;
}

.secret-input :deep(.el-input__wrapper) {
  min-height: 44px;
  padding-right: 38px;
  background: var(--surface);
}

.secret-input :deep(.el-input__inner) {
  color: transparent;
  caret-color: transparent;
}

.api-stars,
.api-placeholder,
.field-lock {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
}

.api-stars {
  left: 13px;
  overflow: hidden;
  max-width: calc(100% - 58px);
  color: var(--text-main);
  font-family: monospace;
  font-size: 17px;
  letter-spacing: 3px;
  white-space: nowrap;
}

.api-placeholder {
  left: 13px;
  color: var(--text-muted);
  font-size: 12px;
}

.field-lock {
  right: 13px;
  display: inline-flex;
  color: var(--text-muted);
}

.api-help {
  margin: 10px 0 0;
  color: var(--text-muted);
  font-size: 10px;
  line-height: 1.6;
}

@keyframes pulse {
  50% {
    transform: scale(1.06);
    box-shadow: 0 15px 42px rgba(37, 99, 235, 0.3);
  }
}

@media (max-width: 1050px) {
  .analysis-controls {
    grid-template-columns: 1fr;
  }

  .analysis-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .ai-hero {
    padding: 28px 24px;
  }

  .ai-orbit {
    display: none;
  }

  .service-row {
    align-items: flex-start;
    flex-direction: column;
  }

  .service-actions {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
