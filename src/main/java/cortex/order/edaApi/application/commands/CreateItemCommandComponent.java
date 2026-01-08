package cortex.order.edaApi.application.commands;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateItemCommandComponent(
    @NotBlank 
    String productName,
    @Min(value = 1, message = "Quantity must be >= 1") 
    int quantity,
    @DecimalMin(value = "0.01", message = "Price must be >= 0.01")
    BigDecimal price
) {}

