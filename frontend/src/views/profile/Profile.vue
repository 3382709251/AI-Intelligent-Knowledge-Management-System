<template>
  <div class="profile-page">
    <h2>个人信息</h2>
    <el-card style="max-width: 600px">
      <el-form
        v-if="userStore.user"
        :model="form"
        label-width="100px"
      >
        <el-form-item label="用户名">
          <el-input :model-value="userStore.user.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input :model-value="userStore.user.email || '未设置'" disabled />
        </el-form-item>
        <el-form-item label="学习方向">
          <el-input v-model="form.learningDirection" placeholder="如 Java, Python, 前端" />
        </el-form-item>
        <el-form-item label="注册时间">
          <span>{{ userStore.user.createTime }}</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="max-width: 600px; margin-top: 20px">
      <template #header>修改密码</template>
      <el-form ref="pwdFormRef" :model="passwordForm" :rules="pwdRules" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="changingPwd" @click="handleChangePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/useUserStore'
import { changePassword as changePasswordApi } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const saving = ref(false)
const changingPwd = ref(false)
const pwdFormRef = ref(null)

const form = reactive({
  nickname: userStore.user?.nickname || '',
  learningDirection: userStore.user?.learningDirection || ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

async function handleSave() {
  saving.value = true
  try {
    await userStore.updateProfile(form)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

async function handleChangePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  changingPwd.value = true
  try {
    await changePasswordApi(passwordForm)
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
  } finally {
    changingPwd.value = false
  }
}
</script>
