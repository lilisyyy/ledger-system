import { createRouter, createWebHistory } from 'vue-router'
const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  {
    path: '/', component: () => import('../views/Layout.vue'), redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '收支概览' } },
      { path: 'accounts', component: () => import('../views/Accounts.vue'), meta: { title: '账户科目' } },
      { path: 'vouchers', component: () => import('../views/Vouchers.vue'), meta: { title: '记账凭证' } },
      { path: 'bills', component: () => import('../views/Bills.vue'), meta: { title: '账单流水' } },
      { path: 'categories', component: () => import('../views/Categories.vue'), meta: { title: '分类与标签' } },
      { path: 'analysis', component: () => import('../views/Analysis.vue'), meta: { title: '消费分析' } },
      { path: 'budgets', component: () => import('../views/Budgets.vue'), meta: { title: '预算管理' } },
      { path: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/admin/login', component: () => import('../views/admin/AdminLogin.vue') },
  {
    path: '/admin', component: () => import('../views/admin/AdminLayout.vue'), redirect: '/admin/overview',
    children: [
      { path: 'overview', component: () => import('../views/admin/AdminOverview.vue'), meta: { title: '系统概览' } },
      { path: 'users', component: () => import('../views/admin/AdminUsers.vue'), meta: { title: '用户管理' } },
      { path: 'vouchers', component: () => import('../views/admin/AdminVouchers.vue'), meta: { title: '凭证监管' } },
      { path: 'accounts', component: () => import('../views/admin/AdminAccounts.vue'), meta: { title: '科目监管' } },
      { path: 'logs', component: () => import('../views/admin/AdminLogs.vue'), meta: { title: '操作日志' } }
    ]
  }
]
const router = createRouter({ history: createWebHistory(), routes })
router.beforeEach((to, from, next) => {
  // 管理员端独立令牌与独立路由守卫
  if (to.path.startsWith('/admin')) {
    if (to.path === '/admin/login') return next()
    if (!localStorage.getItem('admin_token')) return next('/admin/login')
    return next()
  }
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && to.path !== '/register' && !token) return next('/login')
  next()
})
export default router
