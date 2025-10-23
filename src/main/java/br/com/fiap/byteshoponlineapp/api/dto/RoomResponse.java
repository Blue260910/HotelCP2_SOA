package br.com.fiap.byteshoponlineapp.api.dto;

import java.math.BigDecimal;

import br.com.fiap.byteshoponlineapp.domain.RoomStatus;
import br.com.fiap.byteshoponlineapp.domain.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de resposta de um quarto")
public record RoomResponse(
    @Schema(description = "ID do quarto", example = "1")
    Long id,
    @Schema(description = "Número do quarto", example = "101")
    String roomNumber,
    @Schema(description = "Tipo do quarto", example = "STANDARD")
    RoomType type,
    @Schema(description = "Capacidade de hóspedes", example = "2")
    Integer capacity,
    @Schema(description = "Preço por noite", example = "150.00")
    BigDecimal pricePerNight,
    @Schema(description = "Status do quarto", example = "ATIVO")
    RoomStatus status
) {}
