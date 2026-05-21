<template>
  <el-radio-group :model-value="modelValue" @update:model-value="$emit('update:modelValue', $event)">
    <el-radio value="TRUE" class="option-item">正确</el-radio>
    <el-radio value="FALSE" class="option-item">错误</el-radio>
  </el-radio-group>
</template>

<script setup>
defineProps({
  modelValue: { type: String, default: '' }
})
defineEmits(['update:modelValue'])
</script>

<style scoped>
.option-item {
  display: block;
  margin-bottom: 12px;
}
</style>
