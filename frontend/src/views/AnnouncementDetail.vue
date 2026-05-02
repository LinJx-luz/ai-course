<template>
  <div class="announcement-detail">
    <div class="back-btn">
      <el-button type="text" @click="$router.back()">
        <i class="el-icon-arrow-left"></i> 返回列表
      </el-button>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
    </div>

    <div v-else-if="announcement" class="detail-container">
      <h1 class="title">{{ announcement.title }}</h1>
      <div class="meta">
        <span><i class="el-icon-time"></i> {{ formatDate(announcement.publishTime) }}</span>
        <span><i class="el-icon-view"></i> {{ announcement.viewCount }}次浏览</span>
      </div>
      <div class="content" v-html="formatContent(announcement.content)"></div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'AnnouncementDetail',
  data() {
    return {
      loading: true,
      announcement: null
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      this.loading = true
      try {
        const res = await api.announcement.getDetail(this.$route.params.id)
        if (res.code === 200) {
          this.announcement = res.data
        }
      } catch (error) {
        this.$message.error('加载公告详情失败')
      } finally {
        this.loading = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br>')
    }
  }
}
</script>

<style scoped>
.announcement-detail {
  height: 100%;
}

.back-btn {
  margin-bottom: 15px;
}

.detail-container {
  background: white;
  border-radius: 8px;
  padding: 30px;
}

.title {
  margin: 0 0 15px;
  font-size: 24px;
  color: #303133;
}

.meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e6e6e6;
}

.meta i {
  margin-right: 4px;
}

.content {
  line-height: 1.8;
  color: #606266;
  font-size: 15px;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}
</style>
