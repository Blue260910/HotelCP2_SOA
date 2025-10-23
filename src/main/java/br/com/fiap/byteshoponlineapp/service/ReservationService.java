package br.com.fiap.byteshoponlineapp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.byteshoponlineapp.api.dto.ReservationRequest;
import br.com.fiap.byteshoponlineapp.api.dto.ReservationResponse;
import br.com.fiap.byteshoponlineapp.domain.Guest;
import br.com.fiap.byteshoponlineapp.domain.GuestRepository;
import br.com.fiap.byteshoponlineapp.domain.Reservation;
import br.com.fiap.byteshoponlineapp.domain.ReservationRepository;
import br.com.fiap.byteshoponlineapp.domain.ReservationStatus;
import br.com.fiap.byteshoponlineapp.domain.Room;
import br.com.fiap.byteshoponlineapp.domain.RoomRepository;
import br.com.fiap.byteshoponlineapp.domain.exception.CapacityExceededException;
import br.com.fiap.byteshoponlineapp.domain.exception.InvalidDateRangeException;
import br.com.fiap.byteshoponlineapp.domain.exception.InvalidReservationStateException;
import br.com.fiap.byteshoponlineapp.domain.exception.ResourceNotFoundException;
import br.com.fiap.byteshoponlineapp.domain.exception.RoomUnavailableException;

@Service
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;

    public ReservationService(ReservationRepository reservationRepository, 
                            GuestRepository guestRepository,
                            RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        // Validar datas
        validateDates(request.expectedCheckInDate(), request.expectedCheckOutDate());
        
        // Buscar hóspede
        Guest guest = guestRepository.findById(request.guestId())
            .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + request.guestId()));
        
        // Buscar quarto
        Room room = roomRepository.findById(request.roomId())
            .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + request.roomId()));
        
        // Validar se o quarto está ativo
        if (!room.isActive()) {
            throw new RoomUnavailableException("Quarto não está disponível (status INATIVO)");
        }
        
        // Validar capacidade
        if (request.numberOfGuests() > room.getCapacity()) {
            throw new CapacityExceededException(
                String.format("Número de hóspedes (%d) excede a capacidade do quarto (%d)", 
                    request.numberOfGuests(), room.getCapacity())
            );
        }
        
        // Validar disponibilidade (sem sobreposição)
        if (reservationRepository.existsOverlappingReservation(
                request.roomId(), 
                request.expectedCheckInDate(), 
                request.expectedCheckOutDate())) {
            throw new RoomUnavailableException(
                "Quarto não disponível para o período solicitado (há sobreposição com outra reserva)"
            );
        }
        
        Reservation reservation = new Reservation(
            guest,
            room,
            request.expectedCheckInDate(),
            request.expectedCheckOutDate(),
            request.numberOfGuests()
        );
        
        Reservation savedReservation = reservationRepository.save(reservation);
        return toResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByGuest(Long guestId) {
        return reservationRepository.findByGuestId(guestId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByRoom(Long roomId) {
        return reservationRepository.findByRoomId(roomId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        
        // Só permite atualização se estiver CREATED
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException(
                "Só é possível atualizar reservas com status CREATED"
            );
        }
        
        // Validar datas
        validateDates(request.expectedCheckInDate(), request.expectedCheckOutDate());
        
        // Buscar quarto (pode ter mudado)
        Room room = roomRepository.findById(request.roomId())
            .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + request.roomId()));
        
        // Validar capacidade
        if (request.numberOfGuests() > room.getCapacity()) {
            throw new CapacityExceededException(
                String.format("Número de hóspedes (%d) excede a capacidade do quarto (%d)", 
                    request.numberOfGuests(), room.getCapacity())
            );
        }
        
        // Validar disponibilidade (excluindo a reserva atual)
        if (reservationRepository.existsOverlappingReservationExcludingCurrent(
                request.roomId(), 
                id,
                request.expectedCheckInDate(), 
                request.expectedCheckOutDate())) {
            throw new RoomUnavailableException(
                "Quarto não disponível para o período solicitado"
            );
        }
        
        reservation.setRoom(room);
        reservation.setExpectedCheckInDate(request.expectedCheckInDate());
        reservation.setExpectedCheckOutDate(request.expectedCheckOutDate());
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.calculateEstimatedValue();
        
        Reservation updatedReservation = reservationRepository.save(reservation);
        return toResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse checkIn(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        
        // Validar transição de estado
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException(
                "Check-in só pode ser feito em reservas com status CREATED. Status atual: " + reservation.getStatus()
            );
        }
        
        // Validar janela de check-in (permitir apenas no dia previsto ou após)
        LocalDate today = LocalDate.now();
        if (today.isBefore(reservation.getExpectedCheckInDate())) {
            throw new InvalidReservationStateException(
                "Check-in só pode ser feito a partir da data prevista: " + reservation.getExpectedCheckInDate()
            );
        }
        
        reservation.checkIn();
        Reservation updatedReservation = reservationRepository.save(reservation);
        return toResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse checkOut(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        
        // Validar transição de estado
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new InvalidReservationStateException(
                "Check-out só pode ser feito em reservas com status CHECKED_IN. Status atual: " + reservation.getStatus()
            );
        }
        
        reservation.checkOut();
        Reservation updatedReservation = reservationRepository.save(reservation);
        return toResponse(updatedReservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        
        // Só permite cancelamento se estiver CREATED
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException(
                "Cancelamento só é permitido para reservas com status CREATED. Status atual: " + reservation.getStatus()
            );
        }
        
        reservation.cancel();
        reservationRepository.save(reservation);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException(
                "Data de check-out deve ser posterior à data de check-in"
            );
        }
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getGuest().getId(),
            reservation.getGuest().getFullName(),
            reservation.getRoom().getId(),
            reservation.getRoom().getRoomNumber(),
            reservation.getExpectedCheckInDate(),
            reservation.getExpectedCheckOutDate(),
            reservation.getStatus(),
            reservation.getEstimatedValue(),
            reservation.getFinalValue(),
            reservation.getActualCheckInDateTime(),
            reservation.getActualCheckOutDateTime(),
            reservation.getNumberOfGuests(),
            reservation.getCreatedAt(),
            reservation.getUpdatedAt()
        );
    }
}
