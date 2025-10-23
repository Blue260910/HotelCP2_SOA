package br.com.fiap.byteshoponlineapp.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para criação ou atualização de um hóspede")
public record GuestRequest(
    @NotBlank(message = "Nome completo é obrigatório")
    @Size(min = 3, max = 200, message = "Nome deve ter entre 3 e 200 caracteres")
    @Schema(description = "Nome completo do hóspede", example = "João da Silva")
    String fullName,
    
    @NotBlank(message = "Documento é obrigatório")
    @Size(min = 3, max = 50, message = "Documento deve ter entre 3 e 50 caracteres")
    @Schema(description = "Número do documento (CPF/CNPJ)", example = "123.456.789-00")
    String document,
    
    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail deve ser válido")
    @Schema(description = "Endereço de e-mail", example = "joao.silva@email.com")
    String email,
    
    @NotBlank(message = "Telefone é obrigatório")
    @Schema(description = "Número de telefone", example = "(11) 98765-4321")
    String phone
) {}
