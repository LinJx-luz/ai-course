<template>
  <div class="admin-announcements">
    <h2 class="page-title">公告管理</h2>

    <div class="toolbar">
      <el-button type="primary" @click="showDialog()">
        <i class="el-icon-plus"></i> 发布公告
      </el-button>
    </div>

    <el-table :data="announcements" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="isTop" label="置顶" width="80">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.isTop" type="danger" size="small">置顶</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
            {{ scope.row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishTime" label="发布时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.publishTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button type="text" @click="showDialog(scope.row)">编辑</el-button>
          <el-button type="text" class="danger" @click="deleteAnnouncement(scope.row)">删除</el-button>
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

    <el-dialog :title="form.id ? '编辑公告' : '发布公告'" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="10" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAnnouncement">发布</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'AdminAnnouncements',
  data() {
    return {
      loading: false,
      announcements: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      form: {}
    }
  },
  mounted() {
    this.loadAnnouncements()
  },
  methods: {
    async loadAnnouncements() {
      this.loading = true
      try {
        const res = await api.admin.getAnnouncements(this.currentPage, this.pageSize)
        if (res.code === 200) {
          this.announcements = res.data.records
          this.total = res.data.total
        }
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadAnnouncements()
    },
    showDialog(announcement = null) {
      this.form = announcement ? { ...announcement } : { isTop: 0 }
      this.dialogVisible = true
    },
    async saveAnnouncement() {
      try {
        const res = this.form.id
          ? await api.admin.updateAnnouncement(this.form)
          : await api.admin.addAnnouncement(this.form)
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadAnnouncements()
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async deleteAnnouncement(announcement) {
      try {
        await this.$confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
        const res = await api.admin.deleteAnnouncement(announcement.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadAnnouncements()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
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
    }
  }
}
</script>

<style scoped>
.admin-announcements {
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
