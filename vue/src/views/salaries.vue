<template>
  <div class="page-shell">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-label">薪资记录</div>
        <div class="stat-value">{{ stats.totalRecords }}</div>
        <div class="stat-hint">全部月度薪资明细</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">薪资总额</div>
        <div class="stat-value compact">¥{{ formatMoney(stats.totalPayroll) }}</div>
        <div class="stat-hint">按实发金额汇总</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">平均实发</div>
        <div class="stat-value">¥{{ formatMoney(stats.averageSalary) }}</div>
        <div class="stat-hint">人均月度实发薪资</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">待处理记录</div>
        <div class="stat-value">{{ stats.pendingCount }}</div>
        <div class="stat-hint">已发放 {{ stats.paidCount }} 条</div>
      </article>
    </section>

    <section class="content-card salary-list">
      <div class="toolbar">
        <div class="filter-row">
          <el-input
            v-model="keyword"
            clearable
            placeholder="搜索员工姓名或工号"
            style="width: 220px"
            @keyup.enter="applyFilters"
            @clear="applyFilters"
          />
          <el-date-picker
            v-model="monthFilter"
            type="month"
            value-format="YYYY-MM"
            placeholder="全部月份"
            style="width: 150px"
            @change="applyFilters"
          />
          <el-select
            v-model="statusFilter"
            clearable
            placeholder="发放状态"
            style="width: 130px"
            @change="applyFilters"
          >
            <el-option label="已发放" value="已发放" />
            <el-option label="待发放" value="待发放" />
          </el-select>
          <el-button @click="applyFilters">查询</el-button>
          <el-button text @click="resetFilters">重置</el-button>
        </div>
        <el-button v-if="isAdmin" type="primary" @click="openCreate">新增薪资</el-button>
        <el-tag v-else type="info" effect="plain">普通用户 · 只读</el-tag>
      </div>

      <div class="table-shell">
        <el-table v-loading="loading" :data="salaries" height="100%" border>
          <el-table-column label="员工" min-width="170" fixed="left">
            <template #default="{ row }">
              <div class="employee-cell">
                <div class="employee-avatar">{{ row.employeeName.slice(0, 1) }}</div>
                <div>
                  <strong>{{ row.employeeName }}</strong>
                  <small>{{ row.employeeNo }} · {{ row.departmentName }}</small>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="payMonth" label="薪资月份" width="105" />
          <el-table-column label="基本工资" min-width="110" align="right">
            <template #default="{ row }">¥{{ formatMoney(row.baseSalary) }}</template>
          </el-table-column>
          <el-table-column label="奖金" min-width="100" align="right">
            <template #default="{ row }">¥{{ formatMoney(row.bonus) }}</template>
          </el-table-column>
          <el-table-column label="补贴" min-width="100" align="right">
            <template #default="{ row }">¥{{ formatMoney(row.allowance) }}</template>
          </el-table-column>
          <el-table-column label="社保扣款" min-width="105" align="right">
            <template #default="{ row }">-¥{{ formatMoney(row.socialSecurity) }}</template>
          </el-table-column>
          <el-table-column label="实发薪资" min-width="120" align="right">
            <template #default="{ row }">
              <span class="amount total-amount">¥{{ formatMoney(row.totalSalary) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="95">
            <template #default="{ row }">
              <el-tag :type="row.status === '已发放' ? 'success' : 'warning'">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="payDate" label="发放日期" width="115" />
          <el-table-column v-if="isAdmin" label="操作" width="138" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeSalary(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-bar">
        <span>共 {{ total }} 条薪资记录</span>
        <el-pagination
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="total"
          background
          layout="sizes, prev, pager, next"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑薪资记录' : '新增薪资记录'"
      width="680px"
      destroy-on-close
    >
      <p class="section-caption">
        实发薪资 = 基本工资 + 奖金 + 补贴 - 社保公积金扣款，保存时由系统计算。
      </p>
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item label="员工 *">
            <el-select v-model="form.employeeId" filterable placeholder="请选择员工">
              <el-option
                v-for="employee in employees"
                :key="employee.id"
                :label="`${employee.name}（${employee.employeeNo}）`"
                :value="employee.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="薪资月份 *">
            <el-date-picker
              v-model="form.payMonth"
              type="month"
              value-format="YYYY-MM"
              placeholder="选择月份"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="基本工资">
            <el-input-number
              v-model="form.baseSalary"
              :min="0"
              :precision="2"
              :step="500"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="奖金">
            <el-input-number
              v-model="form.bonus"
              :min="0"
              :precision="2"
              :step="100"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="补贴">
            <el-input-number
              v-model="form.allowance"
              :min="0"
              :precision="2"
              :step="100"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="社保公积金扣款">
            <el-input-number
              v-model="form.socialSecurity"
              :min="0"
              :precision="2"
              :step="100"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="发放状态">
            <el-radio-group v-model="form.status">
              <el-radio value="已发放">已发放</el-radio>
              <el-radio value="待发放">待发放</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="发放日期">
            <el-date-picker
              v-model="form.payDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="备注" class="span-2">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="2"
              maxlength="255"
              show-word-limit
              placeholder="可填写调整原因或其他说明"
            />
          </el-form-item>
        </div>
        <div class="salary-total">
          <span>本次实发薪资</span>
          <strong>¥{{ formatMoney(calculatedTotal) }}</strong>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存记录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteSalary,
  getEmployeeOptions,
  getSalaries,
  getSalaryStats,
  saveSalary,
  type EmployeeRecord,
  type SalaryPayload,
  type SalaryRecord,
} from '../api'
import { getCurrentUser } from '../utils/auth'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const salaries = ref<SalaryRecord[]>([])
const employees = ref<EmployeeRecord[]>([])
const keyword = ref('')
const monthFilter = ref('')
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentUser = getCurrentUser()
const isAdmin = computed(() => currentUser?.role === 1)
const stats = reactive({
  totalRecords: 0,
  totalPayroll: 0,
  averageSalary: 0,
  paidCount: 0,
  pendingCount: 0,
})

const emptyForm = (): SalaryPayload => ({
  employeeId: 0,
  baseSalary: 0,
  bonus: 0,
  allowance: 0,
  socialSecurity: 0,
  payMonth: new Date().toISOString().slice(0, 7),
  payDate: '',
  status: '待发放',
  remark: '',
})

const form = reactive<SalaryPayload>(emptyForm())
const calculatedTotal = computed(
  () =>
    Number(form.baseSalary || 0) +
    Number(form.bonus || 0) +
    Number(form.allowance || 0) -
    Number(form.socialSecurity || 0),
)

const formatMoney = (value: number) =>
  Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  })

