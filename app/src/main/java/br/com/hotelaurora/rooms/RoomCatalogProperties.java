package br.com.hotelaurora.rooms;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hotel.rooms")
public record RoomCatalogProperties(List<RoomDefinition> catalog) {
    public record RoomDefinition(String name, int floor, int capacity, boolean foodAllowed,
                                 boolean sunglassesAllowed, String description) {
    }
}
