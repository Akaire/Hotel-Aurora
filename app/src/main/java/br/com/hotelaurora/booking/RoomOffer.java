package br.com.hotelaurora.booking;

import java.util.List;

import br.com.hotelaurora.rooms.Room;

public record RoomOffer(Room room, boolean bookable, boolean recommended, List<String> notes) {
}
