package br.com.fiap.byteshoponlineapp.domain;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByGuestId(Long guestId);
    List<Reservation> findByRoomId(Long roomId);
    List<Reservation> findByStatus(ReservationStatus status);
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reservation r " +
           "WHERE r.room.id = :roomId " +
           "AND r.status NOT IN ('CANCELED', 'CHECKED_OUT') " +
           "AND ((r.expectedCheckInDate <= :checkOut AND r.expectedCheckOutDate >= :checkIn))")
    boolean existsOverlappingReservation(
        @Param("roomId") Long roomId,
        @Param("checkIn") LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut
    );
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reservation r " +
           "WHERE r.room.id = :roomId " +
           "AND r.id != :reservationId " +
           "AND r.status NOT IN ('CANCELED', 'CHECKED_OUT') " +
           "AND ((r.expectedCheckInDate <= :checkOut AND r.expectedCheckOutDate >= :checkIn))")
    boolean existsOverlappingReservationExcludingCurrent(
        @Param("roomId") Long roomId,
        @Param("reservationId") Long reservationId,
        @Param("checkIn") LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut
    );
}
