<template>
  <el-container style="height:100vh">
    <el-aside width="240px" style="background:#D7DDF4">
      <div style="height:64px;display:flex;flex-direction:column;align-items:center;justify-content:center;color:#627C91">
        <span style="font-size:15px;font-weight:500">系统管理后台</span>
        <span style="font-size:11px;letter-spacing:1px">ADMIN CONSOLE</span>
      </div>
      <el-menu :default-active="route.path" router background-color="#D7DDF4" text-color="#627C91" active-text-color="#334E63">
        <el-menu-item index="/admin/overview">系统概览</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/vouchers">凭证监管</el-menu-item>
        <el-menu-item index="/admin/accounts">科目监管</el-menu-item>
        <el-menu-item index="/admin/logs">操作日志</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#F0FBF8;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid #C6EAE5">
        <span style="color:#627C91">系统管理 / {{ route.meta.title }}</span>
        <div style="display:flex;align-items:center;gap:10px">
          <span style="border:1px solid #627C91;border-radius:4px;padding:1px 6px;color:#627C91;font-size:12px">ADMIN</span>
          <span style="color:#627C91;font-size:13px">{{ store.info?.nickname || '管理员' }}</span>
          <el-button size="small" @click="router.push('/')">返回用户端</el-button>
          <el-button size="small" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main style="background:#F0FBF8">
        <div style="margin-bottom:12px;padding:8px 12px;border-left:3px solid #9BCFD8;color:#627C91;font-size:13px">当前为管理视图，以下操作作用于全站用户数据</div>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '../../stores/admin'
const route = useRoute(), router = useRouter(), store = useAdminStore()
function logout() { store.logout(); router.push('/admin/login') }
</script>
