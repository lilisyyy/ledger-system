<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <el-card class="stat-card"><div style="font-size:14px;color:#627C91">{{c.label}}</div>
          <div style="font-size:24px;font-weight:bold;color:#627C91;margin-top:8px">¥ {{c.value}}</div></el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12"><el-card header="支出结构饼图"><Chart :option="pieOption" height="400px" /></el-card></el-col>
      <el-col :span="12"><el-card header="收支趋势"><Chart :option="trendOption" height="400px" /></el-card></el-col>
    </el-row>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import Chart from '../components/Chart.vue'
import { analysisApi } from '../api'
const overview = ref({income:0,expense:0,balance:0}), pie = ref([]), trend = ref([])
const cards = computed(() => [
  {label:'总收入',value:overview.value.income??0},
  {label:'总支出',value:overview.value.expense??0},
  {label:'结余',value:overview.value.balance??0},
  {label:'净资产',value:(Number(assets.value.asset)||0) - (Number(assets.value.liability)||0)}
])
const assets = ref({})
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
  tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
  legend: { data: ['收入', '支出'], top: 0 },
  grid: { left: 64, right: 28, top: 76, bottom: 64, containLabel: true },
  xAxis: {
    type: 'category',
    data: trend.value.map(t => t.month),
    boundaryGap: false,
    axisLabel: { interval: 0, hideOverlap: true, fontSize: 10 }
  },
  yAxis: {
    type: 'value', name: '金额(元)', nameLocation: 'end', nameGap: 14,
    nameTextStyle: { color: '#627C91', fontSize: 11, padding: [0, 0, 0, 4] },
    axisLabel: { color: '#627C91', fontSize: 11 }
  },
  series: [
    {
      name: '收入', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8,
      label: { show: true, position: 'top', distance: 10, fontSize: 10, formatter: '{c}' },
      labelLayout: { moveOverlap: 'shiftY', hideOverlap: true },
      emphasis: { focus: 'series' },
      lineStyle: { width: 2 },
      data: trend.value.map(t => Number(t.income))
    },
    {
      name: '支出', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8,
      label: { show: true, position: 'bottom', distance: 10, fontSize: 10, formatter: '{c}' },
      labelLayout: { moveOverlap: 'shiftY', hideOverlap: true },
      emphasis: { focus: 'series' },
      lineStyle: { width: 2 },
      data: trend.value.map(t => Number(t.expense))
    }
  ]
}))
onMounted(async () => {
  overview.value = await analysisApi.overview({})
  pie.value = (await analysisApi.pie({})).data || []
  trend.value = (await analysisApi.trend({})).data || []
  assets.value = await analysisApi.assets({})
})
</script>
