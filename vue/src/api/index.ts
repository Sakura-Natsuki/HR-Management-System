import http from './http'

export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface UserRecord {
  id: number
  account: string
  password?: string
  realName: string
  enterpriseName: string
  role: number
  createTime?: string
  updateTime?: string
  avatar?: string
}

export interface LoginResponse {
  token: string
  user: UserRecord
  roleName: string
  permissions: string[]
}

export interface LoginLogEntry {
  time: string
  level: 'INFO' | 'WARN' | 'ERROR'
  event: string
  message: string
}

export interface AiConfigResponse {
  configured: boolean
  maskedKey: string
  mode: 'deepseek' | 'local'
  model: string
}

export interface PageResult<T> {
  total: number
  pages: number
  pageNum: number
  pageSize: number
  list: T[]
}

export interface DepartmentRecord {
  id: number
  departmentCode: string
  name: string
  manager: string
  phone: string
  description: string
  status: string
  employeeCount: number
  averageSalary: number
  createTime?: string
  updateTime?: string
}

export type DepartmentPayload = Omit<
  DepartmentRecord,
  'id' | 'employeeCount' | 'averageSalary' | 'createTime' | 'updateTime'
> & { id?: number }

export interface EmployeeRecord {
  id: number
  employeeNo: string
  name: string
  gender: string
  age: number
  status: string
  departmentId: number
  departmentName: string
  performanceScore: number
  personality: string
  hobbies: string
  phone: string
  email: string
  hireDate: string
  createTime?: string
  updateTime?: string
}

export type EmployeePayload = Omit<
  EmployeeRecord,
  'id' | 'departmentName' | 'createTime' | 'updateTime'
> & { id?: number }

export interface SalaryRecord {
  id: number
  employeeId: number
  employeeName: string
  employeeNo: string
  departmentName: string
  baseSalary: number
  bonus: number
  allowance: number
  socialSecurity: number
  totalSalary: number
  payMonth: string
  payDate: string
  status: string
  remark: string
  createTime?: string
  updateTime?: string
}

export type SalaryPayload = Omit<
  SalaryRecord,
  | 'id'
  | 'employeeName'
  | 'employeeNo'
  | 'departmentName'
  | 'totalSalary'
  | 'createTime'
  | 'updateTime'
> & { id?: number }

export interface AttendanceRecord {
  id: number
  employeeId: number
  employeeName: string
  employeeNo: string
  departmentName: string
  attendanceDate: string
  checkIn: string
  checkOut: string
  status: string
  overtimeHours: number
  remark: string
  createTime?: string
  updateTime?: string
}

export type AttendancePayload = Omit<
  AttendanceRecord,
  | 'id'
  | 'employeeName'
  | 'employeeNo'
  | 'departmentName'
  | 'createTime'
  | 'updateTime'
> & { id?: number }

export interface AttendanceOverview {
  employeeId: number
  employeeNo: string
  name: string
  departmentName: string
  totalRecords: number
  normalCount: number
  abnormalCount: number
  lateCount: number
  attendanceRate: number
}

export interface DashboardStats {
  [key: string]: number
}

function assertSuccess<T>(response: ApiResponse<T>): T {
  if (response.code !== 200) {
    const message = typeof response.data === 'string' ? response.data : response.msg
    throw new Error(message || '操作失败')
  }
  return response.data
}

export async function loginUser(account: string, password: string): Promise<LoginResponse> {
  const { data } = await http.post<ApiResponse<LoginResponse>>('/auth/login', {
    account,
    password,
  })
  return assertSuccess(data)
}

export async function registerAccount(payload: {
  account: string
  password: string
  realName: string
}): Promise<UserRecord> {
  const { data } = await http.post<ApiResponse<UserRecord>>('/auth/register', payload)
  return assertSuccess(data)
}

export async function getLoginLogs(limit = 3): Promise<LoginLogEntry[]> {
  const { data } = await http.get<LoginLogEntry[]>('/auth/login-logs', {
    params: { limit },
  })
  return data
}

export async function logoutUser(): Promise<void> {
  await http.post<ApiResponse<string>>('/auth/logout')
}

export async function getEmployees(params: {
  pageNum: number
  pageSize: number
  keyword?: string
  departmentId?: number
  status?: string
}): Promise<PageResult<EmployeeRecord>> {
  const { data } = await http.get<PageResult<EmployeeRecord>>('/employees', { params })
  return data
}

export async function getEmployeeOptions(): Promise<EmployeeRecord[]> {
  const { data } = await http.get<EmployeeRecord[]>('/employees/options')
  return data
}

export async function getEmployeeStats(): Promise<DashboardStats> {
  const { data } = await http.get<DashboardStats>('/employees/stats')
  return data
}

