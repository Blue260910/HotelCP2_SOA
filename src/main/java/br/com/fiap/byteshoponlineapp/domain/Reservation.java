package br.com.fiap.byteshoponlineapp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
@Schema(hidden = true)
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    
    @Column(nullable = false)
    private LocalDate expectedCheckInDate;
    
    @Column(nullable = false)
    private LocalDate expectedCheckOutDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal estimatedValue;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal finalValue;
    
    @Column
    private LocalDateTime actualCheckInDateTime;
    
    @Column
    private LocalDateTime actualCheckOutDateTime;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @Column
    private Integer numberOfGuests;

    public Reservation() {
    }

    public Reservation(Guest guest, Room room, LocalDate expectedCheckInDate, 
                      LocalDate expectedCheckOutDate, Integer numberOfGuests) {
        this.guest = guest;
        this.room = room;
        this.expectedCheckInDate = expectedCheckInDate;
        this.expectedCheckOutDate = expectedCheckOutDate;
        this.numberOfGuests = numberOfGuests;
        this.status = ReservationStatus.CREATED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        // Calcula valor estimado diretamente no construtor
        if (room != null && expectedCheckInDate != null && expectedCheckOutDate != null) {
            long days = ChronoUnit.DAYS.between(expectedCheckInDate, expectedCheckOutDate);
            days = Math.max(1, days);
            this.estimatedValue = room.getPricePerNight().multiply(BigDecimal.valueOf(days));
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void calculateEstimatedValue() {
        if (room != null && expectedCheckInDate != null && expectedCheckOutDate != null) {
            long days = ChronoUnit.DAYS.between(expectedCheckInDate, expectedCheckOutDate);
            days = Math.max(1, days);
            this.estimatedValue = room.getPricePerNight().multiply(BigDecimal.valueOf(days));
        }
    }

    public void calculateFinalValue() {
        if (room != null && actualCheckInDateTime != null && actualCheckOutDateTime != null) {
            long days = ChronoUnit.DAYS.between(
                actualCheckInDateTime.toLocalDate(), 
                actualCheckOutDateTime.toLocalDate()
            );
            days = Math.max(1, days);
            this.finalValue = room.getPricePerNight().multiply(BigDecimal.valueOf(days));
        }
    }

    public void checkIn() {
        this.status = ReservationStatus.CHECKED_IN;
        this.actualCheckInDateTime = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void checkOut() {
        this.status = ReservationStatus.CHECKED_OUT;
        this.actualCheckOutDateTime = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        calculateFinalValue();
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELED;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getExpectedCheckInDate() {
        return expectedCheckInDate;
    }

    public void setExpectedCheckInDate(LocalDate expectedCheckInDate) {
        this.expectedCheckInDate = expectedCheckInDate;
    }

    public LocalDate getExpectedCheckOutDate() {
        return expectedCheckOutDate;
    }

    public void setExpectedCheckOutDate(LocalDate expectedCheckOutDate) {
        this.expectedCheckOutDate = expectedCheckOutDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public BigDecimal getEstimatedValue() {
        return estimatedValue;
    }

    public void setEstimatedValue(BigDecimal estimatedValue) {
        this.estimatedValue = estimatedValue;
    }

    public BigDecimal getFinalValue() {
        return finalValue;
    }

    public void setFinalValue(BigDecimal finalValue) {
        this.finalValue = finalValue;
    }

    public LocalDateTime getActualCheckInDateTime() {
        return actualCheckInDateTime;
    }

    public void setActualCheckInDateTime(LocalDateTime actualCheckInDateTime) {
        this.actualCheckInDateTime = actualCheckInDateTime;
    }

    public LocalDateTime getActualCheckOutDateTime() {
        return actualCheckOutDateTime;
    }

    public void setActualCheckOutDateTime(LocalDateTime actualCheckOutDateTime) {
        this.actualCheckOutDateTime = actualCheckOutDateTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
}
