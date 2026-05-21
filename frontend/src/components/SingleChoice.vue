<template>
  <el-radio-group :model-value="modelValue" @update:model-value="$emit('update:modelValue', $event)">
    <el-radio
      v-for="(option, index) in options"
      :key="index"
      :value="optionLabel(index)"
      class="option-item"
    >
      {{ option }}
    </el-radio>
  </el-radio-group>
</template>

<script setup>
defineProps({
  options: { type: Array, default: () => [] },
  modelValue: { type: String, default: '' }
})
defineEmits(['update:modelValue'])

function optionLabel(index) {
  return String.fromCharCode(65 + index) // A, B, C, D...
}
</script>

<style scoped>
.option-item {
  display: block;
  margin-bottom: 12px;
}
</style>
