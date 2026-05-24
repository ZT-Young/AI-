<template>
  <div class="knowledge">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>知识库管理</span>
          <div>
            <el-button type="primary" @click="showImport">批量导入</el-button>
            <el-button type="success" @click="exportKnowledge">导出</el-button>
            <el-button type="primary" @click="showAdd">添加知识</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="全部" clearable>
            <el-option label="物流" value="物流" />
            <el-option label="退换货" value="退换货" />
            <el-option label="支付" value="支付" />
            <el-option label="发票" value="发票" />
            <el-option label="会员" value="会员" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="question" label="问题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="answer" label="回答" min-width="300" show-overflow-tooltip />
        <el-table-column prop="keywords" label="关键词" width="150" show-overflow-tooltip />
        <el-table-column prop="hitCount" label="命中次数" width="100" sortable />
        <el-table-column prop="usefulCount" label="有用次数" width="100" sortable />
        <el-table-column label="解决率" width="100">
          <template #default="{ row }">
            {{ row.hitCount ? ((row.usefulCount / row.hitCount) * 100).toFixed(1) : 0 }}%
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类" required>
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="物流" value="物流" />
            <el-option label="退换货" value="退换货" />
            <el-option label="支付" value="支付" />
            <el-option label="发票" value="发票" />
            <el-option label="会员" value="会员" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题" required>
          <el-input v-model="form.question" placeholder="请输入问题" />
        </el-form-item>
        <el-form-item label="回答" required>
          <el-input v-model="form.answer" type="textarea" :rows="4" placeholder="请输入回答" />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="form.keywords" placeholder="多个关键词用逗号分隔" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入弹窗 -->
    <el-dialog v-model="importVisible" title="批量导入" width="500px">
      <el-upload
        drag
        action="/api/admin/cs/knowledge/import"
        :headers="uploadHeaders"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        accept=".xlsx,.xls,.csv"
      >
        <el-icon class="el-icon--upload"><Upload /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .xlsx, .xls, .csv 格式，模板请<a href="#">点击下载</a>
          </div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const importVisible = ref(false)
const dialogTitle = ref('添加知识')

const searchForm = reactive({
  category: '',
  keyword: ''
})

const form = reactive({
  id: null,
  category: '',
  question: '',
  answer: '',
  keywords: ''
})

const uploadHeaders = {
  Authorization: localStorage.getItem('token')
}

const fetchData = async () => {
  // TODO: 调用API获取数据
  tableData.value = [
    {
      id: 1,
      category: '物流',
      question: '我的快递到哪里了？',
      answer: '您好，您可以在订单详情页查看物流信息。',
      keywords: '快递,物流,查询',
      hitCount: 156,
      usefulCount: 148,
      status: 1
    },
    {
      id: 2,
      category: '退换货',
      question: '如何申请退款？',
      answer: '您好，申请退款步骤：进入"我的订单"→找到对应订单→点击"申请售后"。',
      keywords: '退款,退货',
      hitCount: 134,
      usefulCount: 127,
      status: 1
    }
  ]
  total.value = 2
}

const resetSearch = () => {
  searchForm.category = ''
  searchForm.keyword = ''
  fetchData()
}

const showAdd = () => {
  dialogTitle.value = '添加知识'
  Object.assign(form, { id: null, category: '', question: '', answer: '', keywords: '' })
  dialogVisible.value = true
}

const showEdit = (row) => {
  dialogTitle.value = '编辑知识'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = () => {
  // TODO: 调用API保存
  ElMessage.success('保存成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条知识吗？', '提示', {
    type: 'warning'
  }).then(() => {
    // TODO: 调用API删除
    ElMessage.success('删除成功')
    fetchData()
  })
}

const showImport = () => {
  importVisible.value = true
}

const exportKnowledge = () => {
  // TODO: 调用API导出
  ElMessage.success('导出成功')
}

const handleImportSuccess = (response) => {
  ElMessage.success('导入成功')
  importVisible.value = false
  fetchData()
}

const handleImportError = () => {
  ElMessage.error('导入失败')
}

fetchData()
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
