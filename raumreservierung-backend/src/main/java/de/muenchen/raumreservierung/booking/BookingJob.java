package de.muenchen.raumreservierung.booking;

import de.muenchen.raumreservierung.configuration.SchedulingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingJob {

    private final BookingService bookingService;

    private final SchedulingProperties schedulingProperties;

    @Scheduled(cron = "${raumreservierung.scheduling.booking-cleanup}")
    public void cleanupOldBookings() {
        log.info("Cleaning up old bookings");
        final int monthsCutOff = schedulingProperties.getMaxBookingAgeMonths();

        final int amountOfDeletedOldBookings = bookingService.cleanupOldBookings(monthsCutOff);

        log.info("Scheduled-Job: removed {} bookings older than {} months", amountOfDeletedOldBookings, monthsCutOff);

    }

}
