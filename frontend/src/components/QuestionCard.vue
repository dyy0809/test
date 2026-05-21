<template>
  <div class="question-card">
    <h3 class="question-content">{{ question.content }}</h3>
    <SingleChoice
      v-if="question.type === 'SINGLE_CHOICE'"
      :options="question.options"
      :modelValue="modelValue"
      @update:modelValue="$emit('update:modelValue', $event)"
    />
    <MultipleChoice
      v-else-if="question.type === 'MULTIPLE_CHOICE'"
      :options="question.options"
      :modelValue="modelValue"
      @update:modelValue="$emit('update:modelValue', $event)"
    />
    <TrueFalse
      v-else-if="question.type === 'TRUE_FALSE'"
      :modelValue="modelValue"
      @update:modelValue="$emit('update:modelValue', $event)"
    />
    <FillBlank
      v-else-if="question.type === 'FILL_IN_BLANK'"
      :modelValue="modelValue"
      @update:modelValue="$emit('update:modelValue', $event)"
    />
  </div>
</template>

<script setup>
import SingleChoice from './SingleChoice.vue'
import MultipleChoice from './MultipleChoice.vue'
import TrueFalse from './TrueFalse.vue'
import FillBlank from './FillBlank.vue'

defineProps({
  question: { type: Object, required: true },
  modelValue: { type: String, default: '' }
})
defineEmits(['update:modelValue'])
</script>

<style scoped>
.question-card {
  min-height: 200px;
}
.question-content {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 20px;
  color: #303133;
}
</style>
