import {BookingRequestDTOBookingTypeEnum, BookingStatusDTOCurrentStatusEnum} from "@/api/raumreservierung-backend";
import {useBookingStatusConfig} from "@/composables/useBookingStatus.ts";
import { FALLBACK_CONFIG } from "@/constants/BookingStatus.ts";

export function useCalendarBookingColor() {
    const { resolveColor } = useBookingStatusConfig();
    const resolveCalendarColor = (status?: BookingStatusDTOCurrentStatusEnum, type?: BookingRequestDTOBookingTypeEnum) =>{
        if (!type || !status) {
            return FALLBACK_CONFIG.color;
        }

        if (type === BookingRequestDTOBookingTypeEnum.DEFAULT) {

            return resolveColor(status);
        }
        return type.toLowerCase();
    };

    return {
        resolveCalendarColor
    };
}
