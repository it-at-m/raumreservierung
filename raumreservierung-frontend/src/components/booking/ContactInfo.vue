<template>
  <icon-information
    v-if="name"
    :icon="mdiCardAccountDetails"
    :text="name"
    class="text-medium-emphasis"
  />
  <icon-information
    :icon="mdiEmail"
    :text="email"
    :href="`mailto:${email}`"
    class="text-medium-emphasis"
  />
  <icon-information
    v-if="phone"
    :icon="mdiPhone"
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
import { mdiCardAccountDetails, mdiDomain, mdiEmail, mdiPhone } from "@mdi/js";
import IconInformation from "@/components/common/IconInformation.vue";

defineProps<{
  name?: string | null;
  organisation?: string | null;
  email: string;
  phone?: string | null;
}>();
</script>
