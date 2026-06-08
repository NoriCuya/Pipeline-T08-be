package pe.edu.vallegrande.losreyes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customers")
public class Customer {

    @Id
    @Schema(hidden = true) // 👈 OCULTAR: Lo genera MongoDB automáticamente
    private String id;

    private String firstName;
    private String lastName;
    private String documentType;
    private String documentNumber;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String ubigeoCode;
    private Byte customerTypeId;

    @Schema(hidden = true) // 👈 OCULTAR: Se controla por defecto en true en el Service
    private Boolean status = true;

    private LocalDate registrationDate;
    private LocalDate lastPurchaseDate;
    private BigDecimal lifetimeValue;
    private String customerPreferences;
    private String location;

    // 🛑 CAMPOS DE AUDITORÍA (Todos ocultos porque los maneja tu CustomerService)
    @CreatedDate
    @Schema(hidden = true) 
    private LocalDateTime createdAt;

    @Schema(hidden = true) 
    private LocalDateTime updatedAt; 

    @Schema(hidden = true) 
    private LocalDateTime deletedAt;

    @Schema(hidden = true) 
    private LocalDateTime restoredAt;
}