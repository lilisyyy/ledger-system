<template>
  <div>
    <el-card shadow="never" style="margin-bottom:14px">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="科目名称" clearable style="width:200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-input-number v-model="query.userId" :min="1" controls-position="right" placeholder="用户ID" style="width:130px" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button></el-form-item>
        <el-form-item><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" size="small" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="所属用户" width="120" />
        <el-table-column prop="name" label="科目名称" min-width="150" />
        <el-table-column prop="typeName" label="类别" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="tagType(row.type)">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额" width="130">
          <template #default="{ row }">¥ {{ Number(row.balance || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.enabled === 1 ? 'success' : 'info'">{{ row.enabled === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:14px;justify-content:flex-end" layout="total, sizes, prev, pager, next"
                     :total="total" v-model:current-page="query.current" v-model:page-size="query.size"
                     :page-sizes="[10, 20, 50]" @current-change="load" @size-change="search" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '../../api'

const query = reactive({ current: 1, size: 10, keyword: '', userId: null })
const list = ref([]), total = ref(0), loading = ref(false)
const tagType = t => ({ ASSET: 'primary', LIABILITY: 'warning', EQUITY: 'info', INCOME: 'success', EXPENSE: 'danger' })[t] || 'info'

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.accounts(query)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}
const search = () => { query.current = 1; load() }
const reset = () => { query.keyword = ''; query.userId = null; search() }
onMounted(load)
</script>
