<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="12"><el-card header="支出分类">
        <el-tag v-for="c in expenses" :key="c.id" closable style="margin:4px" @close="del(c)">{{c.name}}</el-tag>
        <el-input v-model="newExpense" size="small" style="width:140px" placeholder="新增支出分类" @keyup.enter="add('EXPENSE',newExpense)"/>
      </el-card></el-col>
      <el-col :span="12"><el-card header="收入分类">
        <el-tag v-for="c in incomes" :key="c.id" closable type="success" style="margin:4px" @close="del(c)">{{c.name}}</el-tag>
        <el-input v-model="newIncome" size="small" style="width:140px" placeholder="新增收入分类" @keyup.enter="add('INCOME',newIncome)"/>
      </el-card></el-col>
    </el-row>
    <el-card header="标签" style="margin-top:16px">
      <el-tag v-for="t in tags" :key="t.id" closable style="margin:4px" @close="delTag(t)">{{t.name}}</el-tag>
      <el-input v-model="newTag" size="small" style="width:140px" placeholder="新增标签" @keyup.enter="addTag"/>
    </el-card>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { categoryApi, tagApi } from '../api'
const cats=ref([]),tags=ref([]),newExpense=ref(''),newIncome=ref(''),newTag=ref('')
const expenses=computed(()=>cats.value.filter(c=>c.type==='EXPENSE'))
const incomes=computed(()=>cats.value.filter(c=>c.type==='INCOME'))
const load=async()=>{cats.value=await categoryApi.list();tags.value=await tagApi.list()}
const add=async(type,name)=>{if(!name)return;await categoryApi.create({name,type,enabled:true});name='';load()}
const del=async c=>{await categoryApi.remove(c.id);load()}
const addTag=async()=>{if(!newTag.value)return;await tagApi.create({name:newTag.value});newTag.value='';load()}
const delTag=async t=>{await tagApi.remove(t.id);load()}
onMounted(load)
</script>
