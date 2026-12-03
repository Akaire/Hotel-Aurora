package br.com.hotelaurora.booking.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import br.com.hotelaurora.config.HotelProperties;

/** Regras de domínio para a agenda de coworking de um hotel. */
public final class BookingPolicy {
    private final HotelProperties hotel;
    private final Clock clock;

    public BookingPolicy(HotelProperties hotel, Clock clock) {
        this.hotel = hotel;
        this.clock = clock;
    }

    public void validate(LocalDate date, LocalTime startsAt, LocalTime endsAt, int attendees, int capacity) {
        if (date == null || startsAt == null || endsAt == null) {
            throw new BookingRuleViolation("Escolha a data, o horário de início e o horário de término.");
        }

        LocalDate firstBookableDate = LocalDate.now(clock.withZone(hotel.timeZone()))
                .plusDays(hotel.bookingLeadDays());
        if (date.isBefore(firstBookableDate)) {
            throw new BookingRuleViolation("A reserva precisa ser feita com pelo menos " + hotel.bookingLeadDays()
                    + " dias de antecedência, pela data local do hotel.");
        }

        if (startsAt.isBefore(hotel.openingTime()) || !endsAt.isAfter(startsAt)) {
            throw new BookingRuleViolation("Escolha um horário válido dentro do expediente do hotel.");
        }

        LocalTime latestMeetingEnd = hotel.closingTime().minusMinutes(hotel.cleaningMinutes());
        if (endsAt.isAfter(latestMeetingEnd)) {
            throw new BookingRuleViolation("A reunião precisa terminar até " + latestMeetingEnd
                    + " para que a sala seja preparada antes do fechamento.");
        }

        if (endsAt.isAfter(hotel.closingTime())) {
            throw new BookingRuleViolation("A reunião precisa terminar antes do fechamento do hotel.");
        }

        if (!isOnSlotBoundary(startsAt) || !isOnSlotBoundary(endsAt)) {
            throw new BookingRuleViolation("Os horários de início e término devem usar intervalos de "
                    + hotel.bookingSlotMinutes() + " minutos.");
        }

        long durationMinutes = Duration.between(startsAt, endsAt).toMinutes();
        if (durationMinutes < hotel.bookingSlotMinutes()) {
            throw new BookingRuleViolation("A reserva precisa ter pelo menos "
                    + hotel.bookingSlotMinutes() + " minutos.");
        }

        if (attendees < 1 || attendees > capacity) {
            throw new BookingRuleViolation("A capacidade máxima desta sala é de " + capacity + " pessoas.");
        }
    }

    public LocalDateTime occupiedUntil(LocalDate date, LocalTime endsAt) {
        return LocalDateTime.of(date, endsAt).plusMinutes(hotel.cleaningMinutes());
    }

    public ZoneId hotelZone() {
        return hotel.timeZone();
    }

    private boolean isOnSlotBoundary(LocalTime time) {
        long minutesFromOpening = Duration.between(hotel.openingTime(), time).toMinutes();
        return minutesFromOpening % hotel.bookingSlotMinutes() == 0
                && time.getSecond() == 0 && time.getNano() == 0;
    }
}
