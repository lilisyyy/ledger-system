<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2 style="text-align:center;color:#627C91">用户注册</h2>
      <el-form :model="form">
        <el-form-item><el-input v-model="form.username" placeholder="用户名（至少3位）" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码（至少6位）" show-password /></el-form-item>
        <el-form-item><el-input v-model="form.nickname" placeholder="昵称（选填）" /></el-form-item>
        <el-button type="primary" style="width:100%" @click="doRegister">注册</el-button>
      </el-form>
      <div style="text-align:center;margin-top:14px"><router-link to="/login" style="color:#627C91">已有账号？返回登录</router-link></div>
    </el-card>
  </div>
</template>
<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
const form = reactive({ username: '', password: '', nickname: '' })
const router = useRouter()
async function doRegister() {
  try { await authApi.register(form); ElMessage.success('注册成功'); router.push('/login') } catch(e) {}
}
</script>
<style scoped>
.login-wrap { min-height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#F0FBF8,#C6EAE5,#D7DDF4); }
.login-card { width:420px; padding:24px; }
</style>
