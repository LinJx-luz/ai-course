<template>
  <div class="ability-page">
    <div class="page-header">
      <h2>{{ abilityName }}</h2>
      <p class="subtitle">先学习知识内容，再进行能力测试</p>
    </div>

    <div class="ability-tabs">
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 'knowledge' }"
        @click="activeTab = 'knowledge'"
      >
        <i class="el-icon-guide"></i>
        <span>知识学习</span>
      </div>
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 'test' }"
        @click="activeTab = 'test'"
      >
        <i class="el-icon-edit"></i>
        <span>能力测试</span>
      </div>
    </div>

    <div class="ability-content">
      <div v-show="activeTab === 'knowledge'" class="knowledge-section">
        <div class="section-card">
          <div class="card-header">
            <i class="el-icon-share"></i>
            <span>{{ categoryId === 1 ? 'AI知识图谱' : abilityName + '知识体系' }}</span>
            <div class="header-actions" v-if="categoryId === 1">
              <el-button type="text" size="small" @click="resetGraph">
                <i class="el-icon-refresh"></i> 重置
              </el-button>
            </div>
          </div>
          <div class="card-body">
            <div v-if="loading" class="loading-mask">
              <el-spinner></el-spinner>
              <span>加载中...</span>
            </div>
            
            <template v-if="categoryId === 1">
              <div ref="chartContainer" class="chart-container"></div>
              <div class="graph-legend">
                <div class="legend-item">
                  <span class="legend-dot root"></span>
                  <span>根节点</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot big"></span>
                  <span>一级模块</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot small"></span>
                  <span>二级模块</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot point"></span>
                  <span>知识点</span>
                </div>
              </div>
              <div class="graph-tips">
                <i class="el-icon-info"></i>
                <span>点击节点展开/收起子节点，点击知识点查看详情</span>
              </div>
            </template>
            
            <template v-else>
              <div class="knowledge-placeholder">
                <div class="placeholder-content">
                  <div class="placeholder-icon">
                    <i :class="getCategoryIcon()"></i>
                  </div>
                  <h3>{{ abilityName }}知识体系</h3>
                  <p class="placeholder-desc">{{ getCategoryDescription() }}</p>
                  <div class="knowledge-preview">
                    <div class="preview-item" v-for="(item, index) in getKnowledgePreview()" :key="index">
                      <i class="el-icon-reading"></i>
                      <span>{{ item }}</span>
                    </div>
                  </div>
                  <div class="coming-soon">
                    <i class="el-icon-time"></i>
                    <span>完整知识体系正在建设中，敬请期待...</span>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </div>

        <div class="test-entry-card">
          <div class="entry-content">
            <div class="entry-icon">
              <i class="el-icon-edit-outline"></i>
            </div>
            <div class="entry-text">
              <h3>学完了？来测试一下！</h3>
              <p>完成知识学习后，进行能力测试检验学习成果</p>
            </div>
            <el-button type="primary" @click="activeTab = 'test'">
              开始测试 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'test'" class="test-section">
        <TestContent 
          v-if="testLoaded"
          :category-id="categoryId"
          :category-name="abilityName"
          @back="activeTab = 'knowledge'"
        />
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import api from '@/api'
import TestContent from '@/components/TestContent.vue'