const loadStats = async () => {
  Object.assign(stats, await getSalaryStats())
}

const loadSalaries = async () => {
  loading.value = true
  try {
    const result = await getSalaries({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim() || undefined,
      payMonth: monthFilter.value || undefined,
      status: statusFilter.value || undefined,
    })
    salaries.value = result.list
    total.value = Number(result.total)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '薪资列表加载失败')
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  try {
    await Promise.all([loadSalaries(), loadStats()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '薪资数据加载失败')
  }
}

const applyFilters = () => {
  pageNum.value = 1
  loadSalaries()
}

const resetFilters = () => {
  keyword.value = ''
  monthFilter.value = ''
  statusFilter.value = ''
  applyFilters()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  loadSalaries()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  pageNum.value = 1
  loadSalaries()
}

const openCreate = () => {
  Object.assign(form, emptyForm(), {
    id: undefined,
    employeeId: employees.value[0]?.id || 0,
  })
  dialogVisible.value = true
}

const openEdit = (record: SalaryRecord) => {
  Object.assign(form, {
    id: record.id,
    employeeId: record.employeeId,
    baseSalary: Number(record.baseSalary),
    bonus: Number(record.bonus),
    allowance: Number(record.allowance),
    socialSecurity: Number(record.socialSecurity),
    payMonth: record.payMonth,
    payDate: record.payDate,
    status: record.status,
    remark: record.remark,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.employeeId) {
    ElMessage.warning('请选择员工')
    return
  }
  if (!form.payMonth) {
    ElMessage.warning('请选择薪资月份')
    return
  }
  saving.value = true
  try {
    await saveSalary({ ...form })
    ElMessage.success(form.id ? '薪资记录已更新' : '薪资记录已创建')
    dialogVisible.value = false
    await loadAll()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

const removeSalary = async (record: SalaryRecord) => {
  try {
    await ElMessageBox.confirm(
      `确定删除 ${record.employeeName} ${record.payMonth} 的薪资记录吗？`,
      '删除薪资记录',
      { type: 'warning' },
    )
    await deleteSalary(record.id)
    ElMessage.success('薪资记录已删除')
    if (salaries.value.length === 1 && pageNum.value > 1) {
      pageNum.value -= 1
    }
    await loadAll()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}

onMounted(async () => {
  try {
    employees.value = await getEmployeeOptions()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '员工选项加载失败')
  }
  await loadAll()
})
</script>

<style scoped>
.salary-list {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 430px;
  overflow: hidden;
}

.stat-value.compact {
  font-size: 23px;
}

.total-amount {
  color: var(--primary);
}

.salary-total {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: var(--surface-soft);
}

.salary-total span {
  color: var(--text-secondary);
  font-size: 13px;
}

.salary-total strong {
  color: var(--primary);
  font-size: 22px;
  font-variant-numeric: tabular-nums;
}
</style>
