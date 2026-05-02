<template>
  <div class="admin-resources">
    <h2 class="page-title">资源管理</h2>

    <div class="toolbar">
      <el-upload
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :show-file-list="false"
        style="display: inline-block;"
      >
        <el-button type="primary">
          <i class="el-icon-upload2"></i> 上传资源
        </el-button>
      </el-upload>
    </div>

    <el-table :data="resources" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="fileType" label="类型" width="80">
        <template slot-scope="scope">
          <el-tag size="small">{{ scope.row.fileType?.toUpperCase() }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fileSize" label="大小" width="100">
        <template slot-scope="scope">
          {{ formatFileSize(scope.row.fileSize) }}
        </template>
      </el-table-column>
      <el-table-column prop="downloadCount" label="下载次数" width="100" />
      <el-table-column prop="createTime" label="上传时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="scope">
          <el-button type="text" class="danger" @click="deleteResource(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      :current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="handlePageChange"
      class="pagination"
    />
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'AdminResources',
  data() {
    return {
      loading: false,
      resources: [],
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  computed: {
    uploadUrl() {
      return '/api/admin/resource'
    },
    uploadHeaders() {
      return {
        Authorization: `Bearer ${localStorage.getItem('token')}`
      }
    }
  },
  mounted() {
    this.loadResources()
  },
  methods: {
    async loadResources() {
      this.loading = true
      try {
        const res = await api.admin.getResources(this.currentPage, this.pageSize)
        if (res.code === 200) {
          this.resources = res.data.records
          this.total = res.data.total
        }
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadResources()
    },
    handleUploadSuccess(response) {
      if (response.code === 200) {
        this.$message.success('上传成功')
        this.loadResources()
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    handleUploadError() {
      this.$message.error('上传失败')
    },
    async deleteResource(resource) {
      try {
        await this.$confirm('确定要删除该资源吗？', '提示', { type: 'warning' })
        const res = await api.admin.deleteResource(resource.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadResources()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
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
.admin-resources {
  max-width: 1200px;
}

.page-title {
  margin: 0 0 20px;
  font-size: 24px;
  color: #303133;
}

.toolbar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.danger {
  color: #F56C6C;
}
</style>
