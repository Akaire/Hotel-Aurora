package br.com.hotelaurora.booking;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByBookingDateAndStatus(LocalDate bookingDate, ReservationStatus status);

    @Query("select r from Reservation r join fetch r.room join fetch r.company where r.id = :id")
    java.util.Optional<Reservation> findDetailedById(@Param("id") long id);
}
