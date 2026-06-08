package pe.edu.vallegrande.losreyes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ProductRequest", description = "Campos ingresables para registrar o actualizar productos")
public class ProductRequest {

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
}
