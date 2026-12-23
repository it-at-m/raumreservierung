package de.muenchen.raumreservierung.booking.history;

import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingHistoryRepository extends JpaRepository<BookingHistory, UUID> {

    Stream<BookingHistory> streamByBookingIdOrderByChangedAtAsc(UUID bookingId);
}
