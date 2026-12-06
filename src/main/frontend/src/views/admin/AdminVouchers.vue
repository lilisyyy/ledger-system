<template>
  <div>
    <el-card shadow="never" style="margin-bottom:14px">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="凭证备注" clearable style="width:180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-input-number v-model="query.userId" :min="1" controls-position="right" placeholder="用户ID" style="width:130px" />
        </el-form-item>
        <el-form-item>
          <el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" range-separator="至"
                          start-placeholder="开始日期" end-placeholder="结束日期" style="width:260px" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button></el-form-item>
        <el-form-item><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" size="small" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="所属用户" width="120" />
        <el-table-column prop="date" label="凭证日期" width="120" />
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column prop="amount" label="借贷合计" width="120">
          <template #default="{ row }">¥ {{ Number(row.amount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="entryCount" label="分录数" width="80" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="open(row)">查看分录</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:14px;justify-content:flex-end" layout="total, sizes, prev, pager, next"
                     :total="total" v-model:current-page="query.current" v-model:page-size="query.size"
                     :page-sizes="[10, 20, 50]" @current-change="load" @size-change="search" />
    </el-card>

    <el-dialog v-model="visible" title="凭证分录明细（只读）" width="620px">
      <el-descriptions :column="3" border size="small" style="margin-bottom:14px">
        <el-descriptions-item label="凭证ID">{{ current.id }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ current.date }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ current.username }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ current.remark }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="current.entries || []" size="small" border>
        <el-table-column prop="accountName" label="科目" />
        <el-table-column prop="direction" label="方向" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.direction === 'DEBIT' ? 'primary' : 'success'">
              {{ row.direction === 'DEBIT' ? '借' : '贷' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">¥ {{ Number(row.amount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="summary" label="摘要" />
      </el-table>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '../../api'

const query = reactive({ current: 1, size: 10, keyword: '', userId: null, start: null, end: null })
const range = ref(null)
const list = ref([]), total = ref(0), loading = ref(false)
const visible = ref(false), current = ref({})

const load = async () => {
  loading.value = true
  try {
    query.start = range.value?.[0] || null
    query.end = range.value?.[1] || null
    const res = await adminApi.vouchers(query)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}
const search = () => { query.current = 1; load() }
const reset = () => { query.keyword = ''; query.userId = null; range.value = null; search() }
const open = row => { current.value = row; visible.value = true }
onMounted(load)
</script>
