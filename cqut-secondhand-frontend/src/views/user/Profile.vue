<!-- 编辑个人资料与头像 -->
<template>
  <div class="profile-page">
    <el-card>
      <template #header>
        <span>编辑个人信息</span>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="头像">
          <div class="avatar-row">
            <el-avatar :size="80" :src="resolveMediaUrl(form.avatarUrl)">{{ avatarLetter }}</el-avatar>
            <el-upload
              :show-file-list="false"
              accept="image/jpeg,image/png,image/gif,image/webp"
              :http-request="handleAvatarUpload"
            >
              <el-button size="small" type="primary" :loading="avatarUploading">上传头像</el-button>
            </el-upload>
            <span class="avatar-tip">支持 jpg/png/gif/webp，上传后立即生效</span>
          </div>
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input v-model="form.college" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
          <el-button @click="loadProfile">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import userApi from '@/api/user'
import { useUserStore } from '@/stores/user'
import { uploadImage } from '@/api/upload'
import { resolveMediaUrl } from '@/utils/media'

const userStore = useUserStore()
const formRef = ref()
const saving = ref(false)
const avatarUploading = ref(false)
const form = reactive({
  id: null,
  realName: '',
  phone: '',
  email: '',
  college: '',
  grade: '',
  avatarUrl: ''
})

const avatarLetter = computed(() => (form.realName || form.phone || 'U').toString().slice(0, 1))

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadProfile()
})

async function loadProfile() {
  try {
    const data = await userApi.getCurrentUserInfo()
    Object.assign(form, {
      id: data?.id ?? userStore.userInfo?.id ?? null,
      realName: data?.realName || '',
      phone: data?.phone || '',
      email: data?.email || '',
      college: data?.college || '',
      grade: data?.grade || '',
      avatarUrl: data?.avatarUrl || ''
    })
  } catch (error) {
    ElMessage.error('加载个人信息失败')
  }
}

async function submit() {
  await formRef.value?.validate()
  saving.value = true
  try {
    const { avatarUrl, ...rest } = form
    await userApi.updateUserInfo({ ...rest })
    userStore.updateUserInfo({ ...rest, avatarUrl: form.avatarUrl })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

async function handleAvatarUpload({ file, onSuccess, onError }) {
  const raw = file.raw ?? file
  if (!form.id) {
    ElMessage.warning('请先加载个人信息')
    return
  }
  avatarUploading.value = true
  try {
    const data = await uploadImage(raw)
    const url = data?.url
    if (!url) throw new Error('上传失败')
    await userApi.updateAvatar(form.id, url)
    form.avatarUrl = url
    userStore.updateUserInfo({ avatarUrl: url })
    onSuccess?.(data)
    ElMessage.success('头像已更新')
  } catch (e) {
    onError?.(e)
  } finally {
    avatarUploading.value = false
  }
}
</script>

<style scoped lang="scss">
.profile-page {
  padding: 0 8px;
}
.avatar-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}
.avatar-tip {
  font-size: 12px;
  color: #909399;
  width: 100%;
  margin-left: 0;
}
</style>
