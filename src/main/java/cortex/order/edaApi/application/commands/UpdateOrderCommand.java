package cortex.order.edaApi.application.commands;

import java.util.List;
import java.util.UUID;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record UpdateOrderCommand ( 
    UUID id,
    @Valid
    @NotEmpty(message = "At least one item is required")
    List<CreateItemCommandComponent> items
) implements Request<OrderDto> {}