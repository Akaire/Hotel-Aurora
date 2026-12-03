package br.com.hotelaurora.rooms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "coworking_rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private int floor;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private boolean foodAllowed;

    @Column(nullable = false)
    private boolean sunglassesAllowed;

    @Column(nullable = false)
    private boolean projectorInstalled;

    @Column(nullable = false, length = 1000)
    private String description;

    protected Room() {
    }

    public Room(String name, int floor, int capacity, boolean foodAllowed, boolean sunglassesAllowed,
                boolean projectorInstalled, String description) {
        this.name = name;
        this.floor = floor;
        this.capacity = capacity;
        this.foodAllowed = foodAllowed;
        this.sunglassesAllowed = sunglassesAllowed;
        this.projectorInstalled = projectorInstalled;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getFloor() { return floor; }
    public int getCapacity() { return capacity; }
    public boolean isFoodAllowed() { return foodAllowed; }
    public boolean isSunglassesAllowed() { return sunglassesAllowed; }
    public boolean isProjectorInstalled() { return projectorInstalled; }
    public String getDescription() { return description; }
}
