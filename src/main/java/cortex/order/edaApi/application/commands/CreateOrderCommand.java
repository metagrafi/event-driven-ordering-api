package cortex.order.edaApi.application.commands;

import java.util.List;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record CreateOrderCommand(
    @NotBlank
    String customerName,
    @Valid
    @NotEmpty(message = "At least one item is required")
    List<CreateItemCommandComponent> items
) implements Request<OrderDto> {}