export default {
  name: 'ProfessionalAbility',
  components: {
    TestContent
  },
  data() {
    return {
      activeTab: 'knowledge',
      categoryId: 1,
      abilityName: '专业知识能力',
      chart: null,
      graphData: null,
      expandedNodes: new Set(),
      testLoaded: false,
      loading: false,
      abilityMap: {
        1: '专业知识能力',
        2: '实践应用能力',
        3: '高阶创新能力',
        4: '综合素养能力',
        5: 'AI应用能力',
        6: 'AI安全与伦理'
      },
      categoryInfo: {
        2: {
          icon: 'el-icon-s-platform',
          desc: '运用所学知识解决实际问题、完成项目开发的能力',
          preview: ['Python编程实践', '数据处理与分析', '机器学习项目实战', 'AI模型部署']
        },
        3: {
          icon: 'el-icon-magic-stick',
          desc: '独立思考、创新思维、解决复杂问题的能力',
          preview: ['创新思维方法', 'TRIZ理论应用', '设计思维实践', 'AI创新案例']
        },
        4: {
          icon: 'el-icon-user',
          desc: '团队协作、沟通表达、项目管理等综合素养',
          preview: ['团队协作技巧', '项目管理方法', '沟通表达能力', '职业素养培养']
        },
        5: {
          icon: 'el-icon-cpu',
          desc: '使用AI工具解决实际问题的能力',
          preview: ['AI写作工具应用', 'AI图像生成', 'AI辅助编程', 'Prompt工程']
        },
        6: {
          icon: 'el-icon-warning',
          desc: '对AI安全风险、伦理问题的认知和应对能力',
          preview: ['AI安全风险', '算法偏见与公平', '数据隐私保护', 'AI伦理准则']
        }
      }
    }
  },
  created() {
    const id = this.$route.params.id
    if (id) {
      this.categoryId = parseInt(id)
      this.abilityName = this.abilityMap[this.categoryId] || '能力学习'
    }
  },
  mounted() {
    if (this.categoryId === 1) {
      this.loadGraphData()
    }
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
    }
  },
  watch: {
    activeTab(newVal) {
      if (newVal === 'test' && !this.testLoaded) {
        this.testLoaded = true
      }
    }
  },
  methods: {
    getCategoryIcon() {
      return this.categoryInfo[this.categoryId]?.icon || 'el-icon-reading'
    },
    getCategoryDescription() {
      return this.categoryInfo[this.categoryId]?.desc || '提升你的专业能力'
    },
    getKnowledgePreview() {
      return this.categoryInfo[this.categoryId]?.preview || ['知识内容建设中...']
    },
    async loadGraphData() {
      this.loading = true
      try {
        const res = await api.knowledgeGraph.getGraphData()
        if (res.code === 200) {
          this.graphData = res.data
          this.initChart()
        }
      } catch (error) {
        console.error('加载知识图谱失败', error)
      } finally {
        this.loading = false
      }
    },
    initChart() {
      if (this.chart) {
        this.chart.dispose()
      }

      this.chart = echarts.init(this.$refs.chartContainer)
      const option = this.getChartOption()
      this.chart.setOption(option)

      this.chart.on('click', this.handleNodeClick)
    },
    getChartOption() {
      const { roots, bigModules, smallModules, knowledgePoints } = this.graphData

      const nodes = []
      const links = []

      roots.forEach(root => {
        nodes.push({
          id: `root_${root.id}`,
          name: root.name,
          symbolSize: 70,
          category: 0,
          itemStyle: { color: root.color || '#667eea' },
          label: { show: true, fontSize: 16, fontWeight: 'bold' },
          data: { ...root, type: 'root', expanded: true }
        })
      })

      bigModules.forEach((module, index) => {
        const isExpanded = this.expandedNodes.has(`big_${module.id}`)
        nodes.push({
          id: `big_${module.id}`,
          name: module.name,
          symbolSize: 50,
          category: 1,
          itemStyle: { color: module.color || this.getModuleColor(index) },
          label: { show: true, fontSize: 13, fontWeight: 'bold' },
          data: { ...module, type: 'big', expanded: isExpanded }
        })

        const rootId = module.rootId || 1
        links.push({
          source: `root_${rootId}`,
          target: `big_${module.id}`,
          lineStyle: { width: 2, color: '#ccc' }
        })
      })

      smallModules.forEach((module, index) => {
        const isExpanded = this.expandedNodes.has(`small_${module.id}`)
        const parentExpanded = this.expandedNodes.has(`big_${module.bigModuleId}`)

        if (parentExpanded) {
          nodes.push({
            id: `small_${module.id}`,
            name: module.name,
            symbolSize: 35,
            category: 2,
            itemStyle: { color: module.color || this.getSmallModuleColor(index) },
            label: { show: true, fontSize: 11 },
            data: { ...module, type: 'small', expanded: isExpanded }
          })

          links.push({
            source: `big_${module.bigModuleId}`,
            target: `small_${module.id}`,
            lineStyle: { width: 1.5, color: '#ddd' }
          })
        }
      })

      knowledgePoints.forEach((point, index) => {
        const parentExpanded = this.expandedNodes.has(`small_${point.smallModuleId}`)

        if (parentExpanded) {
          nodes.push({
            id: `point_${point.id}`,
            name: point.name,
            symbolSize: 20,
            category: 3,
            itemStyle: { color: point.learned ? '#67C23A' : '#F56C6C' },
            label: { show: true, fontSize: 10 },
            data: { ...point, type: 'point' }
          })

          links.push({
            source: `small_${point.smallModuleId}`,
            target: `point_${point.id}`,
            lineStyle: { width: 1, color: '#eee' }
          })
        }
      })

      return {
        tooltip: {
          trigger: 'item',
          formatter: (params) => {
            if (params.data.data) {
              const typeMap = {
                'root': '根节点',
                'big': '一级模块',
                'small': '二级模块',
                'point': '知识点'
              }
              const learned = params.data.data.learned ? '<br/>已学习' : ''
              return `${params.name}<br/>类型: ${typeMap[params.data.data.type] || '未知'}${learned}`
            }
            return params.name
          }
        },
        legend: {
          show: false
        },
        series: [{
          type: 'graph',
          layout: 'force',
          data: nodes,
          links: links,
          roam: true,
          draggable: true,
          label: {
            show: true,
            position: 'bottom',
            distance: 5
          },
          force: {
            repulsion: 300,
            gravity: 0.1,
            edgeLength: [50, 150],
            layoutAnimation: true
          },
          emphasis: {
            focus: 'adjacency',
            lineStyle: {
              width: 3
            }
          },
          categories: [
            { name: '根节点' },
            { name: '一级模块' },
            { name: '二级模块' },
            { name: '知识点' }
          ]
        }]
      }
    },
    getModuleColor(index) {
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#b37feb']
      return colors[index % colors.length]
    },
    getSmallModuleColor(index) {
      const colors = ['#79bbff', '#95d475', '#eebe77', '#f89898', '#b1b3b8', '#c8b6ff']
      return colors[index % colors.length]
    },
    handleNodeClick(params) {
      if (params.data.data) {
        const { type, id } = params.data.data

        if (type === 'point') {
          this.$router.push(`/knowledge/${id}`)
          return
        }

        const nodeKey = `${type}_${id}`
        if (this.expandedNodes.has(nodeKey)) {
          this.expandedNodes.delete(nodeKey)
        } else {
          this.expandedNodes.add(nodeKey)
        }

        this.chart.setOption(this.getChartOption())
      }
    },
    resetGraph() {
      this.expandedNodes.clear()
      this.chart.setOption(this.getChartOption())
    },
    handleResize() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  }
}
</script>

