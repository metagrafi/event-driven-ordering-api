package cortex.order.edaApi.application.queries;

import java.util.UUID;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Request;

public record OrderByIdQuery (UUID id) implements Request<OrderDto> {}
