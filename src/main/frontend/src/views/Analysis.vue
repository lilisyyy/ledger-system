<template>
  <div>
    <el-form :inline="true">
      <el-form-item label="月份">
        <el-select v-model="month" style="width:150px" @change="load">
          <el-option label="全部月份" value="" />
          <el-option v-for="m in monthOptions" :key="m" :label="m" :value="m" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-tag type="info" effect="plain">共 {{ monthOptions.length }} 个月数据</el-tag>
      </el-form-item>
    </el-form>

    <el-row :gutter="16">
      <el-col :span="8"><el-card class="stat-card"><div>总收入</div><b style="font-size:22px">¥ {{ov.income||0}}</b></el-card></el-col>
      <el-col :span="8"><el-card class="stat-card"><div>总支出</div><b style="font-size:22px">¥ {{ov.expense||0}}</b></el-card></el-col>
      <el-col :span="8"><el-card class="stat-card"><div>结余</div><b style="font-size:22px">¥ {{ov.balance||0}}</b></el-card></el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><div class="card-title">支出结构饼图</div></template>
          <Chart :option="pieOption" height="400px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><div class="card-title">收支趋势折线图</div></template>
          <Chart :option="trendOption" height="400px" />
        </el-card>
      </el-col>
      <el-col :span="24" style="margin-top:16px">
        <el-card shadow="never">
          <template #header><div class="card-title">分类对比柱状图（按月份）</div></template>
          <Chart :option="barOption" height="380px" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top:16px">
      <template #header><div class="card-title">资产负债概览</div></template>
      <span>总资产 <b>¥{{as.asset||0}}</b> ｜ 总负债 <b>¥{{as.liability||0}}</b> ｜ 净资产 <b>¥{{as.equity||0}}</b></span>
    </el-card>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import Chart from '../components/Chart.vue'
import { analysisApi } from '../api'

const month = ref('')
const ov = ref({}), as = ref({}), pie = ref([]), trend = ref([]), compare = ref([]), allCompare = ref([])
const monthOptions = computed(() => [...new Set(allCompare.value.map(c => c.month))].sort())
// 结束日期取所选月份的最后一天，避免 11 月/2 月出现 2026-11-31 这类非法日期
const params = () => {
  if (!month.value) return { start: undefined, end: undefined }
  const [y, m] = month.value.split('-').map(Number)
  const lastDay = new Date(y, m, 0).getDate()
  return { start: month.value + '-01', end: month.value + '-' + String(lastDay).padStart(2, '0') }
}

const pieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}<br/>¥{c} ({d}%)' },
  legend: { bottom: 0, type: 'scroll', icon: 'circle', itemWidth: 10, itemHeight: 10,
            itemGap: 12, textStyle: { fontSize: 11, color: '#627C91' } },
  series: [{
    type: 'pie', radius: ['38%', '55%'], center: ['50%', '40%'], minAngle: 6,
    avoidLabelOverlap: true,
    label: { show: true, position: 'outside', formatter: '{b}', color: '#627C91',
             fontSize: 11, lineHeight: 15, alignTo: 'edge', edgeDistance: 12 },
    labelLine: { show: true, length: 8, length2: 12, lineStyle: { color: '#A8BCC6' } },
    labelLayout: { moveOverlap: 'shiftY', hideOverlap: true },
    data: pie.value
  }]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['收入', '支出'], bottom: 0 },
  grid: { left: 45, right: 20, top: 20, bottom: 50 },
  xAxis: { type: 'category', data: trend.value.map(t => t.month) },
  yAxis: { type: 'value' },
  series: [
    { name: '收入', type: 'line', smooth: true, data: trend.value.map(t => t.income) },
    { name: '支出', type: 'line', smooth: true, data: trend.value.map(t => t.expense) }
  ]
}))

// 按月份分组：x 轴为月份，每个支出分类一条柱子
const barOption = computed(() => {
  const months = [...new Set(compare.value.map(c => c.month))].sort()
  const cats = [...new Set(compare.value.map(c => c.category))]
  const series = cats.map(cat => ({
    name: cat,
    type: 'bar',
    emphasis: { focus: 'series' },
    data: months.map(m => {
      const hit = compare.value.find(c => c.category === cat && c.month === m)
      return hit ? Number(hit.amount) : 0
    })
  }))
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: cats, bottom: 0 },
    grid: { left: 50, right: 20, top: 20, bottom: 55 },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series
  }
})

const load = async () => {
  const p = params()
  ov.value = await analysisApi.overview(p)
  as.value = await analysisApi.assets(p)
  pie.value = (await analysisApi.pie(p)).data || []
  trend.value = (await analysisApi.trend(p)).data || []
  compare.value = (await analysisApi.compare(p)).data || []
  if (!allCompare.value.length) allCompare.value = compare.value
}
onMounted(load)
</script>

<style scoped>
.card-title { font-size: 15px; font-weight: 600; color: #334E63; }
</style>
