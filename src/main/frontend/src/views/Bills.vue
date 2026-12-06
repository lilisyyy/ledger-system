<template>
  <div>
    <el-form :inline="true" :model="q">
      <el-form-item label="开始"><el-date-picker v-model="q.start" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="结束"><el-date-picker v-model="q.end" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="类型"><el-select v-model="q.type" clearable style="width:120px"><el-option label="收入" value="收入"/><el-option label="支出" value="支出"/></el-select></el-form-item>
      <el-form-item label="关键词"><el-input v-model="q.keyword" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="exportExcel">导出Excel</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border>
      <el-table-column prop="voucherDate" label="日期" width="120"/>
      <el-table-column prop="type" label="收支" width="90"/>
      <el-table-column prop="categoryName" label="分类"/>
      <el-table-column prop="accountName" label="账户"/>
      <el-table-column prop="amount" label="金额" width="120"/>
      <el-table-column prop="remark" label="备注"/>
    </el-table>
    <el-pagination style="margin-top:14px" layout="total,prev,pager,next" :total="total" v-model:current-page="q.current" :page-size="q.size" @current-change="load" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { billApi } from '../api'
const q = ref({current:1,size:10,start:'',end:'',type:'',keyword:''}), rows=ref([]), total=ref(0)
const load = async () => { const r = await billApi.page(q.value); rows.value=r.records; total.value=r.total }
const exportExcel = async () => {
  try {
    const res = await billApi.exportRaw({ start: q.value.start || undefined, end: q.value.end || undefined })
    // res 是完整响应，data 已是真正的 xlsx 二进制
    const blob = res.data instanceof Blob
      ? res.data
      : new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '账单流水.xlsx'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    setTimeout(() => URL.revokeObjectURL(url), 1000)
    ElMessage.success('导出成功')
  } catch (e) {
    // 请求拦截器已经弹出错误提示
  }
}
onMounted(load)
</script>
