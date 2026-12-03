package br.com.hotelaurora.booking;

import java.time.Clock;

import br.com.hotelaurora.booking.domain.BookingPolicy;
import br.com.hotelaurora.config.HotelProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class BookingConfiguration {
    @Bean
    BookingPolicy bookingPolicy(HotelProperties properties, Clock clock) {
        return new BookingPolicy(properties, clock);
    }

    @Bean
    Clock systemClock(HotelProperties properties) {
        return Clock.system(properties.timeZone());
    }
}
