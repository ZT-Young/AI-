<template>
  <div class="product-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品列表</span>
          <el-button type="primary" @click="showAddDialog">添加商品</el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <img :src="row.mainImage" style="width: 50px; height: 50px; object-fit: cover; border-radius: 4px;" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="shopName" label="店铺" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isHot ? 'danger' : 'success'" size="small">
              {{ row.isHot ? '热销' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加商品对话框 -->
    <el-dialog v-model="dialogVisible" title="添加商品" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" placeholder="请输入商品副标题" />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-input v-model="form.mainImage" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="市场价">
          <el-input-number v-model="form.marketPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="分类ID">
          <el-input-number v-model="form.categoryId" :min="1" />
        </el-form-item>
        <el-form-item label="商品标签">
          <el-checkbox v-model="form.isHot" :true-label="1" :false-label="0">热销</el-checkbox>
          <el-checkbox v-model="form.isNew" :true-label="1" :false-label="0">新品</el-checkbox>
          <el-checkbox v-model="form.isRecommend" :true-label="1" :false-label="0">推荐</el-checkbox>
        </el-form-item>

        <el-divider content-position="left">SKU规格</el-divider>
        <div v-for="(sku, index) in form.skus" :key="index" class="sku-row">
          <el-input v-model="sku.skuCode" placeholder="SKU编码" style="width: 150px;" />
          <el-input v-model="sku.specs" placeholder='规格，如：{"颜色":"黑色","尺码":"L"}' style="flex: 1;" />
          <el-input-number v-model="sku.price" :min="0" :precision="2" placeholder="价格" style="width: 120px;" />
          <el-input-number v-model="sku.stock" :min="0" placeholder="库存" style="width: 100px;" />
          <el-button type="danger" circle @click="removeSku(index)">×</el-button>
        </div>
        <el-button type="primary" link @click="addSku">+ 添加规格</el-button>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)

const form = reactive({
  name: '',
  subtitle: '',
  mainImage: '',
  price: 0,
  marketPrice: 0,
  stock: 0,
  categoryId: 1,
  isHot: 0,
  isNew: 0,
  isRecommend: 0,
  skus: []
})

const fetchData = async () => {
  try {
    const res = await axios.get('/api/product/list', { params: { pageNum: 1, pageSize: 50 } })
    tableData.value = res.data.data?.list || []
  } catch { tableData.value = [] }
}

const showAddDialog = () => {
  form.name = ''
  form.subtitle = ''
  form.mainImage = ''
  form.price = 0
  form.marketPrice = 0
  form.stock = 0
  form.categoryId = 1
  form.isHot = 0
  form.isNew = 0
  form.isRecommend = 0
  form.skus = [{ skuCode: '', specs: '', price: 0, stock: 0 }]
  dialogVisible.value = true
}

const addSku = () => {
  form.skus.push({ skuCode: '', specs: '', price: 0, stock: 0 })
}

const removeSku = (index) => {
  form.skus.splice(index, 1)
}

const handleAdd = async () => {
  if (!form.name) {
    ElMessage.warning('请输入商品名称')
    return
  }
  if (!form.mainImage) {
    ElMessage.warning('请输入商品图片')
    return
  }
  try {
    await axios.post('/api/product/add', form)
    ElMessage.success('添加成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error('添加失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/product/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

fetchData()
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sku-row {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  align-items: center;
}
</style>
