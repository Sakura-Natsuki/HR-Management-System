import { createRouter, createWebHistory } from 'vue-router'
import { getAuthToken, clearCurrentUser } from '../utils/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: () => import('../views/login.vue'),
      meta: { title: '登录' },
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/home.vue'),
      redirect: '/home/employees',
      meta: { title: '人事管理系统' },
      children: [
        {
          path: '/home/employees',
          name: 'employees',
          component: () => import('../views/employees.vue'),
          meta: { title: '员工管理', subtitle: '维护员工档案与团队结构' },
        },
        {
          path: '/home/departments',
          name: 'departments',
          component: () => import('../views/departments.vue'),
          meta: { title: '部门管理', subtitle: '查看组织架构与部门效能' },
        },
        {
          path: '/home/salaries',
          name: 'salaries',
          component: () => import('../views/salaries.vue'),
          meta: { title: '薪资管理', subtitle: '核对月度薪资与发放记录' },
        },
        {
          path: '/home/attendance',
          name: 'attendance',
          component: () => import('../views/attendance.vue'),
          meta: { title: '考勤管理', subtitle: '掌握全员出勤与个人记录' },
        },
        {
          path: '/home/ai',
          name: 'ai',
          component: () => import('../views/aiSummary.vue'),
          meta: { title: 'AI 智能总结', subtitle: '基于人事数据生成管理洞察' },
        },
        {
          path: '/home/settings',
          name: 'settings',
          component: () => import('../views/settings.vue'),
          meta: { title: '系统设置', subtitle: '管理外观偏好与账户设置' },
        },
      ],
    },
  ],
})

router.beforeEach(to => {
  const hasSession = Boolean(localStorage.getItem('currentUser')) && Boolean(getAuthToken())
  if (!hasSession && localStorage.getItem('currentUser')) {
    clearCurrentUser()
  }
  if (to.path.startsWith('/home') && !hasSession) {
    return '/'
  }
  if (to.path === '/' && hasSession) {
    const defaultPage = localStorage.getItem('hrm-default-page')
    return defaultPage && defaultPage.startsWith('/home/') ? defaultPage : '/home/employees'
  }
  return true
})

export default router
