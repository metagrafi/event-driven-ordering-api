package cortex.order.edaApi.application.commands;

import java.util.UUID;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Request;


public record DeleteOrderCommand (UUID id) implements Request<OrderDto>{}