export async function saveEmployee(payload: EmployeePayload): Promise<EmployeeRecord> {
  const request = payload.id
    ? http.put<ApiResponse<EmployeeRecord>>(`/employees/${payload.id}`, payload)
    : http.post<ApiResponse<EmployeeRecord>>('/employees', payload)
  const { data } = await request
  return assertSuccess(data)
}

export async function deleteEmployee(id: number): Promise<unknown> {
  const { data } = await http.delete<ApiResponse<unknown>>(`/employees/${id}`)
  return assertSuccess(data)
}

export async function getDepartments(params: {
  pageNum: number
  pageSize: number
  keyword?: string
  status?: string
}): Promise<PageResult<DepartmentRecord>> {
  const { data } = await http.get<PageResult<DepartmentRecord>>('/departments', { params })
  return data
}

export async function getDepartmentOptions(): Promise<DepartmentRecord[]> {
  const { data } = await http.get<DepartmentRecord[]>('/departments/options')
  return data
}

export async function getDepartmentStats(): Promise<DashboardStats> {
  const { data } = await http.get<DashboardStats>('/departments/stats')
  return data
}

export async function saveDepartment(payload: DepartmentPayload): Promise<DepartmentRecord> {
  const request = payload.id
    ? http.put<ApiResponse<DepartmentRecord>>(`/departments/${payload.id}`, payload)
    : http.post<ApiResponse<DepartmentRecord>>('/departments', payload)
  const { data } = await request
  return assertSuccess(data)
}

export async function deleteDepartment(id: number): Promise<unknown> {
  const { data } = await http.delete<ApiResponse<unknown>>(`/departments/${id}`)
  return assertSuccess(data)
}

export async function getSalaries(params: {
  pageNum: number
  pageSize: number
  keyword?: string
  payMonth?: string
  status?: string
}): Promise<PageResult<SalaryRecord>> {
  const { data } = await http.get<PageResult<SalaryRecord>>('/salaries', { params })
  return data
}

export async function getSalaryStats(): Promise<DashboardStats> {
  const { data } = await http.get<DashboardStats>('/salaries/stats')
  return data
}

export async function saveSalary(payload: SalaryPayload): Promise<SalaryRecord> {
  const request = payload.id
    ? http.put<ApiResponse<SalaryRecord>>(`/salaries/${payload.id}`, payload)
    : http.post<ApiResponse<SalaryRecord>>('/salaries', payload)
  const { data } = await request
  return assertSuccess(data)
}

export async function deleteSalary(id: number): Promise<unknown> {
  const { data } = await http.delete<ApiResponse<unknown>>(`/salaries/${id}`)
  return assertSuccess(data)
}

export async function getAttendance(params: {
  pageNum: number
  pageSize: number
  keyword?: string
  attendanceDate?: string
  status?: string
  departmentId?: number
}): Promise<PageResult<AttendanceRecord>> {
  const { data } = await http.get<PageResult<AttendanceRecord>>('/attendance', { params })
  return data
}

export async function getAttendanceStats(): Promise<DashboardStats> {
  const { data } = await http.get<DashboardStats>('/attendance/stats')
  return data
}

export async function getAttendanceOverview(): Promise<AttendanceOverview[]> {
  const { data } = await http.get<AttendanceOverview[]>('/attendance/overview')
  return data
}

export async function getEmployeeAttendance(employeeId: number): Promise<{
  records: AttendanceRecord[]
  summary: {
    totalRecords: number
    normalCount: number
    abnormalCount: number
    attendanceRate: number
  }
}> {
  const { data } = await http.get(`/attendance/employees/${employeeId}`)
  return data
}

export async function saveAttendance(payload: AttendancePayload): Promise<AttendanceRecord> {
  const request = payload.id
    ? http.put<ApiResponse<AttendanceRecord>>(`/attendance/${payload.id}`, payload)
    : http.post<ApiResponse<AttendanceRecord>>('/attendance', payload)
  const { data } = await request
  return assertSuccess(data)
}

export async function deleteAttendance(id: number): Promise<unknown> {
  const { data } = await http.delete<ApiResponse<unknown>>(`/attendance/${id}`)
  return assertSuccess(data)
}

export async function generateAiSummary(focus = ''): Promise<string> {
  const { data } = await http.post<ApiResponse<string>>('/ai/summary', {
    message: focus,
  })
  return assertSuccess(data)
}

export async function getAiConfig(): Promise<AiConfigResponse> {
  const { data } = await http.get<AiConfigResponse>('/ai/config')
  return data
}

export async function updateAiConfig(apiKey: string): Promise<AiConfigResponse> {
  const { data } = await http.post<ApiResponse<AiConfigResponse>>('/ai/config', {
    apiKey,
  })
  return assertSuccess(data)
}
