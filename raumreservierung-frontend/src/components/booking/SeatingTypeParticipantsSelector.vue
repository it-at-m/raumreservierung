<template>
  <v-select
    v-model="modelValue"
    v-bind="$attrs"
    :prepend-inner-icon="mdiSofaSingleOutline"
    :loading="getSeatingTypeLoading || loading"
    :items="itemsWithCapacity"
    item-value="id"
    :label="t('generics.select', { domain: t('domain.seatingType.header') })"
    variant="outlined"
    :disabled="getSeatingTypeLoading || loading"
    hide-details="auto"
    :suffix="
      t('components.seatingTypeParticipantsSelector.maxCapacity', {
        count: infoMaxCapacity,
      })
    "
  >
    <template #item="{ props: itemProps, item }">
      <v-list-item v-bind="itemProps">
        <template #title>
          {{ item.title }}
          <span class="text-medium-emphasis">
            {{
              t("common.format.braces", {
                content: t(
                  "components.seatingTypeParticipantsSelector.capacity",
                  {
                    count: item.capacity,
                  }
                ),
              })
            }}
          </span>
        </template>
      </v-list-item>
    </template>
  </v-select>
</template>

<script setup lang="ts">
import { mdiSofaSingleOutline } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import { useGetAllSeatingTypes } from "@/composables/api/useSeatingApi.ts";
import type { SeatingCapacityRequestDTO } from "@/api/raumreservierung-backend";

const { t } = useI18n();

const { data: allSeatingTypes, isPending: getSeatingTypeLoading } =
  useGetAllSeatingTypes();

const modelValue = defineModel<string>();

const { availableSeatingCapacities = [], initialSeatingTypeId } = defineProps<{
  loading?: boolean;
  availableSeatingCapacities?: SeatingCapacityRequestDTO[] | undefined;
  infoMaxCapacity?: number;
  initialSeatingTypeId?: string;
}>();

const itemsWithCapacity = computed(() =>
  (allSeatingTypes.value ?? []).flatMap((seatingType) => {
    if (!seatingType.isActive && seatingType.id !== initialSeatingTypeId) {
      return [];
    }

    const capacity = availableSeatingCapacities.find(
      (rsc) => rsc.seatingTypeId === seatingType.id
    )?.capacity;

    if (!capacity) {
      return [];
    }

    return [
      {
        ...seatingType,
        title: seatingType.name,
        capacity,
      },
    ];
  })
);
</script>

<style scoped></style>
