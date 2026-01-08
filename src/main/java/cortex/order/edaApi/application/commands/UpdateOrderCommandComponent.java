package cortex.order.edaApi.application.commands;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record UpdateOrderCommandComponent ( 
    @Valid
    @NotEmpty(message = "At least one item is required")
    List<CreateItemCommandComponent> items
) {}
