package br.com.hotelaurora.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipment_inventory")
public class WhiteboardInventory {
    @Id
    private Integer id;

    @Column(nullable = false)
    private int quantity;

    protected WhiteboardInventory() {
    }

    public WhiteboardInventory(int quantity) {
        this.id = 1;
        this.quantity = quantity;
    }

    public int getQuantity() { return quantity; }
}
