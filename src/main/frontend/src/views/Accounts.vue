<template>
  <div>
    <el-button type="primary" style="margin-bottom:14px" @click="open()">新增科目</el-button>

    <div v-for="g in groups" :key="g.type" class="group">
      <div class="group-title">
        <span>{{ g.label }}</span>
        <el-tag size="small" type="info" effect="plain">{{ g.items.length }} 个科目</el-tag>
        <span class="group-sum">合计 ¥ {{ groupSum(g.items) }}</span>
      </div>
      <el-row :gutter="14">
        <el-col :span="6" v-for="a in g.items" :key="a.id">
          <el-card class="stat-card account-card" shadow="never">
            <div class="card-head">
              <b>{{ a.name }}</b>
              <el-tag size="small" :type="a.enabled ? tagType(g.type) : 'info'" effect="light">
                {{ a.enabled ? a.typeName : '已停用' }}
              </el-tag>
            </div>
            <div class="balance">¥ {{ a.balance }}</div>
            <div class="card-actions">
              <el-button size="small" @click="open(a)">编辑</el-button>
              <el-button size="small" @click="toggle(a)">{{ a.enabled ? '停用' : '启用' }}</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑科目' : '新增科目'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option v-for="t in types" :key="t.v" :label="t.l" :value="t.v" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前余额">
          <el-input-number v-model="form.balance" :precision="2" controls-position="right" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { accountApi } from '../api'

const list = ref([]), dialog = ref(false)
const types = [
  { v: 'ASSET', l: '资产' },
  { v: 'LIABILITY', l: '负债' },
  { v: 'EQUITY', l: '权益' },
  { v: 'INCOME', l: '收入' },
  { v: 'EXPENSE', l: '支出' }
]
const meta = Object.fromEntries(types.map(t => [t.v, t]))
const form = ref({})

const groups = computed(() => types.map(t => ({
  type: t.v, label: t.l,
  items: list.value.filter(a => a.type === t.v)
})).filter(g => g.items.length > 0))

const groupSum = items => items.reduce((s, a) => s + (Number(a.balance) || 0), 0).toFixed(2)
const tagType = t => ({ ASSET: 'success', LIABILITY: 'warning', EQUITY: 'primary', INCOME: 'success', EXPENSE: 'danger' })[t] || 'info'

const load = async () => { list.value = await accountApi.list() }
const open = a => { form.value = a ? { ...a, balance: Number(a.balance) } : { type: 'ASSET', balance: 0, enabled: true }; dialog.value = true }
const save = async () => {
  try {
    form.value.id ? await accountApi.update(form.value.id, form.value) : await accountApi.create(form.value)
    dialog.value = false; load(); ElMessage.success('保存成功')
  } catch (e) {}
}
const toggle = async a => { await accountApi.toggle(a.id); load() }
onMounted(load)
</script>

<style scoped>
.group { margin-bottom: 22px; }
.group-title {
  display: flex; align-items: center; gap: 8px;
  padding: 0 2px 10px; margin-bottom: 12px;
  border-bottom: 1px solid #EEF2F6;
  font-size: 15px; font-weight: 600; color: #334E63;
}
.group-sum { margin-left: auto; color: #627C91; font-size: 13px; font-weight: normal; }
.account-card { border: none; }
.card-head { display: flex; justify-content: space-between; align-items: center; gap: 6px; }
.balance { font-size: 20px; color: #627C91; margin: 10px 0; }
.card-actions { display: flex; gap: 6px; }
</style>
