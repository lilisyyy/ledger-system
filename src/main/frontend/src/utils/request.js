import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({ baseURL: '/api', timeout: 15000 })
// 管理员端使用独立令牌，避免与普通用户端互相顶掉登录态
const isAdminRequest = cfg => (cfg?.url || '').startsWith('/admin')

request.interceptors.request.use(cfg => {
  const token = localStorage.getItem(isAdminRequest(cfg) ? 'admin_token' : 'token')
  if (token) cfg.headers.Authorization = 'Bearer ' + token
  return cfg
})
request.interceptors.response.use(res => {
  // blob 下载：跳过业务码判断，按需返回完整响应
  if (res.config?.responseType === 'blob') {
    if (res.config?.returnFullResponse) return res
    return res.data
  }
  const data = res.data
  if (data && data.code !== undefined && data.code !== 200) {
    ElMessage.error(data.message || '请求失败')
    if (data.code === 401) router.push(isAdminRequest(res.config) ? '/admin/login' : '/login')
    return Promise.reject(data)
  }
  return data && data.data !== undefined ? data.data : data
}, err => {
  ElMessage.error(err.response?.data?.message || '网络异常')
  if (err.response?.data?.code === 401) {
    router.push(isAdminRequest(err.config) ? '/admin/login' : '/login')
  }
  return Promise.reject(err)
})
export default request
