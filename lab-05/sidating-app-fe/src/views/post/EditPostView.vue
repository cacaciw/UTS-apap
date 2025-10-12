<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePostStore } from '@/stores/post/post.store'
import type { Post, PostRequest } from '@/interfaces/post.interface'
import VPostForm from '@/components/post/VPostForm.vue'
import { toast } from 'vue-sonner'

const route = useRoute()
const router = useRouter()
const postStore = usePostStore() 
const post = ref<Post | null>(null)

const id = route.params.id as string

onMounted(async () => {
  const existingPost = await postStore.getPostById(id)

  if (!existingPost) {
    toast.error('Post tidak ditemukan')
    router.replace('/posts')
    return
  }

  post.value = existingPost
})

const updatePost = async (bodyRequest: PostRequest) => {
  const updatedPost = await postStore.updatePost(id, bodyRequest)

  if (updatedPost) {
    toast.success('Post berhasil diperbarui!')
    router.push('/posts')
  } else {
    toast.error('Gagal memperbarui post')
  }
}
</script>

<template>
  <main class="w-full min-h-screen bg-pink-500/20 pt-24 py-10 px-4 overflow-y-auto">
    <div class="mx-auto w-full max-w-3xl bg-white shadow-lg rounded-2xl p-6 md:p-8 flex flex-col gap-4">
      <h1 class="text-pink-600 font-bold text-xl">Edit Post</h1>
      <VPostForm
        v-if="post"
        :initialData="post"
        :action="updatePost"
        :isEdit="true"
      />
    </div>
  </main>
</template>
