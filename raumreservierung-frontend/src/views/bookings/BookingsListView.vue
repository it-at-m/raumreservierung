<template>
  <base-view
    :header-text="
      t('generics.manage', { domain: t('domain.booking.header', { count: 2 }) })
    "
  >
    <template #headerActions>
      <div class="d-flex ga-2">
        <rr-dialog-button
          :icon="mdiExport"
          :text="t('components.exportBookingsCard.confirm')"
          :content="ExportBookingsCard"
          :visible="canEditBookings"
        />
        <rr-dialog-button
          :icon="mdiCalendarExportOutline"
          :text="t('components.exportWeekScheduleCard.confirm')"
          :content="ExportWeekScheduleCard"
          :visible="canEditBookings"
        />
      </div>
    </template>
    <template #default>
      <booking-filter-panel
        v-model:room-id="roomId"
        v-model:status-filter="statusFilter"
        v-model:start="start"
        v-model:end="end"
        v-model:booked-for-id="bookedForId"
        v-model:title="title"
        :show-inactive-rooms="canEditBookings"
        :get-status-group-key="getStatusGroupKey"
        @updated:filters="applyFilters"
      />
      <v-card
        :title="t('views.bookingListView.tableTitle')"
        class="mt-6"
      >
        <template #text>
          <v-data-table-server
            v-model:sort-by="sortBy"
            v-model:page="page"
            v-model:items-per-page="itemsPerPage"
            :headers="headers"
            :items="bookingsPage?.content || []"
            :items-length="bookingsPage?.page?.totalElements || 0"
            :items-per-page-options="[10, 25, 50, 100]"
            :loading="getBookingsLoading"
            @update:options="displayOptions"
            @click:row="handleRowClick"
          >
            <template #[`item.status`]="{ item }">
              <status-chip
                :status="item.status?.currentStatus"
                variant="text"
              />
            </template>
            <template #[`item.hasEquipment`]="{ item }">
              <v-icon :icon="item.hasEquipment ? mdiCheck : mdiMinus" />
            </template>
            <template #[`item.schedule.appointmentStart`]="{ item }">
              <span
                v-if="
                  dateEquals(
                    item.schedule.occupancyStart,
                    item.schedule.occupancyEnd
                  )
                "
              >
                {{
                  t("common.format.dateSingle", {
                    date: useDateFormat(
                      item.schedule.occupancyStart,
                      DATE_FORMAT_DDMMYY
                    ).value,
                  })
                }}
              </span>

              <span v-else>
                {{
                  t("common.format.dateRange", {
                    start: useDateFormat(
                      item.schedule.occupancyStart,
                      DATE_FORMAT_DDMMYY
                    ).value,
                    end: useDateFormat(
                      item.schedule.occupancyEnd,
                      DATE_FORMAT_DDMMYY
                    ).value,
                  })
                }}
              </span>
            </template>
            <template #[`item.schedule.occupancyStart`]="{ item }">
              <span>
                {{
                  t("common.format.dateRange", {
                    start: useDateFormat(
                      item.schedule.occupancyStart,
                      TIME_FORMAT_HHMM
                    ).value,
                    end: useDateFormat(
                      item.schedule.occupancyEnd,
                      TIME_FORMAT_HHMM
                    ).value,
                  })
                }}
              </span>
            </template>
            <template #[`item.bookedBy`]="{ item }">
              <span>
                {{ item.bookedFor.firstName }} {{ item.bookedFor.lastName }}
              </span>
            </template>
            <template #[`item.hasNote`]="{ item }">
              <v-icon :icon="item.hasNote ? mdiCheck : mdiMinus" />
            </template>
            <template #[`item.actions`]="{ item }">
              <rr-button-group>
                <action-button
                  :disabled="
                    !isBookingEditable(item) || isLeseberechtigtAndAllBookings
                  "
                  type="edit"
                  @click="
                    router.push({
                      name: isMyBooking
                        ? ROUTES.MY_BOOKINGS_EDIT
                        : ROUTES.BOOKINGS_EDIT,
                      params: { id: item.id },
                    })
                  "
                />
                <action-button
                  :disabled="
                    !isBookingEditable(item) || isLeseberechtigt
                  "
                  :icon="mdiCalendarEditOutline"
                  @click="
                    router.push({
                      name: ROUTES.BOOKINGS_CALENDAR,
                      params: { id: item.id },
                    })
                  "
                />
              </rr-button-group>
            </template>
          </v-data-table-server>
        </template>
      </v-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type {
  BookingListResponseDTO,
  BookingStatusDTOCurrentStatusEnum,
} from "@/api/raumreservierung-backend";
import type { SortItem } from "@/types/SortItem";
import type { TableHeader } from "@/types/TableHeader.ts";

import {
  mdiCalendarEditOutline,
  mdiCalendarExportOutline,
  mdiCheck,
  mdiExport,
  mdiMinus,
} from "@mdi/js";
import { useDateFormat } from "@vueuse/core";
import { useRouteQuery } from "@vueuse/router";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";

