package br.com.fiap.byteshoponlineapp.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.fiap.byteshoponlineapp.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de resposta de uma reserva")
public record ReservationResponse(
    @Schema(description = "ID da reserva", example = "1")
    Long id,
    @Schema(description = "ID do hóspede", example = "1")
    Long guestId,
    @Schema(description = "Nome do hóspede", example = "João da Silva")
    String guestName,
    @Schema(description = "ID do quarto", example = "1")
    Long roomId,
    @Schema(description = "Número do quarto", example = "101")
    String roomNumber,
    @Schema(description = "Data prevista de check-in", example = "2025-10-25")
    LocalDate expectedCheckInDate,
    @Schema(description = "Data prevista de check-out", example = "2025-10-28")
    LocalDate expectedCheckOutDate,
    @Schema(description = "Status da reserva", example = "CREATED")
    ReservationStatus status,
    @Schema(description = "Valor estimado", example = "450.00")
    BigDecimal estimatedValue,
    @Schema(description = "Valor final", example = "450.00")
    BigDecimal finalValue,
    @Schema(description = "Data e hora real do check-in", example = "2025-10-25T14:00:00")
    LocalDateTime actualCheckInDateTime,
    @Schema(description = "Data e hora real do check-out", example = "2025-10-28T12:00:00")
    LocalDateTime actualCheckOutDateTime,
    @Schema(description = "Número de hóspedes", example = "2")
    Integer numberOfGuests,
    @Schema(description = "Data de criação", example = "2025-10-23T10:00:00")
    LocalDateTime createdAt,
    @Schema(description = "Data de atualização", example = "2025-10-23T10:00:00")
    LocalDateTime updatedAt
) {}
