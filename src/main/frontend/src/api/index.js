import request from '../utils/request'
export const authApi = {
  login: data => request.post('/auth/login', data),
  register: data => request.post('/auth/register', data)
}
export const userApi = {
  profile: () => request.get('/user/profile'),
  update: data => request.put('/user/profile', data),
  password: data => request.put('/user/password', data),
  avatar: url => request.put('/user/avatar', { url })
}
export const accountApi = {
  list: () => request.get('/accounts'),
  create: data => request.post('/accounts', data),
  update: (id, data) => request.put('/accounts/' + id, data),
  toggle: id => request.post('/accounts/' + id + '/toggle')
}
export const voucherApi = {
  page: params => request.get('/vouchers', { params }),
  detail: id => request.get('/vouchers/' + id),
  create: data => request.post('/vouchers', data),
  update: (id, data) => request.put('/vouchers/' + id, data),
  remove: id => request.delete('/vouchers/' + id)
}
export const categoryApi = {
  list: type => request.get('/categories', { params: { type } }),
  create: data => request.post('/categories', data),
  update: (id, data) => request.put('/categories/' + id, data),
  remove: id => request.delete('/categories/' + id)
}
export const tagApi = {
  list: () => request.get('/tags'),
  create: data => request.post('/tags', data),
  remove: id => request.delete('/tags/' + id)
}
export const billApi = {
  page: params => request.get('/bills', { params }),
  export: params => request.get('/bills/export', { params, responseType: 'blob' }),
  exportRaw: params => request.get('/bills/export', { params, responseType: 'blob', returnFullResponse: true })
}
export const analysisApi = {
  overview: params => request.get('/analysis/overview', { params }),
  pie: params => request.get('/analysis/expense-pie', { params }),
  trend: params => request.get('/analysis/trend', { params }),
  compare: params => request.get('/analysis/category-compare', { params }),
  assets: params => request.get('/analysis/assets', { params })
}
export const budgetApi = {
  list: month => request.get('/budgets', { params: { month } }),
  save: data => request.post('/budgets', data),
  remove: id => request.delete('/budgets/' + id)
}

// 管理员端接口（使用独立的 admin_token，见 utils/request.js）
export const adminApi = {
  login: data => request.post('/admin/auth/login', data),
  overview: () => request.get('/admin/overview'),
  users: params => request.get('/admin/users', { params }),
  userDetail: id => request.get('/admin/users/' + id),
  setEnabled: (id, enabled) => request.put('/admin/users/' + id + '/enabled', null, { params: { enabled } }),
  resetPassword: (id, password) => request.put('/admin/users/' + id + '/password', { password }),
  removeUser: id => request.delete('/admin/users/' + id),
  vouchers: params => request.get('/admin/vouchers', { params }),
  accounts: params => request.get('/admin/accounts', { params }),
  logs: params => request.get('/admin/logs', { params })
}
