<script setup>
defineProps({
  garages: { type: Array, required: true },
  modelValue: { type: String, required: true },
})

defineEmits(['update:modelValue'])
</script>

<template>
  <label v-if="garages.length > 1" class="garage-selector">
    <span>Garage</span>
    <select
      :value="modelValue"
      class="select-control"
      aria-label="Select garage"
      @change="$emit('update:modelValue', $event.target.value)"
    >
      <option v-for="garage in garages" :key="garage.garageId" :value="garage.garageId">
        {{ garage.name }}
      </option>
    </select>
  </label>
</template>
