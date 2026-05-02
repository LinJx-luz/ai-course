<template>
  <div class="knowledge-graph">
    <div class="page-header">
      <h2>AI知识图谱</h2>
      <p class="subtitle">点击节点展开探索人工智能的知识体系</p>
    </div>

    <div class="graph-container" ref="graphContainer">
      <div v-if="loading" class="loading-mask">
        <el-spinner></el-spinner>
        <span>加载中...</span>
      </div>
      <div ref="chart" class="chart"></div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import api from '@/api'

export default {
  name: 'KnowledgeGraph',
  data() {
    return {
      loading: true,
      chart: null,
      graphData: null,
      expandedNodes: new Set()
    }
  },
  mounted() {
    this.loadGraphData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
    }
  },
  methods: {
    async loadGraphData() {
      this.loading = true
      try {
        const res = await api.knowledgeGraph.getGraphData()
        if (res.code === 200) {
          this.graphData = res.data
          this.initChart()
        }
      } catch (error) {
        console.error('加载知识图谱失败:', error)
      } finally {
        this.loading = false
      }
    },
    initChart() {
      if (this.chart) {
        this.chart.dispose()
      }

      this.chart = echarts.init(this.$refs.chart)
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
          lineStyle: { width: 3, color: '#aaa' }
        })

        if (isExpanded) {
          smallModules
            .filter(sm => sm.bigModuleId === module.id)
            .forEach(module2 => {
              const isExpanded2 = this.expandedNodes.has(`small_${module2.id}`)
              nodes.push({
                id: `small_${module2.id}`,
                name: module2.name,
                symbolSize: 35,
                category: 2,
                itemStyle: { color: this.getStudyStatusColor(module2.studyStatus) },
                label: { show: true, fontSize: 11 },
                data: { ...module2, type: 'small', expanded: isExpanded2 }
              })

              links.push({
                source: `big_${module.id}`,
                target: `small_${module2.id}`,
                lineStyle: { width: 2, color: '#bbb' }
              })

              if (isExpanded2) {
                knowledgePoints
                  .filter(kp => kp.smallModuleId === module2.id)
                  .forEach(point => {
                    nodes.push({
                      id: `point_${point.id}`,
                      name: point.name,
                      symbolSize: 22,
                      category: 3,
                      itemStyle: { color: this.getDifficultyColor(point.difficulty) },
                      label: { show: true, fontSize: 10 },
                      data: { ...point, type: 'point' }
                    })

                    links.push({
                      source: `small_${module2.id}`,
                      target: `point_${point.id}`,
                      lineStyle: { width: 1, color: '#ccc' }
                    })
                  })
              }
            })
        }
      })

      const categories = [
        { name: '根节点', itemStyle: { color: '#667eea' } },
        { name: '一级模块', itemStyle: { color: '#5470c6' } },
        { name: '二级模块', itemStyle: { color: '#91cc75' } },
        { name: '知识点', itemStyle: { color: '#fac858' } }
      ]

      return {
        tooltip: {
          trigger: 'item',
          formatter: params => {
            if (params.data.data) {
              const d = params.data.data
              let html = `<div style="padding: 8px;">
                <strong>${d.name}</strong><br/>`
              if (d.description) {
                html += `<span style="color: #666;">${d.description}</span><br/>`
              }
              if (d.type === 'point' && d.difficulty) {
                const diffText = ['', '入门', '基础', '进阶', '高级'][d.difficulty] || ''
                html += `<span style="color: #E6A23C;">难度: ${diffText}</span><br/>`
              }
              if ((d.type === 'small' || d.type === 'point') && d.studyStatus !== undefined) {
                const statusText = ['未学', '学习中', '已学'][d.studyStatus] || '未学'
                html += `<span style="color: #409EFF;">状态: ${statusText}</span>`
              }
              if (d.type !== 'point') {
                html += `<br/><span style="color: #909399;">点击${d.expanded ? '收起' : '展开'}</span>`
              } else {
                html += `<br/><span style="color: #409EFF;">点击查看详情</span>`
              }
              html += '</div>'
              return html
            }
            return params.name
          }
        },
        legend: {
          data: categories.map(c => c.name),
          top: 10
        },
        series: [{
          type: 'graph',
          layout: 'force',
          data: nodes,
          links: links,
          categories: categories,
          roam: true,
          draggable: true,
          force: {
            repulsion: 400,
            edgeLength: [80, 180],
            gravity: 0.08
          },
          emphasis: {
            focus: 'adjacency',
            lineStyle: { width: 4 }
          },
          label: {
            position: 'inside',
            formatter: '{b}'
          },
          lineStyle: { curveness: 0.1 }
        }]
      }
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
        
        this.initChart()
      }
    },
    handleResize() {
      if (this.chart) {
        this.chart.resize()
      }
    },
    getModuleColor(index) {
      const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
      return colors[index % colors.length]
    },
    getStudyStatusColor(status) {
      const colors = ['#e0e0e0', '#409EFF', '#67C23A']
      return colors[status] || colors[0]
    },
    getDifficultyColor(difficulty) {
      const colors = ['', '#67C23A', '#409EFF', '#E6A23C', '#F56C6C']
      return colors[difficulty] || '#fac858'
    }
  }
}
</script>

<style scoped>
.knowledge-graph {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #303133;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.graph-container {
  flex: 1;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  min-height: 500px;
}

.chart {
  width: 100%;
  height: 100%;
  min-height: 500px;
}

.loading-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  z-index: 10;
}
</style>
