package br.com.hotelaurora.booking;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import br.com.hotelaurora.booking.domain.BookingRuleViolation;
import br.com.hotelaurora.config.HotelProperties;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BookingController {
    private final BookingService bookingService;
    private final HotelProperties hotel;
    private final Clock clock;

    public BookingController(BookingService bookingService, HotelProperties hotel, Clock clock) {
        this.bookingService = bookingService;
        this.hotel = hotel;
        this.clock = clock;
    }

    @GetMapping("/")
    public String home(Model model) {
        BookingForm form = new BookingForm();
        form.setDate(LocalDate.now(clock.withZone(hotel.timeZone())).plusDays(hotel.bookingLeadDays()));
        form.setAttendees(hotel.defaultAttendees());
        List<LocalTime> startTimes = startTimes();
        List<LocalTime> endTimes = endTimes();
        form.setStartsAt(startTimes.get(0));
        form.setEndsAt(endTimes.stream().filter(time -> time.isAfter(form.getStartsAt()))
                .findFirst().orElseThrow(() -> new IllegalStateException("A agenda não tem horário de término válido.")));
        model.addAttribute("bookingForm", form);
        addHotelDetails(model);
        return "home";
    }

    @PostMapping("/rooms")
    public String search(@ModelAttribute("bookingForm") BookingForm form, Model model) {
        addSearchResults(form, model);
        addHotelDetails(model);
        return "rooms";
    }

    @PostMapping("/reservations")
    public String create(@Valid @ModelAttribute("bookingForm") BookingForm form,
                         BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            addSearchResults(form, model);
            addHotelDetails(model);
            model.addAttribute("formError", "Confira os dados da empresa e do representante e tente novamente.");
            return "rooms";
        }
        try {
            Reservation reservation = bookingService.create(form);
            return "redirect:/reservations/" + reservation.getId();
        } catch (BookingRuleViolation violation) {
            addSearchResults(form, model);
            addHotelDetails(model);
            model.addAttribute("formError", violation.getMessage());
            return "rooms";
        }
    }

    @GetMapping("/reservations/{id}")
    public String confirmation(@PathVariable long id, Model model) {
        Reservation reservation = bookingService.findById(id);
        model.addAttribute("reservation", reservation);
        model.addAttribute("hotelZone", hotel.timeZone().getId());
        model.addAttribute("reservationDateLabel", DateTimeFormatter.ofPattern("dd/MM/yyyy")
                .format(reservation.getBookingDate()));
        return "confirmation";
    }

    private void addSearchResults(BookingForm form, Model model) {
        List<RoomOffer> offers = bookingService.findRooms(form);
        model.addAttribute("bookingForm", form);
        model.addAttribute("offers", offers);
        model.addAttribute("hotelZone", hotel.timeZone().getId());
        model.addAttribute("hotelDate", form.getDate());
        model.addAttribute("hotelStart", hotel.openingTime());
        model.addAttribute("hotelLatestEnd", hotel.closingTime().minusMinutes(hotel.cleaningMinutes()));
        model.addAttribute("cleanupMinutes", hotel.cleaningMinutes());
        model.addAttribute("requestedDateLabel", form.getDate() == null ? "Data não informada"
                : DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM", Locale.forLanguageTag("pt-BR"))
                        .format(form.getDate()));
    }

    private void addHotelDetails(Model model) {
        model.addAttribute("hotelZone", hotel.timeZone().getId());
        model.addAttribute("hotelOpen", hotel.openingTime());
        model.addAttribute("hotelClose", hotel.closingTime());
        model.addAttribute("earliestDate", LocalDate.now(clock.withZone(hotel.timeZone()))
                .plusDays(hotel.bookingLeadDays()));
        addFormOptions(model, startTimes(), endTimes());
    }

    private void addFormOptions(Model model, List<LocalTime> startTimes, List<LocalTime> endTimes) {
        model.addAttribute("startTimes", startTimes);
        model.addAttribute("endTimes", endTimes);
        model.addAttribute("maximumCapacity", bookingService.maximumRoomCapacity());
        model.addAttribute("whiteboardOptions", java.util.stream.IntStream
                .rangeClosed(0, hotel.whiteboardInventory()).boxed().toList());
        model.addAttribute("bookingSlotMinutes", hotel.bookingSlotMinutes());
        model.addAttribute("cleaningMinutes", hotel.cleaningMinutes());
        model.addAttribute("bookingLeadDays", hotel.bookingLeadDays());
    }

    private List<LocalTime> startTimes() {
        return timesBetween(hotel.openingTime(), latestMeetingEnd(), false);
    }

    private List<LocalTime> endTimes() {
        return timesBetween(hotel.openingTime(), latestMeetingEnd(), true).stream()
                .filter(time -> time.isAfter(hotel.openingTime()))
                .toList();
    }

    private List<LocalTime> timesBetween(LocalTime first, LocalTime last, boolean includeLast) {
        List<LocalTime> times = new ArrayList<>();
        LocalTime current = first;
        while (includeLast ? !current.isAfter(last) : current.isBefore(last)) {
            times.add(current);
            current = current.plusMinutes(hotel.bookingSlotMinutes());
        }
        return List.copyOf(times);
    }

    private LocalTime latestMeetingEnd() {
        return hotel.closingTime().minusMinutes(hotel.cleaningMinutes());
    }
}
