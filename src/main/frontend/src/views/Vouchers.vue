<template>
  <div>
    <el-button type="primary" style="margin-bottom:14px" @click="open()">新增凭证</el-button>
    <el-table :data="rows" border>
      <el-table-column prop="voucherDate" label="日期" width="120" />
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="totalDebit" label="借方合计" width="120" />
      <el-table-column prop="totalCredit" label="贷方合计" width="120" />
      <el-table-column label="操作" width="160">
        <template #default="{row}"><el-button size="small" @click="open(row)">查看</el-button><el-button size="small" type="danger" @click="del(row)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" :title="form.id?'凭证详情':'新增凭证'" width="860px">
      <el-form :model="form" label-width="70px">
        <el-form-item label="日期"><el-date-picker v-model="form.voucherDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <el-table :data="form.entries" border size="small">
        <el-table-column label="科目" width="220"><template #default="{row}"><el-select v-model="row.accountId" filterable><el-option v-for="a in accounts" :key="a.id" :label="a.name" :value="a.id" /></el-select></template></el-table-column>
        <el-table-column label="方向" width="120"><template #default="{row}"><el-select v-model="row.direction"><el-option label="借" value="DEBIT" /><el-option label="贷" value="CREDIT" /></el-select></template></el-table-column>
        <el-table-column label="金额" width="160"><template #default="{row}"><el-input-number v-model="row.amount" :min="0.01" :precision="2" :controls="false" /></template></el-table-column>
        <el-table-column label="摘要"><template #default="{row}"><el-input v-model="row.summary" /></template></el-table-column>
        <el-table-column width="80"><template #default="{row}"><el-button size="small" @click="removeEntry(row)">删</el-button></template></el-table-column>
      </el-table>
      <div style="margin-top:10px">
        <el-button size="small" @click="addEntry">添加分录</el-button>
        <span style="margin-left:20px">借方合计：<b>{{debit}}</b></span>
        <span style="margin-left:20px">贷方合计：<b>{{credit}}</b></span>
        <span :style="{marginLeft:'20px',color:balanced?'#627C91':'red'}">{{balanced?'借贷平衡':'借贷不平衡'}}</span>
      </div>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" :disabled="!balanced" @click="save">保存凭证</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { voucherApi, accountApi } from '../api'
const rows = ref([]), accounts = ref([]), dialog = ref(false), form = ref({entries:[]})
const debit = computed(() => form.value.entries.filter(e=>e.direction==='DEBIT').reduce((s,e)=>s+Number(e.amount||0),0).toFixed(2))
const credit = computed(() => form.value.entries.filter(e=>e.direction==='CREDIT').reduce((s,e)=>s+Number(e.amount||0),0).toFixed(2))
const balanced = computed(() => form.value.entries.length>=2 && debit.value===credit.value && Number(debit.value)>0)
const load = async () => { rows.value = (await voucherApi.page({current:1,size:50})).records }
const open = async v => {
  form.value = v && v.id ? JSON.parse(JSON.stringify(v)) : {voucherDate:new Date().toISOString().slice(0,10),entries:[{direction:'DEBIT'},{direction:'CREDIT'}]}
  dialog.value = true
}
const addEntry = () => form.value.entries.push({direction:'DEBIT'})
const removeEntry = row => { form.value.entries = form.value.entries.filter(e=>e!==row) }
const save = async () => {
  try { form.value.id ? await voucherApi.update(form.value.id, form.value) : await voucherApi.create(form.value); dialog.value=false; load(); ElMessage.success('保存成功') } catch(e){}
}
const del = async v => { await voucherApi.remove(v.id); load(); ElMessage.success('已删除') }
onMounted(async () => { await load(); accounts.value = await accountApi.list() })
</script>
