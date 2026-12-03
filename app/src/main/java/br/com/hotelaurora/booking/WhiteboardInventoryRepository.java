package br.com.hotelaurora.booking;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WhiteboardInventoryRepository extends JpaRepository<WhiteboardInventory, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from WhiteboardInventory i where i.id = :id")
    Optional<WhiteboardInventory> findForUpdate(@Param("id") int id);
}