<style scoped>
.ability-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.ability-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  background: #fff;
  padding: 10px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  color: #606266;
}

.tab-item:hover {
  background: #f5f7fa;
}

.tab-item.active {
  background: #409EFF;
  color: #fff;
}

.tab-item i {
  font-size: 18px;
}

.ability-content {
  min-height: 500px;
}

.knowledge-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  border-bottom: 1px solid #EBEEF5;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-header i {
  color: #409EFF;
}

.header-actions {
  margin-left: auto;
}

.card-body {
  padding: 20px;
  position: relative;
}

.loading-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 10;
  gap: 10px;
  color: #909399;
}

.chart-container {
  width: 100%;
  height: 500px;
}

.graph-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-top: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.root { background: #667eea; }
.legend-dot.big { background: #409EFF; }
.legend-dot.small { background: #67C23A; }
.legend-dot.point { background: #F56C6C; }

.graph-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 15px;
  padding: 10px;
  background: #fdf6ec;
  border-radius: 6px;
  color: #E6A23C;
  font-size: 13px;
}

.knowledge-placeholder {
  width: 100%;
  height: 500px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
}

.placeholder-content {
  text-align: center;
  padding: 40px;
}

.placeholder-icon {
  width: 100px;
  height: 100px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.placeholder-icon i {
  font-size: 50px;
  color: #fff;
}

.placeholder-content h3 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 12px;
}

.placeholder-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 30px;
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
}

.knowledge-preview {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 15px;
  margin-bottom: 30px;
}

.preview-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  color: #606266;
  font-size: 14px;
}

.preview-item i {
  color: #409EFF;
}

.coming-soon {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 24px;
  background: #fdf6ec;
  border-radius: 8px;
  color: #E6A23C;
  font-size: 14px;
}

.test-entry-card {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.entry-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.entry-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.entry-icon i {
  font-size: 30px;
  color: #fff;
}

.entry-text {
  flex: 1;
  color: #fff;
}

.entry-text h3 {
  font-size: 20px;
  margin-bottom: 8px;
}

.entry-text p {
  font-size: 14px;
  opacity: 0.9;
}

.entry-content .el-button {
  background: #fff;
  color: #409EFF;
  border: none;
}

.entry-content .el-button:hover {
  background: #f5f7fa;
}

.test-section {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  min-height: 600px;
}
</style>
