package br.com.hotelaurora.config;

import java.time.LocalTime;
import java.time.ZoneId;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "hotel")
public record HotelProperties(
        @NotNull ZoneId timeZone,
        @NotNull LocalTime openingTime,
        @NotNull LocalTime closingTime,
        @PositiveOrZero int bookingLeadDays,
        @PositiveOrZero int cleaningMinutes,
        @PositiveOrZero int whiteboardInventory,
        @Positive int bookingSlotMinutes,
        @Min(1) int defaultAttendees,
        @Min(1) int recommendedRoomCount) {
}
