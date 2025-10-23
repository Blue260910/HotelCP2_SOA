package br.com.fiap.byteshoponlineapp.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

/**
 * Documento (CPF/CNPJ) como VO simples.
 * Poderia ter validação de formato; aqui mantemos didático.
 */
@Embeddable
@Schema(description = "Documento do hóspede", type = "string")
public class DocumentoVO {

    @Column(name = "documento", length = 30, nullable = false)
    @NotBlank(message = "Documento é obrigatório")
    @Schema(description = "Número do documento", example = "123.456.789-00")
    private String value;

    protected DocumentoVO() {}

    public DocumentoVO(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
