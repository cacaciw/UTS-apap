<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'
import { usePostStore } from '@/stores/post/post.store'
import VButton from '@/components/common/VButton.vue'
import { toast } from 'vue-sonner'

const props = defineProps<{ id: string }>()
const store = usePostStore()
const emit = defineEmits<{ (e: 'deleted'): void }>()

const handleDelete = async () => {
  try {
    const removed = await store.deletePost(props.id)
    if (removed) {
      toast.success('Post deleted successfully')
      emit('deleted')
    } else {
      toast.error('Failed to delete post')
    }
  } catch (error) {
    toast.error('An error occurred while deleting the post')
  }
}
</script>

<template>
  <VButton @click="handleDelete" class="bg-red-600 hover:bg-red-700 text-white">Delete</VButton>
</template>
