<script setup lang="ts">
import { computed, defineProps, defineEmits } from 'vue'
import { usePostStore } from '@/stores/post/post.store'
import VButton from '@/components/common/VButton.vue'
import { toast } from 'vue-sonner'

const props = defineProps<{
  postId: string
  userId: string
  likes: string[]
}>()

const emit = defineEmits<{
  likeToggled: [updatedLikes: string[]]
}>()

const store = usePostStore()

// Computed states
const isLiked = computed(() => props.likes.includes(props.userId))
const likeCount = computed(() => props.likes.length)

const toggleLike = async () => {
  if (!props.postId) {
    toast.error('Post ID missing')
    return
  }
  if (!props.userId) {
    toast.error('User not selected')
    return
  }

  try {
    const ok = await store.likePost(props.postId, props.userId)
    if (ok) {
      // ✅ Fetch the updated likes from backend instead of local changes
      const updatedPost = await store.getPostById(props.postId)
      if (updatedPost) {
        emit('likeToggled', updatedPost.likes)
      }
    } else {
      toast.error('Failed to toggle like')
    }
  } catch (err) {
    toast.error('Error while toggling like')
  }
}
</script>

<template>
  <VButton @click="toggleLike" class="bg-pink-600 hover:bg-pink-700 text-white">
    <span v-if="isLiked">💖</span>
    <span v-else>🤍</span>
    <span class="ml-2">{{ likeCount }}</span>
  </VButton>
</template>
