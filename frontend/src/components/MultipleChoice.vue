<template>
  <el-checkbox-group :model-value="selectedArray" @update:model-value="onCheck">
    <el-checkbox
      v-for="(option, index) in options"
      :key="index"
      :value="optionLabel(index)"
      class="option-item"
    >
      {{ option }}
    </el-checkbox>
  </el-checkbox-group>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  options: { type: Array, default: () => [] },
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

// 将逗号分隔的字符串转为数组
const selectedArray = computed(() => {
  if (!props.modelValue) return []
  return props.modelValue.split(',').filter(s => s.trim())
})

function optionLabel(index) {
  return String.fromCharCode(65 + index)
}

function onCheck(val) {
  emit('update:modelValue', val.join(','))
}
</script>

<style scoped>
.option-item {
  display: block;
  margin-bottom: 12px;
}
</style>
