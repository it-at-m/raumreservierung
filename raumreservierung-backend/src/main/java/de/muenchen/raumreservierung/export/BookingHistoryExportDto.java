package de.muenchen.raumreservierung.export;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "Zeitpunkt",
        "Geändert von",
        "Feld",
        "Alter Wert",
        "Neuer Wert"
})
public record BookingHistoryExportDto(
        @JsonProperty("Zeitpunkt") String changedAt,
        @JsonProperty("Geändert von") String changedBy,
        @JsonProperty("Feld") String fieldName,
        @JsonProperty("Alter Wert") String oldValue,
        @JsonProperty("Neuer Wert") String newValue) {
}
