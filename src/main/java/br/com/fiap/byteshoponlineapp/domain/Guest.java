package br.com.fiap.byteshoponlineapp.domain;

import br.com.fiap.byteshoponlineapp.domain.vo.DocumentoVO;
import br.com.fiap.byteshoponlineapp.domain.vo.EmailVO;
import br.com.fiap.byteshoponlineapp.domain.vo.PhoneVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

@Entity
@Table(name = "guests")
@Schema(hidden = true)
public class Guest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String fullName;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "document", unique = true, nullable = false, length = 50))
    private DocumentoVO document;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "email", unique = true, nullable = false, length = 100))
    private EmailVO email;
    
    @Embedded
    @AttributeOverride(name = "phone", column = @Column(name = "phone", nullable = false, length = 20))
    private PhoneVO phone;

    public Guest() {
    }

    public Guest(String fullName, DocumentoVO document, EmailVO email, PhoneVO phone) {
        this.fullName = fullName;
        this.document = document;
        this.email = email;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public DocumentoVO getDocument() {
        return document;
    }

    public void setDocument(DocumentoVO document) {
        this.document = document;
    }

    public EmailVO getEmail() {
        return email;
    }

    public void setEmail(EmailVO email) {
        this.email = email;
    }

    public PhoneVO getPhone() {
        return phone;
    }

    public void setPhone(PhoneVO phone) {
        this.phone = phone;
    }
}
