package br.com.hotelaurora.booking;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import br.com.hotelaurora.booking.domain.BookingPolicy;
import br.com.hotelaurora.booking.domain.BookingRuleViolation;
import br.com.hotelaurora.config.HotelProperties;
import br.com.hotelaurora.rooms.Room;
import br.com.hotelaurora.rooms.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final RoomRepository rooms;
    private final CompanyRepository companies;
    private final ReservationRepository reservations;
    private final WhiteboardInventoryRepository inventory;
    private final BookingPolicy policy;
    private final HotelProperties hotel;

    public BookingService(RoomRepository rooms, CompanyRepository companies,
                          ReservationRepository reservations, WhiteboardInventoryRepository inventory,
                          BookingPolicy policy, HotelProperties hotel) {
        this.rooms = rooms;
        this.companies = companies;
        this.reservations = reservations;
        this.inventory = inventory;
        this.policy = policy;
        this.hotel = hotel;
    }

    @Transactional(readOnly = true)
    public List<RoomOffer> findRooms(BookingForm form) {
        List<Reservation> dayBookings = form.getDate() == null ? List.of()
                : reservations.findAllByBookingDateAndStatus(form.getDate(), ReservationStatus.CONFIRMED);
        int boardStock = inventory.findById(1).map(WhiteboardInventory::getQuantity)
                .orElse(hotel.whiteboardInventory());
        List<RoomOffer> sortedOffers = rooms.findAllByOrderByFloorAscNameAsc().stream()
                .map(room -> evaluate(room, form, dayBookings, boardStock))
                .sorted(Comparator.comparing(RoomOffer::bookable).reversed()
                        .thenComparingInt(offer -> Math.max(0, offer.room().getCapacity() - form.getAttendees()))
                        .thenComparing(offer -> offer.room().getFloor())
                        .thenComparing(offer -> offer.room().getName()))
                .toList();
        List<RoomOffer> rankedOffers = new ArrayList<>(sortedOffers.size());
        int recommendedCount = 0;
        for (RoomOffer offer : sortedOffers) {
            boolean recommended = offer.bookable() && recommendedCount < hotel.recommendedRoomCount();
            if (recommended) recommendedCount++;
            List<String> notes = new ArrayList<>(offer.notes());
            if (recommended) notes.add("Recomendada pelo melhor encaixe de capacidade.");
            rankedOffers.add(new RoomOffer(offer.room(), offer.bookable(), recommended, List.copyOf(notes)));
        }
        return List.copyOf(rankedOffers);
    }

    @Transactional(readOnly = true)
    public int maximumRoomCapacity() {
        return rooms.findAllByOrderByFloorAscNameAsc().stream()
                .mapToInt(Room::getCapacity)
                .max()
                .orElse(1);
    }

    @Transactional
    public Reservation create(BookingForm form) {
        // Ordem fixa dos bloqueios: estoque compartilhado primeiro, sala escolhida depois.
        WhiteboardInventory stock = inventory.findForUpdate(1)
                .orElseThrow(() -> new BookingRuleViolation("O estoque de quadros não está configurado."));
        Room room = rooms.findForUpdate(form.getRoomId())
                .orElseThrow(() -> new BookingRuleViolation("Esta sala não está mais disponível."));

        policy.validate(form.getDate(), form.getStartsAt(), form.getEndsAt(),
                form.getAttendees(), room.getCapacity());
        List<Reservation> dayBookings = reservations.findAllByBookingDateAndStatus(
                form.getDate(), ReservationStatus.CONFIRMED);
        List<String> reasons = evaluateReasons(room, form, dayBookings, stock.getQuantity());
        if (!reasons.isEmpty()) {
            throw new BookingRuleViolation(String.join(" ", reasons));
        }

        Company company = companies.findFirstByNameIgnoreCase(form.getCompanyName().trim())
                .orElseGet(() -> companies.save(new Company(form.getCompanyName().trim())));
        Reservation booking = new Reservation(room, company, form.getRepresentativeName().trim(),
                form.getRepresentativeEmail().trim(), form.getDate(), form.getStartsAt(), form.getEndsAt(),
                form.getAttendees(), form.getWhiteboards(), form.isFood(), form.isSunglasses());
        return reservations.save(booking);
    }

    @Transactional(readOnly = true)
    public Reservation findById(long id) {
        return reservations.findDetailedById(id)
                .orElseThrow(() -> new BookingRuleViolation("Reserva não encontrada."));
    }

    private RoomOffer evaluate(Room room, BookingForm form, List<Reservation> dayBookings, int boardStock) {
        List<String> notes = evaluateReasons(room, form, dayBookings, boardStock);
        boolean bookable = notes.isEmpty();
        if (bookable) {
            notes.add("Comporta o grupo e a configuração solicitada.");
        }
        return new RoomOffer(room, bookable, false, List.copyOf(notes));
    }

    private List<String> evaluateReasons(Room room, BookingForm form,
                                         List<Reservation> dayBookings, int boardStock) {
        List<String> reasons = new ArrayList<>();
        try {
            policy.validate(form.getDate(), form.getStartsAt(), form.getEndsAt(),
                    form.getAttendees(), room.getCapacity());
        } catch (BookingRuleViolation violation) {
            reasons.add(violation.getMessage());
        }

        if (form.getWhiteboards() < 0) {
            reasons.add("Informe zero ou mais quadros.");
        }
        if (form.isFood() && !room.isFoodAllowed()) {
            reasons.add("Esta sala não permite comida.");
        }
        if (form.isSunglasses() && !room.isSunglassesAllowed()) {
            reasons.add("Esta sala não permite o uso de óculos escuros.");
        }

        if (isCompleteSchedule(form)) {
            LocalDateTime proposedStart = LocalDateTime.of(form.getDate(), form.getStartsAt());
            LocalDateTime proposedEnd = policy.occupiedUntil(form.getDate(), form.getEndsAt());
            boolean roomConflict = dayBookings.stream()
                    .filter(booking -> booking.getRoom().getId().equals(room.getId()))
                    .anyMatch(booking -> overlaps(
                            LocalDateTime.of(form.getDate(), booking.getStartsAt()),
                            policy.occupiedUntil(form.getDate(), booking.getEndsAt()),
                            proposedStart, proposedEnd));
            if (roomConflict) {
                reasons.add("Esta sala já está reservada nesse horário ou no período de limpeza.");
            }

            if (form.getWhiteboards() > 0 && exceedsBoardStock(dayBookings, form, boardStock,
                    proposedStart, proposedEnd)) {
                reasons.add("Não há quadros suficientes disponíveis nesse horário.");
            }
        }
        return reasons;
    }

    private boolean exceedsBoardStock(List<Reservation> bookings, BookingForm form, int stock,
                                      LocalDateTime proposedStart, LocalDateTime proposedEnd) {
        record Change(LocalDateTime at, int amount) { }
        List<Change> changes = new ArrayList<>();
        for (Reservation booking : bookings) {
            if (booking.getWhiteboardsRequested() == 0) continue;
            LocalDateTime start = LocalDateTime.of(form.getDate(), booking.getStartsAt());
            LocalDateTime end = policy.occupiedUntil(form.getDate(), booking.getEndsAt());
            if (overlaps(start, end, proposedStart, proposedEnd)) {
                changes.add(new Change(start, booking.getWhiteboardsRequested()));
                changes.add(new Change(end, -booking.getWhiteboardsRequested()));
            }
        }
        changes.add(new Change(proposedStart, form.getWhiteboards()));
        changes.add(new Change(proposedEnd, -form.getWhiteboards()));
        changes.sort(Comparator.comparing(Change::at).thenComparingInt(Change::amount));
        int current = 0;
        for (Change change : changes) {
            current += change.amount();
            if (current > stock) return true;
        }
        return false;
    }

    private boolean isCompleteSchedule(BookingForm form) {
        return form.getDate() != null && form.getStartsAt() != null && form.getEndsAt() != null;
    }

    private boolean overlaps(LocalDateTime firstStart, LocalDateTime firstEnd,
                              LocalDateTime secondStart, LocalDateTime secondEnd) {
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
