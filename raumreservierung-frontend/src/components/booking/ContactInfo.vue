<template>
  <icon-information
    :icon="mdiEmailOutline"
    :text="email"
    :href="`mailto:${email}`"
    class="text-medium-emphasis"
  />
  <icon-information
    v-if="phone"
    :icon="mdiPhoneOutline"
    :text="phone"
    :href="`tel:${phone}`"
    class="text-medium-emphasis"
  />
  <icon-information
    v-if="organisation"
    :icon="mdiDomain"
    :text="organisation"
    class="text-medium-emphasis"
  />
</template>

<script setup lang="ts">
import { mdiDomain, mdiEmailOutline, mdiPhoneOutline } from "@mdi/js";
import IconInformation from "@/components/common/IconInformation.vue";

defineProps<{
  organisation?: string | null;
  email: string;
  phone?: string | null;
}>();
</script>
