<template>
  <div class="learning-roadmap">
    <div class="roadmap-header">
      <h2><i class="el-icon-guide"></i> Python到人工智能学习路线</h2>
      <p>从Python初学者到AI专家的完整学习路径</p>
    </div>

    <div class="roadmap-flow" v-if="branches.length > 0">
      <div class="flow-line"></div>
      <div class="flow-nodes">
        <div
          v-for="(branch, index) in branches"
          :key="branch.id"
          class="flow-node-wrapper"
        >
          <div class="flow-node" :style="getNodeStyle(branch)" @click="toggleExpand(branch)">
            <div class="node-icon">
              <i :class="branch.icon || 'el-icon-folder'"></i>
            </div>
            <div class="node-content">
              <span class="node-index">{{ String(index + 1).padStart(2, '0') }}</span>
              <span class="node-name">{{ branch.name }}</span>
            </div>
            <div class="node-arrow">
              <i class="el-icon-arrow-right"></i>
            </div>
          </div>

          <div v-if="expandedBranch === branch.id" class="node-subtopics">
            <div
              v-for="sub in branch.topics"
              :key="sub.id"
              class="subtopic"
            >
              <i class="el-icon-folder"></i>
              <span>{{ sub.name }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <i class="el-icon-guide"></i>
      <p>暂无学习路线数据</p>
    </div>

    <div class="roadmap-legend">
      <div class="legend-title">学习阶段</div>
      <div class="legend-items">
        <div v-for="(branch, index) in branches" :key="branch.id" class="legend-item">
          <span class="legend-num">{{ String(index + 1).padStart(2, '0') }}</span>
          <span class="legend-dot" :style="{ background: branch.color || '#409EFF' }"></span>
          <span>{{ branch.name }}</span>
        </div>
      </div>
    </div>

    <div class="roadmap-tips">
      <i class="el-icon-info"></i>
      <span>点击模块展开查看详细内容，从左到右循序渐进</span>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'LearningRoadmap',
  data() {
    return {
      expandedBranch: null,
      branches: []
    }
  },
  async mounted() {
    await this.loadRoadmaps()
  },
  methods: {
    async loadRoadmaps() {
      try {
        const res = await api.knowledgeGraph.getPublicRoadmaps()
        if (res.code === 200) {
          this.branches = res.data || []
        }
      } catch (error) {
        console.error('加载学习路线失败', error)
      }
    },
    getNodeStyle(branch) {
      return {
        background: branch.bgColor || '#ecf5ff',
        borderColor: branch.color || '#409EFF',
        '--theme-color': branch.color || '#409EFF'
      }
    },
    toggleExpand(branch) {
      if (this.expandedBranch === branch.id) {
        this.expandedBranch = null
      } else {
        this.expandedBranch = branch.id
      }
    }
  }
}
</script>

<style scoped>
.learning-roadmap {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
  overflow-x: hidden;
}

.roadmap-header {
  text-align: center;
  margin-bottom: 40px;
}

.roadmap-header h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.roadmap-header h2 i {
  color: #667eea;
  font-size: 32px;
}

.roadmap-header p {
  color: #909399;
  font-size: 16px;
}

.roadmap-flow {
  position: relative;
  padding: 40px 20px;
  overflow-x: auto;
}

.flow-line {
  position: absolute;
  top: 50%;
  left: 40px;
  right: 40px;
  height: 4px;
  background: linear-gradient(90deg, #409EFF, #67C23A, #E6A23C, #F56C6C, #909399, #b37feb, #36d1dc);
  border-radius: 2px;
  transform: translateY(-50%);
  z-index: 1;
}

.flow-nodes {
  display: flex;
  justify-content: space-between;
  position: relative;
  z-index: 2;
  min-width: 900px;
  padding: 0 20px;
}

.flow-node-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-radius: 16px;
  border: 3px solid;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 120px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.flow-node:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.node-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: var(--theme-color);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.node-icon i {
  font-size: 24px;
  color: white;
}

.node-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.node-index {
  font-size: 12px;
  color: #909399;
  font-weight: 600;
}

.node-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  text-align: center;
  max-width: 100px;
}

.node-arrow {
  margin-top: 10px;
  color: var(--theme-color);
}

.flow-node:hover .node-arrow {
  transform: translateX(3px);
  transition: transform 0.3s;
}

.node-subtopics {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  background: white;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  min-width: 180px;
}

.subtopic {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f9f9f9;
  border-radius: 8px;
  font-size: 13px;
  color: #606266;
  transition: all 0.2s;
}

.subtopic:hover {
  background: #f0f0f0;
  color: #409EFF;
}

.subtopic i {
  color: #909399;
  font-size: 14px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}

.empty-state i {
  font-size: 60px;
  margin-bottom: 20px;
}

.roadmap-legend {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-top: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.legend-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  text-align: center;
}

.legend-items {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

.legend-num {
  font-size: 11px;
  font-weight: 600;
  color: #909399;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.roadmap-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 20px;
  padding: 12px 20px;
  background: #fdf6ec;
  border-radius: 8px;
  color: #E6A23C;
  font-size: 13px;
}
</style>