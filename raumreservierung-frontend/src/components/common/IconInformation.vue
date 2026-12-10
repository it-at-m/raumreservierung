<template>
  <div class="d-flex align-center">
    <v-icon
      :icon="icon"
      class="mr-2"
    />
    <a
      v-if="href"
      :href="href"
      class="text-decoration-none text-medium-emphasis"
    >
      {{ text }}
    </a>
    <span v-else>{{ text }}</span>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  icon?: string;
  text?: string;
  href?: string;
}>();
</script>

<style scoped></style>
