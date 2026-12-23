CREATE TABLE booking_history
(
    id         UUID                     NOT NULL,
    booking_id UUID                     NOT NULL,
    changed_by VARCHAR                  NOT NULL,
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    field_name VARCHAR                  NOT NULL,
    old_value  VARCHAR,
    new_value  VARCHAR,

    CONSTRAINT pk_booking_history PRIMARY KEY (id),

    CONSTRAINT fk_booking_history_booking
        FOREIGN KEY (booking_id)
            REFERENCES booking (id)
            ON DELETE CASCADE
);