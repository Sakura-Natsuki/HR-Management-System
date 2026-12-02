<template>
  <div class="page-shell">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-label">员工总数</div>
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-hint">组织内全部员工档案</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">在职人员</div>
        <div class="stat-value">{{ stats.active }}</div>
        <div class="stat-hint">含试用期员工 {{ stats.trial }} 人</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">平均实发薪资</div>
        <div class="stat-value">¥{{ formatMoney(stats.averageSalary) }}</div>
        <div class="stat-hint">基于现有薪资记录</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">离职人员</div>
        <div class="stat-value">{{ stats.departed }}</div>
        <div class="stat-hint">保留历史员工档案</div>
      </article>
    </section>

    <section class="content-card employee-list">
      <div class="toolbar">
        <div class="filter-row">
          <el-input
            v-model="keyword"
            clearable
            placeholder="搜索工号、姓名、性格或爱好"
            style="width: 250px"
            @keyup.enter="applyFilters"
            @clear="applyFilters"
          />
          <el-select
            v-model="departmentFilter"
            clearable
            placeholder="全部部门"
            style="width: 150px"
            @change="applyFilters"
          >
            <el-option
              v-for="department in departments"
              :key="department.id"
              :label="department.name"
              :value="department.id"
            />
          </el-select>
          <el-select
            v-model="statusFilter"
            clearable
            placeholder="全部状态"
            style="width: 130px"
            @change="applyFilters"
          >
            <el-option label="在职" value="在职" />
            <el-option label="试用" value="试用" />
            <el-option label="离职" value="离职" />
          </el-select>
          <el-button @click="applyFilters">查询</el-button>
          <el-button text @click="resetFilters">重置</el-button>
        </div>
        <el-button v-if="isAdmin" type="primary" @click="openCreate">新增员工</el-button>
        <el-tag v-else type="info" effect="plain">普通用户 · 只读</el-tag>
      </div>

      <div class="table-shell">
        <el-table v-loading="loading" :data="employees" height="100%" border>
          <el-table-column label="员工" min-width="170" fixed="left">
            <template #default="{ row }">
              <div class="employee-cell">
                <div class="employee-avatar">{{ row.name.slice(0, 1) }}</div>
                <div>
                  <strong>{{ row.name }}</strong>
                  <small>{{ row.employeeNo }}</small>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="gender" label="性别" width="72" />
          <el-table-column prop="age" label="年龄" width="72" />
          <el-table-column label="在职状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" effect="light">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="departmentName" label="所属部门" min-width="120" />
          <el-table-column label="绩效" width="130">
            <template #default="{ row }">
              <div class="score-cell">
                <el-progress
                  :percentage="row.performanceScore"
                  :stroke-width="6"
                  :show-text="false"
                />
                <span>{{ row.performanceScore }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="personality" label="个人性格" min-width="180" show-overflow-tooltip />
          <el-table-column prop="hobbies" label="喜好" min-width="160" show-overflow-tooltip />
          <el-table-column prop="phone" label="联系电话" min-width="130" />
          <el-table-column prop="hireDate" label="入职日期" width="115" />
          <el-table-column v-if="isAdmin" label="操作" width="138" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeEmployee(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-bar">
        <span>共 {{ total }} 位员工</span>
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
      :title="form.id ? '编辑员工档案' : '新增员工档案'"
      width="720px"
      destroy-on-close
    >
      <p class="section-caption">带 * 的字段为必填项，性格与爱好将用于 AI 团队协作分析。</p>
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item label="工号 *">
            <el-input v-model="form.employeeNo" placeholder="例如 E1009" />
          </el-form-item>
          <el-form-item label="姓名 *">
            <el-input v-model="form.name" placeholder="请输入员工姓名" />
          </el-form-item>
          <el-form-item label="性别">
            <el-select v-model="form.gender" placeholder="请选择">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄">
            <el-input-number v-model="form.age" :min="16" :max="70" controls-position="right" />
          </el-form-item>
          <el-form-item label="在职状态">
            <el-select v-model="form.status">
              <el-option label="在职" value="在职" />
              <el-option label="试用" value="试用" />
              <el-option label="离职" value="离职" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属部门 *">
            <el-select v-model="form.departmentId" placeholder="请选择部门">
              <el-option
                v-for="department in departments"
                :key="department.id"
                :label="department.name"
                :value="department.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="绩效评分">
            <el-slider v-model="form.performanceScore" :min="0" :max="100" show-input />
          </el-form-item>
          <el-form-item label="入职日期">
            <el-date-picker
              v-model="form.hireDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="电子邮箱">
            <el-input v-model="form.email" placeholder="请输入电子邮箱" />
          </el-form-item>
          <el-form-item label="个人性格" class="span-2">
            <el-input
              v-model="form.personality"
              type="textarea"
              :rows="2"
              maxlength="255"
              show-word-limit
              placeholder="例如 ENFJ，善于沟通协调"
            />
          </el-form-item>
          <el-form-item label="个人喜好" class="span-2">
            <el-input
              v-model="form.hobbies"
              type="textarea"
              :rows="2"
              maxlength="255"
              show-word-limit
              placeholder="例如 摄影、徒步、阅读"
            />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存档案</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteEmployee,
  getDepartmentOptions,
  getEmployees,
  getEmployeeStats,
  saveEmployee,
  type DepartmentRecord,
  type EmployeePayload,
  type EmployeeRecord,
} from '../api'
import { getCurrentUser } from '../utils/auth'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const employees = ref<EmployeeRecord[]>([])
const departments = ref<DepartmentRecord[]>([])
const keyword = ref('')
const departmentFilter = ref<number>()
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const stats = reactive({
  total: 0,
  active: 0,
  trial: 0,
  departed: 0,
  averageSalary: 0,
})
const currentUser = getCurrentUser()
const isAdmin = computed(() => currentUser?.role === 1)

const emptyForm = (): EmployeePayload => ({
  employeeNo: '',
  name: '',
  gender: '女',
  age: 25,
  status: '在职',
  departmentId: departments.value[0]?.id || 0,
  performanceScore: 80,
  personality: '',
  hobbies: '',
  phone: '',
  email: '',
  hireDate: '',
})

const form = reactive<EmployeePayload>(emptyForm())

const formatMoney = (value: number) =>
  Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  })

