<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import VInput from '@/components/common/VInput.vue'
import VTextArea from '@/components/common/VTextArea.vue'
import VButton from '@/components/common/VButton.vue'
import VDropdown from '@/components/common/VDropdown.vue'
import type { PropType } from 'vue'
import type { PostRequest } from '@/interfaces/post.interface'
import { useUserProfileStore } from '@/stores/profile/profile.store'

const props = defineProps({
  action: {
    type: Function as PropType<(data: PostRequest) => Promise<void>>,
    required: true
  },
  initialData: {
    type: Object as PropType<Partial<PostRequest>>,
    default: () => ({})
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

const formData = reactive<PostRequest>({
  userId: props.initialData.userId || '',
  imageUrl: props.initialData.imageUrl || '',
  caption: props.initialData.caption || ''
})

const profileStore = useUserProfileStore()
const selectedUserName = ref('Pilih User')
const dropdownRef = ref<InstanceType<typeof VDropdown> | null>(null)

onMounted(async () => {
  await profileStore.fetchProfiles()
  const current = profileStore.profiles.find(p => p.id === formData.userId)
  if (current) selectedUserName.value = current.name
})

const selectUser = (userId: string, userName: string) => {
  formData.userId = userId
  selectedUserName.value = userName
  // Close dropdown after selection
  if (dropdownRef.value) {
    dropdownRef.value.closeDropdown()
  }
}

const handleSubmit = async () => {
  if (!formData.userId) {
    alert('Please select a user')
    return
  }
  await props.action(formData)
}
</script>

<template>
  <form @submit.prevent="handleSubmit" class="flex flex-col gap-4">
    <div class="flex flex-col gap-1">
      <label class="text-sm font-medium text-gray-700">User</label>
      <VDropdown ref="dropdownRef" :label="selectedUserName">
        <button
          v-for="u in profileStore.profiles"
          :key="u.id"
          type="button"
          class="w-full text-left px-4 py-2 text-sm hover:bg-gray-100"
          @click.stop="selectUser(u.id, u.name)"
        >
          {{ u.name }}
        </button>
      </VDropdown>
    </div>

    <VInput
      v-model="formData.imageUrl"
      id="imageUrl"
      name="imageUrl"
      label="Image URL"
      required
    />

    <VTextArea
      v-model="formData.caption"
      id="caption"
      name="caption"
      label="Caption"
      required
    />

    <div class="flex justify-end gap-2">
      <VButton type="submit" class="bg-pink-600 hover:bg-pink-700 text-white">
        {{ isEdit ? 'Update' : 'Create' }} Post
      </VButton>
    </div>
  </form>
</template>