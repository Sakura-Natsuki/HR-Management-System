import axios from 'axios'
import { clearCurrentUser, getAuthToken } from '../utils/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000,
})

http.interceptors.request.use(config => {
  const token = getAuthToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      clearCurrentUser()
      if (window.location.pathname !== '/') {
        window.location.assign('/')
      }
    }
    const responseData = error.response?.data
    const message =
      responseData?.msg ||
      responseData?.message ||
      (typeof responseData === 'string' ? responseData : '') ||
      error.message ||
      '网络请求失败'
    return Promise.reject(new Error(message))
  },
)

export default http