const statusTagType = (status: string): 'success' | 'warning' | 'info' | 'danger' => {
  if (status === '在职') return 'success'
  if (status === '试用') return 'warning'
  if (status === '离职') return 'danger'
  return 'info'
}

const loadStats = async () => {
  const result = await getEmployeeStats()
  Object.assign(stats, result)
}

const loadUsers = async () => {
  loading.value = true
  try {
    const result = await getEmployees({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim() || undefined,
      departmentId: departmentFilter.value || undefined,
      status: statusFilter.value || undefined,
    })
    employees.value = result.list
    total.value = Number(result.total)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '员工列表加载失败')
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  try {
    await Promise.all([loadUsers(), loadStats()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '员工数据加载失败')
  }
}

const applyFilters = () => {
  pageNum.value = 1
  loadUsers()
}

const resetFilters = () => {
  keyword.value = ''
  departmentFilter.value = undefined
  statusFilter.value = ''
  applyFilters()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  loadUsers()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  pageNum.value = 1
  loadUsers()
}

const openCreate = () => {
  Object.assign(form, emptyForm(), { id: undefined })
  dialogVisible.value = true
}

const openEdit = (employee: EmployeeRecord) => {
  Object.assign(form, {
    id: employee.id,
    employeeNo: employee.employeeNo,
    name: employee.name,
    gender: employee.gender,
    age: employee.age,
    status: employee.status,
    departmentId: employee.departmentId,
    performanceScore: employee.performanceScore,
    personality: employee.personality,
    hobbies: employee.hobbies,
    phone: employee.phone,
    email: employee.email,
    hireDate: employee.hireDate,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.employeeNo.trim() || !form.name.trim()) {
    ElMessage.warning('请填写工号和姓名')
    return
  }
  if (!form.departmentId) {
    ElMessage.warning('请选择所属部门')
    return
  }

  saving.value = true
  try {
    await saveEmployee({ ...form })
    ElMessage.success(form.id ? '员工档案已更新' : '员工档案已创建')
    dialogVisible.value = false
    await loadAll()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

const removeEmployee = async (employee: EmployeeRecord) => {
  try {
    await ElMessageBox.confirm(
      `删除员工“${employee.name}”后，其薪资和考勤记录也会一并删除。是否继续？`,
      '删除员工',
      { type: 'warning' },
    )
    await deleteEmployee(employee.id)
    ElMessage.success('员工已删除')
    if (employees.value.length === 1 && pageNum.value > 1) {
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
    departments.value = await getDepartmentOptions()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '部门选项加载失败')
  }
  await loadAll()
})
</script>

<style scoped>
.employee-list {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 430px;
  overflow: hidden;
}

.score-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.score-cell :deep(.el-progress) {
  flex: 1;
}

.score-cell span {
  color: var(--text-secondary);
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}
</style>