import BookingFilterPanel from "@/components/booking/BookingFilterPanel.vue";
import ExportBookingsCard from "@/components/booking/ExportBookingsCard.vue";
import StatusChip from "@/components/booking/StatusChip.vue";
import BaseView from "@/components/common/BaseView.vue";
import ActionButton from "@/components/common/buttons/ActionButton.vue";
import RrButtonGroup from "@/components/common/buttons/rrButtonGroup.vue";
import { useGetBookings } from "@/composables/api/useBookingsApi.ts";
import {
  useBookingStatusConfig,
  useIsBookingEditable,
} from "@/composables/useBookingStatus.ts";
import { useIsPrivileged } from "@/composables/useIsPrivileged.ts";
import { DATE_FORMAT_DDMMYY, TIME_FORMAT_HHMM } from "@/constants.ts";
import { ROUTES } from "@/types/Routes.ts";
import { dateEquals, toEndofDay, toStartOfDay } from "@/util/timeUtil.ts";
import ExportWeekScheduleCard from "@/components/booking/ExportWeekScheduleCard.vue";
import RrDialogButton from "@/components/common/buttons/rrDialogButton.vue";
import { useUserStore } from "@/stores/user.ts";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const { getStatusGroupKey, expandStatus, statusGroups } =
  useBookingStatusConfig();
const isBookingEditable = useIsBookingEditable();

const { t } = useI18n();

const isMyBooking = computed(() => route.name === ROUTES.MY_BOOKINGS_LIST);

//Hot Fix until DIRRNEU-268---------------------------------------------------------------------------------------------
const isAllBookings = computed(() => route.name === ROUTES.BOOKINGS_LIST);
const isLeseberechtigtAndAllBookings = computed(
  () =>
    isAllBookings.value && isLeseberechtigt.value
);
const isLeseberechtigt = computed(
    () => userStore.user.user_roles?.includes("leseberechtigt")
);
//----------------------------------------------------------------------------------------------------------------------

const canEditBookings = useIsPrivileged("bookings:manage");

// ####### Page Filter and Options #########
const bookedForId = useRouteQuery("bookedForId", undefined);
const title = useRouteQuery<string | undefined>("title", undefined);
const roomId = useRouteQuery("roomId", undefined);

const page = useRouteQuery("page", 1, { transform: Number });
const itemsPerPage = useRouteQuery("itemsPerPage", 10, { transform: Number });

const dateTransform = {
  get: (v: string | null) => (v ? new Date(v) : undefined),
  set: (v: Date | undefined): string | null => (v ? v.toISOString() : null),
};

const start = useRouteQuery("start", new Date().toISOString(), {
  transform: dateTransform,
});
const end = useRouteQuery("end", undefined, {
  transform: dateTransform,
});

const statusFilter = useRouteQuery<string, BookingStatusDTOCurrentStatusEnum[]>(
  "status",
  "",
  {
    transform: {
      get: (v) => {
        const keys = v ? v.split(",") : [];
        return keys.flatMap((key) => {
          const status = statusGroups.value.find((g) => g.key === key)
            ?.status[0];
          return status ? [status] : [];
        });
      },
      set: (v) =>
        [...new Set(v.map((status) => getStatusGroupKey(status)))].join(","),
    },
  }
);

const requestStatus = computed(() => expandStatus(statusFilter.value));

const sortBy = useRouteQuery<string | undefined, SortItem[]>(
  "sort",
  undefined,
  {
    transform: {
      get: (v) => {
        if (!v) {
          return [];
        }

        const parts = v.split(",");
        const key = parts[0];
        const order = parts[1];

        return !key
          ? []
          : [
              {
                key,
                order: order === "desc" ? "desc" : "asc",
              },
            ];
      },
      set: (v) => {
        return !v[0] ? undefined : `${v[0].key},${v[0].order}`;
      },
    },
  }
);

// ####### Page Filter and Options #########

const {
  call: getBookings,
  data: bookingsPage,
  loading: getBookingsLoading,
} = useGetBookings();

const handleRowClick = (
  event: PointerEvent,
  { item }: { item: BookingListResponseDTO }
) => {
  router.push({
    name: isMyBooking.value
      ? ROUTES.MY_BOOKINGS_DETAILS
      : ROUTES.BOOKINGS_DETAILS,
    params: { id: item.id },
  });
};

const applyFilters = () => {
  // Changing the page will trigger a fetchPage sometimes
  page.value = 1;

  fetchPage();
};

const displayOptions = () => {
  fetchPage();
};

const fetchPage = async () => {
  const firstSort = sortBy.value[0];
  const sort = firstSort ? [`${firstSort.key},${firstSort.order}`] : [];

  await getBookings({
    page: (page.value ?? 1) - 1,
    size: itemsPerPage.value,
    sort,
    roomId: roomId.value,
    start: start.value ? new Date(toStartOfDay(start.value)) : undefined,
    end: end.value ? new Date(toEndofDay(end.value)) : undefined,
    self: isMyBooking.value,
    status: requestStatus.value,
    bookedForId: bookedForId.value,
    title: title.value,
  });
};

const headers = computed(
  () =>
    [
      {
        title: "Status",
        value: "status",
        sortable: true,
      },
      { title: "Raumname", value: "room.name" },
      { title: "Teilnehmende", value: "participantCount", align: "center" },
      { title: "Veranstaltung", value: "title" },
      { title: "Datum", value: "schedule.appointmentStart", sortable: true },
      { title: "Uhrzeit", value: "schedule.occupancyStart", sortable: true },
      { title: "Gebucht für", value: "bookedBy", sortable: true },
      { title: "Ausstattung", value: "hasEquipment", align: "center" },
      { title: "Bemerkung", value: "hasNote", align: "center" },
      ...(canEditBookings
        ? [
            {
              title: t("common.action", { count: 2 }),
              value: "actions",
              width: "1%",
              align: "center",
            },
          ]
        : []),
    ] as TableHeader<BookingListResponseDTO>[]
);
</script>

<style scoped></style>
