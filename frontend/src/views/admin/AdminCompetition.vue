<template>
  <div class="admin-competition-page">
    <div class="page-header">
      <h2>竞赛管理</h2>
      <el-button type="primary" @click="openDialog()">
        <i class="el-icon-plus"></i> 添加竞赛
      </el-button>
    </div>

    <div class="stats-section">
      <div class="stat-card">
        <div class="stat-value">{{ stats.total || 0 }}</div>
        <div class="stat-label">竞赛总数</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.national || 0 }}</div>
        <div class="stat-label">国家级</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.provincial || 0 }}</div>
        <div class="stat-label">省级</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.school || 0 }}</div>
        <div class="stat-label">校级</div>
      </div>
      <div class="stat-card registering">
        <div class="stat-value">{{ stats.registering || 0 }}</div>
        <div class="stat-label">报名中</div>
      </div>
      <div class="stat-card ongoing">
        <div class="stat-value">{{ stats.ongoing || 0 }}</div>
        <div class="stat-label">进行中</div>
      </div>
    </div>

    <div class="filter-section">
      <el-input
        v-model="keyword"
        placeholder="搜索竞赛名称"
        prefix-icon="el-icon-search"
        clearable
        style="width: 250px"
        @clear="loadData"
        @keyup.enter.native="loadData"
      />
      <el-select v-model="filterLevel" placeholder="竞赛级别" clearable @change="loadData">
        <el-option label="全部级别" value="" />
        <el-option label="国家级" value="national" />
        <el-option label="省级" value="provincial" />
        <el-option label="校级" value="school" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="竞赛状态" clearable @change="loadData">
        <el-option label="全部状态" value="" />
        <el-option label="即将开始" value="upcoming" />
        <el-option label="报名中" value="registering" />
        <el-option label="进行中" value="ongoing" />
        <el-option label="已结束" value="ended" />
      </el-select>
    </div>

    <div class="table-section">
      <el-table :data="competitions" v-loading="loading" stripe>
        <el-table-column prop="name" label="竞赛名称" min-width="200">
          <template slot-scope="scope">
            <div class="name-cell">
              <span class="level-tag" :class="scope.row.level">
                {{ getLevelText(scope.row.level) }}
              </span>
              {{ scope.row.name }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="organizer" label="主办单位" width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registrationStart" label="报名时间" width="180">
          <template slot-scope="scope">
            <div class="time-cell">
              {{ formatDate(scope.row.registrationStart) }} ~ {{ formatDate(scope.row.registrationEnd) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="competitionStart" label="比赛时间" width="180">
          <template slot-scope="scope">
            <div class="time-cell">
              {{ formatDate(scope.row.competitionStart) }} ~ {{ formatDate(scope.row.competitionEnd) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="openDialog(scope.row)">编辑</el-button>
            <el-button type="text" size="small" class="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-section">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="pageNum"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog 
      :title="isEdit ? '编辑竞赛' : '添加竞赛'" 
      :visible.sync="dialogVisible" 
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="竞赛名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入竞赛名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="竞赛级别" prop="level">
              <el-select v-model="form.level" placeholder="请选择竞赛级别" style="width: 100%">
                <el-option label="国家级" value="national" />
                <el-option label="省级" value="provincial" />
                <el-option label="校级" value="school" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主办单位" prop="organizer">
              <el-input v-model="form.organizer" placeholder="请输入主办单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="竞赛状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择竞赛状态" style="width: 100%">
                <el-option label="即将开始" value="upcoming" />
                <el-option label="报名中" value="registering" />
                <el-option label="进行中" value="ongoing" />
                <el-option label="已结束" value="ended" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="竞赛简介" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入竞赛简介"
          />
        </el-form-item>

        <el-form-item label="竞赛内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="6" 
            placeholder="请输入竞赛内容详情（支持Markdown格式）"
          />
        </el-form-item>

        <el-form-item label="参赛要求" prop="requirements">
          <el-input 
            v-model="form.requirements" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入参赛要求（支持Markdown格式）"
          />
        </el-form-item>

        <el-form-item label="奖项设置" prop="awards">
          <el-input 
            v-model="form.awards" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入奖项设置（支持Markdown格式）"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报名开始">
              <el-date-picker 
                v-model="form.registrationStart" 
                type="datetime" 
                placeholder="选择日期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报名截止">
              <el-date-picker 
                v-model="form.registrationEnd" 
                type="datetime" 
                placeholder="选择日期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="比赛开始">
              <el-date-picker 
                v-model="form.competitionStart" 
                type="datetime" 
                placeholder="选择日期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="比赛结束">
              <el-date-picker 
                v-model="form.competitionEnd" 
                type="datetime" 
                placeholder="选择日期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="封面图片">
              <el-input v-model="form.coverImage" placeholder="请输入封面图片URL" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="附件链接">
              <el-input v-model="form.attachmentUrl" placeholder="请输入附件URL" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'AdminCompetition',
  data() {
    return {
      loading: false,
      submitting: false,
      competitions: [],
      stats: {},
      keyword: '',
      filterLevel: '',
      filterStatus: '',
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      isEdit: false,
      form: {
        id: null,
        name: '',
        level: 'national',
        organizer: '',
        description: '',
        content: '',
        requirements: '',
        awards: '',
        registrationStart: null,
        registrationEnd: null,
        competitionStart: null,
        competitionEnd: null,
        status: 'upcoming',
        coverImage: '',
        attachmentUrl: ''
      },
      rules: {
        name: [{ required: true, message: '请输入竞赛名称', trigger: 'blur' }],
        level: [{ required: true, message: '请选择竞赛级别', trigger: 'change' }],
        status: [{ required: true, message: '请选择竞赛状态', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadStats()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.keyword) {
          params.keyword = this.keyword
        }
        if (this.filterLevel) {
          params.level = this.filterLevel
        }
        if (this.filterStatus) {
          params.status = this.filterStatus
        }
        
        const res = await request.get('/competition/page', { params })
        if (res.code === 200) {
          this.competitions = res.data.records
          this.total = res.data.total
        }
      } catch (error) {
        console.error('加载数据失败', error)
      } finally {
        this.loading = false
      }
    },
    async loadStats() {
      try {
        const res = await request.get('/competition/stats')
        if (res.code === 200) {
          this.stats = res.data
        }
      } catch (error) {
        console.error('加载统计失败', error)
      }
    },
    handlePageChange(page) {
      this.pageNum = page
      this.loadData()
    },
    openDialog(row = null) {
      this.isEdit = !!row
      if (row) {
        this.form = { ...row }
      } else {
        this.form = {
          id: null,
          name: '',
          level: 'national',
          organizer: '',
          description: '',
          content: '',
          requirements: '',
          awards: '',
          registrationStart: null,
          registrationEnd: null,
          competitionStart: null,
          competitionEnd: null,
          status: 'upcoming',
          coverImage: '',
          attachmentUrl: ''
        }
      }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (!valid) return
        
        this.submitting = true
        try {
          const data = { ...this.form }
          if (this.isEdit) {
            const res = await request.put(`/competition/${this.form.id}`, data)
            if (res.code === 200) {
              this.$message.success('修改成功')
              this.dialogVisible = false
              this.loadData()
              this.loadStats()
            } else {
              this.$message.error(res.message || '修改失败')
            }
          } else {
            const res = await request.post('/competition', data)
            if (res.code === 200) {
              this.$message.success('添加成功')
              this.dialogVisible = false
              this.loadData()
              this.loadStats()
            } else {
              this.$message.error(res.message || '添加失败')
            }
          }
        } catch (error) {
          console.error('提交失败', error)
          this.$message.error('操作失败')
        } finally {
          this.submitting = false
        }
      })
    },
    handleDelete(row) {
      this.$confirm(`确定要删除竞赛"${row.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await request.delete(`/competition/${row.id}`)
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
            this.loadStats()
          } else {
            this.$message.error(res.message || '删除失败')
          }
        } catch (error) {
          console.error('删除失败', error)
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    getLevelText(level) {
      const map = {
        national: '国家级',
        provincial: '省级',
        school: '校级'
      }
      return map[level] || level
    },
    getStatusText(status) {
      const map = {
        upcoming: '即将开始',
        registering: '报名中',
        ongoing: '进行中',
        ended: '已结束'
      }
      return map[status] || status
    },
    getStatusType(status) {
      const map = {
        upcoming: 'warning',
        registering: 'success',
        ongoing: 'primary',
        ended: 'info'
      }
      return map[status] || 'info'
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped>
.admin-competition-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}

.stats-section {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-card.registering {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.stat-card.ongoing {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #409EFF;
}

.stat-card.registering .stat-value {
  color: #67C23A;
}

.stat-card.ongoing .stat-value {
  color: #409EFF;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.filter-section {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.table-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  flex-shrink: 0;
}

.level-tag.national {
  background: #fef0f0;
  color: #f56c6c;
}

.level-tag.provincial {
  background: #ecf5ff;
  color: #409eff;
}

.level-tag.school {
  background: #f0f9eb;
  color: #67c23a;
}

.time-cell {
  font-size: 12px;
  color: #606266;
  line-height: 1.5;
}

.danger {
  color: #F56C6C;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
