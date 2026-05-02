<template>
  <div class="admin-knowledge">
    <h2 class="page-title">知识图谱管理（四级结构）</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="根节点管理" name="root">
        <div class="toolbar">
          <el-button type="primary" @click="showRootDialog()">
            <i class="el-icon-plus"></i> 添加根节点
          </el-button>
        </div>

        <el-table :data="roots" v-loading="loadingRoot" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="color" label="颜色" width="100">
            <template slot-scope="scope">
              <div :style="{ backgroundColor: scope.row.color, width: '30px', height: '20px', borderRadius: '4px' }"></div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="text" @click="showRootDialog(scope.row)">编辑</el-button>
              <el-button type="text" class="danger" @click="deleteRoot(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="一级模块管理" name="big">
        <div class="toolbar">
          <el-button type="primary" @click="showBigModuleDialog()">
            <i class="el-icon-plus"></i> 添加一级模块
          </el-button>
          <el-button type="warning" @click="saveBigModuleOrder" :disabled="bigModules.length === 0">
            <i class="el-icon-sort"></i> 保存排序
          </el-button>
        </div>

        <el-table :data="bigModules" v-loading="loadingBig" stripe row-key="id">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="orderNum" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="text" @click="showBigModuleDialog(scope.row)">编辑</el-button>
              <el-button type="text" class="danger" @click="deleteBigModule(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="二级模块管理" name="small">
        <div class="toolbar">
          <el-select v-model="filterBigModuleId" placeholder="筛选一级模块" clearable style="width: 200px; margin-right: 10px;">
            <el-option
              v-for="item in bigModules"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
          <el-button type="primary" @click="showSmallModuleDialog()">
            <i class="el-icon-plus"></i> 添加二级模块
          </el-button>
          <el-button type="warning" @click="saveSmallModuleOrder" :disabled="filteredSmallModules.length === 0">
            <i class="el-icon-sort"></i> 保存排序
          </el-button>
        </div>

        <el-table :data="filteredSmallModules" v-loading="loadingSmall" stripe row-key="id">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="bigModuleName" label="所属一级模块" width="150" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="orderNum" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="text" @click="showSmallModuleDialog(scope.row)">编辑</el-button>
              <el-button type="text" class="danger" @click="deleteSmallModule(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="知识点管理" name="point">
        <div class="toolbar">
          <el-cascader
            v-model="filterPath"
            :options="moduleOptions"
            :props="{ checkStrictly: true, value: 'id', label: 'name', children: 'children' }"
            placeholder="筛选模块路径"
            clearable
            style="width: 300px; margin-right: 10px;"
            @change="handleFilterChange"
          />
          <el-button type="primary" @click="showKnowledgePointDialog()">
            <i class="el-icon-plus"></i> 添加知识点
          </el-button>
          <el-button type="warning" @click="saveKnowledgePointOrder" :disabled="filteredKnowledgePoints.length === 0">
            <i class="el-icon-sort"></i> 保存排序
          </el-button>
        </div>

        <el-table :data="filteredKnowledgePoints" v-loading="loadingPoint" stripe row-key="id">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="smallModuleName" label="所属二级模块" width="150" />
          <el-table-column prop="name" label="知识点名称" />
          <el-table-column prop="difficulty" label="难度" width="100">
            <template slot-scope="scope">
              <el-tag :type="getDifficultyTagType(scope.row.difficulty)" size="small">
                {{ getDifficultyText(scope.row.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="orderNum" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="text" @click="showKnowledgePointDialog(scope.row)">编辑</el-button>
              <el-button type="text" class="danger" @click="deleteKnowledgePoint(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="rootForm.id ? '编辑根节点' : '添加根节点'" :visible.sync="rootDialogVisible" width="500px">
      <el-form :model="rootForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="rootForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="rootForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="rootForm.color" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="rootForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="rootDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoot">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="bigModuleForm.id ? '编辑一级模块' : '添加一级模块'" :visible.sync="bigModuleDialogVisible" width="500px">
      <el-form :model="bigModuleForm" label-width="80px">
        <el-form-item label="所属根节点">
          <el-select v-model="bigModuleForm.rootId" placeholder="选择根节点">
            <el-option
              v-for="item in roots"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="bigModuleForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="bigModuleForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="bigModuleForm.color" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="bigModuleForm.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="bigModuleForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="bigModuleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBigModule">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="smallModuleForm.id ? '编辑二级模块' : '添加二级模块'" :visible.sync="smallModuleDialogVisible" width="700px">
      <el-form :model="smallModuleForm" label-width="80px">
        <el-form-item label="所属模块">
          <el-select v-model="smallModuleForm.bigModuleId" placeholder="选择一级模块">
            <el-option
              v-for="item in bigModules"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="smallModuleForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="smallModuleForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="smallModuleForm.content" type="textarea" :rows="10" placeholder="支持Markdown格式" />
        </el-form-item>
        <el-form-item label="视频URL">
          <el-input v-model="smallModuleForm.videoUrl" placeholder="视频链接地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="smallModuleForm.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="smallModuleForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="smallModuleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSmallModule">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="knowledgePointForm.id ? '编辑知识点' : '添加知识点'" :visible.sync="knowledgePointDialogVisible" width="800px">
      <el-form :model="knowledgePointForm" label-width="100px">
        <el-form-item label="所属模块">
          <el-select v-model="knowledgePointForm.smallModuleId" placeholder="选择二级模块">
            <el-option
              v-for="item in smallModules"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="knowledgePointForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="knowledgePointForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="knowledgePointForm.resourceType" placeholder="选择资源类型">
            <el-option label="知识文档" value="document" />
            <el-option label="视频学习" value="video" />
            <el-option label="项目实战" value="project" />
            <el-option label="开发工具" value="tool" />
            <el-option label="在线课程" value="course" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容介绍">
          <el-input v-model="knowledgePointForm.introduction" type="textarea" :rows="4" placeholder="中转页面展示的介绍内容，支持Markdown格式" />
        </el-form-item>
        <el-form-item label="评价与建议">
          <el-input v-model="knowledgePointForm.evaluation" type="textarea" :rows="4" placeholder="中转页面展示的评价与建议，支持Markdown格式" />
        </el-form-item>
        <el-form-item label="外部链接">
          <el-input v-model="knowledgePointForm.externalLinks" type="textarea" :rows="3" placeholder='外部链接JSON，格式：[{"title":"","url":"","description":"","icon":"el-icon-document","rating":5,"tag":"","featured":true}]' />
        </el-form-item>
        <el-form-item label="详细内容">
          <el-input v-model="knowledgePointForm.content" type="textarea" :rows="6" placeholder="支持Markdown格式" />
        </el-form-item>
        <el-form-item label="视频URL">
          <el-input v-model="knowledgePointForm.videoUrl" placeholder="视频链接地址" />
        </el-form-item>
        <el-form-item label="视频标题">
          <el-input v-model="knowledgePointForm.videoTitle" placeholder="视频标题" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="knowledgePointForm.difficulty" placeholder="选择难度">
            <el-option label="入门" :value="1" />
            <el-option label="基础" :value="2" />
            <el-option label="进阶" :value="3" />
            <el-option label="高级" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="knowledgePointForm.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="knowledgePointForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="knowledgePointDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveKnowledgePoint">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
import Sortable from 'sortablejs'

export default {
  name: 'AdminKnowledge',
  data() {
    return {
      activeTab: 'root',
      loadingRoot: false,
      loadingBig: false,
      loadingSmall: false,
      loadingPoint: false,
      roots: [],
      bigModules: [],
      smallModules: [],
      knowledgePoints: [],
      filterBigModuleId: null,
      filterSmallModuleId: null,
      filterPath: [],
      rootDialogVisible: false,
      bigModuleDialogVisible: false,
      smallModuleDialogVisible: false,
      knowledgePointDialogVisible: false,
      rootForm: {},
      bigModuleForm: {},
      smallModuleForm: {},
      knowledgePointForm: {}
    }
  },
  computed: {
    filteredSmallModules() {
      if (!this.filterBigModuleId) return this.smallModules
      return this.smallModules.filter(m => m.bigModuleId === this.filterBigModuleId)
    },
    filteredKnowledgePoints() {
      if (this.filterSmallModuleId) {
        return this.knowledgePoints.filter(p => p.smallModuleId === this.filterSmallModuleId)
      }
      if (this.filterBigModuleId) {
        const smallIds = this.smallModules.filter(m => m.bigModuleId === this.filterBigModuleId).map(m => m.id)
        return this.knowledgePoints.filter(p => smallIds.includes(p.smallModuleId))
      }
      return this.knowledgePoints
    },
    moduleOptions() {
      return this.bigModules.map(big => ({
        id: big.id,
        name: big.name,
        children: this.smallModules.filter(s => s.bigModuleId === big.id).map(small => ({
          id: small.id,
          name: small.name,
          smallModuleId: small.id
        }))
      }))
    }
  },
  mounted() {
    this.loadRoots()
    this.loadBigModules()
    this.loadSmallModules()
    this.loadKnowledgePoints()
    this.initSortable()
  },
  methods: {
    initSortable() {
      this.$nextTick(() => {
        const bigTable = document.querySelector('.el-table')
        if (bigTable) {
          Sortable.create(bigTable.querySelector('.el-table__body-wrapper tbody'), {
            onEnd: ({ newIndex, oldIndex }) => {
              const currRow = this.bigModules.splice(oldIndex, 1)[0]
              this.bigModules.splice(newIndex, 0, currRow)
            }
          })
        }
      })
    },
    handleFilterChange(value) {
      if (value && value.length > 0) {
        this.filterBigModuleId = value[0]
        this.filterSmallModuleId = value.length > 1 ? value[1] : null
      } else {
        this.filterBigModuleId = null
        this.filterSmallModuleId = null
      }
    },
    async loadRoots() {
      this.loadingRoot = true
      try {
        const res = await api.admin.getRoots()
        if (res.code === 200) {
          this.roots = res.data
        }
      } finally {
        this.loadingRoot = false
      }
    },
    async loadBigModules() {
      this.loadingBig = true
      try {
        const res = await api.admin.getBigModules()
        if (res.code === 200) {
          this.bigModules = res.data
        }
      } finally {
        this.loadingBig = false
      }
    },
    async loadSmallModules() {
      this.loadingSmall = true
      try {
        const res = await api.admin.getSmallModules()
        if (res.code === 200) {
          this.smallModules = res.data
        }
      } finally {
        this.loadingSmall = false
      }
    },
    async loadKnowledgePoints() {
      this.loadingPoint = true
      try {
        const res = await api.admin.getKnowledgePoints()
        if (res.code === 200) {
          this.knowledgePoints = res.data
        }
      } finally {
        this.loadingPoint = false
      }
    },
    showRootDialog(root = null) {
      this.rootForm = root ? { ...root } : { status: 1, color: '#667eea' }
      this.rootDialogVisible = true
    },
    showBigModuleDialog(module = null) {
      this.bigModuleForm = module ? { ...module } : { status: 1, orderNum: 0, color: '#409EFF', rootId: this.roots[0]?.id }
      this.bigModuleDialogVisible = true
    },
    showSmallModuleDialog(module = null) {
      this.smallModuleForm = module ? { ...module } : { status: 1, orderNum: 0 }
      this.smallModuleDialogVisible = true
    },
    showKnowledgePointDialog(point = null) {
      this.knowledgePointForm = point ? { ...point } : { status: 1, orderNum: 0, difficulty: 1 }
      this.knowledgePointDialogVisible = true
    },
    async saveRoot() {
      try {
        const res = this.rootForm.id
          ? await api.admin.updateRoot(this.rootForm)
          : await api.admin.addRoot(this.rootForm)
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.rootDialogVisible = false
          this.loadRoots()
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async saveBigModule() {
      try {
        const res = this.bigModuleForm.id
          ? await api.admin.updateBigModule(this.bigModuleForm)
          : await api.admin.addBigModule(this.bigModuleForm)
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.bigModuleDialogVisible = false
          this.loadBigModules()
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async saveSmallModule() {
      try {
        const res = this.smallModuleForm.id
          ? await api.admin.updateSmallModule(this.smallModuleForm)
          : await api.admin.addSmallModule(this.smallModuleForm)
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.smallModuleDialogVisible = false
          this.loadSmallModules()
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async saveKnowledgePoint() {
      try {
        const res = this.knowledgePointForm.id
          ? await api.admin.updateKnowledgePoint(this.knowledgePointForm)
          : await api.admin.addKnowledgePoint(this.knowledgePointForm)
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.knowledgePointDialogVisible = false
          this.loadKnowledgePoints()
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async saveBigModuleOrder() {
      try {
        const ids = this.bigModules.map(m => m.id)
        const res = await api.admin.updateBigModuleOrder(ids)
        if (res.code === 200) {
          this.$message.success('排序保存成功')
          this.loadBigModules()
        }
      } catch (error) {
        this.$message.error('保存排序失败')
      }
    },
    async saveSmallModuleOrder() {
      try {
        const ids = this.filteredSmallModules.map(m => m.id)
        const res = await api.admin.updateSmallModuleOrder(ids)
        if (res.code === 200) {
          this.$message.success('排序保存成功')
          this.loadSmallModules()
        }
      } catch (error) {
        this.$message.error('保存排序失败')
      }
    },
    async saveKnowledgePointOrder() {
      try {
        const ids = this.filteredKnowledgePoints.map(p => p.id)
        const res = await api.admin.updateKnowledgePointOrder(ids)
        if (res.code === 200) {
          this.$message.success('排序保存成功')
          this.loadKnowledgePoints()
        }
      } catch (error) {
        this.$message.error('保存排序失败')
      }
    },
    async deleteRoot(root) {
      try {
        await this.$confirm('确定要删除该根节点吗？相关模块也会被删除。', '提示', { type: 'warning' })
        const res = await api.admin.deleteRoot(root.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadRoots()
          this.loadBigModules()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async deleteBigModule(module) {
      try {
        await this.$confirm('确定要删除该一级模块吗？相关二级模块也会被删除。', '提示', { type: 'warning' })
        const res = await api.admin.deleteBigModule(module.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadBigModules()
          this.loadSmallModules()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async deleteSmallModule(module) {
      try {
        await this.$confirm('确定要删除该二级模块吗？相关知识点也会被删除。', '提示', { type: 'warning' })
        const res = await api.admin.deleteSmallModule(module.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadSmallModules()
          this.loadKnowledgePoints()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async deleteKnowledgePoint(point) {
      try {
        await this.$confirm('确定要删除该知识点吗？', '提示', { type: 'warning' })
        const res = await api.admin.deleteKnowledgePoint(point.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.loadKnowledgePoints()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    getDifficultyText(difficulty) {
      const texts = ['', '入门', '基础', '进阶', '高级']
      return texts[difficulty] || ''
    },
    getDifficultyTagType(difficulty) {
      const types = ['', 'success', 'primary', 'warning', 'danger']
      return types[difficulty] || 'info'
    }
  }
}
</script>

<style scoped>
.admin-knowledge {
  max-width: 1200px;
}

.page-title {
  margin: 0 0 20px;
  font-size: 24px;
  color: #303133;
}

.toolbar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.danger {
  color: #F56C6C;
}
</style>
