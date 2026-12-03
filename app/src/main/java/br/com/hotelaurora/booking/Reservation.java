package br.com.hotelaurora.booking;

import java.time.LocalDate;
import java.time.LocalTime;

import br.com.hotelaurora.rooms.Room;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "coworking_reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String representativeName;

    @Column(nullable = false)
    private String representativeEmail;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalTime startsAt;

    @Column(nullable = false)
    private LocalTime endsAt;

    @Column(nullable = false)
    private int attendees;

    @Column(nullable = false)
    private int whiteboardsRequested;

    @Column(nullable = false)
    private boolean foodRequested;

    @Column(nullable = false)
    private boolean sunglassesRequested;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    protected Reservation() {
    }

    public Reservation(Room room, Company company, String representativeName, String representativeEmail,
                       LocalDate bookingDate, LocalTime startsAt, LocalTime endsAt, int attendees,
                       int whiteboardsRequested, boolean foodRequested, boolean sunglassesRequested) {
        this.room = room;
        this.company = company;
        this.representativeName = representativeName;
        this.representativeEmail = representativeEmail;
        this.bookingDate = bookingDate;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.attendees = attendees;
        this.whiteboardsRequested = whiteboardsRequested;
        this.foodRequested = foodRequested;
        this.sunglassesRequested = sunglassesRequested;
        this.status = ReservationStatus.CONFIRMED;
    }

    public Long getId() { return id; }
    public Room getRoom() { return room; }
    public Company getCompany() { return company; }
    public String getRepresentativeName() { return representativeName; }
    public String getRepresentativeEmail() { return representativeEmail; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalTime getStartsAt() { return startsAt; }
    public LocalTime getEndsAt() { return endsAt; }
    public int getAttendees() { return attendees; }
    public int getWhiteboardsRequested() { return whiteboardsRequested; }
    public boolean isFoodRequested() { return foodRequested; }
    public boolean isSunglassesRequested() { return sunglassesRequested; }
    public ReservationStatus getStatus() { return status; }
}
