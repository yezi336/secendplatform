<!-- 发布或编辑帖子（路由含 edit/:id 时走更新逻辑） -->
<template>
  <div class="publish">
    <div class="panel">
    <h2>{{ isEditMode ? '编辑帖子' : '发帖' }}</h2>
    <p class="tip">可选择发布「出售」或「求购」帖子，填写类别与详情后发布。</p>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 620px; margin: 0 auto;">
      <el-form-item label="帖子类型" prop="type">
        <el-radio-group v-model="form.type">
          <el-radio :value="1">出售（我要卖出二手）</el-radio>
          <el-radio :value="2">求购（我想收二手）</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="商品类别" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择类别" style="width: 100%">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="form.title"
          :placeholder="form.type === 1 ? '例：九成新高数教材' : '例：求购高数教材第七版'"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="详细描述" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="补充说明成色、规格、交易方式等（选填）" />
      </el-form-item>
      <el-form-item label="闲置位置" prop="itemLocation">
        <el-input
          v-model="form.itemLocation"
          maxlength="120"
          show-word-limit
          placeholder="例如：南苑3舍楼下、图书馆北门、快递站旁"
        />
      </el-form-item>
      <template v-if="form.type === 1">
        <el-form-item label="出售价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="必填" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" placeholder="选填" />
        </el-form-item>
      </template>
      <template v-else>
        <el-form-item label="期望价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="选填，不填则面议" />
        </el-form-item>
      </template>
      <el-form-item label="封面图" prop="coverImage">
        <div class="cover-block">
          <el-upload
            class="cover-upload"
            :show-file-list="false"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :disabled="coverUploading"
            :http-request="handleCoverUpload"
          >
            <div v-if="form.coverImage" class="cover-preview-wrap">
              <el-image :src="form.coverImage" fit="cover" class="cover-preview" />
              <div class="cover-mask">点击更换</div>
            </div>
            <el-button v-else type="primary" :loading="coverUploading">选择本地图片</el-button>
          </el-upload>
          <div class="cover-side">
            <el-button v-if="form.coverImage" link type="danger" size="small" @click="form.coverImage = ''">清除封面</el-button>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="多图" prop="images">
        <div class="gallery-block">
          <el-upload
            v-model:file-list="galleryList"
            list-type="picture-card"
            multiple
            :limit="9"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleGalleryUpload"
          >
            <el-icon class="gallery-plus"><Plus /></el-icon>
          </el-upload>
          
        </div>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="submit">{{ isEditMode ? '保存并重新发布' : '发布' }}</el-button>
        <el-button @click="$router.push('/product/list')">取消</el-button>
      </el-form-item>
    </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import productApi from '@/api/product'
import { uploadImage } from '@/api/upload'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const submitting = ref(false)
const coverUploading = ref(false)
const galleryList = ref([])
const categories = ref([])
const isEditMode = computed(() => !!route.params.id)
const editId = computed(() => (route.params.id ? Number(route.params.id) : null))
const form = reactive({
  type: 1,
  categoryId: null,
  title: '',
  description: '',
  price: null,
  originalPrice: null,
  itemLocation: '',
  coverImage: '',
  images: ''
})

const validatePrice = (rule, value, callback) => {
  if (form.type === 1 && (value == null || value < 0)) {
    callback(new Error('出售帖请填写出售价'))
  } else {
    callback()
  }
}

const rules = {
  type: [{ required: true, message: '请选择帖子类型', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择类别', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }, { max: 100, message: '最多100字', trigger: 'blur' }],
  price: [{ validator: validatePrice, trigger: 'blur' }]
}

watch(() => form.type, () => {
  if (form.type === 2) form.price = null
  formRef.value?.clearValidate('price')
})

watch(
  galleryList,
  list => {
    const urls = list
      .filter(f => f.status === 'success' && f.url)
      .map(f => f.url)
    form.images = urls.join(',')
  },
  { deep: true }
)

function parseImageUrls(raw) {
  if (raw == null || !String(raw).trim()) return []
  return String(raw)
    .split(',')
    .map(s => s.trim())
    .filter(Boolean)
}

function syncGalleryListFromForm() {
  galleryList.value = parseImageUrls(form.images).map((url, i) => ({
    uid: `g-${i}-${url.slice(-16)}`,
    name: `图${i + 1}`,
    url,
    status: 'success'
  }))
}

async function handleCoverUpload({ file, onSuccess, onError }) {
  const raw = file.raw ?? file
  coverUploading.value = true
  try {
    const data = await uploadImage(raw)
    const url = data?.url
    if (!url) throw new Error('未返回图片地址')
    form.coverImage = url
    onSuccess(data)
    ElMessage.success('封面上传成功')
  } catch (e) {
    onError(e)
  } finally {
    coverUploading.value = false
  }
}

async function handleGalleryUpload({ file, onSuccess, onError }) {
  const raw = file.raw ?? file
  try {
    const data = await uploadImage(raw)
    const url = data?.url
    if (!url) throw new Error('未返回图片地址')
    onSuccess({ url })
    ElMessage.success('已添加图片')
  } catch (e) {
    onError(e)
  }
}

onMounted(async () => {
  try {
    categories.value = await productApi.getCategories() || []
  } catch (e) {
    console.error(e)
  }

  // 编辑模式：加载原帖子数据
  if (isEditMode.value && editId.value) {
    try {
      const detail = await productApi.getDetail(editId.value)
      const product = detail.product ?? detail
      form.type = product?.type ?? 1
      form.categoryId = product?.categoryId ?? null
      form.title = product?.title ?? ''
      form.description = product?.description ?? ''
      form.price = product?.price ?? null
      form.originalPrice = product?.originalPrice ?? null
      form.itemLocation = product?.itemLocation ?? ''
      form.coverImage = product?.coverImage ?? ''
      form.images = product?.images ?? ''
      syncGalleryListFromForm()
    } catch (e) {
      console.error(e)
      ElMessage.error('加载帖子失败')
    }
  }
})

async function submit() {
  await formRef.value?.validate()
  if (form.type === 1 && (form.price == null || form.price < 0)) {
    ElMessage.warning('出售帖请填写出售价')
    return
  }
  submitting.value = true
  try {
    if (isEditMode.value && editId.value) {
      await productApi.update(editId.value, form)
      ElMessage.success('编辑成功')
      router.push('/user/posts')
    } else {
      await productApi.publish(form)
      ElMessage.success('发布成功')
      router.push('/product/list')
    }
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.publish { padding: 0 8px 18px; }
.panel {
  background: #fff;
  border: 1px solid #eceff4;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 8px 26px rgba(22, 35, 59, 0.06);
}
.tip { color: #666; margin-bottom: 20px; font-size: 14px; }

.cover-block {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
}
.cover-upload {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 8px;
    cursor: pointer;
    overflow: hidden;
    transition: border-color 0.2s;
    &:hover { border-color: var(--el-color-primary); }
  }
}
.cover-preview-wrap {
  position: relative;
  width: 148px;
  height: 148px;
}
.cover-preview {
  width: 148px;
  height: 148px;
  display: block;
}
.cover-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
  pointer-events: none;
}
.cover-preview-wrap:hover .cover-mask {
  opacity: 1;
}
.cover-side {
  flex: 1;
  min-width: 200px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.gallery-block {
  width: 100%;
}
.gallery-plus {
  font-size: 28px;
  color: #8c939d;
}
.gallery-hint {
  margin: 8px 0;
  font-size: 12px;
  color: #909399;
}
</style>
