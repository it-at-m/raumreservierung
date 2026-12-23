package de.muenchen.raumreservierung.booking.history;

import de.muenchen.raumreservierung.appointment.Appointment;
import de.muenchen.raumreservierung.booking.Booking;
import de.muenchen.raumreservierung.booking.ScheduleTemplate;
import de.muenchen.raumreservierung.equipment.Equipment;
import de.muenchen.raumreservierung.person.PersonService;
import de.muenchen.raumreservierung.person.domain.Person;
import de.muenchen.raumreservierung.room.Room;
import de.muenchen.raumreservierung.seating.SeatingType;
import de.muenchen.raumreservierung.security.SecurityContextService;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingHistoryService {

    private static final DateTimeFormatter HISTORY_TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter HISTORY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final BookingHistoryRepository bookingHistoryRepository;
    private final PersonService personService;
    private final SecurityContextService securityContextService;


    public void logUpdate(final Booking existingBooking, final Booking bookingUpdates) {
        final String changedBy =
                personService.resolveInternalPersonByOrganisationIDOrThrowException(
                        securityContextService.getCurrentOID()).getEmail();

        final OffsetDateTime changedAt = OffsetDateTime.now();
        final List<BookingHistory> changes = new ArrayList<>();

        final BiConsumer<BookingHistoryFieldName, Function<Booking, String>> track =
                (fieldName, value) -> addChange(
                        changes, existingBooking, bookingUpdates,
                        changedBy, changedAt, fieldName, value);

        track.accept(BookingHistoryFieldName.ROOM, booking -> valueOrNull(booking.getRoom(), Room::getName));
        track.accept(BookingHistoryFieldName.TITLE, Booking::getTitle);
        track.accept(BookingHistoryFieldName.PARTICIPANT_COUNT, booking -> String.valueOf(booking.getParticipantCount()));
        track.accept(BookingHistoryFieldName.EQUIPMENT, booking -> equipmentValue(booking.getEquipment()));
        track.accept(BookingHistoryFieldName.CATERING_NEEDED, booking -> String.valueOf(booking.isCateringNeeded()));
        track.accept(BookingHistoryFieldName.INTERNAL_NOTES, Booking::getInternalNotes);
        track.accept(BookingHistoryFieldName.ADDITIONAL_NOTES, Booking::getAdditionalNotes);
        track.accept(BookingHistoryFieldName.RECURRING_RULE, Booking::getRecurringRule);
        track.accept(BookingHistoryFieldName.SCHEDULE, booking -> scheduleValue(booking.getSchedule()));
        track.accept(BookingHistoryFieldName.APPOINTMENTS, booking -> appointmentsValue(booking.getAppointments()));
        track.accept(BookingHistoryFieldName.BOOKED_BY, booking -> valueOrNull(booking.getBookedBy(), Person::getEmail));
        track.accept(BookingHistoryFieldName.BOOKED_FOR, booking -> valueOrNull(booking.getBookedFor(), Person::getEmail));
        track.accept(BookingHistoryFieldName.ORGANISATION_UNIT, Booking::getOrganisationUnit);
        track.accept(BookingHistoryFieldName.SEATING_TYPE, booking -> valueOrNull(booking.getSeatingType(), SeatingType::getName));
        track.accept(BookingHistoryFieldName.STATUS, booking -> booking.getStatus().toString());
        track.accept(BookingHistoryFieldName.REASON_FOR_STATUS_CHANGE, Booking::getReasonForStatusChange);
        track.accept(BookingHistoryFieldName.BOOKING_TYPE, booking -> booking.getBookingType().toString());

        if (!changes.isEmpty()) {
            bookingHistoryRepository.saveAll(changes);
        }
    }

    private void addChange(
            final List<BookingHistory> changes,
            final Booking booking,
            final Booking bookingUpdates,
            final String changedBy,
            final OffsetDateTime changedAt,
            final BookingHistoryFieldName fieldName,
            final Function<Booking, String> value) {

        final String oldValue = value.apply(booking);
        final String newValue = value.apply(bookingUpdates);

        if (Objects.equals(oldValue, newValue)) {
            return;
        }

        final BookingHistory history = new BookingHistory();
        history.setBooking(booking);
        history.setChangedBy(changedBy);
        history.setChangedAt(changedAt);
        history.setFieldName(fieldName);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);

        changes.add(history);
    }

    private static <T, R> R valueOrNull(
            final T source,
            final Function<? super T, ? extends R> mapper) {

        return source == null ? null : mapper.apply(source);
    }

    private String equipmentValue(final Set<Equipment> equipment) {
        if (equipment == null) {
            return "";
        }

        return equipment.stream()
                .filter(Objects::nonNull)
                .map(Equipment::getName)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String appointmentsValue(final Set<Appointment> appointments) {
        return appointments.stream()
                .map(Appointment::getSchedule)
                .sorted(Comparator.comparing(
                        ScheduleTemplate::occupancyStart))
                .map(this::scheduleValue)
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private String scheduleValue(final ScheduleTemplate schedule) {
        return String.format(
                "%s: %s - %s (%s - %s)",
                dateRange(schedule.occupancyStart(), schedule.occupancyEnd()),
                HISTORY_TIME_FORMAT.format(schedule.occupancyStart()),
                HISTORY_TIME_FORMAT.format(schedule.occupancyEnd()),
                HISTORY_TIME_FORMAT.format(schedule.appointmentStart()),
                HISTORY_TIME_FORMAT.format(schedule.appointmentEnd()));
    }

    private String dateRange(
            final OffsetDateTime start,
            final OffsetDateTime end) {

        final LocalDate startDate = start.toLocalDate();
        final LocalDate endDate = end.toLocalDate();
        final String formattedStart = HISTORY_DATE_FORMAT.format(startDate);

        return startDate.equals(endDate)
                ? formattedStart
                : String.format(
                "%s - %s",
                formattedStart,
                HISTORY_DATE_FORMAT.format(endDate));
    }

}
