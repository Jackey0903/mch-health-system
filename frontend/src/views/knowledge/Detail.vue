<template>
  <div class="knowledge-detail-container" v-loading="loading">
    <el-card v-if="knowledge">
      <div class="header">
        <el-tag type="info">{{ knowledge.category || '未分类' }}</el-tag>
        <h1>{{ knowledge.title }}</h1>
        <div class="meta">
          <span>发布时间：{{ knowledge.publishTime || knowledge.createTime || '-' }}</span>
          <span>浏览量：{{ knowledge.viewCount || 0 }}</span>
          <span>作者：{{ knowledge.author || '-' }}</span>
        </div>
      </div>

      <div v-if="knowledge.coverImage" class="cover">
        <el-image :src="knowledge.coverImage" fit="cover" />
      </div>

      <div v-if="knowledge.videoUrl" class="video-wrapper">
        <video :src="knowledge.videoUrl" controls preload="metadata"></video>
      </div>

      <div v-if="knowledge.summary" class="summary">
        {{ knowledge.summary }}
      </div>

      <div class="article-content" v-html="knowledge.content"></div>
    </el-card>

    <el-empty v-if="!loading && !knowledge" description="知识内容不存在" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getKnowledgeDetail } from '@/api/knowledge'

const route = useRoute()
const loading = ref(false)
const knowledge = ref(null)

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getKnowledgeDetail(route.params.id)
    if (res.code === 200) {
      knowledge.value = res.data
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.knowledge-detail-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.header h1 {
  margin: 14px 0;
}

.meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  color: #909399;
}

.cover {
  margin: 24px 0;
}

.cover .el-image {
  width: 100%;
  max-height: 420px;
}

.summary {
  margin-bottom: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-left: 4px solid #409eff;
  line-height: 1.7;
}

.video-wrapper {
  margin-bottom: 24px;
}

.video-wrapper video {
  width: 100%;
  max-height: 420px;
  border-radius: 8px;
  background: #000;
}

.article-content {
  line-height: 1.9;
}

.article-content :deep(img) {
  max-width: 100%;
}
</style>
