package br.com.fiap.byteshoponlineapp.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embeddable;

@Embeddable
@Schema(description = "Telefone do hóspede", type = "string")
public class PhoneVO {
    
    @Schema(description = "Número do telefone", example = "(11) 98765-4321")
    private String phone;

    public PhoneVO() {
    }

    public PhoneVO(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Telefone não pode ser vazio");
        }
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
