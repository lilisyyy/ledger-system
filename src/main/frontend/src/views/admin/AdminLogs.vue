<template>
  <div>
    <el-card shadow="never" style="margin-bottom:14px">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="操作 / 对象 / 管理员" clearable style="width:240px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button></el-form-item>
        <el-form-item><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" size="small" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="adminName" label="管理员" width="130" />
        <el-table-column prop="operation" label="操作" width="130">
          <template #default="{ row }">
            <el-tag size="small" :type="row.operation.includes('删除') || row.operation.includes('停用') ? 'danger' : 'info'">{{ row.operation }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="target" label="操作对象" min-width="150" />
        <el-table-column prop="detail" label="说明" min-width="180" />
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column prop="createdAt" label="时间" width="170" />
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

const query = reactive({ current: 1, size: 10, keyword: '' })
const list = ref([]), total = ref(0), loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.logs(query)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}
const search = () => { query.current = 1; load() }
const reset = () => { query.keyword = ''; search() }
onMounted(load)
</script>
