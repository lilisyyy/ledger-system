<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2 style="text-align:center;color:#627C91">管理员端</h2>
      <p style="text-align:center;color:#9BCFD8">个人复式记账与消费分析系统</p>
      <div style="margin:0 0 16px;padding:8px 12px;border:1px solid #C6EAE5;border-radius:6px;text-align:center;color:#627C91;font-size:13px">系统管理入口 · 仅限管理员账号登录</div>
      <el-form :model="form" @keyup.enter="doLogin">
        <el-form-item><el-input v-model="form.username" placeholder="管理员账号" size="large" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-button type="primary" size="large" style="width:100%" @click="doLogin">登录管理后台</el-button>
      </el-form>
      <div style="text-align:center;margin-top:14px">
        <router-link to="/login" style="color:#627C91">返回用户端登录</router-link>
      </div>
    </el-card>
  </div>
</template>
<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAdminStore } from '../../stores/admin'

const form = reactive({ username: '', password: '' })
const router = useRouter(), store = useAdminStore()
async function doLogin() {
  try {
    await store.login(form)
    router.push('/admin/overview')
    ElMessage.success('管理员登录成功')
  } catch (e) {}
}
</script>
<style scoped>
.login-wrap { min-height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#F0FBF8,#D7DDF4,#C6EAE5); }
.login-card { width:420px; padding:24px; }
</style>
