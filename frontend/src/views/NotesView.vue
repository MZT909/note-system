<template>
  <div class="page">
    <header class="header">
      <div class="logo">我的便签</div>
      <div class="user-info">
        <span>你好，{{ nickname }}</span>
        <el-button link type="primary" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="main">
      <aside class="sidebar">
        <div class="sidebar-title">
          <span>分类</span>
          <el-button link type="primary" @click="handleAddCategory">+ 新建分类</el-button>
        </div>
        <div :class="['category-item', { active: activeCategoryId === null }]" @click="selectCategory(null)">
          全部便签
        </div>
        <div
          v-for="c in categories"
          :key="c.id"
          :class="['category-item', { active: activeCategoryId === c.id }]"
          @click="selectCategory(c.id)"
        >
          <span>{{ c.name }}</span>
          <span class="category-actions">
            <el-button link type="primary" size="small" @click.stop="handleEditCategory(c)">改名</el-button>
            <el-button link type="danger" size="small" @click.stop="handleDeleteCategory(c)">删除</el-button>
          </span>
        </div>
      </aside>

      <section class="content">
        <div class="toolbar">
          <el-input
            v-model="keyword"
            placeholder="搜索标题或内容"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button type="success" @click="openCreateDialog">新建便签</el-button>
        </div>

        <div v-loading="loading" class="note-list">
          <el-empty v-if="!loading && notes.length === 0" description="暂无便签，点击右上角新建" />
          <el-card
            v-for="note in notes"
            :key="note.id"
            class="note-card"
            shadow="hover"
            @click="openEditDialog(note)"
          >
            <div class="note-title">{{ note.title }}</div>
            <div class="note-content">{{ note.content }}</div>
            <div class="note-footer">
              <span class="tag">{{ categoryName(note.categoryId) }}</span>
              <span>{{ formatTime(note.updateTime) }}</span>
            </div>
          </el-card>
        </div>

        <div class="pagination">
          <el-pagination
            background
            layout="prev, pager, next, total"
            :total="total"
            :page-size="pageSize"
            v-model:current-page="pageNum"
            @current-change="loadNotes"
          />
        </div>
      </section>
    </main>

    <el-dialog v-model="dialogVisible" :title="editingNote ? '编辑便签' : '新建便签'" width="560px">
      <el-form ref="noteFormRef" :model="noteForm" :rules="noteRules" label-width="70px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="noteForm.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="noteForm.categoryId" placeholder="选择分类（可不选）" clearable style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="noteForm.content" type="textarea" :rows="6" placeholder="写点什么..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button v-if="editingNote" type="danger" plain @click="handleDeleteNote">删除</el-button>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveNote">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import {
  getCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  getNotes,
  createNote,
  updateNote,
  deleteNote
} from '../api'

const router = useRouter()
const userStore = useUserStore()

const nickname = computed(() => {
  const info = userStore.userInfo
  return (info && (info.nickname || info.username)) || '用户'
})

// ==================== 分类 ====================
const categories = ref([])
const activeCategoryId = ref(null)

const loadCategories = async () => {
  categories.value = await getCategories()
}

const selectCategory = (id) => {
  activeCategoryId.value = id
  pageNum.value = 1
  loadNotes()
}

const categoryName = (id) => {
  const category = categories.value.find((item) => item.id === id)
  return category ? category.name : '未分类'
}

const handleAddCategory = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入分类名称', '新建分类', {
      inputPattern: /\S+/,
      inputErrorMessage: '分类名称不能为空'
    })
    await createCategory({ name: value.trim() })
    ElMessage.success('分类创建成功')
    loadCategories()
  } catch (e) {
    // 用户取消或请求失败（失败提示已由拦截器处理）
  }
}

const handleEditCategory = async (category) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入新的分类名称', '修改分类', {
      inputValue: category.name,
      inputPattern: /\S+/,
      inputErrorMessage: '分类名称不能为空'
    })
    await updateCategory(category.id, { name: value.trim() })
    ElMessage.success('修改成功')
    loadCategories()
  } catch (e) {
    // 忽略取消
  }
}

const handleDeleteCategory = async (category) => {
  try {
    await ElMessageBox.confirm(`确定删除分类「${category.name}」吗？`, '提示', { type: 'warning' })
    await deleteCategory(category.id)
    ElMessage.success('删除成功')
    if (activeCategoryId.value === category.id) {
      activeCategoryId.value = null
    }
    loadCategories()
    loadNotes()
  } catch (e) {
    // 忽略取消
  }
}

// ==================== 便签 ====================
const notes = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(8)
const keyword = ref('')
const loading = ref(false)

const loadNotes = async () => {
  loading.value = true
  try {
    const data = await getNotes({
      categoryId: activeCategoryId.value,
      keyword: keyword.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    notes.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadNotes()
}

const formatTime = (time) => (time ? time.replace('T', ' ').slice(0, 16) : '')

// ==================== 新建 / 编辑弹窗 ====================
const dialogVisible = ref(false)
const editingNote = ref(null)
const noteFormRef = ref()
const noteForm = reactive({ title: '', content: '', categoryId: null })
const noteRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const openCreateDialog = () => {
  editingNote.value = null
  noteForm.title = ''
  noteForm.content = ''
  noteForm.categoryId = activeCategoryId.value
  dialogVisible.value = true
}

const openEditDialog = (note) => {
  editingNote.value = note
  noteForm.title = note.title
  noteForm.content = note.content
  noteForm.categoryId = note.categoryId
  dialogVisible.value = true
}

const handleSaveNote = async () => {
  const valid = await noteFormRef.value.validate().catch(() => false)
  if (!valid) return
  const payload = { title: noteForm.title, content: noteForm.content, categoryId: noteForm.categoryId }
  if (editingNote.value) {
    await updateNote(editingNote.value.id, payload)
  } else {
    await createNote(payload)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadNotes()
}

const handleDeleteNote = async () => {
  try {
    await ElMessageBox.confirm('确定删除这条便签吗？', '提示', { type: 'warning' })
    await deleteNote(editingNote.value.id)
    ElMessage.success('删除成功')
    dialogVisible.value = false
    loadNotes()
  } catch (e) {
    // 忽略取消
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  try {
    if (!userStore.userInfo) {
      await userStore.fetchMe()
    }
    await loadCategories()
    await loadNotes()
  } catch (e) {
    // 错误提示已由拦截器处理
  }
})
</script>

<style scoped>
.page {
  min-height: 100vh;
}
.header {
  height: 56px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #1f3864;
  color: #fff;
}
.logo {
  font-size: 18px;
  font-weight: 600;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}
.user-info .el-button {
  color: #cfe0ff;
}
.main {
  max-width: 1120px;
  margin: 24px auto;
  display: flex;
  gap: 20px;
  padding: 0 16px;
}
.sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 10px;
  padding: 14px;
  height: fit-content;
}
.sidebar-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  margin-bottom: 10px;
}
.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 10px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
}
.category-item:hover {
  background: #f0f4ff;
}
.category-item.active {
  background: #e6efff;
  color: #1f3864;
  font-weight: 600;
}
.category-actions {
  display: none;
}
.category-item:hover .category-actions {
  display: inline-flex;
}
.content {
  flex: 1;
  min-width: 0;
}
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.note-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
  min-height: 200px;
}
.note-card {
  cursor: pointer;
  border-radius: 10px;
}
.note-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.note-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  height: 62px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}
.note-footer {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #a8abb2;
}
.tag {
  background: #f0f4ff;
  color: #1f3864;
  padding: 2px 8px;
  border-radius: 4px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
