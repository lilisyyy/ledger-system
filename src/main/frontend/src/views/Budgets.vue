<template>
  <div>
    <el-form :inline="true"><el-form-item label="月份"><el-date-picker v-model="month" type="month" value-format="YYYY-MM" @change="load"/></el-form-item></el-form>
    <el-button type="primary" style="margin-bottom:14px" @click="openDialog">设置预算</el-button>
    <el-alert v-if="overCount>0" :title="`本月有 ${overCount} 项预算已超支，请注意控制支出！`" type="error" show-icon style="margin-bottom:14px"/>
    <el-table :data="list" border>
      <el-table-column prop="categoryName" label="分类"/>
      <el-table-column prop="amount" label="预算金额"/>
      <el-table-column label="已使用">
        <template #default="{row}">
          <span :style="{color: pct(row)>100 ? '#F56C6C' : '#303133', fontWeight: pct(row)>100 ? 'bold' : 'normal'}">¥{{row.used}}</span>
        </template>
      </el-table-column>
      <el-table-column label="进度"><template #default="{row}"><el-progress :percentage="pct(row)" :color="pct(row)>100?'#F56C6C':(pct(row)>=80?'#E6A23C':'#9BCFD8')"/></template></el-table-column>
      <el-table-column label="状态">
        <template #default="{row}">
          <el-tag v-if="pct(row)>100" type="danger" effect="dark">已超支</el-tag>
          <el-tag v-else-if="pct(row)>=80" type="warning">接近上限</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="设置预算" width="420px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="分类"><el-select v-model="form.categoryId"><el-option v-for="c in cats" :key="c.id" :label="c.name" :value="c.id"/></el-select></el-form-item>
        <el-form-item label="月份"><el-input v-model="form.month" placeholder="YYYY-MM"/></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { budgetApi, categoryApi } from '../api'
const month=ref(new Date().toISOString().slice(0,7)),list=ref([]),cats=ref([]),dialog=ref(false),form=ref({})
const load=async()=>{list.value=await budgetApi.list(month.value)}
const pct=r=>r.amount?Math.round(Number(r.used)/Number(r.amount)*100):0
const overCount=computed(()=>list.value.filter(r=>pct(r)>100).length)
const openDialog=()=>{form.value={categoryId:null,month:month.value,amount:null};dialog.value=true}
const save=async()=>{
  if(!form.value.categoryId){ElMessage.warning('请选择分类');return}
  if(form.value.amount===null||form.value.amount===undefined){ElMessage.warning('请输入金额');return}
  if(!form.value.month){form.value.month=month.value}
  await budgetApi.save(form.value)
  dialog.value=false
  ElMessage.success('保存成功')
  await load()
}
onMounted(async()=>{await load();cats.value=await categoryApi.list('EXPENSE')})
</script>
