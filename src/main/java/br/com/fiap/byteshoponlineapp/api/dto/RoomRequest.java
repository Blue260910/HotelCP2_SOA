package br.com.fiap.byteshoponlineapp.api.dto;

import java.math.BigDecimal;

import br.com.fiap.byteshoponlineapp.domain.RoomStatus;
import br.com.fiap.byteshoponlineapp.domain.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para criação ou atualização de um quarto")
public record RoomRequest(
    @NotBlank(message = "Número do quarto é obrigatório")
    @Size(max = 10, message = "Número do quarto deve ter no máximo 10 caracteres")
    @Schema(description = "Número identificador do quarto", example = "101")
    String roomNumber,
    
    @NotNull(message = "Tipo do quarto é obrigatório")
    @Schema(description = "Tipo do quarto", example = "STANDARD")
    RoomType type,
    
    @NotNull(message = "Capacidade é obrigatória")
    @Min(value = 1, message = "Capacidade deve ser no mínimo 1")
    @Max(value = 10, message = "Capacidade deve ser no máximo 10")
    @Schema(description = "Capacidade de hóspedes", example = "2")
    Integer capacity,
    
    @NotNull(message = "Preço por noite é obrigatório")
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @Schema(description = "Preço por noite", example = "150.00")
    BigDecimal pricePerNight,
    
    @NotNull(message = "Status é obrigatório")
    @Schema(description = "Status do quarto", example = "ATIVO")
    RoomStatus status
) {}
