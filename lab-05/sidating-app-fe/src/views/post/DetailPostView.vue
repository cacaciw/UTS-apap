<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePostStore } from '@/stores/post/post.store'
import { useUserProfileStore } from '@/stores/profile/profile.store'
import VButton from '@/components/common/VButton.vue'
import type { Post } from '@/interfaces/post.interface'
import { toast } from 'vue-sonner'
import VLikeButton from '@/components/post/VLikeButton.vue'
import VDeletePostButton from '@/components/post/VDeletePostButton.vue'
import VDropdown from '@/components/common/VDropdown.vue'

const route = useRoute()
const router = useRouter()
const store = usePostStore()
const profileStore = useUserProfileStore()

const post = ref<Post | null>(null)
const selectedUser = ref<{ id: string; name: string } | null>(null)

// ✅ Fetch post (with likes from backend)
const fetchPost = async () => {
  const postId = route.params.id as string
  const fetchedPost = await store.getPostById(postId)
  if (!fetchedPost) {
    toast.error('Post not found')
    router.push('/posts')
    return
  }
  post.value = fetchedPost
}

const handleDeleted = () => {
  toast.success('Post deleted')
  router.push('/posts')
}

onMounted(async () => {
  await profileStore.fetchProfiles()
  await fetchPost()
})


const likedUsers = computed(() => {
  if (!post.value) return []
  return profileStore.profiles.filter(p =>
    post.value!.likes.includes(p.name)
  )
})




const handleLikeToggled = async () => {
  if (!post.value) return
  const updated = await store.getPostById(post.value.id)
  if (updated) post.value = updated
}
</script>

<template>
  <main
    v-if="post"
    class="w-full min-h-screen bg-pink-500/20 pt-24 py-10 px-4 overflow-y-auto"
  >
    <div
      class="mx-auto w-full max-w-3xl bg-white shadow-lg rounded-2xl p-6 md:p-8 flex flex-col gap-4"
    >
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-pink-600 font-bold text-xl">Post Details</h1>
        <div class="flex gap-2">
          <VButton @click="router.back()" class="bg-slate-600 hover:bg-slate-700 text-white">
            Back
          </VButton>
          <VButton
            @click="router.push(`/posts/edit/${post.id}`)"
            class="bg-yellow-600 hover:bg-yellow-700 text-white"
          >
            Edit
          </VButton>
          <VDeletePostButton :id="post.id" :confirm="true" @deleted="handleDeleted" />
        </div>
      </div>

      <!-- Post image -->
      <img
        :src="post.imageUrl"
        :alt="post.caption"
        class="w-full rounded-lg object-cover max-h-[600px]"
      />

      <!-- Post details -->
      <div class="flex flex-col gap-3">
        <div class="flex justify-between items-center">
          <span class="font-bold text-lg">{{ post.userName ?? post.userId }}</span>
          <span class="text-gray-500">{{ new Date(post.createdAt).toLocaleDateString() }}</span>
        </div>

        <p class="text-gray-700">{{ post.caption }}</p>

        <!-- Like section -->
        <div v-if="post && post.id" class="flex items-center gap-4 mt-4">
          <VDropdown :label="selectedUser ? selectedUser.name : 'Select User'">
            <div
              v-for="u in profileStore.profiles"
              :key="u.id"
              class="px-4 py-2 hover:bg-gray-100 cursor-pointer"
              @click="selectedUser = u"
            >
              {{ u.name }}
            </div>
          </VDropdown>

          <VLikeButton
            v-if="selectedUser"
            :post-id="post.id"
            :user-id="selectedUser.id"
            :likes="post.likes"
            @likeToggled="handleLikeToggled"
          />

          <span v-else class="text-gray-500 text-sm">Select a user to like</span>
        </div>

        <!-- 👇 List users who liked -->
        <div v-if="likedUsers.length" class="mt-6 border-t pt-4">
          <h2 class="text-lg font-semibold text-pink-600 mb-2">Liked by:</h2>
          <ul class="flex flex-wrap gap-2">
            <li
              v-for="user in likedUsers"
              :key="user.id"
              class="bg-pink-100 text-pink-700 px-3 py-1 rounded-full text-sm"
            >
              {{ user.name }}
            </li>
          </ul>
        </div>
        <div v-else class="mt-6 border-t pt-4 text-gray-500 text-sm">
          No likes yet.
        </div>
      </div>
    </div>
  </main>
</template>
