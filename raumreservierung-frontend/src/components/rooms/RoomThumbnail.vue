<template>
  <v-card
    height="250"
    :disabled="!room.isActive"
    :loading="pictureLoading"
  >
    <template #default>
      <div
        class="w-100 h-75 d-flex justify-center align-center bg-grey-lighten-4"
      >
        <v-img
          v-if="pictureUrl"
          :src="pictureUrl"
          class="h-100"
          cover
        />
        <v-icon
          v-else
          size="70"
          color="accent"
          :icon="mdiImage"
        />
        <v-chip
          class="position-absolute"
          style="top: 8px; left: 8px"
          variant="flat"
          :prepend-icon="mdiAccountGroup"
        >
          {{ room.capacity }}
        </v-chip>
      </div>
    </template>
    <template #actions>
      <v-card-title>{{ room.name }} </v-card-title>
    </template>
  </v-card>
</template>

<script setup lang="ts">
import type { RoomListResponseDTO } from "@/api/raumreservierung-backend";

import { mdiAccountGroup, mdiImage } from "@mdi/js";
import { useObjectUrl } from "@vueuse/core";

import { useGetFile } from "@/composables/api/useFileAttachmentApi.ts";

const { data: pictureData, isLoading: pictureLoading } = useGetFile(
  () => room.pictureId
);

const pictureUrl = useObjectUrl(pictureData);

const { room } = defineProps<{
  room: RoomListResponseDTO;
}>();
</script>
