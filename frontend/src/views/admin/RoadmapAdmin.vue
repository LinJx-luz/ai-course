<template>
  <div class="roadmap-admin">
    <div class="page-header">
      <h2>学习路线管理</h2>
      <p>管理人工智能学习路线内容</p>
    </div>

    <div class="toolbar">
      <el-button type="primary" icon="el-icon-plus" @click="showRoadmapDialog(null)">新增路线</el-button>
    </div>

    <el-table :data="roadmaps" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"></el-table-column>
      <el-table-column prop="name" label="路线名称" width="150"></el-table-column>
      <el-table-column prop="icon" label="图标" width="120">
        <template slot-scope="scope">
          <i :class="scope.row.icon"></i> {{ scope.row.icon }}
        </template>
      </el-table-column>
      <el-table-column prop="orderNum" label="排序" width="80"></el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="280">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="showTopicDialog(scope.row)">主题管理</el-button>
          <el-button type="text" size="small" @click="showRoadmapDialog(scope.row)">编辑</el-button>
          <el-button type="text" size="small" @click="deleteRoadmap(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="roadmapDialogTitle" :visible.sync="roadmapDialogVisible" width="500px">
      <el-form :model="roadmapForm" label-width="100px">
        <el-form-item label="路线名称">
          <el-input v-model="roadmapForm.name" placeholder="请输入路线名称"></el-input>
        </el-form-item>
        <el-form-item label="路线描述">
          <el-input v-model="roadmapForm.description" type="textarea" :rows="2" placeholder="请输入路线描述"></el-input>
        </el-form-item>
        <el-form-item label="图标">
          <el-select v-model="roadmapForm.icon" placeholder="选择图标" style="width: 100%">
            <el-option label="编辑 el-icon-edit" value="el-icon-edit"></el-option>
            <el-option label="工具 el-icon-s-tools" value="el-icon-s-tools"></el-option>
            <el-option label="数据 el-icon-data-analysis" value="el-icon-data-analysis"></el-option>
            <el-option label="营销 el-icon-s-marketing" value="el-icon-s-marketing"></el-option>
            <el-option label="网格 el-icon-s-grid" value="el-icon-s-grid"></el-option>
            <el-option label="平台 el-icon-s-platform" value="el-icon-s-platform"></el-option>
            <el-option label="CPU el-icon-cpu" value="el-icon-cpu"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="主题颜色">
          <el-color-picker v-model="roadmapForm.color"></el-color-picker>
        </el-form-item>
        <el-form-item label="背景颜色">
          <el-color-picker v-model="roadmapForm.bgColor"></el-color-picker>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="roadmapForm.orderNum" :min="1" :max="100"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="roadmapForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="roadmapDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoadmap">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="主题管理" :visible.sync="topicDialogVisible" width="800px">
      <div class="topic-toolbar">
        <el-button type="primary" size="small" icon="el-icon-plus" @click="showTopicItemDialog(null)">新增主题</el-button>
      </div>
      <el-collapse v-if="selectedRoadmap" v-model="activeTopics">
        <el-collapse-item v-for="topic in selectedRoadmap.topics" :key="topic.id" :name="topic.id">
          <template slot="title">
            <span class="topic-title">{{ topic.name }}</span>
            <el-button type="text" size="small" @click.stop="showTopicItemDialog(topic)">添加知识点</el-button>
            <el-button type="text" size="small" @click.stop="editTopic(topic)">编辑</el-button>
            <el-button type="text" size="small" @click.stop="deleteTopic(topic)">删除</el-button>
          </template>
          <div class="items-list">
            <div v-for="item in topic.items" :key="item.id" class="item-row">
              <span>{{ item.name }}</span>
              <div class="item-actions">
                <el-button type="text" size="small" @click="editItem(item)">编辑</el-button>
                <el-button type="text" size="small" @click="deleteItem(item)">删除</el-button>
              </div>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
      <span slot="footer">
        <el-button @click="topicDialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="topicDialogTitle" :visible.sync="topicItemDialogVisible" width="400px">
      <el-form :model="topicForm" label-width="80px">
        <el-form-item label="主题名称">
          <el-input v-model="topicForm.name" placeholder="请输入主题名称"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="topicForm.orderNum" :min="1" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="topicItemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTopic">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="itemDialogTitle" :visible.sync="itemDialogVisible" width="400px">
      <el-form :model="itemForm" label-width="80px">
        <el-form-item label="知识点">
          <el-input v-model="itemForm.name" placeholder="请输入知识点名称"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="itemForm.orderNum" :min="1" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'RoadmapAdmin',
  data() {
    return {
      loading: false,
      roadmaps: [],
      selectedRoadmap: null,
      activeTopics: [],
      roadmapDialogVisible: false,
      roadmapDialogTitle: '新增路线',
      roadmapForm: {
        id: null,
        name: '',
        description: '',
        icon: 'el-icon-edit',
        color: '#409EFF',
        bgColor: '#ecf5ff',
        orderNum: 1,
        status: 1
      },
      topicDialogVisible: false,
      topicDialogTitle: '新增主题',
      topicForm: {
        id: null,
        roadmapId: null,
        name: '',
        orderNum: 1
      },
      topicItemDialogVisible: false,
      itemDialogTitle: '新增知识点',
      itemForm: {
        id: null,
        topicId: null,
        name: '',
        orderNum: 1
      }
    }
  },
  mounted() {
    this.loadRoadmaps()
  },
  methods: {
    async loadRoadmaps() {
      this.loading = true
      try {
        const res = await api.knowledgeGraph.getAllRoadmaps()
        if (res.code === 200) {
          this.roadmaps = res.data || []
        }
      } catch (error) {
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },
    showRoadmapDialog(row) {
      if (row) {
        this.roadmapDialogTitle = '编辑路线'
        this.roadmapForm = { ...row }
      } else {
        this.roadmapDialogTitle = '新增路线'
        this.roadmapForm = {
          id: null,
          name: '',
          description: '',
          icon: 'el-icon-edit',
          color: '#409EFF',
          bgColor: '#ecf5ff',
          orderNum: 1,
          status: 1
        }
      }
      this.roadmapDialogVisible = true
    },
    async saveRoadmap() {
      if (!this.roadmapForm.name) {
        this.$message.warning('请输入路线名称')
        return
      }
      try {
        let res
        if (this.roadmapForm.id) {
          res = await api.knowledgeGraph.updateRoadmap(this.roadmapForm)
        } else {
          res = await api.knowledgeGraph.saveRoadmap(this.roadmapForm)
        }
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.roadmapDialogVisible = false
          this.loadRoadmaps()
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async deleteRoadmap(row) {
      try {
        await this.$confirm('确定要删除该路线吗？', '提示', { type: 'warning' })
        const res = await api.knowledgeGraph.deleteRoadmap(row.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadRoadmaps()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async showTopicDialog(row) {
      this.selectedRoadmap = row
      try {
        const res = await api.knowledgeGraph.getRoadmapById(row.id)
        if (res.code === 200) {
          this.selectedRoadmap = res.data
        }
      } catch (error) {
        this.$message.error('加载失败')
      }
      this.topicDialogVisible = true
    },
    showTopicItemDialog(topic) {
      if (topic) {
        this.topicForm.roadmapId = this.selectedRoadmap.id
        this.topicForm.topicId = topic.id
        this.topicDialogTitle = '新增知识点'
        this.itemForm = {
          id: null,
          topicId: topic.id,
          name: '',
          orderNum: 1
        }
        this.itemDialogVisible = true
      } else {
        this.topicDialogTitle = '新增主题'
        this.topicForm = {
          id: null,
          roadmapId: this.selectedRoadmap.id,
          name: '',
          orderNum: 1
        }
        this.topicItemDialogVisible = true
      }
    },
    editTopic(topic) {
      this.topicDialogTitle = '编辑主题'
      this.topicForm = { ...topic, roadmapId: this.selectedRoadmap.id }
      this.topicItemDialogVisible = true
    },
    async saveTopic() {
      if (!this.topicForm.name) {
        this.$message.warning('请输入主题名称')
        return
      }
      try {
        let res
        if (this.topicForm.id) {
          res = await api.knowledgeGraph.updateTopic(this.topicForm)
        } else {
          res = await api.knowledgeGraph.saveTopic(this.topicForm)
        }
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.topicItemDialogVisible = false
          this.showTopicDialog(this.selectedRoadmap)
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async deleteTopic(topic) {
      try {
        await this.$confirm('确定要删除该主题及其知识点吗？', '提示', { type: 'warning' })
        const res = await api.knowledgeGraph.deleteTopic(topic.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.showTopicDialog(this.selectedRoadmap)
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    editItem(item) {
      this.itemDialogTitle = '编辑知识点'
      this.itemForm = { ...item }
      this.itemDialogVisible = true
    },
    async saveItem() {
      if (!this.itemForm.name) {
        this.$message.warning('请输入知识点名称')
        return
      }
      try {
        let res
        if (this.itemForm.id) {
          res = await api.knowledgeGraph.updateItem(this.itemForm)
        } else {
          res = await api.knowledgeGraph.saveItem(this.itemForm)
        }
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.itemDialogVisible = false
          this.showTopicDialog(this.selectedRoadmap)
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async deleteItem(item) {
      try {
        await this.$confirm('确定要删除该知识点吗？', '提示', { type: 'warning' })
        const res = await api.knowledgeGraph.deleteItem(item.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.showTopicDialog(this.selectedRoadmap)
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    }
  }
}
</script>

<style scoped>
.roadmap-admin {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 5px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.toolbar {
  margin-bottom: 15px;
}

.topic-toolbar {
  margin-bottom: 15px;
}

.topic-title {
  font-weight: 600;
  margin-right: 20px;
}

.items-list {
  padding: 10px 0;
}

.item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 20px;
  border-bottom: 1px solid #ebeef5;
}

.item-row:last-child {
  border-bottom: none;
}

.item-actions {
  display: flex;
  gap: 10px;
}
</style>