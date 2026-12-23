package de.muenchen.raumreservierung.booking.history;

import de.muenchen.raumreservierung.booking.Booking;
import de.muenchen.raumreservierung.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import java.io.Serial;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class BookingHistory extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @ManyToOne(optional = false)
    private Booking booking;

    @Column(nullable = false)
    private String changedBy;

    @Column(nullable = false)
    private OffsetDateTime changedAt;

    @Enumerated(EnumType.STRING)
    private BookingHistoryFieldName fieldName;

    @Column
    private String oldValue;

    @Column
    private String newValue;
}
