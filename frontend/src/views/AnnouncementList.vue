<template>
  <div class="announcement-list">
    <div class="page-header">
      <h2>课程公告</h2>
    </div>

    <div class="announcement-container">
      <div v-if="loading" class="loading-container">
        <el-spinner></el-spinner>
      </div>

      <div v-else-if="announcements.length === 0" class="empty-container">
        <el-empty description="暂无公告"></el-empty>
      </div>

      <div v-else class="announcement-list-content">
        <div
          v-for="item in announcements"
          :key="item.id"
          class="announcement-item"
          @click="viewDetail(item.id)"
        >
          <div class="item-header">
            <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
            <h3 class="item-title">{{ item.title }}</h3>
          </div>
          <div class="item-meta">
            <span><i class="el-icon-time"></i> {{ formatDate(item.publishTime) }}</span>
            <span><i class="el-icon-view"></i> {{ item.viewCount }}次浏览</span>
          </div>
        </div>
      </div>

      <el-pagination
        v-if="total > pageSize"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
        class="pagination"
      />
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'AnnouncementList',
  data() {
    return {
      loading: true,
      announcements: [],
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  mounted() {
    this.loadAnnouncements()
  },
  methods: {
    async loadAnnouncements() {
      this.loading = true
      try {
        const res = await api.announcement.getList(this.currentPage, this.pageSize)
        if (res.code === 200) {
          this.announcements = res.data.records
          this.total = res.data.total
        }
      } catch (error) {
        console.error('加载公告失败:', error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadAnnouncements()
    },
    viewDetail(id) {
      this.$router.push(`/announcement/${id}`)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
      })
    }
  }
}
</script>

<style scoped>
.announcement-list {
  height: 100%;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.announcement-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 200px);
}

.announcement-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;
}

.announcement-item:hover {
  background: #f8f9fa;
}

.announcement-item:last-child {
  border-bottom: none;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.item-title {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.item-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 13px;
}

.item-meta i {
  margin-right: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.loading-container,
.empty-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}
</style>
