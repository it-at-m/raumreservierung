import {BookingRequestDTOBookingTypeEnum, BookingStatusDTOCurrentStatusEnum} from "@/api/raumreservierung-backend";
import {useBookingStatusConfig} from "@/composables/useBookingStatus.ts";
import { FALLBACK_CONFIG } from "@/constants/BookingStatus.ts";

export function useCalendarBookingColor(
    status?: BookingStatusDTOCurrentStatusEnum,
    type?: BookingRequestDTOBookingTypeEnum
) {
    if (!type || !status) {
        return FALLBACK_CONFIG.color;
    }

    if (type === BookingRequestDTOBookingTypeEnum.DEFAULT) {
        const { config } = useBookingStatusConfig(
            () => status
        );
        return config.value.color;
    }
    return type.toLowerCase();
}
