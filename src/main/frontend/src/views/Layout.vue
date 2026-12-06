<template>
  <el-container style="height:100vh">
    <el-aside width="220px" style="background:#C6EAE5">
      <div style="height:60px;display:flex;align-items:center;justify-content:center;font-weight:bold;color:#627C91">复式记账系统</div>
      <el-menu :default-active="route.path" router background-color="#C6EAE5" text-color="#627C91" active-text-color="#334E63">
        <el-menu-item index="/dashboard">收支概览</el-menu-item>
        <el-menu-item index="/accounts">账户科目</el-menu-item>
        <el-menu-item index="/vouchers">记账凭证</el-menu-item>
        <el-menu-item index="/bills">账单流水</el-menu-item>
        <el-menu-item index="/categories">分类与标签</el-menu-item>
        <el-menu-item index="/analysis">消费分析</el-menu-item>
        <el-menu-item index="/budgets">预算管理</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#F0FBF8;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid #C6EAE5">
        <span style="color:#627C91">{{ route.meta.title }}</span>
        <el-button @click="logout" size="small">退出登录</el-button>
      </el-header>
      <el-main style="background:#F0FBF8"><router-view /></el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
const route = useRoute(), router = useRouter(), store = useUserStore()
function logout() { store.logout(); router.push('/login') }
</script>
