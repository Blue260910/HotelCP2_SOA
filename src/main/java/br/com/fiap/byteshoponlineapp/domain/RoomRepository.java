package br.com.fiap.byteshoponlineapp.domain;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findByStatus(RoomStatus status);
    boolean existsByRoomNumber(String roomNumber);
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reservation r WHERE r.room.id = :roomId AND r.status IN (br.com.fiap.byteshoponlineapp.domain.ReservationStatus.CREATED, br.com.fiap.byteshoponlineapp.domain.ReservationStatus.CHECKED_IN)")
    boolean hasActiveReservations(@Param("roomId") Long roomId);
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reservation r WHERE r.room.id = :roomId")
    boolean hasAnyReservations(@Param("roomId") Long roomId);
}
