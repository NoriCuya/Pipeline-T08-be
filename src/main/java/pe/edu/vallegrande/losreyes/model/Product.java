package pe.edu.vallegrande.losreyes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "InventoryProduct", description = "Producto del inventario")
@Document(collection = "products")
public class Product {

    @Id
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Nombre comercial del producto", example = "Vino Tinto Reserva")
    private String productName;

    @Schema(description = "Codigo interno o SKU", example = "VIN-RES-750")
    private String sku;

    @Schema(description = "Marca del producto", example = "Los Reyes")
    private String brand;

    @Schema(description = "Caracteristicas del producto", example = "Botella 750 ml, uva quebranta")
    private String attributes;

    @Schema(description = "Identificador numerico de categoria", example = "1")
    private Integer categoryId;

    @Schema(description = "Precio unitario", example = "49.90")
    private BigDecimal unitPrice;

    @Schema(description = "Cantidad disponible", example = "24")
    private Integer stock;

    @Schema(description = "Porcentaje de alcohol", example = "12.5")
    private BigDecimal alcoholPercentage;

    @Schema(description = "Fecha de vencimiento o consumo recomendado", example = "2027-12-31")
    private LocalDate expirationDate;

    @Schema(description = "Indica si es una edicion limitada", example = "false")
    private Boolean limitedEdition;

    @Schema(description = "Estado logico del registro", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean status; // 👈 Modificado: Sin inicializar en la declaración de clase

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime deletedAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime restoredAt;
}