<template>
  <div class="admin-users">
    <h2 class="page-title">用户管理</h2>

    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名或邮箱"
        style="width: 300px;"
        @keyup.enter.native="loadUsers"
      >
        <el-button slot="append" icon="el-icon-search" @click="loadUsers"></el-button>
      </el-input>
    </div>

    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="role" label="角色" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.role === 1 ? 'danger' : 'success'">
            {{ scope.row.role === 1 ? '管理员' : '学生' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.role !== 1"
            :type="scope.row.status === 1 ? 'danger' : 'success'"
            size="small"
            @click="toggleStatus(scope.row)"
          >
            {{ scope.row.status === 1 ? '禁用' : '启用' }}
          </el-button>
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
  name: 'AdminUsers',
  data() {
    return {
      loading: false,
      users: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchKeyword: ''
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      this.loading = true
      try {
        const res = await api.admin.getUsers(this.currentPage, this.pageSize, this.searchKeyword)
        if (res.code === 200) {
          this.users = res.data.records
          this.total = res.data.total
        }
      } catch (error) {
        console.error('加载用户失败:', error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadUsers()
    },
    async toggleStatus(user) {
      const newStatus = user.status === 1 ? 0 : 1
      const action = newStatus === 0 ? '禁用' : '启用'
      try {
        await this.$confirm(`确定要${action}用户 "${user.username}" 吗？`, '提示', {
          type: 'warning'
        })
        const res = await api.admin.updateUserStatus(user.id, newStatus)
        if (res.code === 200) {
          this.$message.success(`${action}成功`)
          this.loadUsers()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('操作失败')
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
.admin-users {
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
</style>
