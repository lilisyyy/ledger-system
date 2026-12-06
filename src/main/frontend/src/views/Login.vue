<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2 style="text-align:center;color:#627C91">个人复式记账与消费分析系统</h2>
      <p style="text-align:center;color:#9BCFD8">欢迎登录</p>
      <el-form :model="form" @keyup.enter="doLogin">
        <el-form-item><el-input v-model="form.username" placeholder="用户名" size="large" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-button type="primary" size="large" style="width:100%" @click="doLogin">登录</el-button>
      </el-form>
      <div style="text-align:center;margin-top:14px">
        <router-link to="/register" style="color:#627C91">没有账号？立即注册</router-link>
      </div>
    </el-card>
  </div>
</template>
<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { useAdminStore } from '../stores/admin'
const form = reactive({ username: '', password: '' })
const router = useRouter(), store = useUserStore(), adminStore = useAdminStore()
async function doLogin() {
  try {
    await store.login(form)
    if (store.info?.role === 'ADMIN') {
      adminStore.token = store.token
      adminStore.info = store.info
      localStorage.setItem('admin_token', store.token)
      localStorage.setItem('admin_info', JSON.stringify(store.info))
      store.token = ''; store.info = null
      localStorage.removeItem('token')
      router.push('/admin/overview')
      ElMessage.success('管理员登录成功，已进入管理后台')
    } else {
      router.push('/')
      ElMessage.success('登录成功')
    }
  } catch (e) {}
}
</script>
<style scoped>
.login-wrap { min-height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#F0FBF8,#C6EAE5,#D7DDF4); }
.login-card { width:420px; padding:24px; }
</style>
