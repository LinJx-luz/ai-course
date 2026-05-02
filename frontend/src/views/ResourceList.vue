<template>
  <div class="resource-list">
    <div class="page-header">
      <h2>资源中心</h2>
    </div>

    <div class="resource-container">
      <div v-if="loading" class="loading-container">
        <el-spinner></el-spinner>
      </div>

      <div v-else-if="resources.length === 0" class="empty-container">
        <el-empty description="暂无资源"></el-empty>
      </div>

      <div v-else class="resource-grid">
        <div
          v-for="item in resources"
          :key="item.id"
          class="resource-item"
        >
          <div class="resource-icon">
            <i :class="getFileIcon(item.fileType)"></i>
          </div>
          <div class="resource-info">
            <h4 class="resource-title">{{ item.title }}</h4>
            <p class="resource-desc" v-if="item.description">{{ item.description }}</p>
            <div class="resource-meta">
              <span>{{ item.fileType?.toUpperCase() }}</span>
              <span>{{ formatFileSize(item.fileSize) }}</span>
              <span>{{ item.downloadCount }}次下载</span>
            </div>
          </div>
          <div class="resource-action">
            <el-button type="primary" size="small" @click="downloadResource(item)">
              <i class="el-icon-download"></i> 下载
            </el-button>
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
  name: 'ResourceList',
  data() {
    return {
      loading: true,
      resources: [],
      currentPage: 1,
      pageSize: 12,
      total: 0
    }
  },
  mounted() {
    this.loadResources()
  },
  methods: {
    async loadResources() {
      this.loading = true
      try {
        const res = await api.resource.getList(this.currentPage, this.pageSize)
        if (res.code === 200) {
          this.resources = res.data.records
          this.total = res.data.total
        }
      } catch (error) {
        console.error('加载资源失败:', error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadResources()
    },
    downloadResource(item) {
      window.open(api.resource.download(item.id), '_blank')
    },
    getFileIcon(type) {
      const icons = {
        pdf: 'el-icon-document',
        ppt: 'el-icon-data-analysis',
        pptx: 'el-icon-data-analysis',
        doc: 'el-icon-document',
        docx: 'el-icon-document',
        xls: 'el-icon-s-grid',
        xlsx: 'el-icon-s-grid',
        zip: 'el-icon-files',
        rar: 'el-icon-files',
        py: 'el-icon-document',
        java: 'el-icon-document'
      }
      return icons[type?.toLowerCase()] || 'el-icon-document'
    },
    formatFileSize(bytes) {
      if (!bytes) return '0 B'
      const units = ['B', 'KB', 'MB', 'GB']
      let i = 0
      while (bytes >= 1024 && i < units.length - 1) {
        bytes /= 1024
        i++
      }
      return bytes.toFixed(2) + ' ' + units[i]
    }
  }
}
</script>

<style scoped>
.resource-list {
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

.resource-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 200px);
}

.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 16px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  transition: all 0.3s;
}

.resource-item:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.resource-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f7ff;
  border-radius: 8px;
  color: #409EFF;
  font-size: 24px;
}

.resource-info {
  flex: 1;
  min-width: 0;
}

.resource-title {
  margin: 0 0 6px;
  font-size: 15px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-desc {
  margin: 0 0 6px;
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #c0c4cc;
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
