<template>
  <div class="page-shell">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-label">部门总数</div>
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-hint">覆盖组织全部职能部门</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">启用部门</div>
        <div class="stat-value">{{ stats.activeDepartments }}</div>
        <div class="stat-hint">处于正常运营状态</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">部门经理</div>
        <div class="stat-value">{{ stats.managerCount }}</div>
        <div class="stat-hint">已配置负责人的部门</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">在职员工</div>
        <div class="stat-value">{{ stats.employeeCount }}</div>
        <div class="stat-hint">平均薪资 ¥{{ formatMoney(stats.averageSalary) }}</div>
      </article>
    </section>

    <section class="content-card department-list">
      <div class="toolbar">
        <div class="filter-row">
          <el-input
            v-model="keyword"
            clearable
            placeholder="搜索部门名称、编码或经理"
            style="width: 270px"
            @keyup.enter="applyFilters"
            @clear="applyFilters"
          />
          <el-select
            v-model="statusFilter"
            clearable
            placeholder="全部状态"
            style="width: 130px"
            @change="applyFilters"
          >
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
          <el-button @click="applyFilters">查询</el-button>
          <el-button text @click="resetFilters">重置</el-button>
        </div>
        <el-button v-if="isAdmin" type="primary" @click="openCreate">新增部门</el-button>
        <el-tag v-else type="info" effect="plain">普通用户 · 只读</el-tag>
      </div>

      <div class="table-shell">
        <el-table v-loading="loading" :data="departments" height="100%" border>
          <el-table-column label="部门" min-width="190" fixed="left">
            <template #default="{ row }">
              <div class="department-cell">
                <div class="department-code">{{ row.departmentCode }}</div>
                <div>
                  <strong>{{ row.name }}</strong>
                  <small>{{ row.description || '暂未填写部门职责' }}</small>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="manager" label="部门经理" min-width="110" />
          <el-table-column prop="phone" label="联系电话" min-width="135" />
          <el-table-column label="员工人数" width="110" align="center">
            <template #default="{ row }">
              <span class="count-pill">{{ row.employeeCount }} 人</span>
            </template>
          </el-table-column>
          <el-table-column label="平均薪资" min-width="120" align="right">
            <template #default="{ row }">
              <span class="amount">¥{{ formatMoney(row.averageSalary) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === '启用' ? 'success' : 'info'">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" min-width="165" />
          <el-table-column v-if="isAdmin" label="操作" width="138" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeDepartment(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-bar">
        <span>共 {{ total }} 个部门</span>
        <el-pagination
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[5, 10, 20]"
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
      :title="form.id ? '编辑部门信息' : '新增部门'"
      width="620px"
      destroy-on-close
    >
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item label="部门编码 *">
            <el-input v-model="form.departmentCode" placeholder="例如 D005" />
          </el-form-item>
          <el-form-item label="部门名称 *">
            <el-input v-model="form.name" placeholder="请输入部门名称" />
          </el-form-item>
          <el-form-item label="部门经理">
            <el-input v-model="form.manager" placeholder="请输入负责人姓名" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="请输入部门联系电话" />
          </el-form-item>
          <el-form-item label="部门状态">
            <el-radio-group v-model="form.status">
              <el-radio value="启用">启用</el-radio>
              <el-radio value="停用">停用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="部门职责" class="span-2">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="描述部门主要负责的业务与协作边界"
            />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存部门</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteDepartment,
  getDepartments,
  getDepartmentStats,
  saveDepartment,
  type DepartmentPayload,
  type DepartmentRecord,
} from '../api'
import { getCurrentUser } from '../utils/auth'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const departments = ref<DepartmentRecord[]>([])
const keyword = ref('')
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentUser = getCurrentUser()
const isAdmin = computed(() => currentUser?.role === 1)
const stats = reactive({
  total: 0,
  activeDepartments: 0,
  managerCount: 0,
  employeeCount: 0,
  averageSalary: 0,
})

const emptyForm = (): DepartmentPayload => ({
  departmentCode: '',
  name: '',
  manager: '',
  phone: '',
  description: '',
  status: '启用',
})

const form = reactive<DepartmentPayload>(emptyForm())

const formatMoney = (value: number) =>
  Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  })

const loadStats = async () => {
  Object.assign(stats, await getDepartmentStats())
}

const loadDepartments = async () => {
  loading.value = true
  try {
    const result = await getDepartments({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim() || undefined,
      status: statusFilter.value || undefined,
    })
    departments.value = result.list
    total.value = Number(result.total)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '部门列表加载失败')
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  try {
    await Promise.all([loadDepartments(), loadStats()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '部门数据加载失败')
  }
}

const applyFilters = () => {
  pageNum.value = 1
  loadDepartments()
}

const resetFilters = () => {
  keyword.value = ''
  statusFilter.value = ''
  applyFilters()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  loadDepartments()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  pageNum.value = 1
  loadDepartments()
}

const openCreate = () => {
  Object.assign(form, emptyForm(), { id: undefined })
  dialogVisible.value = true
}

const openEdit = (department: DepartmentRecord) => {
  Object.assign(form, {
    id: department.id,
    departmentCode: department.departmentCode,
    name: department.name,
    manager: department.manager,
    phone: department.phone,
    description: department.description,
    status: department.status,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.departmentCode.trim() || !form.name.trim()) {
    ElMessage.warning('请填写部门编码和部门名称')
    return
  }
  saving.value = true
  try {
    await saveDepartment({ ...form })
    ElMessage.success(form.id ? '部门信息已更新' : '部门已创建')
    dialogVisible.value = false
    await loadAll()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

const removeDepartment = async (department: DepartmentRecord) => {
  try {
    await ElMessageBox.confirm(`确定删除部门“${department.name}”吗？`, '删除部门', {
      type: 'warning',
    })
    await deleteDepartment(department.id)
    ElMessage.success('部门已删除')
    if (departments.value.length === 1 && pageNum.value > 1) {
      pageNum.value -= 1
    }
    await loadAll()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}

onMounted(loadAll)
</script>

<style scoped>
.department-list {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 430px;
  overflow: hidden;
}

.department-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.department-code {
  display: grid;
  flex: 0 0 44px;
  height: 36px;
  place-items: center;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 10px;
  font-weight: 750;
}

.department-cell strong {
  display: block;
  color: var(--text-main);
  font-size: 14px;
}

.department-cell small {
  display: block;
  max-width: 260px;
  margin-top: 4px;
  overflow: hidden;
  color: var(--text-muted);
  font-size: 11px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.count-pill {
  display: inline-flex;
  padding: 3px 9px;
  border-radius: 999px;
  background: var(--surface-soft);
  color: var(--text-secondary);
  font-size: 12px;
}
</style>
