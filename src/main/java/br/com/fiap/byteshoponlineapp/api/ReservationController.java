package br.com.fiap.byteshoponlineapp.api;

import br.com.fiap.byteshoponlineapp.api.dto.ReservationRequest;
import br.com.fiap.byteshoponlineapp.api.dto.ReservationResponse;
import br.com.fiap.byteshoponlineapp.domain.ReservationStatus;
import br.com.fiap.byteshoponlineapp.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "API para gerenciamento de reservas")
public class ReservationController {
    
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Criar nova reserva", description = "Cria uma nova reserva validando disponibilidade e regras de negócio")
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar reserva por ID", description = "Retorna os dados de uma reserva específica")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar reservas", description = "Lista todas as reservas ou filtra por status")
    public ResponseEntity<List<ReservationResponse>> getAllReservations(
            @RequestParam(required = false) ReservationStatus status) {
        if (status != null) {
            List<ReservationResponse> reservations = reservationService.getReservationsByStatus(status);
            return ResponseEntity.ok(reservations);
        }
        List<ReservationResponse> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/guest/{guestId}")
    @Operation(summary = "Listar reservas por hóspede", description = "Retorna todas as reservas de um hóspede específico")
    public ResponseEntity<List<ReservationResponse>> getReservationsByGuest(@PathVariable Long guestId) {
        List<ReservationResponse> reservations = reservationService.getReservationsByGuest(guestId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/room/{roomId}")
    @Operation(summary = "Listar reservas por quarto", description = "Retorna todas as reservas de um quarto específico")
    public ResponseEntity<List<ReservationResponse>> getReservationsByRoom(@PathVariable Long roomId) {
        List<ReservationResponse> reservations = reservationService.getReservationsByRoom(roomId);
        return ResponseEntity.ok(reservations);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar reserva", description = "Atualiza uma reserva (apenas se status = CREATED)")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/check-in")
    @Operation(summary = "Realizar check-in", description = "Realiza o check-in de uma reserva (muda status de CREATED para CHECKED_IN)")
    public ResponseEntity<ReservationResponse> checkIn(@PathVariable Long id) {
        ReservationResponse response = reservationService.checkIn(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/check-out")
    @Operation(summary = "Realizar check-out", description = "Realiza o check-out de uma reserva (muda status de CHECKED_IN para CHECKED_OUT e calcula valor final)")
    public ResponseEntity<ReservationResponse> checkOut(@PathVariable Long id) {
        ReservationResponse response = reservationService.checkOut(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar reserva", description = "Cancela uma reserva (apenas se status = CREATED)")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
