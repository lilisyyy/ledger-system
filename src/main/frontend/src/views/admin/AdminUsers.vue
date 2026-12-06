<template>
  <div>
    <el-card shadow="never" style="margin-bottom:14px">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable style="width:200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.role" placeholder="角色" clearable style="width:130px">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.enabled" placeholder="状态" clearable style="width:130px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button></el-form-item>
        <el-form-item><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" size="small" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="nickname" label="昵称" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.role === 'ADMIN' ? 'warning' : 'info'">{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.enabled === 1 ? 'success' : 'danger'">{{ row.enabled === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="accountCount" label="科目" width="80" />
        <el-table-column prop="voucherCount" label="凭证" width="80" />
        <el-table-column prop="expenseTotal" label="累计支出" width="120">
          <template #default="{ row }">¥ {{ Number(row.expenseTotal || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">详情</el-button>
            <el-button link :type="row.enabled === 1 ? 'warning' : 'success'" size="small" @click="toggle(row)">
              {{ row.enabled === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button link type="primary" size="small" @click="openPwd(row)">重置密码</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:14px;justify-content:flex-end" layout="total, sizes, prev, pager, next"
                     :total="total" v-model:current-page="query.current" v-model:page-size="query.size"
                     :page-sizes="[10, 20, 50]" @current-change="load" @size-change="search" />
    </el-card>

    <el-dialog v-model="detailVisible" title="用户账簿详情" width="720px">
      <template v-if="detail">
        <el-descriptions :column="2" border size="small" style="margin-bottom:14px">
          <el-descriptions-item label="用户名">{{ detail.user.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detail.user.nickname }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detail.user.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ detail.user.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <el-row :gutter="10">
          <el-col :span="4" v-for="k in assetKeys" :key="k.key">
            <el-card shadow="never" class="mini"><div>{{ k.label }}</div><b>¥ {{ Number(detail[k.key] || 0).toFixed(2) }}</b></el-card>
          </el-col>
        </el-row>
        <div style="margin:14px 0 6px;font-weight:600;color:#334E63">最近凭证</div>
        <el-table :data="detail.recentVouchers" size="small" border>
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="remark" label="备注" />
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{ row }">¥ {{ Number(row.amount || 0).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="entryCount" label="分录数" width="80" />
        </el-table>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdVisible" title="重置用户密码" width="420px">
      <el-form label-width="90px">
        <el-form-item :label="'用户：' + (pwdForm.username || '')">
          <el-input v-model="pwdForm.password" type="password" placeholder="新密码（至少 6 位）" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible=false">取消</el-button>
        <el-button type="primary" @click="savePwd">确定重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'

const query = reactive({ current: 1, size: 10, keyword: '', role: '', enabled: null })
const list = ref([]), total = ref(0), loading = ref(false)
const detail = ref(null), detailVisible = ref(false)
const pwdVisible = ref(false), pwdForm = reactive({ id: null, username: '', password: '' })
const assetKeys = [
  { key: 'asset', label: '资产' }, { key: 'liability', label: '负债' }, { key: 'equity', label: '权益' },
  { key: 'income', label: '收入' }, { key: 'expense', label: '支出' }
]

const load = async () => {
  loading.value = true
  try {
    const res = await adminApi.users(query)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}
const search = () => { query.current = 1; load() }
const reset = () => { query.keyword = ''; query.role = ''; query.enabled = null; search() }

const openDetail = async row => {
  try { detail.value = await adminApi.userDetail(row.id); detailVisible.value = true } catch (e) {}
}
const toggle = async row => {
  try {
    await adminApi.setEnabled(row.id, row.enabled === 1 ? 0 : 1)
    ElMessage.success('状态已更新'); load()
  } catch (e) {}
}
const openPwd = row => { pwdForm.id = row.id; pwdForm.username = row.username; pwdForm.password = ''; pwdVisible.value = true }
const savePwd = async () => {
  try {
    await adminApi.resetPassword(pwdForm.id, pwdForm.password)
    pwdVisible.value = false; ElMessage.success('密码已重置')
  } catch (e) {}
}
const remove = async row => {
  try {
    await ElMessageBox.confirm(`确认删除用户「${row.username}」及其全部账务数据？此操作不可恢复。`, '危险操作', { type: 'warning' })
    await adminApi.removeUser(row.id); ElMessage.success('已删除'); load()
  } catch (e) {}
}
onMounted(load)
</script>
<style scoped>
.mini { text-align:center; font-size:12px; color:#9BCFD8; border:none; }
.mini b { display:block; margin-top:6px; font-size:15px; color:#627C91; }
</style>
