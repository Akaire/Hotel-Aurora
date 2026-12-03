package br.com.hotelaurora.rooms;

import br.com.hotelaurora.booking.WhiteboardInventory;
import br.com.hotelaurora.booking.WhiteboardInventoryRepository;
import br.com.hotelaurora.config.HotelProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class DemoDataConfiguration {
    @Bean
    CommandLineRunner seedDemoData(RoomRepository rooms, WhiteboardInventoryRepository inventory,
                                   HotelProperties hotel, RoomCatalogProperties catalog) {
        return args -> {
            if (rooms.count() == 0) {
                catalog.catalog().forEach(room -> rooms.save(new Room(room.name(), room.floor(), room.capacity(),
                        room.foodAllowed(), room.sunglassesAllowed(), true, room.description())));
            }
            if (!inventory.existsById(1)) {
                inventory.save(new WhiteboardInventory(hotel.whiteboardInventory()));
            }
        };
    }
}
