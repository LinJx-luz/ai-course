<template>
  <div class="roadmap-page">
    <LearningRoadmap />
  </div>
</template>

<script>
import LearningRoadmap from '@/components/LearningRoadmap.vue'

export default {
  name: 'RoadmapPage',
  components: {
    LearningRoadmap
  }
}
</script>

<style scoped>
.roadmap-page {
  min-height: calc(100vh - 60px);
}
</style>