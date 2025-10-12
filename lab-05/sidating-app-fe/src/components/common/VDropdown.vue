<script setup lang="ts">
import { ref } from 'vue'

defineProps<{
  label: string
}>()

const isOpen = ref(false)

const toggleDropdown = () => {
  isOpen.value = !isOpen.value
}

const closeDropdown = () => {
  isOpen.value = false
}

defineExpose({ closeDropdown })
</script>

<template>
  <div class="relative inline-block text-left w-full">
    <button
      @click="toggleDropdown"
      type="button"
      class="inline-flex justify-between w-full rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 focus:outline-none"
    >
      {{ label }}
      <svg
        class="ml-2 h-5 w-5"
        :class="{ 'rotate-180': isOpen }"
        xmlns="http://www.w3.org/2000/svg"
        viewBox="0 0 20 20"
        fill="currentColor"
      >
        <path
          fill-rule="evenodd"
          d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 111.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z"
          clip-rule="evenodd"
        />
      </svg>
    </button>

    <!-- Backdrop -->
    <div
      v-if="isOpen"
      @click="closeDropdown"
      class="fixed inset-0 z-10"
    ></div>

    <!-- Dropdown Menu -->
    <div
      v-if="isOpen"
      class="origin-top-left absolute left-0 mt-2 w-full rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5 z-20 max-h-60 overflow-y-auto"
      @click="closeDropdown"
    >
      <div class="py-1">
        <slot></slot>
      </div>
    </div>
  </div>
</template>