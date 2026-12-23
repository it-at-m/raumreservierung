package de.muenchen.raumreservierung.export;

import de.muenchen.raumreservierung.booking.history.BookingHistory;
import de.muenchen.raumreservierung.booking.history.BookingHistoryFieldName;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper
public interface BookingHistoryExportMapper {

    @Mapping(target="changedAt", source="changedAt", qualifiedByName = "mapTimestamp")
    @Mapping(target = "fieldName", source = "fieldName", qualifiedByName = "exportFieldLabel")
    BookingHistoryExportDto toExportDto(BookingHistory bookingHistory);

    @Named("mapTimestamp")
    default String mapTime(final OffsetDateTime dateTime) {
        return (dateTime == null) ? null
                : dateTime
                .atZoneSameInstant(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    @Named("exportFieldLabel")
    @SuppressWarnings("PMD.CyclomaticComplexity")
    default String exportFieldLabel(final BookingHistoryFieldName field) {
        if (field == null) {
            return null;
        }

        return switch (field) {
            case BookingHistoryFieldName.ROOM -> "Raum";
            case BookingHistoryFieldName.TITLE -> "Titel";
            case BookingHistoryFieldName.PARTICIPANT_COUNT -> "Teilnehmerzahl";
            case BookingHistoryFieldName.EQUIPMENT -> "Ausstattung";
            case BookingHistoryFieldName.CATERING_NEEDED -> "Catering erforderlich";
            case BookingHistoryFieldName.INTERNAL_NOTES -> "Interne Notizen";
            case BookingHistoryFieldName.ADDITIONAL_NOTES -> "Zusätzliche Notizen";
            case BookingHistoryFieldName.RECURRING_RULE -> "Serienterminregel";
            case BookingHistoryFieldName.SCHEDULE -> "Buchungszeitraum";
            case BookingHistoryFieldName.APPOINTMENTS -> "Termine";
            case BookingHistoryFieldName.BOOKED_BY -> "Gebucht von";
            case BookingHistoryFieldName.BOOKED_FOR -> "Gebucht für";
            case BookingHistoryFieldName.ORGANISATION_UNIT -> "Organisationseinheit";
            case BookingHistoryFieldName.SEATING_TYPE -> "Bestuhlung";
            case BookingHistoryFieldName.STATUS -> "Status";
            case BookingHistoryFieldName.REASON_FOR_STATUS_CHANGE -> "Grund für Ablehnung";
            case BookingHistoryFieldName.BOOKING_TYPE -> "Buchungsart";
        };
    }
}
