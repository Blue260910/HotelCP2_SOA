package br.com.fiap.byteshoponlineapp.api.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Dados para criação ou atualização de uma reserva")
public record ReservationRequest(
    @NotNull(message = "ID do hóspede é obrigatório")
    @Schema(description = "ID do hóspede", example = "1")
    Long guestId,
    
    @NotNull(message = "ID do quarto é obrigatório")
    @Schema(description = "ID do quarto", example = "1")
    Long roomId,
    
    @NotNull(message = "Data de check-in prevista é obrigatória")
    @FutureOrPresent(message = "Data de check-in deve ser hoje ou no futuro")
    @Schema(description = "Data prevista de check-in", example = "2025-10-25")
    LocalDate expectedCheckInDate,
    
    @NotNull(message = "Data de check-out prevista é obrigatória")
    @Future(message = "Data de check-out deve ser no futuro")
    @Schema(description = "Data prevista de check-out", example = "2025-10-28")
    LocalDate expectedCheckOutDate,
    
    @NotNull(message = "Número de hóspedes é obrigatório")
    @Min(value = 1, message = "Deve haver pelo menos 1 hóspede")
    @Schema(description = "Número de hóspedes", example = "2")
    Integer numberOfGuests
) {}
