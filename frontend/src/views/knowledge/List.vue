<template>
  <div class="knowledge-list-container">
    <div class="page-header">
      <div>
        <h2>健康知识专区</h2>
        <p>查看健康文章和视频课程，有疑问可直接发起在线咨询</p>
      </div>
      <el-button type="primary" @click="$router.push('/consultation/create')">咨询医生</el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="分类">
          <el-select v-model="query.category" clearable placeholder="全部分类" style="width: 180px">
            <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" clearable placeholder="搜索标题或标签" style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" v-loading="loading">
      <el-col v-for="item in list" :key="item.id" :span="8">
        <el-card class="knowledge-card" shadow="hover" @click="goToDetail(item.id)">
          <div class="cover" v-if="item.coverImage">
            <el-image :src="item.coverImage" fit="cover" />
          </div>
          <div class="content">
            <el-tag size="small" type="info">{{ item.category || '未分类' }}</el-tag>
            <el-tag v-if="item.videoUrl" size="small" type="primary" class="video-tag">视频</el-tag>
            <h3>{{ item.title }}</h3>
            <p>{{ item.summary || '暂无摘要' }}</p>
            <div class="meta">
              <span>浏览 {{ item.viewCount || 0 }}</span>
              <span>{{ item.publishTime || item.createTime || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && list.length === 0" description="暂无知识内容" />

    <el-pagination
      v-if="total > 0"
      v-model:current-page="query.page"
      v-model:page-size="query.size"
      :total="total"
      :page-sizes="[9, 18, 27]"
      layout="total, sizes, prev, pager, next"
      class="pagination"
      @size-change="loadList"
      @current-change="loadList"
    />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getKnowledgeByCategory, getKnowledgeList, searchKnowledge } from '@/api/knowledge'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ['孕期保健', '产后护理', '儿童保健', '疫苗接种', '营养指导', '视频课程']

const query = reactive({
  page: 1,
  size: 9,
  category: '',
  keyword: ''
})

const loadList = async () => {
  loading.value = true
  try {
    let res
    const params = { page: query.page, size: query.size }
    if (query.keyword) {
      res = await searchKnowledge({ ...params, keyword: query.keyword })
    } else if (query.category) {
      res = await getKnowledgeByCategory(query.category, params)
    } else {
      res = await getKnowledgeList(params)
    }

    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  query.page = 1
  query.category = ''
  query.keyword = ''
  loadList()
}

const goToDetail = (id) => {
  router.push(`/knowledge/detail/${id}`)
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.knowledge-list-container {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.knowledge-card {
  cursor: pointer;
  margin-bottom: 20px;
}

.cover {
  height: 180px;
  margin: -20px -20px 16px;
  overflow: hidden;
}

.cover .el-image {
  width: 100%;
  height: 100%;
}

.content h3 {
  margin: 12px 0 10px;
}

.video-tag {
  margin-left: 8px;
}

.content p {
  color: #606266;
  min-height: 44px;
}

.meta {
  display: flex;
  justify-content: space-between;
  color: #909399;
  font-size: 13px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
