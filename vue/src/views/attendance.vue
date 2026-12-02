<template>
  <div class="page-shell">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-label">考勤记录</div>
        <div class="stat-value">{{ stats.totalRecords }}</div>
        <div class="stat-hint">当前全部考勤明细</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">正常出勤</div>
        <div class="stat-value">{{ stats.normalCount }}</div>
        <div class="stat-hint">状态为正常的记录</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">异常记录</div>
        <div class="stat-value">{{ stats.abnormalCount }}</div>
        <div class="stat-hint">迟到、请假等需关注记录</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">累计加班</div>
        <div class="stat-value">{{ stats.overtimeHours }}h</div>
        <div class="stat-hint">覆盖 {{ stats.employeeCount }} 名在职员工</div>
      </article>
    </section>

    <section class="content-card attendance-card">
      <div class="toolbar attendance-toolbar">
        <div class="mode-switch">
          <button
            :class="{ active: activeView === 'overview' }"
            @click="activeView = 'overview'"
          >
            全员概况
          </button>
          <button
            :class="{ active: activeView === 'records' }"
            @click="activeView = 'records'"
          >
            考勤明细
          </button>
        </div>

        <div v-if="activeView === 'records'" class="filter-row">
          <el-input
            v-model="keyword"
            clearable
            placeholder="搜索姓名或工号"
            style="width: 190px"
            @keyup.enter="applyFilters"
            @clear="applyFilters"
          />
          <el-date-picker
            v-model="dateFilter"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="考勤日期"
            style="width: 145px"
            @change="applyFilters"
          />
          <el-select
            v-model="departmentFilter"
            clearable
            placeholder="全部部门"
            style="width: 130px"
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
            placeholder="考勤状态"
            style="width: 120px"
            @change="applyFilters"
          >
            <el-option v-for="status in statuses" :key="status" :label="status" :value="status" />
          </el-select>
          <el-button @click="applyFilters">查询</el-button>
        </div>

        <el-button v-if="isAdmin" type="primary" @click="openCreate()">手动添加考勤</el-button>
        <el-tag v-else type="info" effect="plain">普通用户 · 只读</el-tag>
      </div>

      <div v-if="activeView === 'overview'" class="table-shell">
        <el-table
          v-loading="overviewLoading"
          :data="overview"
          height="100%"
          border
        >
          <el-table-column label="员工" min-width="180" fixed="left">
            <template #default="{ row }">
              <div class="employee-cell">
                <div class="employee-avatar">{{ row.name.slice(0, 1) }}</div>
                <div>
                  <strong>{{ row.name }}</strong>
                  <small>{{ row.employeeNo }} · {{ row.departmentName }}</small>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="totalRecords" label="记录数" width="90" align="center" />
          <el-table-column prop="normalCount" label="正常" width="80" align="center" />
          <el-table-column prop="lateCount" label="迟到" width="80" align="center" />
          <el-table-column prop="abnormalCount" label="异常" width="80" align="center" />
          <el-table-column label="出勤率" min-width="180">
            <template #default="{ row }">
              <div class="rate-cell">
                <el-progress
                  :percentage="Math.min(Number(row.attendanceRate), 100)"
                  :stroke-width="7"
                  :color="rateColor(row.attendanceRate)"
                  :show-text="false"
                />
                <strong>{{ row.attendanceRate }}%</strong>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openPersonal(row)">个人记录</el-button>
              <el-button v-if="isAdmin" link @click="openCreate(row.employeeId)">补录</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <template v-else>
        <div class="table-shell">
          <el-table v-loading="loading" :data="records" height="100%" border>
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
            <el-table-column prop="attendanceDate" label="考勤日期" width="115" />
            <el-table-column prop="checkIn" label="签到" width="95" />
            <el-table-column prop="checkOut" label="签退" width="95" />
            <el-table-column label="状态" width="95">
              <template #default="{ row }">
                <el-tag :type="attendanceTagType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="加班时长" width="100" align="center">
              <template #default="{ row }">{{ row.overtimeHours }} h</template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="190" show-overflow-tooltip />
            <el-table-column v-if="isAdmin" label="操作" width="138" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button link type="danger" @click="removeRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="pagination-bar">
          <span>共 {{ total }} 条考勤记录</span>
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
      </template>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑考勤记录' : '手动添加考勤'"
      width="650px"
      destroy-on-close
    >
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
          <el-form-item label="考勤日期 *">
            <el-date-picker
              v-model="form.attendanceDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="签到时间">
            <el-time-picker
              v-model="form.checkIn"
              value-format="HH:mm:ss"
              placeholder="选择时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="签退时间">
            <el-time-picker
              v-model="form.checkOut"
              value-format="HH:mm:ss"
              placeholder="选择时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="考勤状态">
            <el-select v-model="form.status">
              <el-option v-for="status in statuses" :key="status" :label="status" :value="status" />
            </el-select>
          </el-form-item>
          <el-form-item label="加班时长（小时）">
            <el-input-number
              v-model="form.overtimeHours"
              :min="0"
              :max="24"
              :precision="1"
              :step="0.5"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="备注" class="span-2">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              maxlength="255"
              show-word-limit
              placeholder="可填写请假原因、补卡说明等"
            />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存考勤</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" size="680px" :with-header="false">
      <div class="drawer-content" v-loading="personalLoading">
        <div class="drawer-heading">
          <div>
            <p>个人考勤档案</p>
            <h2>{{ personalEmployee?.name }}</h2>
            <span>{{ personalEmployee?.employeeNo }} · {{ personalEmployee?.departmentName }}</span>
          </div>
          <el-button @click="drawerVisible = false">关闭</el-button>
        </div>
        <div class="personal-stats">
          <div>
            <span>记录总数</span>
            <strong>{{ personalSummary.totalRecords }}</strong>
          </div>
          <div>
            <span>正常出勤</span>
            <strong>{{ personalSummary.normalCount }}</strong>
          </div>
          <div>
            <span>异常记录</span>
            <strong>{{ personalSummary.abnormalCount }}</strong>
          </div>
          <div>
            <span>出勤率</span>
            <strong>{{ personalSummary.attendanceRate }}%</strong>
          </div>
        </div>
        <div class="drawer-actions">
          <span>最近考勤记录</span>
          <el-button
            v-if="isAdmin"
            type="primary"
            size="small"
            @click="openCreate(personalEmployee?.employeeId)"
          >
            补录考勤
          </el-button>
        </div>
        <el-table :data="personalRecords" max-height="480" border>
          <el-table-column prop="attendanceDate" label="日期" width="105" />
          <el-table-column prop="checkIn" label="签到" width="85" />
          <el-table-column prop="checkOut" label="签退" width="85" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag size="small" :type="attendanceTagType(row.status)">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="加班" width="70">
            <template #default="{ row }">{{ row.overtimeHours }}h</template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120" />
          <el-table-column v-if="isAdmin" label="操作" width="105">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeRecord(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteAttendance,
  getAttendance,
  getAttendanceOverview,
  getAttendanceStats,
  getDepartmentOptions,
  getEmployeeAttendance,
  getEmployeeOptions,
  saveAttendance,
  type AttendanceOverview,
  type AttendancePayload,
  type AttendanceRecord,
  type DepartmentRecord,
  type EmployeeRecord,
} from '../api'
import { getCurrentUser } from '../utils/auth'

