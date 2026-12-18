<template>
  <v-input
    :model-value="modelValue"
    :rules="rules"
    hide-details="auto"
    class="w-100 seating-capacity-input"
  >
    <template #default="{ isValid }">
      <card-form
        :subtitle="t('domain.seatingType.header')"
        :loading="getAllSeatingTypesLoading"
        class="w-100"
        :class="{
          'card-form--error': isValid.value !== null && !isValid.value,
        }"
      >
        <template #text>
          <v-list density="compact">
            <v-list-item
              v-for="seatCap in combinedSeatingTypesCapacities"
              :key="seatCap.id"
              class="mb-2"
              rounded
            >
              <template #default>
                <seating-capacity-editor
                  :model-value="seatCap"
                  :max-room-capacity="maxRoomCapacity"
                  :room-id="roomId"
                  :selectable-seating-types="filteredSeatingTypes"
                  @update:model-value="(el) => handleUpdate(el, seatCap.id)"
                  @delete="handleRemove"
                />
              </template>
            </v-list-item>
            <v-list-item
              v-if="filteredSeatingTypes && filteredSeatingTypes.length > 0"
            >
              <template #default>
                <seating-capacity-editor
                  :model-value="newSeatCap"
                  :max-room-capacity="maxRoomCapacity"
                  :room-id="roomId"
                  :selectable-seating-types="filteredSeatingTypes"
                  @update:model-value="(el) => handleUpdate(el, undefined)"
                />
              </template>
            </v-list-item>
          </v-list>
        </template>
        <template #actions>
          <div class="w-100 d-flex justify-end">
            <v-dialog persistent>
              <template #activator="{ props: activatorProps }">
                <base-button
                  v-bind="activatorProps"
                  class="mb-2 mr-2"
                  secondary
                  :prepend-icon="mdiPlus"
                  :text="
                    t('generics.add', {
                      domain: t('domain.seatingType.header'),
                    })
                  "
                />
              </template>
              <template #default="{ isActive }">
                <room-resource-management-card
                  :item-list="seatingTypes"
                  :loading="
                    getAllSeatingTypesLoading || createSeatingTypeLoading
                  "
                  :domain="t('domain.seatingType.header')"
                  @close="isActive.value = false"
                  @create="handleCreate"
                />
              </template>
            </v-dialog>
          </div>
        </template>
      </card-form>
    </template>
  </v-input>
</template>

<script setup lang="ts">
import type { SeatingCapacityRequestDTO } from "@/api/raumreservierung-backend";
import type { SeatingTypeWithCapacity } from "@/types/SeatingTypeWithCapacity.ts";

import { mdiPlus } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import BaseButton from "@/components/common/buttons/BaseButton.vue";
import CardForm from "@/components/common/CardForm.vue";
import RoomResourceManagementCard from "@/components/rooms/RoomResourceManagementCard.vue";
import SeatingCapacityEditor from "@/components/rooms/SeatingCapacityEditor.vue";
import {
  useCreateSeatingType,
  useGetAllSeatingTypes,
} from "@/composables/api/useSeatingApi.ts";

const modelValue = defineModel<SeatingCapacityRequestDTO[]>({
  required: true,
});

const newSeatCap = ref<SeatingTypeWithCapacity | undefined>();

const { maxRoomCapacity = -1, roomId } = defineProps<{
  maxRoomCapacity?: number;
  roomId?: string;
  rules?: Array<(value: SeatingCapacityRequestDTO[]) => boolean | string>;
}>();

const { data: seatingTypes, isPending: getAllSeatingTypesLoading } =
  useGetAllSeatingTypes();

const { mutateAsync: createSeatingType, isPending: createSeatingTypeLoading } =
  useCreateSeatingType();

const { t } = useI18n();

const combinedSeatingTypesCapacities = computed(() => {
  if (seatingTypes.value) {
    return modelValue.value.map((seatCap) => {
      const seatType = seatingTypes.value?.find(
        (el) => el.id === seatCap.seatingTypeId
      );

      return {
        ...seatType,
        capacity: seatCap.capacity,
      } as SeatingTypeWithCapacity;
    });
  }
  return [];
});

const filteredSeatingTypes = computed(() =>
  seatingTypes.value?.filter(
    (seatType) =>
      seatType.isActive &&
      !modelValue.value.some((seatCap) => seatCap.seatingTypeId === seatType.id)
  )
);

const handleUpdate = (
  value: SeatingTypeWithCapacity | undefined,
  originalId: string | undefined
) => {
  if (!value?.id) {
    return;
  }

  if (!originalId) {
    // create
    modelValue.value = [
      ...modelValue.value,
      {
        seatingTypeId: value.id,
        capacity: value.capacity,
      },
    ];
    newSeatCap.value = undefined;
  } else {
    // update
    const index = modelValue.value.findIndex(
      (el) => el.seatingTypeId === originalId
    );
    const tmpArr = [...modelValue.value];

    tmpArr[index] = {
      seatingTypeId: value.id,
      capacity: value.capacity,
    };
    modelValue.value = tmpArr;
  }
};

const handleRemove = (toRemove: SeatingTypeWithCapacity) => {
  modelValue.value = modelValue.value.filter(
    (sc) => sc.seatingTypeId !== toRemove.id
  );
};

const handleCreate = async (newItemName: string) => {
  await createSeatingType({
    seatingTypeRequestDto: {
      name: newItemName,
      description: "",
      isActive: true,
    },
  });
};
</script>

<style scoped>
.seating-capacity-input :deep(.v-input__details) {
  padding-inline-start: 16px;
}

.card-form--error {
  outline: 1px solid rgb(var(--v-theme-error));
  outline-offset: -1px;
}

.card-form--error :deep(.v-card-title),
.card-form--error :deep(.v-card-subtitle),
.card-form--error :deep(.card-form__title) {
  color: rgb(var(--v-theme-error));
}

.card-form--error :deep(.v-field--variant-outlined .v-field__outline) {
  --v-field-border-opacity: 1;
  color: rgb(var(--v-theme-error));
}
.card-form--error :deep(.v-field__input::placeholder),
.card-form--error :deep(.v-field__input input::placeholder),
.card-form--error :deep(.v-field__input textarea::placeholder) {
  color: rgb(var(--v-theme-error));
  opacity: 1;
}
</style>
