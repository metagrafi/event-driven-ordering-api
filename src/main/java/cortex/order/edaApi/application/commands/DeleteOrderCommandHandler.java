package cortex.order.edaApi.application.commands;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.AppMapper;
import cortex.order.edaApi.domain.models.Order;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.exceptions.NotFoundException;
import cortex.order.edaApi.infrastructure.repositories.OrderRepository;
import cortex.order.edaApi.mediator.RequestHandler;
import jakarta.transaction.Transactional;



@Component
@Transactional
public class DeleteOrderCommandHandler
        implements RequestHandler<DeleteOrderCommand, OrderDto> {

    private final OrderRepository repository;
    private final AppMapper mapper;

    public DeleteOrderCommandHandler(
            OrderRepository repository,
            AppMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public OrderDto handle(DeleteOrderCommand command) {
        Order existing = repository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Order not found"));
        repository.delete(existing);
        return mapper.OrderToDto(existing);
    }

}
