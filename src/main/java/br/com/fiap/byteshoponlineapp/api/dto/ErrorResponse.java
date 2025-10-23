package br.com.fiap.byteshoponlineapp.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Resposta de erro padrão da API")
public record ErrorResponse(
    @Schema(description = "Timestamp do erro", example = "2025-10-23T10:00:00")
    LocalDateTime timestamp,
    @Schema(description = "Código de status HTTP", example = "400")
    int status,
    @Schema(description = "Tipo de erro", example = "Bad Request")
    String error,
    @Schema(description = "Mensagem de erro", example = "Erro de validação")
    String message,
    @Schema(description = "Caminho da requisição", example = "/api/guests")
    String path,
    @Schema(description = "Erros de validação por campo")
    Map<String, String> validationErrors
) {
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, null);
    }
}
