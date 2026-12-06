<template>
  <div>
    <el-row :gutter="14">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <el-card class="stat-card" shadow="never">
          <div class="card-label">{{ c.label }}</div>
          <div class="card-value">{{ c.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="14" style="margin-top:14px">
      <el-col :span="16">
        <el-card class="panel-card" shadow="never">
          <template #header><span>用户月度收支趋势</span></template>
          <Chart :option="chartOption" height="300px" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="panel-card" shadow="never">
          <template #header><span>系统概况</span></template>
          <div class="kv"><span>累计凭证</span><b>{{ data.voucherCount || 0 }}</b></div>
          <div class="kv"><span>借贷分录</span><b>{{ data.entryCount || 0 }}</b></div>
          <div class="kv"><span>账户科目</span><b>{{ data.accountCount || 0 }}</b></div>
          <div class="kv"><span>收支分类</span><b>{{ data.categoryCount || 0 }}</b></div>
          <div class="kv"><span>自定义标签</span><b>{{ data.tagCount || 0 }}</b></div>
          <div class="kv"><span>预算记录</span><b>{{ data.budgetCount || 0 }}</b></div>
          <div class="kv"><span>管理员</span><b>{{ data.adminCount || 0 }}</b></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top:14px">
      <template #header><span>最近注册用户</span></template>
      <el-table :data="data.latestUsers || []" size="small" stripe>
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.role === 'ADMIN' ? 'warning' : 'info'">{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="accountCount" label="科目数" width="90" />
        <el-table-column prop="voucherCount" label="凭证数" width="90" />
        <el-table-column prop="createdAt" label="注册时间" width="170" />
      </el-table>
    </el-card>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '../../api'
import Chart from '../../components/Chart.vue'

const data = ref({})
const fmt = v => '¥ ' + Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
const cards = computed(() => [
  { label: '注册用户', value: data.value.userCount || 0 },
  { label: '活跃用户', value: data.value.activeUserCount || 0 },
  { label: '用户收入合计', value: fmt(data.value.income) },
  { label: '用户支出合计', value: fmt(data.value.expense) }
])
const chartOption = computed(() => {
  const trend = data.value.trend || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['用户收入', '用户支出'], bottom: 0 },
    grid: { left: 50, right: 20, top: 30, bottom: 45 },
    xAxis: { type: 'category', data: trend.map(t => t.month) },
    yAxis: { type: 'value' },
    series: [
      { name: '用户收入', type: 'bar', data: trend.map(t => Number(t.income)) },
      { name: '用户支出', type: 'bar', data: trend.map(t => Number(t.expense)) }
    ]
  }
})
onMounted(async () => { data.value = await adminApi.overview() })
</script>
<style scoped>
.card-label { font-size: 13px; color: #9BCFD8; }
.card-value { font-size: 24px; font-weight: 600; color: #627C91; margin-top: 8px; }
.panel-card { height: 100%; }
.kv { display:flex; justify-content:space-between; padding:8px 2px; border-bottom:1px solid #EEF2F6; font-size:13px; color:#627C91; }
.kv:last-child { border-bottom:none; }
</style>