const statuses = ['正常', '迟到', '早退', '请假', '缺勤']
const activeView = ref<'overview' | 'records'>('overview')
const loading = ref(false)
const overviewLoading = ref(false)
const saving = ref(false)
const personalLoading = ref(false)
const dialogVisible = ref(false)
const drawerVisible = ref(false)
const records = ref<AttendanceRecord[]>([])
const overview = ref<AttendanceOverview[]>([])
const employees = ref<EmployeeRecord[]>([])
const departments = ref<DepartmentRecord[]>([])
const personalRecords = ref<AttendanceRecord[]>([])
const personalEmployee = ref<AttendanceOverview>()
const personalSummary = reactive({
  totalRecords: 0,
  normalCount: 0,
  abnormalCount: 0,
  attendanceRate: 0,
})
const keyword = ref('')
const dateFilter = ref('')
const departmentFilter = ref<number>()
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentUser = getCurrentUser()
const isAdmin = computed(() => currentUser?.role === 1)
const stats = reactive({
  totalRecords: 0,
  normalCount: 0,
  abnormalCount: 0,
  overtimeHours: 0,
  employeeCount: 0,
})

const today = new Date().toISOString().slice(0, 10)
const emptyForm = (): AttendancePayload => ({
  employeeId: 0,
  attendanceDate: today,
  checkIn: '09:00:00',
  checkOut: '18:00:00',
  status: '正常',
  overtimeHours: 0,
  remark: '',
})
const form = reactive<AttendancePayload>(emptyForm())

const loadStats = async () => {
  Object.assign(stats, await getAttendanceStats())
}

const loadOverview = async () => {
  overviewLoading.value = true
  try {
    overview.value = await getAttendanceOverview()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '考勤概况加载失败')
  } finally {
    overviewLoading.value = false
  }
}

