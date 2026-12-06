<template>
  <div>
    <el-card class="profile-header" shadow="never">
      <div class="header-content">
        <el-avatar :size="86" :src="profile.avatar || undefined" class="avatar">
          {{ initial }}
        </el-avatar>
        <div class="header-text">
          <div class="name">{{ profile.nickname || profile.username || '未命名用户' }}</div>
          <div class="sub">@{{ profile.username || 'unknown' }} · ID {{ profile.id || '-' }}</div>
          <div class="tags">
            <el-tag size="small" type="success">已登录</el-tag>
            <el-tag size="small" type="info">个人中心</el-tag>
          </div>
        </div>
        <div class="avatar-edit">
          <el-input v-model="avatarUrl" size="small" placeholder="头像图片 URL（选填）" />
          <el-button size="small" type="primary" style="margin-top:8px;width:100%" :loading="savingAvatar" @click="saveAvatar">更换头像</el-button>
          <div class="hint">支持图片链接，重启后端后可永久保存</div>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card class="profile-card" shadow="never">
          <template #header>
            <div class="card-title">个人资料</div>
          </template>
          <el-form :model="profile" label-width="90px">
            <el-form-item label="用户 ID">
              <el-input :model-value="profile.id" disabled />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input :model-value="profile.username || ''" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profile.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profile.email" placeholder="请输入邮箱（选填）" />
            </el-form-item>
          </el-form>
          <div class="card-footer">
            <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="profile-card" shadow="never">
          <template #header>
            <div class="card-title">修改密码</div>
          </template>
          <el-form :model="pwd" label-width="90px">
            <el-form-item label="原密码">
              <el-input v-model="pwd.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwd.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
          </el-form>
          <div class="card-footer">
            <el-button type="primary" :loading="changing" @click="changePassword">修改密码</el-button>
            <span class="pwd-tip">修改成功后需要使用新密码重新登录</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '../api'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const profile = reactive({ id: '', username: '', nickname: '', email: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const avatarUrl = ref('')
const saving = ref(false)
const changing = ref(false)
const savingAvatar = ref(false)

const initial = computed(() => {
  const text = profile.nickname || profile.username || '用'
  return text.slice(0, 1).toUpperCase()
})

async function load() {
  try {
    Object.assign(profile, await userApi.profile())
    avatarUrl.value = profile.avatar || ''
  } catch (e) {
    // 请求拦截器已经弹出错误提示
  }
}

async function saveProfile() {
  if (!profile.nickname) {
    ElMessage.warning('昵称不能为空')
    return
  }
  saving.value = true
  try {
    await userApi.update({ nickname: profile.nickname, email: profile.email })
    store.info = { ...(store.info || {}), nickname: profile.nickname, email: profile.email }
    ElMessage.success('资料已更新')
  } catch (e) {
    // 请求拦截器已经弹出错误提示
  } finally {
    saving.value = false
  }
}

async function saveAvatar() {
  if (!avatarUrl.value) {
    ElMessage.warning('请输入头像图片 URL')
    return
  }
  savingAvatar.value = true
  try {
    await userApi.avatar(avatarUrl.value)
    ElMessage.success('头像已更新')
  } catch (e) {
    ElMessage.warning('头像已在本地预览，重启后端后可永久保存')
  } finally {
    profile.avatar = avatarUrl.value
    store.info = { ...(store.info || {}), avatar: avatarUrl.value }
    savingAvatar.value = false
  }
}

async function changePassword() {
  if (!pwd.oldPassword || !pwd.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  if (pwd.newPassword.length < 6) {
    ElMessage.warning('新密码至少需要 6 位')
    return
  }
  if (pwd.newPassword !== pwd.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  changing.value = true
  try {
    await userApi.password({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    pwd.oldPassword = ''
    pwd.newPassword = ''
    pwd.confirmPassword = ''
    ElMessage.success('密码修改成功，请使用新密码重新登录')
  } catch (e) {
    // 请求拦截器已经弹出错误提示
  } finally {
    changing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.profile-header {
  margin-bottom: 16px;
  border: none;
  background: linear-gradient(135deg, #F0FBF8, #D7DDF4);
}
.header-content {
  display: flex;
  align-items: center;
  gap: 18px;
}
.avatar {
  border: 3px solid #FFFFFF;
  box-shadow: 0 2px 12px rgba(98, 124, 145, 0.25);
  background: #9BCFD8;
  color: #334E63;
  font-size: 32px;
}
.name {
  font-size: 22px;
  font-weight: bold;
  color: #334E63;
}
.sub {
  margin-top: 6px;
  color: #627C91;
  font-size: 13px;
}
.tags {
  margin-top: 10px;
}
.avatar-edit {
  margin-left: auto;
  width: 300px;
}
.hint {
  margin-top: 6px;
  color: #9B9B9B;
  font-size: 12px;
}
.profile-card {
  border: none;
  min-height: 360px;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #334E63;
}
.card-footer {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid #EEF2F6;
  display: flex;
  align-items: center;
  gap: 12px;
}
.pwd-tip {
  color: #9B9B9B;
  font-size: 12px;
}
</style>
