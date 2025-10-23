package br.com.fiap.byteshoponlineapp.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de resposta de um hóspede")
public record GuestResponse(
    @Schema(description = "ID do hóspede", example = "1")
    Long id,
    @Schema(description = "Nome completo", example = "João da Silva")
    String fullName,
    @Schema(description = "Documento", example = "123.456.789-00")
    String document,
    @Schema(description = "E-mail", example = "joao.silva@email.com")
    String email,
    @Schema(description = "Telefone", example = "(11) 98765-4321")
    String phone
) {}