const loadRecords = async () => {
  loading.value = true
  try {
    const result = await getAttendance({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim() || undefined,
      attendanceDate: dateFilter.value || undefined,
      departmentId: departmentFilter.value || undefined,
      status: statusFilter.value || undefined,
    })
    records.value = result.list
    total.value = Number(result.total)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '考勤列表加载失败')
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  try {
    await Promise.all([loadStats(), loadOverview(), loadRecords()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '考勤数据加载失败')
  }
}

const applyFilters = () => {
  pageNum.value = 1
  loadRecords()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  loadRecords()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  pageNum.value = 1
  loadRecords()
}

const openCreate = (employeeId?: number) => {
  Object.assign(form, emptyForm(), {
    id: undefined,
    employeeId: employeeId || employees.value[0]?.id || 0,
  })
  dialogVisible.value = true
}

const openEdit = (record: AttendanceRecord) => {
  Object.assign(form, {
    id: record.id,
    employeeId: record.employeeId,
    attendanceDate: record.attendanceDate,
    checkIn: record.checkIn,
    checkOut: record.checkOut,
    status: record.status,
    overtimeHours: Number(record.overtimeHours),
    remark: record.remark,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.employeeId) {
    ElMessage.warning('请选择员工')
    return
  }
  if (!form.attendanceDate) {
    ElMessage.warning('请选择考勤日期')
    return
  }
  saving.value = true
  try {
    await saveAttendance({ ...form })
    ElMessage.success(form.id ? '考勤记录已更新' : '考勤记录已添加')
    dialogVisible.value = false
    await loadAll()
    if (drawerVisible.value && personalEmployee.value) {
      await refreshPersonal()
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

const removeRecord = async (record: AttendanceRecord) => {
  try {
    await ElMessageBox.confirm(
      `确定删除 ${record.employeeName} ${record.attendanceDate} 的考勤记录吗？`,
      '删除考勤',
      { type: 'warning' },
    )
    await deleteAttendance(record.id)
    ElMessage.success('考勤记录已删除')
    await loadAll()
    if (drawerVisible.value) {
      await refreshPersonal()
    }
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}

const openPersonal = async (employee: AttendanceOverview) => {
  personalEmployee.value = employee
  drawerVisible.value = true
  await refreshPersonal()
}

const refreshPersonal = async () => {
  if (!personalEmployee.value) return
  personalLoading.value = true
  try {
    const result = await getEmployeeAttendance(personalEmployee.value.employeeId)
    personalRecords.value = result.records
    Object.assign(personalSummary, result.summary)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '个人考勤加载失败')
  } finally {
    personalLoading.value = false
  }
}

const attendanceTagType = (status: string): 'success' | 'warning' | 'info' | 'danger' => {
  if (status === '正常') return 'success'
  if (status === '迟到' || status === '早退') return 'warning'
  if (status === '缺勤') return 'danger'
  return 'info'
}

const rateColor = (rate: number) => {
  if (rate >= 90) return '#0f9f7a'
  if (rate >= 75) return '#d58b12'
  return '#e5484d'
}

onMounted(async () => {
  try {
    ;[employees.value, departments.value] = await Promise.all([
      getEmployeeOptions(),
      getDepartmentOptions(),
    ])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '基础选项加载失败')
  }
  await loadAll()
})
</script>

<style scoped>
.attendance-card {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 460px;
  overflow: hidden;
}

.attendance-toolbar {
  flex-wrap: wrap;
}

.mode-switch {
  display: flex;
  padding: 3px;
  border-radius: 11px;
  background: var(--surface-soft);
}

.mode-switch button {
  padding: 7px 14px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 12px;
  font-weight: 650;
}

.mode-switch button.active {
  background: var(--surface);
  box-shadow: 0 3px 10px rgba(27, 55, 95, 0.1);
  color: var(--primary);
}

.rate-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rate-cell :deep(.el-progress) {
  flex: 1;
}

.rate-cell strong {
  min-width: 42px;
  color: var(--text-secondary);
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.drawer-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 100%;
  padding: 24px;
  background: var(--surface);
}

.drawer-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.drawer-heading p {
  margin: 0 0 5px;
  color: var(--primary);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.drawer-heading h2 {
  margin: 0;
  color: var(--text-main);
  font-size: 23px;
}

.drawer-heading span {
  display: block;
  margin-top: 6px;
  color: var(--text-muted);
  font-size: 12px;
}

.personal-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.personal-stats div {
  padding: 14px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: var(--surface-soft);
}

.personal-stats span,
.personal-stats strong {
  display: block;
}

.personal-stats span {
  color: var(--text-muted);
  font-size: 10px;
}

.personal-stats strong {
  margin-top: 6px;
  color: var(--text-main);
  font-size: 20px;
}

.drawer-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.drawer-actions > span {
  color: var(--text-main);
  font-size: 13px;
  font-weight: 650;
}

@media (max-width: 720px) {
  .personal-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
