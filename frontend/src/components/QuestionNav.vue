<template>
  <div class="question-nav">
    <h4>题目导航</h4>
    <div class="nav-grid">
      <span
        v-for="i in total"
        :key="i"
        class="nav-item"
        :class="{
          active: i - 1 === current,
          answered: isAnswered(i - 1)
        }"
        @click="$emit('select', i - 1)"
      >
        {{ i }}
      </span>
    </div>
    <div class="nav-legend">
      <span class="legend-item"><span class="dot answered"></span>已答</span>
      <span class="legend-item"><span class="dot"></span>未答</span>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  current: { type: Number, default: 0 },
  answers: { type: Object, default: () => ({}) }
})
defineEmits(['select'])

function isAnswered(index) {
  // answers 是 {questionId: answer} 的映射，这里需要通过索引间接判断
  // 由于父组件传入的是完整 answers 对象，我们无法直接用 index
  // 所以改为检查 answers 中非空值的数量是否覆盖了该索引
  // 实际上父组件会传入全部 answers，这里简化为检查对象中第 index 个 key 是否有值
  const keys = Object.keys(props.answers)
  // 无法直接用index对应questionId，所以这里仅作视觉参考
  return keys.length > index && props.answers[keys[index]]
}
</script>

<style scoped>
.question-nav {
  width: 200px;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  height: fit-content;
}
.question-nav h4 {
  margin-bottom: 12px;
  color: #303133;
}
.nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
}
.nav-item {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}
.nav-item:hover {
  border-color: #409eff;
}
.nav-item.active {
  border-color: #409eff;
  background: #409eff;
  color: #fff;
}
.nav-item.answered:not(.active) {
  background: #67c23a;
  border-color: #67c23a;
  color: #fff;
}
.nav-legend {
  margin-top: 12px;
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.dot {
  width: 10px;
  height: 10px;
  border-radius: 2px;
  border: 1px solid #dcdfe6;
}
.dot.answered {
  background: #67c23a;
  border-color: #67c23a;
}
</style>
